package com.northbridge.casevault.evidence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.CurrentUserService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

//this class will handle evidence uploads and downloads
//and pass the work to EvidenceService
@Controller
public class EvidenceController {

    private final EvidenceService evidence;
    private final CurrentUserService currentUser;

    public EvidenceController(EvidenceService evidence, CurrentUserService currentUser) {
        this.evidence = evidence;
        this.currentUser = currentUser;
    }

    //runs when someone uploads a file on a case page
    @PostMapping("/cases/{caseId}/evidence")
    public String upload(@PathVariable UUID caseId,
                         @RequestParam("file") MultipartFile file) throws IOException {
        evidence.upload(caseId, file, currentUser.get());
        return "redirect:/cases/" + caseId;
    }

    //runs when someone clicks a file's link always sent as a download
    //and never opened in the browser
    @GetMapping("/evidence/{fileId}")
    public ResponseEntity<byte[]> download(@PathVariable UUID fileId) throws IOException {
        AppUser user = currentUser.get();
        EvidenceFile file = evidence.getFileForUser(fileId, user);
        byte[] bytes = evidence.readBytes(file, user);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.getOriginalName(), StandardCharsets.UTF_8)
                                .build().toString())
                .body(bytes);
    }
}