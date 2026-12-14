package com.spo.core_app.services;

import com.spo.core_app.dtos.request.CreatePurchaseOrderDto;
import com.spo.core_app.dtos.request.PurchaseOrderItemDto;
import com.spo.core_app.enums.PurchaseOrderStatus;
import com.spo.core_app.enums.RequestStatus;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.PurchaseOrder;
import com.spo.core_app.models.PurchaseOrderItem;
import com.spo.core_app.models.PurchaseRequest;
import com.spo.core_app.repositories.PurchaseOrderItemRepository;
import com.spo.core_app.repositories.PurchaseOrderRepository;
import com.spo.core_app.repositories.PurchaseRequestRepository;
import com.spo.core_app.transformers.PurchaseOrderAdaptor;
import com.spo.core_app.transformers.PurchaseRequestAdaptor;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PurchaseOrderService {

    private PurchaseOrderRepository purchaseOrderRepository;
    private PurchaseRequestRepository purchaseRequestRepository;
    private PurchaseOrderItemRepository purchaseOrderItemRepository;
    private PurchaseOrderAdaptor purchaseOrderAdaptor;

    @Autowired
    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository, PurchaseRequestRepository purchaseRequestRepository, PurchaseOrderItemRepository purchaseOrderItemRepository, PurchaseOrderAdaptor purchaseOrderAdaptor){
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.purchaseOrderAdaptor = purchaseOrderAdaptor;
    }


    @Transactional
    public PurchaseOrder createPurchaseOrder(UUID purchaseRequestSysId, CreatePurchaseOrderDto purchaseOrderDto, Employee employee) {

        // 1. Find Purchase Request
        PurchaseRequest purchaseRequest = purchaseRequestRepository.findById(purchaseRequestSysId).orElseThrow(() -> new NotFound("Purchase request not found"));

        // 2. Supplier company from authenticated employee
        UUID supplierCompanySysId = employee.getCompany().getSysId();

        // 3. Verify that this Purchase Request was sent to this supplier company
        if (!purchaseRequest.getSupplierCompanySysId().equals(supplierCompanySysId)) {
            throw new UnauthorisedUser("You are not authorized to create a purchase order for this purchase request");
        }

        // 4. Validate Purchase Request status
        if (purchaseRequest.getRequestStatus() != RequestStatus.SUBMITTED) {
            throw new InvalidData("Purchase request cannot be processed");
        }

        // 5. Create Purchase Order
        PurchaseOrder purchaseOrder = PurchaseOrder.builder().
                purchaseOrderId(SystemUtility.generate("PURCHASEORDER"))
                        .purchaseRequestSysId(purchaseRequest.getSysId())
                        .procurementCompanySysId(purchaseRequest.getProcurementCompanySysId())
                        .supplierCompanySysId(supplierCompanySysId)
                        .deliveryDate(purchaseOrderDto.getDeliveryDate())
                        .remarks(purchaseOrderDto.getRemarks())
                        .orderStatus(PurchaseOrderStatus.CREATED)
                        .build();



        List<PurchaseOrderItem> purchaseOrderItemList = purchaseOrderAdaptor.mapPurchaseOrderItemtoModel(purchaseOrderDto.getPurchaseOrderItemsDto());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for(PurchaseOrderItem purchaseOrderItem : purchaseOrderItemList){
            BigDecimal itemTotal = purchaseOrderItem.getUnitPrice().multiply(BigDecimal.valueOf(purchaseOrderItem.getQuantity()));
            // purchaseOrderItem.setTotalPrice(itemTotal);
            totalAmount = totalAmount.add(itemTotal);
        }
        
        // 7. Set calculated values
        purchaseOrder.setPurchaseOrderItems(purchaseOrderItemList);
        purchaseOrder.setTotalAmount(totalAmount);

        // 8. Save items
        purchaseOrderItemRepository.saveAll(purchaseOrderItemList);

        // 9. Save Purchase Order
        return purchaseOrderRepository.save(purchaseOrder);
    }
}
