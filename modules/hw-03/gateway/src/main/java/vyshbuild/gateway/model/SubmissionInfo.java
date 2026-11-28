package vyshbuild.gateway.model;

import java.time.Instant;

// Submission data from the file storing service
public record SubmissionInfo(
        long id,
        String studentId,
        String assignmentId,
        String fileName,
        long fileSize,
        Instant submittedAt
) { }
