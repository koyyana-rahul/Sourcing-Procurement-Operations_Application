package com.spo.core_app.services;


import com.spo.core_app.constants.SystemConstant;
import com.spo.core_app.dtos.request.ProcurementCompanyRegistrationDto;
import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.exceptions.NotFound;
import com.spo.core_app.models.Attachment;
import com.spo.core_app.models.Employee;
import com.spo.core_app.models.ProcurementCompany;
import com.spo.core_app.models.SupplierCompany;
import com.spo.core_app.repositories.AttachmentRepository;
import com.spo.core_app.repositories.ProcurementCompanyRepository;
import com.spo.core_app.repositories.SupplierCompanyRepository;
import com.spo.core_app.responses.FileUploadResultDto;
import com.spo.core_app.strategy.MultiMediaServiceStrategy;
import com.spo.core_app.transformers.CompanyAdaptor;
import com.spo.core_app.utilities.SystemUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
public class ProcurementCompanyService {

    private CompanyAdaptor companyAdaptor;
    private ProcurementCompanyRepository procurementCompanyRepository;
    private MultiMediaServiceStrategy multiMediaServiceStrategy;
    private AttachmentRepository attachmentRepository;
    private EmployeeService employeeService;
    private NotificationService notificationService;
    private SupplierCompanyRepository supplierCompanyRepository;
    private ExecutorService executorService;

    @Autowired
    ProcurementCompanyService(CompanyAdaptor companyAdaptor
            , ProcurementCompanyRepository procurementCompanyRepository
            , MultiMediaServiceStrategy multiMediaServiceStrategy
            , AttachmentRepository attachmentRepository
            , EmployeeService employeeService
            , NotificationService notificationService
            , SupplierCompanyRepository supplierCompanyRepository
            ,  ExecutorService executorService){

        this.companyAdaptor = companyAdaptor;
        this.procurementCompanyRepository = procurementCompanyRepository;
        this.multiMediaServiceStrategy = multiMediaServiceStrategy;
        this.attachmentRepository = attachmentRepository;
        this.employeeService = employeeService;
        this.notificationService = notificationService;
        this.supplierCompanyRepository = supplierCompanyRepository;
        this.executorService = executorService;


    }


