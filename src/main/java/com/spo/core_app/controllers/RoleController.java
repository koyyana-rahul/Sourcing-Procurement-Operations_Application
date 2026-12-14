package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.CreateRoleRequestDto;
import com.spo.core_app.exceptions.AlreadyExist;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.Role;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    private AuthService authService;
    private RoleService roleService;

    @Autowired
    public RoleController(AuthService authService, RoleService roleService){
        this.authService = authService;
        this.roleService = roleService;
    }

    @PostMapping("/createRole")
    public ResponseEntity createRole(@RequestBody CreateRoleRequestDto createRoleRequestDto, @RequestHeader String token){

        // we have authenticated the user accessing this private endpoint so
        // now we need to authorize the user accessing this private endpoint whether he has the role which has the operation CREATE_ROLE in his role.

           Employee employee = authService.isUserAllowedToPerformOperation(token,"CREATE_ROLE");
           // now if employee not null means he has the role with the operation createRole and is authorised
           // so create the role passing the createRoleRequestDto and employee as we are creating role for that Procurement Company so the detail will be in the employee only.
           Role role = roleService.createRole(createRoleRequestDto,employee);
           return new ResponseEntity(role, HttpStatus.CREATED);

    }
}
