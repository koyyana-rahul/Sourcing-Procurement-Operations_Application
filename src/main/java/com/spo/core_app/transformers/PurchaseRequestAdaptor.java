package com.spo.core_app.transformers;


import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.PurchaseRequestDto;
import com.spo.core_app.dtos.request.RequestItemDto;
import com.spo.core_app.models.PurchaseRequest;
import com.spo.core_app.models.RequestItem;
import com.spo.core_app.utilities.SystemUtility;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class PurchaseRequestAdaptor {

    public PurchaseRequest mapPurchaseRequestDtoToModel(PurchaseRequestDto purchaseRequestDto){

        PurchaseRequest purchaseRequest =  PurchaseRequest.builder()
                .requestId(SystemUtility.generate(SystemConstant.REQUEST_ENTITY_NAME))
                .title(purchaseRequestDto.getTitle())
                .description(purchaseRequestDto.getDescription())
                .requestPriority(purchaseRequestDto.getRequestPriority())
                .requestedDate(LocalDate.now())
                .requiredByDate(purchaseRequestDto.getRequiredByDate())
                .deliveryLocation(purchaseRequestDto.getDeliveryLocation())
                .remarks(purchaseRequestDto.getRemarks())
                .supplierCompanySysId(purchaseRequestDto.getSupplierCompanySysId())
                .build();

        List<RequestItem> requestItemList = new ArrayList<>();
        List<RequestItemDto> requestItemDtoList = purchaseRequestDto.getRequestItemsDto();
        for(RequestItemDto rtdto : requestItemDtoList){
            RequestItem requestItem = mapRequestItemDtoToModel(rtdto);
            requestItemList.add(requestItem);
        }
        purchaseRequest.setRequestItems(requestItemList);
        return purchaseRequest;
    }


    public RequestItem mapRequestItemDtoToModel(RequestItemDto requestItemDto){
        return RequestItem.builder()
                .requestItemId(SystemUtility.generate(SystemConstant.REQUESTITEM_ENTITY_NAME))
                .itemName(requestItemDto.getItemName())
                .description(requestItemDto.getDescription())
                .procurementCategory(requestItemDto.getProcurementCategory())
                .quantity(requestItemDto.getQuantity())
                .unitOfMeasure(requestItemDto.getUnitOfMeasure())
                .estimatedUnitPrice(requestItemDto.getEstimatedUnitPrice())
                .specifications(requestItemDto.getSpecifications())
                .build();
    }
}
