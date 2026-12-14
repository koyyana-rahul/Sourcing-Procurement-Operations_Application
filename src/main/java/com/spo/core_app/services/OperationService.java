package com.spo.core_app.services;


import com.spo.core_app.models.Company;
import com.spo.core_app.models.Operation;
import com.spo.core_app.repositories.OperationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class OperationService {

    private OperationRepository operationRepository;

    @Autowired
    public OperationService(OperationRepository operationRepository){
        this.operationRepository=operationRepository;
    }

    // categorize what all operations belong to what all roles
    // example SuperAdmin role

    public List<Operation> fetchAllCompanySuperAdminOperations(Company company){
        if(company.getCompanyType().name().equals("PROCUREMENT")){
            return operationRepository.findByOperationCategoryIn(List.of("PROCUREMENT", "PROCUREMENT/SUPPLIER"));
        }else{
            return operationRepository.findByOperationCategoryIn(List.of("SUPPLIER", "PROCUREMENT/SUPPLIER"));
        }
    }

    public List<Operation> fetchOperationsByOperationList(List<String> operationNames){
        List<Operation> operations = new ArrayList<>();
        for(String operation :operationNames){
            Optional<Operation> op = operationRepository.findByOperationName(operation);

            if(op.isEmpty()){
                log.error("the operation " + op + " is not present in the DB");
            }else{
                operations.add(op.get());
            }
        }
        return operations;
    }
}
