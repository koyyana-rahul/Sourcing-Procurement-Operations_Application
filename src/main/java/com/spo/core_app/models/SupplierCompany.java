package com.spo.core_app.models;


import com.spo.core_app.enums.Currency;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.cache.interceptor.CompositeCacheOperationSource;

import java.math.BigDecimal;
import java.time.LocalDate;


@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_company")
public class SupplierCompany extends Company {

    private String supplierCompanyId;

    // Supplier Organization Details
    private String supplierHead;
    private String supplierEmail;
    private String supplierPhone;

    // Financial Information
    @Enumerated(EnumType.STRING)
    private Currency baseCurrency;
    private BigDecimal annualRevenue;
    private BigDecimal creditLimit;
    private BigDecimal outstandingAmount;

    // Payment Configuration
    private Integer paymentTermsDays;
    private Boolean advancePaymentRequired;
    private BigDecimal minimumOrderValue;

    // Compliance
    private Boolean complianceReviewRequired;
    private Boolean legalReviewRequired;
    private Boolean complianceApproved;

    // Erp Integration

    private String erpSystem;
    private String erpCompanyCode;
    private String costCenterPrefix;


    // Supplier Metrics
    private Integer activeContracts;
    private Integer activePurchaseOrders;
    private Integer totalPurchaseOrders;
    private BigDecimal totalPurchaseOrderValue;


    // Dates
    private LocalDate goLiveDate;
    private LocalDate lastAuditDate;

    private String remarks;



}
