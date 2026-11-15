package com.northbridge.casevault.cases;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

//saves and loads cases
public interface CaseRepository extends JpaRepository<IncidentCase, UUID> {

    Optional<IncidentCase> findByIdAndOrgId(UUID id, UUID orgId);

    // All cases for one organisation
    List<IncidentCase> findByOrgId(UUID orgId);

    // All cases assigned to one analyst
    List<IncidentCase> findByAssignedAnalystId(UUID analystId);
}
