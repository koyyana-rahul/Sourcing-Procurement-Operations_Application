package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.CreatePurchaseOrderDto;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.PurchaseOrder;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.PurchaseOrderService;
import com.spo.core_app.services.PurchaseRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/purchaseorder")
public class PurchaseOrderController {

    private AuthService authService;
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    public PurchaseOrderController(AuthService authService,PurchaseOrderService purchaseOrderService){
        this.authService = authService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping("/createpurchaseorder")
    public ResponseEntity createPurchaseOrder(@RequestHeader String token, @RequestParam UUID purchaseRequestSysId, @RequestBody CreatePurchaseOrderDto createPurchaseOrderDto) {

            Employee employee = authService.isUserAllowedToPerformOperation(token, "CREATE_PURCHASE_ORDER");
            PurchaseOrder purchaseOrder = purchaseOrderService.createPurchaseOrder(purchaseRequestSysId, createPurchaseOrderDto, employee);
            return new ResponseEntity<>(purchaseOrder, HttpStatus.CREATED);

    }
}
