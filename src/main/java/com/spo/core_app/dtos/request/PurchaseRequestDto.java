package com.spo.core_app.dtos.request;


import com.spo.core_app.enums.RequestPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Component

public class PurchaseRequestDto {

    private String title;

    private String description;

    private RequestPriority requestPriority;

    private LocalDate requiredByDate;

    private String deliveryLocation;

    private UUID supplierCompanySysId;

    private String remarks;

    private List<RequestItemDto> requestItemsDto;
}
