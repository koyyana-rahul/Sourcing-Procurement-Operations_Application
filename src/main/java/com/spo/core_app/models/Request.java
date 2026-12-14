package com.spo.core_app.models;


import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.enums.ProcurementCategory;
import com.spo.core_app.enums.RequestPriority;
import com.spo.core_app.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Data
@Entity
@Table(name = "request")
public class Request extends GlobalRecord{
    private String requestId;

    private String title;

    private String description;

    private UUID procurementCompanySysId;

    private UUID requestedBySysId;

    @Enumerated(EnumType.STRING)
    private RequestPriority requestPriority;

    @Enumerated(EnumType.STRING)
    private RequestStatus requestStatus;

    private LocalDate requestedDate;

    private LocalDate requiredByDate;

    private String deliveryLocation;

    private String remarks;

    @OneToMany
    private List<RequestItem> requestItems;

}
