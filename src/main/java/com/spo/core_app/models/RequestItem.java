package com.spo.core_app.models;

import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.enums.ProcurementCategory;
import com.spo.core_app.enums.UnitOfMeasure;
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
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "request_item")
public class RequestItem extends GlobalRecord {

    private String requestItemId;
    private String itemName;

    private String description;

    @Enumerated(EnumType.STRING)
    private ProcurementCategory procurementCategory;

    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private UnitOfMeasure unitOfMeasure;

    private BigDecimal estimatedUnitPrice;

    private String specifications;


}
