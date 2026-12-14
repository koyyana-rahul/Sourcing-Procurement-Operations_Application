package com.spo.core_app.controllers;


import com.spo.core_app.dtos.request.InviteEmployeeRequestDto;
import com.spo.core_app.dtos.request.LoginRequestDTO;
import com.spo.core_app.exceptions.AlreadyExist;
import com.spo.core_app.exceptions.InvalidUserCredentials;
import com.spo.core_app.exceptions.NotRegisteredUser;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.responses.LoginResponseDto;
import com.spo.core_app.services.AuthService;
import com.spo.core_app.services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private AuthService authService;
    private EmployeeService employeeService;

    @Autowired
    public EmployeeController(AuthService authService, EmployeeService employeeService){
        this.authService = authService;
        this.employeeService = employeeService;
    }

    @PostMapping("/login")
    public ResponseEntity validateEmployeeCredentials(@RequestBody LoginRequestDTO loginRequestDTO){

            LoginResponseDto loginResponseDTO = authService.authenticateEmployee(loginRequestDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "user successfully logged in");
            response.put("data", loginResponseDTO);
            // if you want to return the successfull messsage also along with the obj follow this
            return new ResponseEntity(response, HttpStatus.OK);

    }


    @PostMapping("/inviteEmployee")
    public ResponseEntity inviteEmployee(@RequestBody InviteEmployeeRequestDto inviteEmployeeRequestDto, @RequestHeader String token){
        //authorize whether the user hitting this private endpoint is having the access to invite_user.

            Employee invitor = authService.isUserAllowedToPerformOperation(token,"INVITE-EMPLOYEE");
            Employee invitee = employeeService.inviteEmployee(inviteEmployeeRequestDto,invitor);
            HashMap<String, Object> response = new HashMap<>();
            response.put("message", "employee successfully invited with an email sent");
            response.put("data", invitee);
            return new ResponseEntity(response,HttpStatus.OK);

    }



}
