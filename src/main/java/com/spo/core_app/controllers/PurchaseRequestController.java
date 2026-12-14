package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.PurchaseRequestDto;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.PurchaseRequest;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.PurchaseRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/purchaserequest")
public class PurchaseRequestController {
    private PurchaseRequestService purchaseRequestService;
    private AuthService authService;

    @Autowired
    public PurchaseRequestController(PurchaseRequestService purchaseRequestService, AuthService authService){
        this.purchaseRequestService = purchaseRequestService;
        this.authService = authService;
    }

    @PostMapping("/createpurchaserequest")
    public ResponseEntity createPurchaseRequest(@RequestBody PurchaseRequestDto purchaseRequestDto, @RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"CREATE_PURCHASE_REQUEST");
            PurchaseRequest purchaseRequest = purchaseRequestService.createPurchaseRequest(purchaseRequestDto,employee);
            return new ResponseEntity(purchaseRequest,HttpStatus.OK);

    }

    @GetMapping("/viewpurchaserequests")
    public ResponseEntity viewPurchaseRequests(@RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_PURCHASE_REQUEST");
            List<PurchaseRequest> purchaseRequests = purchaseRequestService.viewPurchaseRequests(employee);
            return new ResponseEntity(purchaseRequests, HttpStatus.OK);

    }

    @PatchMapping ("/rejectpurchaserequest")
    public ResponseEntity RejectPurchaseRequest(@RequestHeader String token,@RequestParam UUID PurchaseRequestSysId){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"APPROVE_REJECT_PURCHASE_REQUEST");
            String message = purchaseRequestService.rejectPurchaseRequest(PurchaseRequestSysId,employee);
            return new ResponseEntity(message, HttpStatus.OK);

    }

}
