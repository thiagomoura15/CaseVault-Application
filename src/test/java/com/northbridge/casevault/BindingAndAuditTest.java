package com.northbridge.casevault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditEvent;
import com.northbridge.casevault.audit.AuditEventRepository;
import com.northbridge.casevault.cases.CaseRepository;
import com.northbridge.casevault.cases.Category;
import com.northbridge.casevault.cases.IncidentCase;
import com.northbridge.casevault.cases.Severity;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

//this test will check that forms cannot set the organisation and that viewing a case is audited.
@SpringBootTest
@AutoConfigureMockMvc
class BindingAndAuditTest {

    @Autowired MockMvc mvc;
    @Autowired CaseRepository cases;
    @Autowired UserRepository users;
    @Autowired AuditEventRepository events;

    //MC-03: a client adds an extra orgId to the new-case form but the case still belongs to their own organisation
    @Test
    @WithUserDetails("client.knox")
    void extraOrgIdFieldIsIgnored() throws Exception {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        AppUser ldx = users.findByUsername("client.ldx").orElseThrow();
        //submit the form with a sneaky orgId pointing at LDX.
        String redirect = mvc.perform(post("/cases")
                        .param("title", "Binding test")
                        .param("description", "Created by a test")
                        .param("category", "PHISHING")
                        .param("severity", "LOW")
                        .param("orgId", ldx.getOrgId().toString())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        //the redirect is /cases/<new id>, so take the id from the end of it
        UUID newId = UUID.fromString(redirect.substring(redirect.lastIndexOf('/') + 1));
        IncidentCase saved = cases.findById(newId).orElseThrow();
        //the server set the organisation itself, so it's still Knox's not LDX's
        assertEquals(knox.getOrgId(), saved.getOrgId());
    }

    //MC-13: when a case manager opens a case, a CASE_VIEWED row is written for that case.
    @Test
    @WithUserDetails("manager1")
    void caseViewIsAudited() throws Exception {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        UUID id = cases.save(new IncidentCase(knox.getOrgId(), "Audit test", "Created by a test",
                Category.PHISHING, Severity.LOW, knox.getId())).getId();
        mvc.perform(get("/cases/" + id))
                .andExpect(status().isOk());

        //look through the audit rows for a CASE_VIEWED row about this case
        boolean found = false;
        for (AuditEvent e : events.findAll()) {
            if (e.getAction() == AuditAction.CASE_VIEWED && id.equals(e.getTargetId())) {
                found = true;
            }
        }
        assertTrue(found);
    }
}
