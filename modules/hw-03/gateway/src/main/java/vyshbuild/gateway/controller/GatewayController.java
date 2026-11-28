package vyshbuild.gateway.controller;

import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vyshbuild.gateway.model.AssignmentSummary;
import vyshbuild.gateway.model.BuildReport;
import vyshbuild.gateway.model.FileDownload;
import vyshbuild.gateway.model.SubmissionResult;
import vyshbuild.gateway.service.SubmissionFlow;

// Public JSON API of the system
@RestController
public final class GatewayController {

    private final SubmissionFlow flow;

    // Creates the controller
    public GatewayController(final SubmissionFlow flow) {
        this.flow = flow;
    }

    // Student sends a work: the file is saved and checked at once
    @PostMapping(
            value = "/submissions",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<SubmissionResult> submit(
            @RequestParam("studentId") final String studentId,
            @RequestParam("assignmentId") final String assignmentId,
            @RequestPart("file") final MultipartFile file
    ) {
        SubmissionResult result = flow.submit(studentId, assignmentId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // Returns a submission with its last report
    @GetMapping("/submissions/{id}")
    public SubmissionResult details(@PathVariable("id") final long id) {
        return flow.details(id);
    }

    // Checks a saved submission again
    @PostMapping("/submissions/{id}/analysis")
    public ResponseEntity<BuildReport> reanalyze(
            @PathVariable("id") final long id
    ) {
        BuildReport report = flow.reanalyze(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    // Returns the submitted file
    @GetMapping("/submissions/{id}/file")
    public ResponseEntity<byte[]> file(@PathVariable("id") final long id) {
        FileDownload file = flow.file(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(file.content());
    }

    // Teacher gets reports of all submissions of an assignment
    @GetMapping("/assignments/{assignmentId}/reports")
    public AssignmentSummary assignment(
            @PathVariable("assignmentId") final String assignmentId
    ) {
        return flow.assignment(assignmentId);
    }
}
