package com.spo.core_app.models;


import com.spo.core_app.enums.SourcingRequestSupplierStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "sourcing_request_supplier")
public class SourcingRequestSupplier extends GlobalRecord {

    private UUID supplierCompanySysId;

    @Enumerated(EnumType.STRING)
    private SourcingRequestSupplierStatus status;

    private BigDecimal bidAmount;

    private LocalDateTime respondedAt;

    private String supplierRemarks;
}
