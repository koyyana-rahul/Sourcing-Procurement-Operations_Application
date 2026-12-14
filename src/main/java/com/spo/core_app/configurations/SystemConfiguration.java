package com.spo.core_app.configurations;


import io.imagekit.sdk.ImageKit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.mail.autoconfigure.MailProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.TemplateResolution;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class SystemConfiguration {

    @Value("${imagekit.public.key}")
    private String publicKey;
    @Value("${imagekit.private.key}")
    private String privateKey;
    @Value("${imagekit.endpoint}")
    private String endPoint;
    @Value("${spring.mail.username}")
    private String apiEmail;
    @Value("${spring.mail.password}")
    private String apiPassword;



    @Bean
    public ImageKit createImageKit(){
        io.imagekit.sdk.config.Configuration config = new io.imagekit.sdk.config.Configuration(
                 publicKey,
                 privateKey,
                 endPoint
                );
        ImageKit imageKit = ImageKit.getInstance();
        imageKit.setConfig(config);
        return imageKit;
    }

    @Bean
    public TemplateEngine createTemplateEngine(){
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
        return templateEngine;
    }

    @Bean
    public JavaMailSender createJavaMailSender(){
        JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
        Properties mailProperties = new Properties();
        mailProperties.put("mail.smtp.auth",true);
        mailProperties.put("mail.smtp.starttls.enable",true);
        javaMailSender.setJavaMailProperties(mailProperties);
        javaMailSender.setHost("smtp.gmail.com");
        javaMailSender.setPort(587);
        javaMailSender.setUsername(apiEmail);
        javaMailSender.setPassword(apiPassword);
        return javaMailSender;
    }

    @Bean
    public ExecutorService executorService(){
        ExecutorService executor = Executors.newFixedThreadPool(3);
        return executor;
    }

}
