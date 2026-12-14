package com.spo.core_app.models;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "sourcing_request")
public class SourcingRequest extends  Request {

    @OneToMany
    private List<SourcingRequestSupplier> sourcingRequestSuppliers;
}
