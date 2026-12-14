package com.spo.core_app.jobs;

import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.models.Operation;
import com.spo.core_app.repositories.OperationRepository;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class SystemJob {

    private OperationRepository operationRepository;

    @Autowired
    public SystemJob(OperationRepository operationRepository){
    this.operationRepository=operationRepository;
    }

    public List<Operation> getAllSystemOperations(){
         return List.of(
                 Operation.builder()
                         .id("OPR-1")
                         .operationName("CREATE_PURCHASE_REQUEST")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-2")
                         .operationName("CANCEL_PURCHASE_REQUEST")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-3")
                         .operationName("CREATE_SOURCING_REQUEST")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-4")
                         .operationName("SEND_SOURCING_REQUEST")
                         .operationCategory("PROCUREMENT")
                         .build(),


                 Operation.builder()
                         .id("OPR-5")
                         .operationName(getViewSourcingRequest() + "_RESPONSES")
                         .operationCategory("PROCUREMENT")
                         .build(),


                 Operation.builder()
                         .id("OPR-6")
                         .operationName("EVALUATE_SOURCING_RESPONSES")
                         .operationCategory("PROCUREMENT")
                         .build(),


                 Operation.builder()
                         .id("OPR-7")
                         .operationName("VIEW_SUPPLIERS")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-8")
                         .operationName("VIEW_SUPPLIER_DETAILS")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-9")
                         .operationName("ACCEPT_REJECT_SOURCING_REQUEST")
                         .operationCategory("PROCUREMENT")
                         .build(),

                 Operation.builder()
                         .id("OPR-10")
                         .operationName("CREATE_PURCHASE_ORDER")
                         .operationCategory("SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-11")
                         .operationName("APPROVE_REJECT_PURCHASE_REQUEST")
                         .operationCategory("SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-12")
                         .operationName("RESPOND_TO_SOURCING_REQUEST")
                         .operationCategory("SUPPLIER")
                         .build(),


                 Operation.builder()
                         .id("OPR-13")
                         .operationName("VIEW_SOURCING_REQUEST_RESPONSE")
                         .operationCategory("SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-14")
                         .operationName("VIEW_PURCHASE_REQUEST")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-15")
                         .operationName("VIEW_PURCHASE_REQUEST_RESPONSE")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-16")
                         .operationName("VIEW_PURCHASE_REQUEST")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-17")
                         .operationName("INVITE-EMPLOYEE")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-18")
                         .operationName("VIEW_SOURCING_REQUEST")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-19")
                         .operationName("CREATE_ROLE")
                         .operationCategory("PROCUREMENT/SUPPLIER")
                         .build(),

                 Operation.builder()
                         .id("OPR-20")
                         .operationName("INVITE_USER")
                         .operationCategory("SYSTEM")
                         .build(),

                 Operation.builder()
                         .id("OPR-21")
                         .operationName("VIEW_USER")
                         .operationCategory("SYSTEM")
                         .build(),

                 Operation.builder()
                         .id("OPR-22")
                         .operationName("UPDATE_USER")
                         .operationCategory("SYSTEM")
                         .build(),

                 Operation.builder()
                         .id("OPR-23")
                         .operationName("ASSIGN_ROLE")
                         .operationCategory("SYSTEM")
                         .build(),

                 Operation.builder()
                         .id("OPR-24")
                         .operationName("REMOVE_ROLE")
                         .operationCategory("SYSTEM")
                         .build(),

                 Operation.builder()
                         .id("OPR-25")
                         .operationName("VIEW_ROLE")
                         .operationCategory("SYSTEM")
                         .build()
                 );
    }

    private static @NonNull String getViewSourcingRequest() {
        return "VIEW_SOURCING_REQUEST";
    }


    @Scheduled(fixedRate = 30000, initialDelay = 5000)
    public void loadAllOperations(){
        // or noramlly also we can call getAllSystemOperations();
        // if local variable is same as instance var then using this is advised to differentiate.

        List<Operation> operations = this.getAllSystemOperations();

        for(Operation operation : operations){

            SystemUtility.setGlobalRecordProperties(operation,
                    LocalDateTime.now(),
                    LocalDateTime.now(),
                    SystemConstant.APPLICATION_USER_NAME,
                    SystemConstant.APPLICATION_USER_NAME);

            Optional<Operation> opr = operationRepository.findByOperationName(operation.getOperationName());

            if(opr.isEmpty()){
                operationRepository.save(operation);
                log.info(String.format("the operation-Name %s got saved in the operations Table",operation.getOperationName()));
            }else{
                log.info(String.format("the operation-Name %s alreay exists in the operations table",operation.getOperationName()));
            }


        }
        System.out.println();
    }


}
