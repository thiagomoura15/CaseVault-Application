package com.northbridge.casevault;

import static org.hamcrest.Matchers.containsString;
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

// This test will check note permissions, safe display of note text, and the status rules.
@SpringBootTest
@AutoConfigureMockMvc
class NoteAndStatusTest {

    @Autowired MockMvc mvc;
    @Autowired CaseRepository cases;
    @Autowired UserRepository users;

    //creates a fresh OPEN case that belongs to Knox org
    private UUID knoxCaseId() {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        IncidentCase c = new IncidentCase(knox.getOrgId(), "Test case", "Created by a test",
                Category.PHISHING, Severity.LOW, knox.getId());
        return cases.save(c).getId();
    }

    //a client can see their case but must not be able to add notes
    @Test
    @WithUserDetails("client.knox")
    void clientCannotAddNote() throws Exception {
        mvc.perform(post("/cases/" + knoxCaseId() + "/notes")
                        .param("kind", "NOTE").param("body", "Hello").with(csrf()))
                .andExpect(status().isForbidden());
    }

    //a script typed into a note comes back just as text and cannot run
    @Test
    @WithUserDetails("manager1")
    void noteTextIsEscaped() throws Exception {
        UUID id = knoxCaseId();
        mvc.perform(post("/cases/" + id + "/notes")
                        .param("kind", "NOTE").param("body", "<script>alert(1)</script>").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/cases/" + id))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")));
    }

    //jumping from OPEN straight to CLOSED is refused
    @Test
    @WithUserDetails("manager1")
    void invalidStatusJumpIsRejected() throws Exception {
        mvc.perform(post("/cases/" + knoxCaseId() + "/status")
                        .param("status", "CLOSED").with(csrf()))
                .andExpect(status().isBadRequest());
    }
}