package com.spo.core_app.repositories;

import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SourcingRequestSupplierRepository extends JpaRepository<SourcingRequestSupplier, UUID> {

    public List<SourcingRequestSupplier> findBySupplierCompanySysId(UUID supplierCompanySysId);
    // public Optional<SourcingRequestSupplier> findBySourcingRequestSysIdAndSupplierCompanySysId(UUID sourcingRequestSysId, UUID suppliercompanySysId);
}
