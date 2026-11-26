package com.northbridge.casevault;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import com.northbridge.casevault.cases.CaseRepository;
import com.northbridge.casevault.cases.Category;
import com.northbridge.casevault.cases.IncidentCase;
import com.northbridge.casevault.cases.Severity;
import com.northbridge.casevault.evidence.EvidenceFile;
import com.northbridge.casevault.evidence.EvidenceFileRepository;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

//this test will check that bad uploads are refused and evidence can only be accessed by its own
@SpringBootTest
@AutoConfigureMockMvc
class FileUploadTest {

    @Autowired MockMvc mvc;
    @Autowired CaseRepository cases;
    @Autowired UserRepository users;
    @Autowired EvidenceFileRepository files;

    //creates a fresh case that belongs to Knox.
    private UUID knoxCaseId() {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        IncidentCase c = new IncidentCase(knox.getOrgId(), "Test case", "Created by a test",
                Category.PHISHING, Severity.LOW, knox.getId());
        return cases.save(c).getId();
    }


    //a plain text file is accepted
    @Test
    @WithUserDetails("client.knox")
    void validTextFileIsAccepted() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "notes.txt", "text/plain", "hello".getBytes());
        mvc.perform(multipart("/cases/" + knoxCaseId() + "/evidence").file(file).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    //text file pretending to be a PDF is not accepted
    @Test
    @WithUserDetails("client.knox")
    void disguisedFileIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", "not a pdf".getBytes());
        mvc.perform(multipart("/cases/" + knoxCaseId() + "/evidence").file(file).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    //an extension that isn't on the allow-list is refused
    @Test
    @WithUserDetails("client.knox")
    void disallowedExtensionIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "tool.exe", "application/octet-stream", "MZ".getBytes());
        mvc.perform(multipart("/cases/" + knoxCaseId() + "/evidence").file(file).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    //another organisation can't download Knox's evidence
    @Test
    @WithUserDetails("client.ldx")
    void otherOrgCannotDownloadEvidence() throws Exception {
        AppUser knox = users.findByUsername("client.knox").orElseThrow();
        EvidenceFile f = files.save(new EvidenceFile(knoxCaseId(), "secret.txt",
                UUID.randomUUID().toString(), "text/plain", 5, "0".repeat(64), knox.getId()));
        mvc.perform(get("/evidence/" + f.getId()))
                .andExpect(status().isNotFound());
    }
}