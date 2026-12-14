package com.spo.core_app.services;


import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.SupplierCompanyRegistrationDto;
import com.spo.core_app.models.Attachment;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.SupplierCompany;
import com.spo.core_app.repositories.AttachmentRepository;
import com.spo.core_app.repositories.SupplierCompanyRepository;
import com.spo.core_app.responses.FileUploadResultDto;
import com.spo.core_app.strategy.MultiMediaServiceStrategy;
import com.spo.core_app.transformers.CompanyAdaptor;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
public class SupplierCompanyService {

    private CompanyAdaptor companyAdaptor;
    private MultiMediaServiceStrategy multiMediaServiceStrategy;
    private AttachmentRepository attachmentRepository;
    private SupplierCompanyRepository supplierCompanyRepository;
    private RoleService roleService;
    private EmployeeService employeeService;
    private NotificationService notificationService;
    private ExecutorService executorService;


    @Autowired
    public SupplierCompanyService(CompanyAdaptor companyAdaptor,
                                  MultiMediaServiceStrategy multiMediaServiceStrategy,
                                  AttachmentRepository attachmentRepository,
                                  SupplierCompanyRepository supplierCompanyRepository,
                                  EmployeeService employeeService,
                                  NotificationService notificationService,
                                  ExecutorService executorService){
        this.companyAdaptor = companyAdaptor;
        this.multiMediaServiceStrategy = multiMediaServiceStrategy;
        this.attachmentRepository = attachmentRepository;
        this.supplierCompanyRepository = supplierCompanyRepository;
        this.employeeService = employeeService;
        this.notificationService = notificationService;
        this.executorService = executorService;

    }

    public SupplierCompany registerSupplierCompany(SupplierCompanyRegistrationDto supplierCompanyRegistrationDto,
                                                   MultipartFile supplierCompanyLogo,
                                                   MultipartFile supplierCompanyRegCertificate){

        SupplierCompany supplierCompany = companyAdaptor.mapSupplierCompanyDtoToModel(supplierCompanyRegistrationDto);

        MultiMediaService multiMediaService = multiMediaServiceStrategy.getService(SystemConstant.IMAGE_KIT_SERVICE_NAME);
        FileUploadResultDto suppCompLogoResult = multiMediaService.uploadImage(supplierCompanyLogo,SystemConstant.SUPPLIER_COMPANY_DOC_BASE_PATH + "/" +supplierCompany.getLegalName(), "supplierCompanyLogo");

        Attachment suppCompLogoAttachment = Attachment.builder()
                .attachmentId(SystemUtility.generate(SystemConstant.ATTACHMENT_ENTITY_NAME))
                .AttachmentUrl(suppCompLogoResult.getFileLink())
                .attachmentType(suppCompLogoResult.getFileType()) // enum means how to do so for now im converting the datatype from enum to String
                .attachmentDescription("Supplier company logo document")
                .fileOriginalName(suppCompLogoResult.getFileName())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(SystemConstant.APPLICATION_USER_NAME)
                .updatedBy(SystemConstant.APPLICATION_USER_NAME)
                .build();

        suppCompLogoAttachment = attachmentRepository.save(suppCompLogoAttachment);

        FileUploadResultDto suppCompRegCertificateResult = multiMediaService.uploadImage(supplierCompanyRegCertificate,SystemConstant.SUPPLIER_COMPANY_DOC_BASE_PATH + "/" + supplierCompany.getLegalName(), "supplierCompanyCertificate");
        Attachment suppCompRegCertiAttachment = Attachment.builder()
                .attachmentId(SystemUtility.generate(SystemConstant.ATTACHMENT_ENTITY_NAME))
                .AttachmentUrl(suppCompRegCertificateResult.getFileLink())
                .attachmentType(suppCompRegCertificateResult.getFileType()) // enum means how to do so for now im converting the datatype from enum to String
                .attachmentDescription("Supplier company Registered Certificate document")
                .fileOriginalName(suppCompRegCertificateResult.getFileName())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(SystemConstant.APPLICATION_USER_NAME)
                .updatedBy(SystemConstant.APPLICATION_USER_NAME)
                .build();

        suppCompRegCertiAttachment = attachmentRepository.save(suppCompRegCertiAttachment);

        supplierCompany.setAttachments(List.of(suppCompLogoAttachment,suppCompRegCertiAttachment));

        supplierCompanyRepository.save(supplierCompany);

        Employee supplierAdmin = employeeService.createSuperAdminForCompany(supplierCompany);

        executorService.submit(()->{
            notificationService.sendEmailToSuperAdminOfSupplierCompany(supplierAdmin.getEmail(),supplierAdmin.getFirstName() ,supplierAdmin.getPassword(), supplierCompany.getDisplayName());
        });


        return supplierCompany;
    }


    public SupplierCompany getSupplierComany(UUID sysid){
        Optional<SupplierCompany> supplierCompany =  supplierCompanyRepository.findById(sysid);
        return supplierCompany.get();
    }




}
