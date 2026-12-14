package com.spo.core_app.dtos.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AcceptRejectSourcingRequestDto {

    private UUID supplierCompanySysId;

    private String procurementRemarks;

}
