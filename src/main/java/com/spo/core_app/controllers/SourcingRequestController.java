package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.AcceptRejectSourcingRequestDto;
import com.spo.core_app.dtos.request.RespondToSourcingRequestDto;
import com.spo.core_app.dtos.request.SourcingRequestDto;
import com.spo.core_app.exceptions.InvalidData;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.SourcingRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/sourcingrequest")
public class  SourcingRequestController {
    private SourcingRequestService sourcingRequestService;
    private AuthService authService;

    @Autowired
    public SourcingRequestController(SourcingRequestService sourcingRequestService, AuthService authService) {
        this.sourcingRequestService = sourcingRequestService;
        this.authService = authService;
    }

    @PostMapping("/createsourcingrequest")
    public ResponseEntity createSourcingRequest(@RequestBody SourcingRequestDto sourcingRequestDto, @RequestHeader String token) {
        try {
            Employee employee = authService.isUserAllowedToPerformOperation(token,"CREATE_SOURCING_REQUEST");
            SourcingRequest sourcingRequest = sourcingRequestService.createSourcingRequest(sourcingRequestDto, employee);
            return new ResponseEntity<>(sourcingRequest, HttpStatus.OK);
        }catch(UnauthorisedUser e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        }catch (InvalidData e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("internal error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/respondtosourcingrequest")
    public ResponseEntity respondToSourcingRequest(@RequestHeader String token, @RequestParam UUID sourcingRequestSupplierSysId, @RequestBody RespondToSourcingRequestDto respondToSourcingRequestDto) {
        try {
            Employee employee = authService.isUserAllowedToPerformOperation(token, "RESPOND_TO_SOURCING_REQUEST");
            SourcingRequestSupplier sourcingRequestSupplier = sourcingRequestService.respondToSourcingRequest(sourcingRequestSupplierSysId, respondToSourcingRequestDto, employee);
            return new ResponseEntity<>(sourcingRequestSupplier, HttpStatus.OK);
        } catch (UnauthorisedUser e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        } catch (NotFound e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (InvalidData e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Internal error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/acceptrejectsourcingrequest")// done by the procurement company
    public ResponseEntity acceptRejectSourcingRequest(@RequestHeader String token, @RequestParam UUID sourcingRequestSysId, @RequestBody AcceptRejectSourcingRequestDto dto) {

            Employee employee = authService.isUserAllowedToPerformOperation(token,"ACCEPT_REJECT_SOURCING_REQUEST");
            List<SourcingRequestSupplier> sourcingRequestSuppliers = sourcingRequestService.acceptRejectSourcingRequest(sourcingRequestSysId, dto, employee);
            HashMap<String,Object> response = new HashMap<>();
            response.put("mesaage","accepted the sourcing request of the supplier company u chose and sent the purchase request to the respective supplier company");
            response.put("data1",sourcingRequestSuppliers);
            //  response.put("data2",purchaseResquestDto); need to verify and add where the return type pf line 70 should be list<Object> where
            // 0th index containd the sourcingRequestSuppliers and the 1st index contains the purchaseResquestDto to know we have processed the dto.
            return new ResponseEntity<>(sourcingRequestSuppliers, HttpStatus.OK);

    }


    @GetMapping("/viewsourcingrequestsfromprocurementside")
    public ResponseEntity viewSourcingRequestsFromProcurementSide(@RequestHeader String token, @RequestParam UUID sourcingRequestSysId) {

            Employee employee = authService.isUserAllowedToPerformOperation(token,"VIEW_SOURCING_REQUEST");
            SourcingRequest sourcingRequest = sourcingRequestService.viewSourcingRequestFromProcurementSide(employee,sourcingRequestSysId);
            return new ResponseEntity<>(sourcingRequest, HttpStatus.OK);

    }



}
