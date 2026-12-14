package com.spo.core_app.repositories;

import com.spo.core_app.models.Operation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OperationRepository extends JpaRepository<Operation, UUID> {

  //  @Query(nativeQuery = true, value = "SELECT * FROM operations WHERE operation_category = 'PROCUREMENT' OR operation_category = 'PROCUREMENT/SUPPLIER' ")
  //  public List<Operation> findOperationsByOperationCategory();
    // because i have used inheritanceType.joined and every table extends global records while writing native query i need to write it based on a join condition
    // or else the result hibernate expects from native query would fail bc using JPA methods internally join happens
    // externally if we try to write native quesry we have write it in that way as our db design is like that
    /*SELECT
    g.sys_id,
    g.created_at,
    g.updated_at,
    g.created_by,
    g.updated_by,
    o.id,
    o.operation_name,
    o.operation_category
    FROM global_records g
    JOIN operations o
    ON g.sys_id = o.sys_id
    WHERE o.operation_category = 'PROCUREMENT'
    OR o.operation_category = 'PROCUREMENT/SUPPLIER'*/

    public List<Operation> findByOperationCategoryIn(List<String> operationCategories);

    public Optional<Operation> findByOperationName(String operationName);
}
