package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.ProcurementCompanyRegistrationDto;
import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.ProcurementCompany;
import com.spo.core_app.models.SupplierCompany;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.ProcurementCompanyService;
import com.spo.core_app.services.SupplierCompanyService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.boot.jaxb.hbm.internal.ExecuteUpdateResultCheckStyleConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.ExecutorService;


@Slf4j
@RestController
@RequestMapping("/api/procurementcompany")
public class ProcurementCompanyController {

    private ProcurementCompanyService procurementCompanyService;
    private SupplierCompanyService supplierCompanyService;
    private AuthService authService;

    @Autowired
    public ProcurementCompanyController(ProcurementCompanyService procurementCompanyService, SupplierCompanyService supplierCompanyService, AuthService authService) {
        this.procurementCompanyService = procurementCompanyService;
        this.supplierCompanyService = supplierCompanyService;
        this.authService=authService;
    }

    @PostMapping(value = "/register/procurementcompany", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity registerProcurementCompany(
            @RequestPart String prcourementCompanyDetails,
            @RequestPart MultipartFile procurementCompanyLogo,
            @RequestPart MultipartFile procurementCompanyRegCertificate){

        // convert String prcourementCompanyDetails text to Java Object
        ObjectMapper objectMapper = new ObjectMapper();
        ProcurementCompanyRegistrationDto procurementCompanyRegistrationDto = objectMapper.readValue(prcourementCompanyDetails, ProcurementCompanyRegistrationDto.class);
        // now pass the dto obj to the ProcurementCompanyService Class for businessLogic

        // need to add exceptions here ie try and catch


        ProcurementCompany procurementCompany = procurementCompanyService.registerProcurementCompany(procurementCompanyRegistrationDto, procurementCompanyLogo, procurementCompanyRegCertificate);

        return new ResponseEntity(procurementCompany, HttpStatus.CREATED);
    }






}
