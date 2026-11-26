package com.northbridge.casevault.evidence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.cases.CaseService;
import com.northbridge.casevault.common.BadRequestException;
import com.northbridge.casevault.common.NotFoundException;
import com.northbridge.casevault.user.AppUser;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

//this class will check every upload and download
// use EvidenceFileRepository to record the files
@Service
public class EvidenceService {

    //he only extensions that allowed and the real type each one must be
    private static final Map<String, String> ALLOWED = Map.of(
            "pdf", "application/pdf",
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "txt", "text/plain");

    private final EvidenceFileRepository files;
    private final CaseService caseService;
    private final AuditService audit;
    private final Path storageDir;
    private final Tika tika = new Tika(); // detects a file's real type

    //spring passes in the helpers and the folder from application.properties
    public EvidenceService(EvidenceFileRepository files, CaseService caseService, AuditService audit,
                           @Value("${casevault.evidence-dir}") String storageDir) throws IOException {
        this.files = files;
        this.caseService = caseService;
        this.audit = audit;
        this.storageDir = Path.of(storageDir).toAbsolutePath().normalize();
        Files.createDirectories(this.storageDir);   // make the folder if it doesn't exist yet
    }

    //the files on a case for users who are allowed to see the case
    public List<EvidenceFile> listForCase(UUID caseId, AppUser user) {
        caseService.getCaseForUser(caseId, user);
        return files.findByCaseId(caseId);
    }

    //the upload pipeline, each check refuses the file before anything is saved
    public void upload(UUID caseId, MultipartFile upload, AppUser user) throws IOException {
        //checks who can access
        caseService.getCaseForUser(caseId, user);

        //if file is empty
        if (upload.isEmpty()) {
            throw rejected(user, caseId, "empty file");
        }

        //extension must be on the allow-list
        String originalName = upload.getOriginalFilename() == null ? "" : upload.getOriginalFilename();
        String expectedType = ALLOWED.get(extensionOf(originalName));
        if (expectedType == null) {
            throw rejected(user, caseId, "extension not allowed");
        }

        //what the bytes really are must match the extension
        byte[] bytes = upload.getBytes();
        String realType = tika.detect(bytes);
        if (!expectedType.equals(realType)) {
            throw rejected(user, caseId, "content does not match extension");
        }

        //creates file fingerprint, then save under a random name and never the user's file name
        String sha256 = sha256Hex(bytes);
        String storedName = UUID.randomUUID().toString();
        Files.write(storageDir.resolve(storedName), bytes, StandardOpenOption.CREATE_NEW);

        //record the details and then audit the size and hash
        EvidenceFile file = new EvidenceFile(caseId, displayName(originalName), storedName,
                realType, bytes.length, sha256, user.getId());
        files.save(file);
        audit.record(user, AuditAction.EVIDENCE_UPLOADED, "EVIDENCE", file.getId(),
                AuditOutcome.SUCCESS, "size=" + bytes.length + " sha256=" + sha256);
    }

    //finds a file's details but only if the user may see the case it belongs to
    public EvidenceFile getFileForUser(UUID fileId, AppUser user) {
        EvidenceFile file = files.findById(fileId).orElseThrow(NotFoundException::new);
        caseService.getCaseForUser(file.getCaseId(), user);   // 404 if not allowed
        return file;
    }

    //reads the file from disk and records the download
    public byte[] readBytes(EvidenceFile file, AppUser user) throws IOException {
        byte[] bytes = Files.readAllBytes(storageDir.resolve(file.getStoredName()));
        audit.record(user, AuditAction.EVIDENCE_DOWNLOADED, "EVIDENCE", file.getId(), AuditOutcome.SUCCESS);
        return bytes;
    }

    //audits a refused upload with the reason and returns a 400 error to throw.
    private BadRequestException rejected(AppUser user, UUID caseId, String reason) {
        audit.record(user, AuditAction.EVIDENCE_UPLOAD_REJECTED, "CASE", caseId,
                AuditOutcome.DENIED, reason);
        return new BadRequestException();
    }

    //get the file type from the name eg "Report.PDF" will give "pdf"
    private String extensionOf(String name) {
        //find the last dot in the name
        int dot = name.lastIndexOf('.');
        //no dot means no file type, if there is a dot, take the letters after the dot
        return dot == -1 ? "" : name.substring(dot + 1).toLowerCase();
    }

    //make the file name safe to show on the page
    private String displayName(String name) {
        //remove any folder parts so only the file name is left
        String base = name.replaceAll(".*[/\\\\]", "");
        //cut the name short if it is too long to fit into database
        return base.length() > 255 ? base.substring(0, 255) : base;
    }

    //makes a fingerprint of the file so we can tell if it changes
    private String sha256Hex(byte[] bytes) {
        //Java needs a try here in case SHA-256 is missing
        try {
            //get the SHA-256 tool
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            //make the fingerprint from the file
            byte[] hash = digest.digest(bytes);
            //turn the fingerprint into readable text
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            //stop with a clear message if SHA-256 is missing
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}