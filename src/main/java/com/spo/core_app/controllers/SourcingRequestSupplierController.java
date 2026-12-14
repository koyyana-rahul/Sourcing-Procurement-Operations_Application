package com.spo.core_app.controllers;


import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.SourcingRequestService;
import com.spo.core_app.services.SourcingRequestSupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("api/sourcingrequestsupplier")
public class SourcingRequestSupplierController {

        private SourcingRequestSupplierService sourcingRequestSupplierService;
        private AuthService authService;

        @Autowired
        public SourcingRequestSupplierController( SourcingRequestSupplierService sourcingRequestSupplierService, AuthService authService) {
            this.sourcingRequestSupplierService = sourcingRequestSupplierService;
            this.authService = authService;
        }

    @GetMapping("/viewsourcingrequestsfromsupplierside")
    public ResponseEntity viewSourcingRequestsFromSupplierSide(@RequestHeader String token) {

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SOURCING_REQUEST");
            List<SourcingRequestSupplier> sourcingRequestSuppliers = sourcingRequestSupplierService.viewSourcingRequestsFromSupplierSide(employee);
            return new ResponseEntity<>(sourcingRequestSuppliers, HttpStatus.OK);

    }
    @GetMapping("/viewsourcingrequestsfromsuppliersidebasedonsourcingrequest")
    public ResponseEntity viewSourcingRequestsFromSupplierSideBasedOnSourcingRequest(@RequestHeader String token, @RequestParam UUID sourcingRequestSysId) {

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SOURCING_REQUEST");
            SourcingRequest sourcingRequest = sourcingRequestSupplierService.viewSourcingRequestsFromSupplierSideBasedOnSourcingRequest(employee,sourcingRequestSysId);
            return new ResponseEntity<>(sourcingRequest, HttpStatus.OK);

    }
}
