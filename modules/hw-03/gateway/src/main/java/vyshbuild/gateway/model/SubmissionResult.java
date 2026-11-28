package vyshbuild.gateway.model;

// Submission with its last report, report can be null
public record SubmissionResult(
        SubmissionInfo submission,
        BuildReport report
) { }
