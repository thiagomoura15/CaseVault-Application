package com.northbridge.casevault.cases;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

//saves and loads cases
public interface CaseRepository extends JpaRepository<IncidentCase, UUID> {

    //all cases for one organisation
    List<IncidentCase> findByOrgId(UUID orgId);

    //all cases assigned to one analyst
    List<IncidentCase> findByAssignedAnalystId(UUID analystId);

    //searches one organisation's case titles for clients
    List<IncidentCase> findByOrgIdAndTitleContainingIgnoreCase(UUID orgId, String title, Pageable pageable);

    //searches the titles of the cases assigned to one analyst.
    List<IncidentCase> findByAssignedAnalystIdAndTitleContainingIgnoreCase(UUID analystId, String title, Pageable pageable);

    //searches every case title for case managers
    List<IncidentCase> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
