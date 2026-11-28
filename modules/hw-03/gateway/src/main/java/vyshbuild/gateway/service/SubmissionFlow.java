package vyshbuild.gateway.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vyshbuild.gateway.client.AnalysisClient;
import vyshbuild.gateway.client.StoringClient;
import vyshbuild.gateway.exception.DownstreamException;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.AnalysisRequest;
import vyshbuild.gateway.model.AssignmentSummary;
import vyshbuild.gateway.model.BuildReport;
import vyshbuild.gateway.model.FileDownload;
import vyshbuild.gateway.model.SubmissionInfo;
import vyshbuild.gateway.model.SubmissionResult;

// Scenarios that need several services
@Service
public final class SubmissionFlow {

    private final StoringClient storingClient;
    private final AnalysisClient analysisClient;

    // Creates the flow
    public SubmissionFlow(
            final StoringClient storingClient,
            final AnalysisClient analysisClient
    ) {
        this.storingClient = storingClient;
        this.analysisClient = analysisClient;
    }

    // Saves the file, then checks it: Gateway -> Store -> Analyze
    public SubmissionResult submit(
            final String studentId,
            final String assignmentId,
            final MultipartFile file
    ) {
        SubmissionInfo submission =
                storingClient.upload(studentId, assignmentId, file);
        try {
            BuildReport report = analysisClient.analyze(requestFor(submission));
            return new SubmissionResult(submission, report);
        } catch (ServiceUnavailableException | DownstreamException e) {
            // the file is already saved, so the check can be repeated later
            throw new ServiceUnavailableException(
                    "Submission " + submission.id() + " is saved, but it was"
                            + " not checked: " + e.getMessage()
                            + ". Retry: POST /submissions/" + submission.id()
                            + "/analysis"
            );
        }
    }

    // Checks a saved submission again
    public BuildReport reanalyze(final long submissionId) {
        SubmissionInfo submission = storingClient.get(submissionId);
        return analysisClient.analyze(requestFor(submission));
    }

    // Returns a submission with its last report
    public SubmissionResult details(final long submissionId) {
        SubmissionInfo submission = storingClient.get(submissionId);
        List<BuildReport> reports = analysisClient.bySubmission(submissionId);
        if (reports.isEmpty()) {
            return new SubmissionResult(submission, null);
        }
        return new SubmissionResult(
                submission,
                reports.get(reports.size() - 1)
        );
    }

    // Returns reports of an assignment with the counts for the teacher
    public AssignmentSummary assignment(final String assignmentId) {
        List<BuildReport> reports = analysisClient.byAssignment(assignmentId);
        int successful = 0;
        for (BuildReport report : reports) {
            if (report.success()) {
                successful++;
            }
        }
        return new AssignmentSummary(
                assignmentId,
                reports.size(),
                successful,
                reports.size() - successful,
                reports
        );
    }

    // Returns the submitted file
    public FileDownload file(final long submissionId) {
        SubmissionInfo submission = storingClient.get(submissionId);
        byte[] content = storingClient.download(submissionId);
        return new FileDownload(submission.fileName(), content);
    }

    private static AnalysisRequest requestFor(final SubmissionInfo submission) {
        return new AnalysisRequest(
                submission.id(),
                submission.studentId(),
                submission.assignmentId(),
                submission.fileName()
        );
    }
}
