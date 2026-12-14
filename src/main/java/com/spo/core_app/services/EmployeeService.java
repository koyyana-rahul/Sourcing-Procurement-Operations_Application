package com.spo.core_app.services;


import com.spo.core_app.constants.MessageConstant;
import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.InviteEmployeeRequestDto;
import com.spo.core_app.dtos.request.LoginRequestDTO;
import com.spo.core_app.enums.UserStatus;
import com.spo.core_app.enums.UserType;
import com.spo.core_app.exceptions.*;
import com.spo.core_app.models.Company;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.ProcurementCompany;
import com.spo.core_app.models.Role;
import com.spo.core_app.repositories.EmployeeRepository;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
public class EmployeeService {

    private RoleService roleService;
    private EmployeeRepository employeeRepository;
    private NotificationService notificationService;
    private ExecutorService executorService;


    @Autowired
    public EmployeeService(RoleService roleService, EmployeeRepository employeeRepository, NotificationService notificationService,ExecutorService executorService) {
        this.roleService = roleService;
        this.employeeRepository = employeeRepository;
        this.notificationService = notificationService;
        this.executorService = executorService;
    }

    public Employee createSuperAdminForCompany(Company company) {
        Role role = roleService.createSuperAdminRole(company);
        Employee emp = Employee.builder().employeeId(SystemUtility.generate(SystemConstant.EMPLOYEE_ENTITY_NAME))
                .company(company)
                .password("Temp@123")// use generateRandomTempPassword for the user so we can send that
                // through the mail so the superAdmin User can use that login and reset and change his
                // pass in his first attempt.
                .userStatus(UserStatus.PENDING_ACTIVATION)
                .address1(company.getAddressLine1())
                .address2(company.getAddressLine2())
                .address3(company.getAddressLine3())
                .email(company.getContactEmail())
                .roles(List.of(role))
                .businessUnit("ADMIN")
                .costCenter("ADMIN")
                .firstName(company.getLegalName() + "_" + "SUPER_ADMIN")
                .lastName(company.getDisplayName())
                .build();
        // SUPER_ADMIN_ROLE
        if(company.getCompanyType().name().equals("PROCUREMENT")){
            emp.setUserType(UserType.PROCUREMENT_USER);
        }else{
            emp.setUserType(UserType.SUPPLIER_USER);
        }

        return employeeRepository.save(emp);

    }


    public Employee validateEmployeeCredentials(String email, String password) {
        Employee employee = employeeRepository.findByEmail(email);

        if (employee == null) {
            throw new NotRegisteredUser(MessageConstant.NOT_REGISTERED_USER_MESSAGE);
        } else if (employee != null && employee.getPassword().equals(password) && /* this email check also needed*/employee.getEmail().equals(email)) {
            return employee;
        } else {
            throw new InvalidUserCredentials(MessageConstant.INVALID_USER_CREDENTIALS_MESSGASE);
        }

    }

    public Employee findEmpByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }


    public Employee inviteEmployee(InviteEmployeeRequestDto inviteEmployeeRequestDto, Employee invitor) {

        Employee invitee = employeeRepository.findByEmail(inviteEmployeeRequestDto.getEmail());
        if(invitee!=null){
            throw new AlreadyExist("employee already exists");
        }

        List<Role> roles = roleService.fetchRoles(inviteEmployeeRequestDto.getRoleSysIds(),invitor);
        Optional<Employee> manager = employeeRepository.findById(inviteEmployeeRequestDto.getManagerSysId());
        if(manager.isEmpty()){
            throw new NotFound("manager not found");
        }
        if(!manager.get().getCompany().getSysId().equals(invitor.getCompany().getSysId())){
            throw  new UnauthorisedUser("you cannot add a different company's magnager to our company");
        }
        //If ur not using Optional do .orElse() Employee manager = employeeRepository.findById(inviteEmployeeRequestDto.getManagerSysId()).orElse(null);
         invitee = Employee.builder()
                .firstName(inviteEmployeeRequestDto.getFirstName())
                .lastName(inviteEmployeeRequestDto.getLastName())
                .email(inviteEmployeeRequestDto.getEmail())
                .password("Xyz@123")
                .manager(manager.get())
                .address1(inviteEmployeeRequestDto.getAddress1())
                .address2(inviteEmployeeRequestDto.getAddress2())
                .address3(inviteEmployeeRequestDto.getAddress3())
                .businessUnit(inviteEmployeeRequestDto.getBusinessUnit())
                .company(invitor.getCompany())
                .employeeId(inviteEmployeeRequestDto.getEmployeeId())
                .roles(roles)
                .build();
        // send a notification to the invitee ie  inviteEmployeeRequestDto.getEmail or use invitee.getEmail() as email and generate a temp pass so that he can login and be redirected to change his pass.
        executorService.submit(() -> {
            notificationService.sendEmailtoInvtiedEmployee(inviteEmployeeRequestDto.getEmail(), inviteEmployeeRequestDto.getFirstName(), invitee.getPassword());
        });

        // if notification goes save the invitee in the DB.
        employeeRepository.save(invitee);
        return invitee;
    }


}
