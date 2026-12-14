package com.spo.core_app.services;

import com.spo.core_app.dtos.request.PurchaseRequestDto;
import com.spo.core_app.enums.CompanyType;
import com.spo.core_app.enums.RequestStatus;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.*;
import com.spo.core_app.repositories.PurchaseRequestRepository;
import com.spo.core_app.repositories.RequestItemRepository;
import com.spo.core_app.transformers.PurchaseRequestAdaptor;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class PurchaseRequestService {

    private PurchaseRequestRepository purchaseRequestRepository;
    private PurchaseRequestAdaptor purchaseRequestAdaptor;
    private SupplierCompanyService supplierCompanyService;
    private RequestItemRepository requestItemRepository;

    @Autowired
    public PurchaseRequestService(PurchaseRequestRepository purchaseRequestRepository,PurchaseRequestAdaptor purchaseRequestAdaptor,SupplierCompanyService supplierCompanyService,RequestItemRepository requestItemRepository){
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.purchaseRequestAdaptor = purchaseRequestAdaptor;
        this.supplierCompanyService = supplierCompanyService;
        this.requestItemRepository = requestItemRepository;

    }

    @Transactional
    public PurchaseRequest createPurchaseRequest(PurchaseRequestDto purchaseRequestDto, Employee employee){
        PurchaseRequest purchaseRequest = purchaseRequestAdaptor.mapPurchaseRequestDtoToModel(purchaseRequestDto);
        purchaseRequest.setRequestedBySysId(employee.getSysId());
        purchaseRequest.setProcurementCompanySysId(employee.getCompany().getSysId());
        purchaseRequest.setRequestStatus(RequestStatus.SUBMITTED);

        BigDecimal total = BigDecimal.ZERO;
        for (RequestItem requestItem : purchaseRequest.getRequestItems()) {

            requestItemRepository.save(requestItem);
            BigDecimal itemTotal = requestItem.getEstimatedUnitPrice().multiply(BigDecimal.valueOf(requestItem.getQuantity()));
            total = total.add(itemTotal);
        }

        purchaseRequest.setEstimatedTotalAmount(total);

        SupplierCompany supplierCompany =supplierCompanyService.getSupplierComany(purchaseRequest.getSupplierCompanySysId());
        List<RequestItem> requestItemList = purchaseRequest.getRequestItems();


        String supplierCompanyCategoryString = supplierCompany.getCompanyCategory().name();

        for(RequestItem requestItem : requestItemList){
            String requestItemProcurementCategpryString = requestItem.getProcurementCategory().name();

            if(!requestItemProcurementCategpryString.equals(supplierCompanyCategoryString)){
                System.out.println("incorrect");
                throw new InvalidData("Incorrect Purchase Request entries,check Entered Data again");
            }
        }
        return purchaseRequestRepository.save(purchaseRequest);
    }

    public List<PurchaseRequest> viewPurchaseRequests(Employee employee){
        UUID companySysId = employee.getCompany().getSysId();

        if (employee.getCompany().getCompanyType() == CompanyType.PROCUREMENT) {
            List<PurchaseRequest> procurementPurchaseRequests= purchaseRequestRepository.findByProcurementCompanySysId(companySysId);
            if(procurementPurchaseRequests.isEmpty()){
                throw new NotFound("No active purchase requests from procurement dashboard");
            }
            return procurementPurchaseRequests;
        }else{
            List<PurchaseRequest> supplierPurchaseRequests= purchaseRequestRepository.findBySupplierCompanySysId(companySysId);
            if(supplierPurchaseRequests.isEmpty()){
                throw new NotFound("No active purchase requests from supplier dashboard");
            }
            return supplierPurchaseRequests;
        }
    }
    @Transactional
    public String rejectPurchaseRequest(UUID PurchaseRequestSysId, Employee employee){
       PurchaseRequest purchaseRequest = purchaseRequestRepository.findById(PurchaseRequestSysId).orElseThrow(()-> new NotFound("purchase request not found"));

       if(!employee.getCompany().getSysId().equals(purchaseRequest.getSupplierCompanySysId())){
           throw new UnauthorisedUser("u cannot reject other company's purchase request");
       }

       if(purchaseRequest.getRequestStatus() !=RequestStatus.SUBMITTED){
           throw new InvalidData("Purchase request cannot be processed");
       }

       purchaseRequest.setRequestStatus(RequestStatus.REJECTED);

       purchaseRequestRepository.save(purchaseRequest);

        return "Purchase request rejected successfully";



    }
}
