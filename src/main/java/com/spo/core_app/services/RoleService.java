package com.spo.core_app.services;


import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.CreateRoleRequestDto;
import com.spo.core_app.exceptions.AlreadyExist;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Company;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.Operation;
import com.spo.core_app.models.Role;
import com.spo.core_app.repositories.RoleRepository;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLOutput;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class RoleService {

    private OperationService operationService;
    private RoleRepository roleRepository;

    @Autowired
    public RoleService(OperationService operationService, RoleRepository roleRepository){
        this.operationService = operationService;
        this.roleRepository = roleRepository;
    }

    // categorise roles with role specific operations
    // dont fetch all operations for maintRole as there are internal Employee specific roles as well
    // which the procurementCompany or Supplier Company employees shouldn't have.

    public Role createSuperAdminRole(Company company){
        List<Operation> operations =operationService.fetchAllCompanySuperAdminOperations(company);

        Role role = Role.builder().roleId(SystemUtility.generate(SystemConstant.ROLE_ENTITY_NAME))
                .roleName(company.getLegalName() + "_" +  "SUPER_ADMIN")
                .createdBy(SystemConstant.APPLICATION_USER_NAME)
                .updatedBy(SystemConstant.APPLICATION_USER_NAME)
                .operations(operations)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return roleRepository.save(role);
        // or you can do roleRepository.save(role);
        // and then return role;

    }

    public Role createRole(CreateRoleRequestDto createRoleRequestDto, Employee employee ){

        List<String> operationNames = createRoleRequestDto.getOperationNames();
        List<Operation> operations = operationService.fetchOperationsByOperationList(operationNames);
        if(!createRoleRequestDto.getRoleName().toUpperCase().contains(employee.getCompany().getCompanyType().name())){
            throw new UnauthorisedUser("you cannot create a "+createRoleRequestDto.getRoleName()+" role for your company");
        }
        Role role = Role.builder()
                .roleId(SystemUtility.generate("ROLE"))
                .roleName(employee.getCompany().getLegalName() + "_" + createRoleRequestDto.getRoleName())
                .operations(operations)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(employee.getEmail())
                .updatedBy(employee.getEmail())
                .build();
        // check if same role present or not if yes throw an caught exception
        Optional<Role> rolePresent = roleRepository.findByRoleName(role.getRoleName());
        if(rolePresent.isEmpty()){
            roleRepository.save(role);
        }else{
            throw new AlreadyExist("role already exixts");
        }
        return role;
    }

    public List<Role> fetchRoles(List<UUID> roleSysIds,Employee invitor){
        System.out.println(roleSysIds.get(0));
       // System.out.println(roleSysIds.get(1));
       // System.out.println(invitor);

        List<Role> roles = new ArrayList<>();

        for(UUID rolesysid : roleSysIds){
            Optional<Role> role = roleRepository.findById(rolesysid);

            if(role.isEmpty()){
                log.error("the role "+ role.get().getRoleName() + " is not present in the Role DB");
                throw new NotFound("role not found for your company");
            }
            String expectedPrefix =
                    invitor.getCompany().getLegalName() + "_";
            System.out.println(expectedPrefix);
            System.out.println(role.get().getRoleName());

            if (!role.get().getRoleName().startsWith(expectedPrefix)) {
                throw new UnauthorisedUser("You cannot assign a role belonging to another company");
            }
            roles.add(role.get());
        }
        System.out.println("fetchRoles reached end");
    return roles;
    }
}
