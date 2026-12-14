package com.spo.core_app.dtos.request;

import com.spo.core_app.enums.EmploymentType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class InviteEmployeeRequestDto {
    private String firstName;
    private String lastName;
    private String email;
 //   private String password; we send that employee a temp pass so he can login in and immediately be redirected to change pass of his choice.
    private String phoneNumber;
    private String address1;
    private String address2;
    private String address3;
    private LocalDate joiningDate;
    private String employeeId;
    private String designation;
    private String department;
    private String costCenter;
    private String businessUnit;
    private EmploymentType employmentType;
    private UUID managerSysId; // OR Write the manager Name from the dropdown box. Since using primaryKey, by default findById id there we are going with UUID ie PK
    private BigDecimal approvalLimit;
    private Boolean procurementApprover;
    private Boolean financeApprover;
    private List<UUID> roleSysIds; // or select the String roleNames from the dropdown box. Since using primaryKey, by default findById id there we are going with UUID ie PK

}
