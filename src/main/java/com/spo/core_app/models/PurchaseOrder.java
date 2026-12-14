
package com.spo.core_app.models;

import com.spo.core_app.enums.PurchaseOrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "purchase_order")
public class PurchaseOrder extends GlobalRecord {

    private String purchaseOrderId;

    private UUID purchaseRequestSysId;

    private UUID procurementCompanySysId;
    private UUID supplierCompanySysId;

    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    private PurchaseOrderStatus orderStatus;

    private BigDecimal totalAmount;

    private String remarks;

    @OneToMany
    private List<PurchaseOrderItem> purchaseOrderItems;
}