package com.spo.core_app.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;


@Data
@NoArgsConstructor
@SuperBuilder
@AllArgsConstructor
@Table(name = "roles")
@Entity
public class Role extends GlobalRecord{
    private String roleId;
    @Column(unique = true) // INFOSYS_RoleName, TCS_RoleName, SERVICENOW_RoleName so that for each company that role is Unique
    private String roleName;// so that in the table level it can have sameName Role bc prefix = companyName;
                            // if a sameName Prefix also same company name role gets created it should throw error
                            // thats why unique is defined as a constraint.
                            // many users can have the sameRole assigned but there should not be duplicate roleName
                            // with same company prefix in the role table.

    @ManyToMany
    private List<Operation> operations;
}
