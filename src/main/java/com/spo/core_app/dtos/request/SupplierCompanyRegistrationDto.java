package com.spo.core_app.dtos.request;


import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.enums.CompanyStatus;
import com.spo.core_app.enums.CompanyType;
import com.spo.core_app.enums.Currency;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Component
@AllArgsConstructor
@NoArgsConstructor

public class SupplierCompanyRegistrationDto {
    // Company Details
    private String legalName;
    private String displayName;

    private CompanyType companyType;
    private CompanyCategory companyCategory;
    private CompanyStatus companyStatus;

    private String taxId;
    private String taxRegNumber;
    private String govRegNumber;

    private String primaryContactNumber;
    private String contactName;

    private String contactEmail;

    private String addressLine1;
    private String addressLine2;
    private String addressLine3;

    private String city;
    private String country;


    // Supplier Organization Details
    private String supplierHead;


    // Financial Information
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
}
