package com.spo.core_app.repositories;

import com.spo.core_app.enums.CompanyCategory;
import com.spo.core_app.enums.CompanyType;
import com.spo.core_app.models.SupplierCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SupplierCompanyRepository extends JpaRepository<SupplierCompany, UUID> {

    public List<SupplierCompany> findByCompanyCategory(CompanyCategory companyCategory);

}
