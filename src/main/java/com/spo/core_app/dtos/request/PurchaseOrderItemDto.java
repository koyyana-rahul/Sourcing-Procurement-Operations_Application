package com.spo.core_app.dtos.request;

import com.spo.core_app.enums.ProcurementCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderItemDto {

    private String itemName;

    private String description;

    private ProcurementCategory procurementCategory;

    private Integer quantity;

    private String unitOfMeasure;

    private BigDecimal unitPrice;

    private String specifications;
}