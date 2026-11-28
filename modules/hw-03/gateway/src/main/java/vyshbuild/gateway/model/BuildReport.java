package vyshbuild.gateway.model;

import java.time.Instant;
import java.util.List;

// Build report from the file analysis service
public record BuildReport(
        long id,
        long submissionId,
        String studentId,
        String assignmentId,
        String fileName,
        String status,
        boolean success,
        List<CheckResult> checks,
        Instant createdAt
) { }
