package com.spo.core_app.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePurchaseOrderDto {

    private LocalDate deliveryDate;

    private String remarks;

    private List<PurchaseOrderItemDto> purchaseOrderItemsDto;
}