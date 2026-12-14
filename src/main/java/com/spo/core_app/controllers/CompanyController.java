package com.spo.core_app.controllers;


import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.SupplierCompany;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.ProcurementCompanyService;
import com.spo.core_app.services.SupplierCompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private ProcurementCompanyService procurementCompanyService;
    private SupplierCompanyService supplierCompanyService;
    private AuthService authService;

    @Autowired
    public CompanyController(ProcurementCompanyService procurementCompanyService, SupplierCompanyService supplierCompanyService, AuthService authService) {
        this.procurementCompanyService = procurementCompanyService;
        this.supplierCompanyService = supplierCompanyService;
        this.authService=authService;
    }

    @GetMapping("/getallsuppliercompany")
    public ResponseEntity getAllSupplierCompanies(@RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SUPPLIERS");
            List<SupplierCompany> supplierCompanies = procurementCompanyService.getAllSupplierCompanies();
            return new ResponseEntity(supplierCompanies, HttpStatus.OK);

    }

    @GetMapping("/getallsuppliercompanyByPage/{pageNo}/{pageSize}")
    public ResponseEntity getAllSupplierCompaniesByPage(@PathVariable int pageNo, @PathVariable int pageSize, @RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SUPPLIERS");
            List<SupplierCompany> supplierCompanies = procurementCompanyService.getAllSupplierCompaniesByPage(pageNo, pageSize);
            return new ResponseEntity(supplierCompanies,HttpStatus.OK);

    }

    @GetMapping("/getallsuppliercompanyByPageSortedByName")
    public ResponseEntity getAllSupplierCompaniesByPageSortedByName(@RequestParam int pageNo, @RequestParam int pageSize, @RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SUPPLIERS");
            List<SupplierCompany> supplierCompanies = procurementCompanyService.getAllSupplierCompaniesByPageSortedByName(pageNo, pageSize);
            return new ResponseEntity(supplierCompanies,HttpStatus.OK);

    }

    @GetMapping("/getallsuppliercompanyByCategory")
    public ResponseEntity getSuppliersByCompanyCategory(@RequestParam CompanyCategory companyCategory, @RequestHeader String token){

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SUPPLIERS");
            List<SupplierCompany> supplierCompanies = procurementCompanyService.getSuppliersByCompanyCategory(companyCategory);
            return new ResponseEntity(supplierCompanies,HttpStatus.OK);

    }
}
