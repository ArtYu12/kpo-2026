package vyshbuild.gateway;

import java.time.Instant;
import java.util.List;
import vyshbuild.gateway.model.BuildReport;
import vyshbuild.gateway.model.CheckResult;
import vyshbuild.gateway.model.SubmissionInfo;

// Objects for gateway tests
public final class TestData {

    private static final Instant TIME = Instant.parse("2026-11-18T10:00:00Z");

    private TestData() {
    }

    // Returns a saved submission
    public static SubmissionInfo submission(final long id) {
        return new SubmissionInfo(id, "ivanov", "hw-01", "hw.zip", 10, TIME);
    }

    // Returns a report of a submission
    public static BuildReport report(
            final long id,
            final long submissionId,
            final boolean success
    ) {
        String status = "FAILED";
        if (success) {
            status = "SUCCESS";
        }
        return new BuildReport(
                id,
                submissionId,
                "ivanov",
                "hw-01",
                "hw.zip",
                status,
                success,
                List.of(new CheckResult("File size", "PASSED", "10 bytes")),
                TIME
        );
    }
}
