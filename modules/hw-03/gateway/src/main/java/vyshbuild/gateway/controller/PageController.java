package vyshbuild.gateway.controller;

import java.nio.charset.StandardCharsets;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import vyshbuild.gateway.service.SubmissionFlow;
import vyshbuild.gateway.web.ReportPages;

// HTML pages with reports for the browser
@RestController
public final class PageController {

    private static final MediaType HTML =
            new MediaType("text", "html", StandardCharsets.UTF_8);

    private final SubmissionFlow flow;

    // Creates the controller
    public PageController(final SubmissionFlow flow) {
        this.flow = flow;
    }

    // Table of builds of an assignment
    @GetMapping("/assignments/{assignmentId}/dashboard")
    public ResponseEntity<String> dashboard(
            @PathVariable("assignmentId") final String assignmentId
    ) {
        String page = ReportPages.assignment(flow.assignment(assignmentId));
        return ResponseEntity.ok().contentType(HTML).body(page);
    }

    // Build card of one submission
    @GetMapping("/submissions/{id}/card")
    public ResponseEntity<String> card(@PathVariable("id") final long id) {
        String page = ReportPages.submission(flow.details(id));
        return ResponseEntity.ok().contentType(HTML).body(page);
    }
}
