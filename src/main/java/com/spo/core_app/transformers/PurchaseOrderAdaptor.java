package com.spo.core_app.transformers;

import com.spo.core_app.dtos.request.PurchaseOrderItemDto;
import com.spo.core_app.models.PurchaseOrderItem;
import com.spo.core_app.utilities.SystemUtility;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class PurchaseOrderAdaptor {


    public List<PurchaseOrderItem> mapPurchaseOrderItemtoModel(List<PurchaseOrderItemDto> purchaseOrderItemDtoList){
        List<PurchaseOrderItem> purchaseOrderItems = new ArrayList<>();

        for (PurchaseOrderItemDto itemDto : purchaseOrderItemDtoList) {

            PurchaseOrderItem purchaseOrderItem = PurchaseOrderItem.builder()
                    .purchaseOrderItemId(SystemUtility.generate("PURCHASEORDERITEM"))
                    .itemName(itemDto.getItemName())
                    .description(itemDto.getDescription())
                    .procurementCategory(itemDto.getProcurementCategory())
                    .quantity(itemDto.getQuantity())
                    .unitOfMeasure(itemDto.getUnitOfMeasure())
                    .unitPrice(itemDto.getUnitPrice())
                    .specifications(itemDto.getSpecifications())
                    .build();

            purchaseOrderItems.add(purchaseOrderItem);
        }
        return purchaseOrderItems;
    }
}
