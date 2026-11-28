package vyshbuild.analysis.model;

// Data about a submission that has to be checked
public record AnalysisRequest(
        long submissionId,
        String studentId,
        String assignmentId,
        String fileName
) { }
