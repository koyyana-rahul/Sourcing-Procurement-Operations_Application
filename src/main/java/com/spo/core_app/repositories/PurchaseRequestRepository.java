package com.spo.core_app.repositories;


import com.spo.core_app.models.PurchaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, UUID> {

    public List<PurchaseRequest> findBySupplierCompanySysId(UUID supplierCompanySysId);
    public List<PurchaseRequest> findByProcurementCompanySysId(UUID procurementCompanySysId);
}
