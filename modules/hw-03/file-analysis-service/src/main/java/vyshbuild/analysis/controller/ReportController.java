package vyshbuild.analysis.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vyshbuild.analysis.model.AnalysisRequest;
import vyshbuild.analysis.model.BuildReport;
import vyshbuild.analysis.service.AnalysisService;

// REST API for build reports
@RestController
public final class ReportController {

    private final AnalysisService service;

    // Creates the controller
    public ReportController(final AnalysisService service) {
        this.service = service;
    }

    // Checks a submission and returns the new report
    @PostMapping("/reports")
    public ResponseEntity<BuildReport> analyze(
            @RequestBody final AnalysisRequest request
    ) {
        BuildReport report = service.analyze(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    // Returns one report
    @GetMapping("/reports/{id}")
    public BuildReport get(@PathVariable("id") final long id) {
        return service.get(id);
    }

    // Returns all reports of a submission
    @GetMapping("/submissions/{submissionId}/reports")
    public List<BuildReport> bySubmission(
            @PathVariable("submissionId") final long submissionId
    ) {
        return service.bySubmission(submissionId);
    }

    // Returns the last report of every submission of an assignment
    @GetMapping("/assignments/{assignmentId}/reports")
    public List<BuildReport> byAssignment(
            @PathVariable("assignmentId") final String assignmentId
    ) {
        return service.byAssignment(assignmentId);
    }
}
