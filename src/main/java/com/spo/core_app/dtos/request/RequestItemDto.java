package com.spo.core_app.dtos.request;

import com.spo.core_app.enums.ProcurementCategory;
import com.spo.core_app.enums.UnitOfMeasure;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Component

public class RequestItemDto {
    private String itemName;

    private String description;

    private ProcurementCategory procurementCategory;

    private Integer quantity;

    private UnitOfMeasure unitOfMeasure;

    private BigDecimal estimatedUnitPrice;

    private String specifications;






}