    public ProcurementCompany registerProcurementCompany(
            ProcurementCompanyRegistrationDto procurementCompanyRegistrationDto,
            MultipartFile procurementCompanyLogo,
            MultipartFile procurementCompanyRegCertificate
    ){
        // now we have to map the ProcurementCompanyRegistrationDto obj with ProcurementCompany model class obj
        // so we are going to use the  Adapter/Transformer design Pattern.

        ProcurementCompany procurementCompany = companyAdaptor.mapProcurementCompanyDtoToModel(procurementCompanyRegistrationDto);
        //procurementCompany = procurementCompanyRepository.save(procurementCompany);
        // now imageKit connectivity and logic
        MultiMediaService multiMediaService = multiMediaServiceStrategy.getService(SystemConstant.IMAGE_KIT_SERVICE_NAME);
        // procurementCompany.getSysId() SINCE DB has not stored the procurementCompany data so sysID is not being generated
        // and showing null in the ImageKit Server so we'll use
       // log.info((procurementCompany.getSysId()).toString());
       // log.info(procurementCompany.getLegalName());
        FileUploadResultDto procurementCompLogoResult = multiMediaService.uploadImage(procurementCompanyLogo,SystemConstant.PROCUREMENT_COMPANY_DOC_BASE_PATH + "/" + procurementCompany.getLegalName(), "companyLogo");
        Attachment procurementCompLogoAttachment = Attachment.builder()
                .attachmentId(SystemUtility.generate(SystemConstant.ATTACHMENT_ENTITY_NAME))
                .AttachmentUrl(procurementCompLogoResult.getFileLink())
                .attachmentType(procurementCompLogoResult.getFileType()) // enum means how to do so for now im comnverting the datatype from enum to String
                .attachmentDescription("procurement company logo document")
                .fileOriginalName(procurementCompLogoResult.getFileName())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(SystemConstant.APPLICATION_USER_NAME)
                .updatedBy(SystemConstant.APPLICATION_USER_NAME)
                .build();

        procurementCompLogoAttachment = attachmentRepository.save(procurementCompLogoAttachment);

        FileUploadResultDto procurementCompRegCertificateResult = multiMediaService.uploadImage(procurementCompanyRegCertificate,SystemConstant.PROCUREMENT_COMPANY_DOC_BASE_PATH + "/" + procurementCompany.getLegalName(), "companyRegisterCertificate");
        Attachment procurementCompRegCertiAttachment = Attachment.builder()
                .attachmentId(SystemUtility.generate(SystemConstant.ATTACHMENT_ENTITY_NAME))
                .AttachmentUrl(procurementCompRegCertificateResult.getFileLink())
                .attachmentType(procurementCompRegCertificateResult.getFileType()) // enum means how to do so for now im comnverting the datatype from enum to String
                .attachmentDescription("procurement company Registered Certificate document")
                .fileOriginalName(procurementCompRegCertificateResult.getFileName())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(SystemConstant.APPLICATION_USER_NAME)
                .updatedBy(SystemConstant.APPLICATION_USER_NAME)
                .build();

        procurementCompRegCertiAttachment = attachmentRepository.save(procurementCompRegCertiAttachment);

        List<Attachment> attachments = List.of(procurementCompLogoAttachment,procurementCompRegCertiAttachment);

        procurementCompany.setAttachments(attachments);

        procurementCompanyRepository.save(procurementCompany);

        // create super admin user for this procurementCompany

        Employee procurementAdmin = employeeService.createSuperAdminForCompany(procurementCompany);

        //send an email to the procumentCompany Super admin

        executorService.submit(() -> {
            notificationService.sendEmailToSuperAdminOfProcurementCompany(
                    procurementAdmin.getEmail(),
                    procurementAdmin.getFirstName(),
                    procurementAdmin.getPassword(),
                    procurementCompany.getDisplayName());

        });

        return procurementCompany;
    }

    public List<SupplierCompany> getAllSupplierCompanies(){
        List<SupplierCompany> supplierCompanies = supplierCompanyRepository.findAll();
        if(supplierCompanies.size()==0 || supplierCompanies==null){
            throw new NotFound("no supplier companies registered in this application");
        }
        return supplierCompanies;
    }

    public List<SupplierCompany> getAllSupplierCompaniesByPage(int pageNo,int PageSize){

        Pageable pageable = PageRequest.of(pageNo,PageSize,Sort.by("displayName").ascending());
        supplierCompanyRepository.findAll(pageable);
        List<SupplierCompany> supplierCompanies = supplierCompanyRepository.findAll(PageRequest.of(pageNo, PageSize)).getContent();
        if(supplierCompanies.size()==0 || supplierCompanies==null){
            throw new NotFound("no more supplier companies there");
        }
        return supplierCompanies;

    }

    public List<SupplierCompany> getAllSupplierCompaniesByPageSortedByName(int pageNo,int PageSize){

        List<SupplierCompany> supplierCompanies = supplierCompanyRepository.findAll(PageRequest.of(pageNo, PageSize, Sort.by("displayName").ascending())).getContent();
        if(supplierCompanies.size()==0 || supplierCompanies==null){
            throw new NotFound("no supplier companies registered in this application");
        }
        return supplierCompanies;

    }

    public List<SupplierCompany> getSuppliersByCompanyCategory(CompanyCategory companyCategory){
        List<SupplierCompany> supplierCompanies = supplierCompanyRepository.findByCompanyCategory(companyCategory);
        if(supplierCompanies.size()==0 || supplierCompanies==null){
            throw new NotFound("no supplier companies with category "+companyCategory+" registered in this application");
        }
        return supplierCompanies;

    }
}
