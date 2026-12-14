package com.spo.core_app.services;

import com.spo.core_app.dtos.request.*;
import com.spo.core_app.enums.RequestStatus;
import com.spo.core_app.enums.SourcingRequestSupplierStatus;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.*;
import com.spo.core_app.repositories.RequestItemRepository;
import com.spo.core_app.repositories.SourcingRequestRepository;
import com.spo.core_app.repositories.SourcingRequestSupplierRepository;
import com.spo.core_app.transformers.SourcingRequestAdaptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class SourcingRequestService {

    private SourcingRequestAdaptor sourcingRequestAdaptor;
    private RequestItemRepository requestItemRepository;
    private SourcingRequestRepository sourcingRequestRepository;
    private SupplierCompanyService supplierCompanyService;
    private SourcingRequestSupplierRepository sourcingRequestSupplierRepository;
    private PurchaseRequestService purchaseRequestService;

    @Autowired
    public SourcingRequestService(SourcingRequestAdaptor sourcingRequestAdaptor,RequestItemRepository requestItemRepository,SourcingRequestRepository sourcingRequestRepository,SupplierCompanyService supplierCompanyService,SourcingRequestSupplierRepository sourcingRequestSupplierRepository,PurchaseRequestService purchaseRequestService){
        this.sourcingRequestAdaptor = sourcingRequestAdaptor;
        this.requestItemRepository = requestItemRepository;
        this.sourcingRequestRepository = sourcingRequestRepository;
        this.supplierCompanyService = supplierCompanyService;
        this.sourcingRequestSupplierRepository = sourcingRequestSupplierRepository;
        this.purchaseRequestService = purchaseRequestService;
    }

    public SourcingRequest createSourcingRequest(SourcingRequestDto sourcingRequestDto, Employee employee) {

        SourcingRequest sourcingRequest = sourcingRequestAdaptor.mapSourcingRequestDtoToModel(sourcingRequestDto);
       // List<SourcingRequestSupplier> sourcingRequestSuppliers = sourcingRequestAdaptor.mapSuppliersToModel(sourcingRequestDto.getSupplierCompanySysIds());
        List<SourcingRequestSupplier> sourcingRequestSuppliers = new ArrayList<>();
        // Backend-controlled values
        sourcingRequest.setRequestedBySysId(employee.getSysId());
        sourcingRequest.setProcurementCompanySysId(employee.getCompany().getSysId());
        sourcingRequest.setRequestStatus(RequestStatus.SUBMITTED);

        // Save Request Items
        List<RequestItem> requestItemList = sourcingRequest.getRequestItems();
        for (RequestItem requestItem : requestItemList) {
            requestItemRepository.save(requestItem);
        }

        // Get the suppliers sysid selected by the procurement employee
        List<UUID> supplierCompanySysIds = new ArrayList<>();
        for (UUID supplierCompanySysId : sourcingRequestDto.getSupplierCompanySysIds()) {
            supplierCompanySysIds.add(supplierCompanySysId);
        }


        // Validate every selected supplier
        for (UUID supplierCompanySysId : supplierCompanySysIds) {
            SupplierCompany supplierCompany = supplierCompanyService.getSupplierComany(supplierCompanySysId);
            String supplierCompanyCategoryString = supplierCompany.getCompanyCategory().name();

            // Check every RequestItem against this supplier
            for (RequestItem requestItem : requestItemList) {
                String requestItemProcurementCategoryString = requestItem.getProcurementCategory().name();
                if (!requestItemProcurementCategoryString.equals(supplierCompanyCategoryString)) {
                    throw new InvalidData("Incorrect Sourcing Request entries, " + "supplier category does not match request item category");
                }
            }

            // Supplier passed validation
            SourcingRequestSupplier sourcingRequestSupplier = SourcingRequestSupplier.builder().supplierCompanySysId(supplierCompanySysId).status(SourcingRequestSupplierStatus.SENT).build();
            sourcingRequestSuppliers.add(sourcingRequestSupplier);
        }

        // If you don't want to manually save this and want to auto save this when saving the sourcingRequest in
        //sourcingRequestRepository then use the below in the model class...
        // @OneToMany(cascade = CascadeType.ALL)
        //private List<SourcingRequestSupplier> sourcingRequestSuppliers;

        for (SourcingRequestSupplier supplier : sourcingRequestSuppliers) {
            sourcingRequestSupplierRepository.save(supplier);
        }

        // Attach all validated suppliers to the Sourcing Request
        sourcingRequest.setSourcingRequestSuppliers(sourcingRequestSuppliers);

        // Finally save the Sourcing Request
        return sourcingRequestRepository.save(sourcingRequest);
    }




    public SourcingRequestSupplier respondToSourcingRequest(
            UUID sourcingRequestSupplierSysId, RespondToSourcingRequestDto dto, Employee employee) {

        SourcingRequestSupplier sourcingRequestSupplier = sourcingRequestSupplierRepository.findById(sourcingRequestSupplierSysId).orElseThrow(() -> new NotFound("Sourcing request supplier not found"));

        // Company-level authorization
        if (!sourcingRequestSupplier.getSupplierCompanySysId().equals(employee.getCompany().getSysId())) {
            throw new UnauthorisedUser("You cannot respond to this sourcing request");
        }

        // Validate whether supplier is actually allowed to respond
        if (sourcingRequestSupplier.getStatus() != SourcingRequestSupplierStatus.SENT && sourcingRequestSupplier.getStatus() != SourcingRequestSupplierStatus.VIEWED) {
            throw new InvalidData("This sourcing request cannot be responded to");
        }

        // Supplier's response
        sourcingRequestSupplier.setBidAmount(dto.getBidAmount());

        sourcingRequestSupplier.setSupplierRemarks(dto.getSupplierRemarks());

        // Backend-controlled values
        sourcingRequestSupplier.setRespondedAt(LocalDateTime.now());
        sourcingRequestSupplier.setStatus(SourcingRequestSupplierStatus.RESPONDED);

        return sourcingRequestSupplierRepository.save(sourcingRequestSupplier);
    }

    @Transactional
    public List<SourcingRequestSupplier> acceptRejectSourcingRequest(UUID sourcingRequestSysId, AcceptRejectSourcingRequestDto dto, Employee employee) {
        // 1. Find the sourcing request
        SourcingRequest sourcingRequest = sourcingRequestRepository.findById(sourcingRequestSysId).orElseThrow(() -> new NotFound("Sourcing request not found"));

        // 2. Company-level authorization
        UUID employeeCompanySysId = employee.getCompany().getSysId();

        if (!sourcingRequest.getProcurementCompanySysId().equals(employeeCompanySysId)) {
            throw new UnauthorisedUser("You are not authorized to manage this sourcing request");
        }

        // 3. Find the supplier selected by procurement employee
        List<SourcingRequestSupplier> sourcingRequestSuppliers = sourcingRequest.getSourcingRequestSuppliers();
        SourcingRequestSupplier selectedSupplier = null;

        for (SourcingRequestSupplier supplier : sourcingRequestSuppliers) {
            if (supplier.getSupplierCompanySysId().equals(dto.getSupplierCompanySysId())) {
                selectedSupplier = supplier;
                break;
            }
        }

        // 4. Make sure selected supplier actually belongs to this sourcing request
        if (selectedSupplier == null) {
            throw new InvalidData("Selected supplier is not part of this sourcing request");
        }

        // 5. Supplier must have responded before being accepted
        if (selectedSupplier.getStatus() != SourcingRequestSupplierStatus.RESPONDED ) {
            throw new InvalidData("Selected supplier has not responded to the sourcing request");
        }

        // 6. Accept selected supplier
        selectedSupplier.setStatus(SourcingRequestSupplierStatus.ACCEPTED);

        selectedSupplier.setSupplierRemarks(dto.getProcurementRemarks()
        );

        // 7. Reject all remaining suppliers
        for (SourcingRequestSupplier supplier :
                sourcingRequestSuppliers) {

            if (!supplier.getSysId().equals(selectedSupplier.getSysId())) {
                supplier.setStatus(SourcingRequestSupplierStatus.REJECTED);
            }
        }

        // 8. Save all supplier responses
        sourcingRequestSupplierRepository.saveAll(sourcingRequestSuppliers);

        // 9. Convert Sourcing Request items to RequestItemDto
        List<RequestItemDto> requestItemDtos = new ArrayList<>();

        for (RequestItem requestItem : sourcingRequest.getRequestItems()) {

            RequestItemDto requestItemDto =
                    RequestItemDto.builder()
                            .itemName(requestItem.getItemName())
                            .description(requestItem.getDescription())
                            .procurementCategory(requestItem.getProcurementCategory())
                            .quantity(requestItem.getQuantity())
                            .unitOfMeasure(requestItem.getUnitOfMeasure())
                            .estimatedUnitPrice(requestItem.getEstimatedUnitPrice())
                            .specifications(requestItem.getSpecifications())
                            .build();

            requestItemDtos.add(requestItemDto);
        }


        // 10. Create PurchaseRequestDto
        PurchaseRequestDto purchaseRequestDto = PurchaseRequestDto.builder()
                        .title(sourcingRequest.getTitle())
                        .description(sourcingRequest.getDescription())
                        .requestPriority(sourcingRequest.getRequestPriority())
                        .requiredByDate(sourcingRequest.getRequiredByDate())
                        .deliveryLocation(sourcingRequest.getDeliveryLocation())
                        .remarks(sourcingRequest.getRemarks())
                        .supplierCompanySysId(selectedSupplier.getSupplierCompanySysId())
                        .requestItemsDto(requestItemDtos)
                        .build();

        // 12. Create Purchase Request using existing flow
        purchaseRequestService.createPurchaseRequest(purchaseRequestDto, employee);


        // 13. Return updated supplier records
        return sourcingRequestSuppliers;


    }

    public SourcingRequest viewSourcingRequestFromProcurementSide(Employee employee, UUID sourcingRequestSysId){
        UUID procurementCompanySysId = employee.getCompany().getSysId();
        Optional<SourcingRequest> sourcingRequest = sourcingRequestRepository.findById(sourcingRequestSysId);

        if(sourcingRequest.isEmpty()){
            throw new NotFound("NO SOURCING REQUESTS FOUND FOR UR COMPANY");
        }

        if(!sourcingRequest.get().getProcurementCompanySysId().equals(procurementCompanySysId)){
            throw new UnauthorisedUser("not your sourcing request");
        }
        return sourcingRequest.get();
    }


}
