package com.spo.core_app.services;

import com.spo.core_app.constants.MessageConstant;
import com.spo.core_app.dtos.request.LoginRequestDTO;
import com.spo.core_app.exceptions.InvalidUserCredentials;
import com.spo.core_app.exceptions.UnauthorisedUser;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.Operation;
import com.spo.core_app.models.Role;
import com.spo.core_app.responses.LoginResponseDto;
import com.spo.core_app.utilities.JWTUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class AuthService {

    private EmployeeService employeeService;
    private JWTUtility jwtUtility;

    @Autowired
    public AuthService(EmployeeService employeeService, JWTUtility jwtUtility){
        this.employeeService = employeeService;
        this.jwtUtility = jwtUtility;
    }


    public LoginResponseDto authenticateEmployee(LoginRequestDTO loginRequestDTO) throws InvalidUserCredentials {
        String email = loginRequestDTO.getEmail();
        String password = loginRequestDTO.getPassword();
        Employee employee = employeeService.validateEmployeeCredentials(email,password);
        // generate JWT token
        String token = jwtUtility.generateToken(employee);
        return LoginResponseDto.builder()
                .loginTime(LocalDateTime.now())
                .token(token)
                .build();

    }

    public Employee isUserAllowedToPerformOperation(String token, String operationName){

        Employee employee = jwtUtility.validateToken(token);
        // or you can findEmployee by the help of token's email ie findEmployeeByEmail
       // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       // Employee employee = (Employee) authentication.getPrincipal();

        System.out.println(employee);
        for(Role role : employee.getRoles()){
            System.out.println(role);
            System.out.println(role.getOperations());
        }

        List<Role> roles = employee.getRoles();
        for(Role role : roles){
            for(Operation op :role.getOperations()){
                if(op.getOperationName().equals(operationName)){
                    System.out.println("done");
                    return employee;
                }
            }
        }
        throw new UnauthorisedUser(MessageConstant.UNAUTHORISED_USER);
    }

}
