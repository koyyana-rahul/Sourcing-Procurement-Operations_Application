package com.spo.core_app.dtos.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespondToSourcingRequestDto {
    private BigDecimal bidAmount;

    private String supplierRemarks;

}
