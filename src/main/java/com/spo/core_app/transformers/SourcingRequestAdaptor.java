package com.spo.core_app.transformers;

import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.RequestItemDto;
import com.spo.core_app.dtos.request.SourcingRequestDto;
import com.spo.core_app.enums.SourcingRequestSupplierStatus;
import com.spo.core_app.models.RequestItem;
import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import com.spo.core_app.utilities.SystemUtility;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class SourcingRequestAdaptor {

    public SourcingRequest mapSourcingRequestDtoToModel(SourcingRequestDto dto) {

        SourcingRequest sourcingRequest =
                SourcingRequest.builder()
                        .requestId(SystemUtility.generate(SystemConstant.REQUEST_ENTITY_NAME))
                        .title(dto.getTitle())
                        .description(dto.getDescription())
                        .requestPriority(dto.getRequestPriority())
                        .requestedDate(LocalDate.now())
                        .requiredByDate(dto.getRequiredByDate())
                        .deliveryLocation(dto.getDeliveryLocation())
                        .remarks(dto.getRemarks())
                        .build();
        List<RequestItem> requestItems = new ArrayList<>();

        for (RequestItemDto itemDto : dto.getRequestItems()) {

            RequestItem requestItem = RequestItem.builder()
                            .requestItemId(SystemConstant.REQUESTITEM_ENTITY_NAME)
                            .itemName(itemDto.getItemName())
                            .description(itemDto.getDescription())
                            .procurementCategory(itemDto.getProcurementCategory())
                            .quantity(itemDto.getQuantity())
                            .unitOfMeasure(itemDto.getUnitOfMeasure())
                            .estimatedUnitPrice(itemDto.getEstimatedUnitPrice())
                            .specifications(itemDto.getSpecifications())
                            .build();

            requestItems.add(requestItem);
        }
        sourcingRequest.setRequestItems(requestItems);
        return sourcingRequest;
    }

    /*public List<SourcingRequestSupplier> mapSuppliersToModel(
            List<UUID> supplierCompanySysIds) {

        List<SourcingRequestSupplier> suppliers = new ArrayList<>();

        for (UUID supplierCompanySysId : supplierCompanySysIds) {

            SourcingRequestSupplier sourcingRequestSupplier =
                    SourcingRequestSupplier.builder()
                            .supplierCompanySysId(supplierCompanySysId)
                            .build();

            suppliers.add(sourcingRequestSupplier);
        }

        return suppliers;
    }*/
}
