package vyshbuild.storing.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vyshbuild.storing.model.Submission;
import vyshbuild.storing.service.SubmissionService;

// REST API for submissions and files
@RestController
@RequestMapping("/submissions")
public final class SubmissionController {

    private final SubmissionService service;

    // Creates the controller
    public SubmissionController(final SubmissionService service) {
        this.service = service;
    }

    // Saves a submission with its file
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Submission> store(
            @RequestParam("studentId") final String studentId,
            @RequestParam("assignmentId") final String assignmentId,
            @RequestPart("file") final MultipartFile file
    ) {
        Submission submission = service.store(studentId, assignmentId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(submission);
    }

    // Returns submission data
    @GetMapping("/{id}")
    public Submission get(@PathVariable("id") final long id) {
        return service.get(id);
    }

    // Returns all submissions for an assignment
    @GetMapping
    public List<Submission> byAssignment(
            @RequestParam("assignmentId") final String assignmentId
    ) {
        return service.byAssignment(assignmentId);
    }

    // Returns the file of a submission
    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> file(@PathVariable("id") final long id) {
        Submission submission = service.get(id);
        byte[] content = service.content(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(submission.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(content);
    }
}
