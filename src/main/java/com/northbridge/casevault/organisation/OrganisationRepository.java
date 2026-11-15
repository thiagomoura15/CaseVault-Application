package com.northbridge.casevault.organisation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

//saves and loads organisations
public interface OrganisationRepository extends JpaRepository<Organisation, UUID> {

    //all organisations of one type, eg only "CLIENT"
    List<Organisation> findByType(OrgType type);
}
