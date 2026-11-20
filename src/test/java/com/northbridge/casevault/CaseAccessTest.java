package com.northbridge.casevault;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

//Testing access controls
@SpringBootTest
@AutoConfigureMockMvc

class CaseAccessTest {

    @Autowired MockMvc mvc;
    @Autowired CaseRepository cases;
    @Autowired UserRepository users;

    //Creates a fresh case that belongs to Knox, for each test to try to reach.
    private UUID knoxCaseId() {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        IncidentCase c = new IncidentCase(knox.getOrgId(), "Test case", "Created by a test",
                Category.PHISHING, Severity.LOW, knox.getId());
        return cases.save(c).getId();
    }

    //@WithUserDetails runs the test as that seeded user, without a password.
    @Test
    @WithUserDetails("client.ldx")
    void clientCannotViewOtherOrgCase() throws Exception {
        mvc.perform(get("/cases/" + knoxCaseId()))
                .andExpect(status().isNotFound());
    }

    //The positive check: proves the 404 above isn't just a broken page.
    @Test
    @WithUserDetails("client.knox")
    void clientCanViewOwnOrgCase() throws Exception {
        mvc.perform(get("/cases/" + knoxCaseId()))
                .andExpect(status().isOk());
    }

    //An analyst who isn't assigned gets a 404.
    @Test
    @WithUserDetails("analyst1")
    void unassignedAnalystCannotViewCase() throws Exception {
        mvc.perform(get("/cases/" + knoxCaseId()))
                .andExpect(status().isNotFound());
    }

    //A client posting straight to the manager-only URL is refused with 403.
    @Test
    @WithUserDetails("client.knox")
    void clientCannotAssignAnalyst() throws Exception {
        UUID analystId = users.findByUsername("analyst1").orElseThrow().getId();
        mvc.perform(post("/cases/" + knoxCaseId() + "/assign")
                        .param("analystId", analystId.toString())
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
