package com.spo.core_app.models;

import com.spo.core_app.enums.ProcurementCategory;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "purchase_order_item")
public class PurchaseOrderItem extends GlobalRecord {

    private String purchaseOrderItemId;

    private String itemName;

    private String description;

    @Enumerated(EnumType.STRING)
    private ProcurementCategory procurementCategory;

    private Integer quantity;

    private String unitOfMeasure;

    // Final price agreed with supplier
    private BigDecimal unitPrice;

    private String specifications;
}