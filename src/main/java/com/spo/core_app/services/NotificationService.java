package com.spo.core_app.services;

import com.spo.core_app.constants.EmailConstant;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.ast.Not;
import org.hibernate.sql.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.util.Date;

@Service
@Slf4j
public class NotificationService {

    private TemplateEngine templateEngine;
    private JavaMailSender javaMailSender;


    @Autowired
    public NotificationService(TemplateEngine templateEngine, JavaMailSender javaMailSender){
        this.templateEngine = templateEngine;
        this.javaMailSender = javaMailSender;
    }

    public void sendEmailToSuperAdminOfProcurementCompany(
                            String toEmail
                            ,String user
                            ,String password
                            ,String companyName){

        Context context = new Context();
        context.setVariable("maintUserName",user);
        context.setVariable("email",toEmail);
        context.setVariable("temporaryPassword",password);
        context.setVariable("currentYear", LocalDateTime.now().getYear());

        String htmlEmail = templateEngine.process(EmailConstant.PROCUREMENT_COMPANY_REG_EMAIL_TEMPLATE_NAME,context);



        try{
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
            mimeMessageHelper.setTo(toEmail);
            mimeMessageHelper.setSubject(EmailConstant.EMAIL_SUBJECT_TO_SUPER_ADMIN_OF_PROCUREMENT_COMPANY);
            mimeMessageHelper.setText(htmlEmail,true);
            javaMailSender.send(mimeMessage);

        }catch(Exception e){
            log.error(e.getMessage());
        }


    }

    public void sendEmailToSuperAdminOfSupplierCompany(
            String toEmail
            ,String user
            ,String password
            ,String companyName){

        Context context = new Context();
        context.setVariable("maintUserName",user);
        context.setVariable("email",toEmail);
        context.setVariable("temporaryPassword",password);
        context.setVariable("currentYear", LocalDateTime.now().getYear());

        String htmlEmail = templateEngine.process(EmailConstant.SUPPLIER_COMPANY_REG_EMAIL_TEMPLATE_NAME,context);



        try{
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
            mimeMessageHelper.setTo(toEmail);
            mimeMessageHelper.setSubject(EmailConstant.EMAIL_SUBJECT_TO_SUPER_ADMIN_OF_SUPPLIER_COMPANY);
            mimeMessageHelper.setText(htmlEmail,true);
            javaMailSender.send(mimeMessage);

        }catch(Exception e){
            log.error(e.getMessage());
        }


    }

    public void sendEmailtoInvtiedEmployee(
            String toEmail
            ,String user
            ,String password
            ){
        Context context = new Context();
        context.setVariable("employeeName",user);
        context.setVariable("employeeEmail",toEmail);
        context.setVariable("temporaryPassword",password);
        context.setVariable("currentYear", LocalDateTime.now().getYear());

        String htmlEmail = templateEngine.process(EmailConstant.INVITE_EMPLOYEE_EMAIL_TEMPLATE_NAME,context);



        try{
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
            mimeMessageHelper.setTo(toEmail);
            mimeMessageHelper.setSubject(EmailConstant.EMAIL_SUBJECT_TO_INVITE_EMPLOYEE_EMAIL);
            mimeMessageHelper.setText(htmlEmail,true);
            javaMailSender.send(mimeMessage);

        }catch(Exception e){
            log.error(e.getMessage());
        }

    }


}
