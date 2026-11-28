package vyshbuild.gateway.model;

import java.util.List;

// Reports of all submissions of an assignment for the teacher
public record AssignmentSummary(
        String assignmentId,
        int total,
        int successful,
        int failed,
        List<BuildReport> reports
) { }
