package com.spo.core_app.services;


import com.spo.core_app.enums.CompanyType;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import com.spo.core_app.repositories.RequestItemRepository;
import com.spo.core_app.repositories.SourcingRequestRepository;
import com.spo.core_app.repositories.SourcingRequestSupplierRepository;
import com.spo.core_app.transformers.SourcingRequestAdaptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class SourcingRequestSupplierService {

    private SourcingRequestSupplierRepository sourcingRequestSupplierRepository;
    private SourcingRequestRepository sourcingRequestRepository;

    @Autowired
    public SourcingRequestSupplierService(SourcingRequestSupplierRepository sourcingRequestSupplierRepository,SourcingRequestRepository sourcingRequestRepository){
        this.sourcingRequestSupplierRepository = sourcingRequestSupplierRepository;
        this.sourcingRequestRepository = sourcingRequestRepository;
    }


    public List<SourcingRequestSupplier> viewSourcingRequestsFromSupplierSide(Employee employee) {
        UUID suppliercompanySysId = employee.getCompany().getSysId();
        List<SourcingRequestSupplier> requests = sourcingRequestSupplierRepository.findBySupplierCompanySysId(suppliercompanySysId);
        if (requests.isEmpty()) {
            throw new NotFound("No sourcing requests found");
        }
        return requests;
    }

    public SourcingRequest viewSourcingRequestsFromSupplierSideBasedOnSourcingRequest(Employee employee,UUID sourcingRequestSysId){
        UUID suppliercompanySysId = employee.getCompany().getSysId();

        Optional<SourcingRequest> sourcingRequest = sourcingRequestRepository.findBySysIdAndSourcingRequestSuppliers_SupplierCompanySysId(sourcingRequestSysId, suppliercompanySysId);

        if (sourcingRequest.isEmpty()) {
            throw new NotFound("No sourcing requests found");
        }

        return sourcingRequest.get();
    }
}
