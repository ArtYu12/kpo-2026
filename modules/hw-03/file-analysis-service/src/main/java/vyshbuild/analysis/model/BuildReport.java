package vyshbuild.analysis.model;

import java.time.Instant;
import java.util.List;

// Result of checking one submission
public record BuildReport(
        long id,
        long submissionId,
        String studentId,
        String assignmentId,
        String fileName,
        BuildStatus status,
        boolean success,
        List<CheckResult> checks,
        Instant createdAt
) { }
