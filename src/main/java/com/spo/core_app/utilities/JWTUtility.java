package com.spo.core_app.utilities;

import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.Role;
import com.spo.core_app.services.EmployeeService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class JWTUtility {

    private EmployeeService employeeService;

    @Autowired
    public JWTUtility(EmployeeService employeeService){
        this.employeeService = employeeService;
    }


    private static final Key key = Keys.hmacShaKeyFor(SystemConstant.JWT_SECRET_PASSWORD.getBytes());

    public String generateToken(Employee employee){

        List<Role> roles = employee.getRoles();
        List<String> roleNames = new ArrayList<>();
        for(Role role : roles){
            roleNames.add(role.getRoleName());
        }

        return Jwts.builder().setSubject(employee.getEmail())
                //   .setSubject(employee.getPassword()) we dont need to pass password to encrypt because
                .claim("roles",roleNames)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + SystemConstant.JWT_EXPIRATION_TIME ))
                .signWith(key)
                .compact(); // compact will convert to string

    }



    public Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractSubjectFromJwt(String token){
        Claims claims = extractAllClaims(token);
        return claims.getSubject();

    }

    public Employee validateToken(String token){
        String subject = extractSubjectFromJwt(token);
        return employeeService.findEmpByEmail(subject);




    }
}
