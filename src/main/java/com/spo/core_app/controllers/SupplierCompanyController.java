package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.CreatePurchaseOrderDto;
import com.spo.core_app.dtos.request.SupplierCompanyRegistrationDto;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.PurchaseOrder;
import com.spo.core_app.models.PurchaseRequest;
import com.spo.core_app.models.SupplierCompany;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.PurchaseOrderService;
import com.spo.core_app.services.PurchaseRequestService;
import com.spo.core_app.services.SupplierCompanyService;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/api/suppliercompany")
public class SupplierCompanyController {

    private SupplierCompanyService supplierCompanyService;
    private PurchaseRequestService purchaseRequestService;
    private AuthService authService;
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    public SupplierCompanyController(SupplierCompanyService supplierCompanyService, PurchaseRequestService purchaseRequestService, AuthService authService,PurchaseOrderService purchaseOrderService){
        this.supplierCompanyService = supplierCompanyService;
        this.purchaseRequestService = purchaseRequestService;
        this.authService = authService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping(value = "/register/suppliercompany", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity registerSupplierCompany(
            @RequestPart String SupplierCompanyDetails,
            @RequestPart MultipartFile supplierCompanyLogo,
            @RequestPart MultipartFile supplierCompanyRegCertificate
    ){

        ObjectMapper objectMapper = new ObjectMapper();
        SupplierCompanyRegistrationDto supplierCompanyRegistrationDto = objectMapper.readValue(SupplierCompanyDetails, SupplierCompanyRegistrationDto.class);
        SupplierCompany supplierCompany = supplierCompanyService.registerSupplierCompany(supplierCompanyRegistrationDto,supplierCompanyLogo,supplierCompanyRegCertificate);

        return new ResponseEntity(supplierCompany, HttpStatus.CREATED);
    }




}
