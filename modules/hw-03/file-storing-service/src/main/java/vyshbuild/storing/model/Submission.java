package vyshbuild.storing.model;

import java.time.Instant;

// Fact of a submission: who, when, what assignment and what file
public record Submission(
        long id,
        String studentId,
        String assignmentId,
        String fileName,
        long fileSize,
        Instant submittedAt
) { }
