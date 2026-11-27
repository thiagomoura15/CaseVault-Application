package com.northbridge.casevault;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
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

//this test will check search stays inside the user's cases, auditors can't read any reports and only auditors manage accounts
@SpringBootTest
@AutoConfigureMockMvc
class SearchReportAdminTest {

    @Autowired MockMvc mvc;
    @Autowired CaseRepository cases;
    @Autowired UserRepository users;

    //creates a case in this user's organisation with the given title.
    private IncidentCase caseFor(String username, String title) {
        AppUser u = users.findByUsername(username).orElseThrow();
        return cases.save(new IncidentCase(u.getOrgId(), title, "Created by a test",
                Category.PHISHING, Severity.LOW, u.getId()));
    }

    //LDX searching for a word in Knox's case title can't find Knox's case
    @Test
    @WithUserDetails("client.ldx")
    void searchStaysInsideOwnOrganisation() throws Exception {
        String marker = UUID.randomUUID().toString();
        caseFor("client.knox", "Knoxsecret " + marker);
        mvc.perform(get("/cases").param("q", "Knoxsecret"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(marker))));
    }

    //SQL injection typed in the search box is treated as plain text.
    @Test
    @WithUserDetails("client.knox")
    void sqlInjectionInSearchFindsNothingExtra() throws Exception {
        String marker = UUID.randomUUID().toString();
        caseFor("client.ldx", "LDX case " + marker);
        mvc.perform(get("/cases").param("q", "' OR 1=1 --"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(marker))));
    }

    //the auditor can't open a case report because auditors see no case content
    @Test
    @WithUserDetails("auditor1")
    void auditorCannotViewReport() throws Exception {
        UUID id = caseFor("client.knox", "Report test").getId();
        mvc.perform(get("/cases/" + id + "/report"))
                .andExpect(status().isNotFound());
    }

    //the auditor can open the audit log
    @Test
    @WithUserDetails("auditor1")
    void auditorCanViewAuditLog() throws Exception {
        mvc.perform(get("/admin/audit"))
                .andExpect(status().isOk());
    }

    //a client can't open the audit log
    @Test
    @WithUserDetails("client.knox")
    void clientCannotViewAuditLog() throws Exception {
        mvc.perform(get("/admin/audit"))
                .andExpect(status().isForbidden());
    }

    //a client can't disable someone else's account
    @Test
    @WithUserDetails("client.knox")
    void clientCannotDisableAccount() throws Exception {
        UUID ldxId = users.findByUsername("client.ldx").orElseThrow().getId();
        mvc.perform(post("/admin/users/" + ldxId + "/disable").with(csrf()))
                .andExpect(status().isForbidden());
    }
}