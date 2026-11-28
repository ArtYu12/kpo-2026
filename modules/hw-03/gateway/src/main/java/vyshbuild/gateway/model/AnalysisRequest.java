package vyshbuild.gateway.model;

// Request to the file analysis service
public record AnalysisRequest(
        long submissionId,
        String studentId,
        String assignmentId,
        String fileName
) { }
