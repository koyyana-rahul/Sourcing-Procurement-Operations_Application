package com.spo.core_app.repositories;

import com.spo.core_app.models.SourcingRequest;
import com.spo.core_app.models.SourcingRequestSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SourcingRequestRepository extends JpaRepository<SourcingRequest, UUID> {

    Optional<SourcingRequest> findBySysIdAndSourcingRequestSuppliers_SupplierCompanySysId(UUID sourcingRequestSysId, UUID supplierCompanySysId);


}
