package com.spo.core_app.dtos.request;

import com.spo.core_app.enums.RequestPriority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SourcingRequestDto {
    private String title;

    private String description;

    private RequestPriority requestPriority;

    private LocalDate requiredByDate;

    private String deliveryLocation;

    private String remarks;

    private List<UUID> supplierCompanySysIds;

    private List<RequestItemDto> requestItems;

}
