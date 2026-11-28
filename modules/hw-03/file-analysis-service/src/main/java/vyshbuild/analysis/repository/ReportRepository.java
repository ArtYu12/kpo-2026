package vyshbuild.analysis.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import vyshbuild.analysis.model.AnalysisRequest;
import vyshbuild.analysis.model.BuildReport;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// Stores build reports in the service's own database
@Component
public final class ReportRepository {

    private static final int MAX_MESSAGE = 1000;

    private final JdbcClient jdbcClient;

    // Creates the repository
    public ReportRepository(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Saves a new report with its checks
    public BuildReport save(
            final AnalysisRequest request,
            final List<CheckResult> checks,
            final BuildStatus status,
            final Instant createdAt
    ) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("""
                INSERT INTO build_reports (submission_id, student_id,
                    assignment_id, file_name, status, success, created_at)
                VALUES (:submissionId, :studentId,
                    :assignmentId, :fileName, :status, :success, :createdAt)
                """)
                .param("submissionId", request.submissionId())
                .param("studentId", request.studentId())
                .param("assignmentId", request.assignmentId())
                .param("fileName", request.fileName())
                .param("status", status.name())
                .param("success", status == BuildStatus.SUCCESS)
                .param("createdAt", Timestamp.from(createdAt))
                .update(keyHolder);
        long id = keyHolder.getKey().longValue();

        for (int i = 0; i < checks.size(); i++) {
            CheckResult check = checks.get(i);
            jdbcClient.sql("""
                    INSERT INTO check_results (report_id, check_order,
                        name, status, message)
                    VALUES (:reportId, :checkOrder, :name, :status, :message)
                    """)
                    .param("reportId", id)
                    .param("checkOrder", i)
                    .param("name", check.name())
                    .param("status", check.status().name())
                    .param("message", shorten(check.message()))
                    .update();
        }
        return findById(id).orElseThrow();
    }

    // Finds a report by id
    public Optional<BuildReport> findById(final long id) {
        return jdbcClient.sql("SELECT * FROM build_reports WHERE id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    // Finds all reports of a submission, oldest first
    public List<BuildReport> findBySubmission(final long submissionId) {
        return jdbcClient.sql("""
                SELECT * FROM build_reports
                WHERE submission_id = :submissionId
                ORDER BY id
                """)
                .param("submissionId", submissionId)
                .query(this::mapRow)
                .list();
    }

    // Finds all reports of an assignment, oldest first
    public List<BuildReport> findByAssignment(final String assignmentId) {
        return jdbcClient.sql("""
                SELECT * FROM build_reports
                WHERE assignment_id = :assignmentId
                ORDER BY id
                """)
                .param("assignmentId", assignmentId)
                .query(this::mapRow)
                .list();
    }

    private BuildReport mapRow(final ResultSet row, final int number)
            throws SQLException {
        long id = row.getLong("id");
        return new BuildReport(
                id,
                row.getLong("submission_id"),
                row.getString("student_id"),
                row.getString("assignment_id"),
                row.getString("file_name"),
                BuildStatus.valueOf(row.getString("status")),
                row.getBoolean("success"),
                findChecks(id),
                row.getTimestamp("created_at").toInstant()
        );
    }

    private List<CheckResult> findChecks(final long reportId) {
        return jdbcClient.sql("""
                SELECT * FROM check_results
                WHERE report_id = :reportId
                ORDER BY check_order
                """)
                .param("reportId", reportId)
                .query((row, number) -> new CheckResult(
                        row.getString("name"),
                        CheckStatus.valueOf(row.getString("status")),
                        row.getString("message")
                ))
                .list();
    }

    private static String shorten(final String message) {
        if (message.length() <= MAX_MESSAGE) {
            return message;
        }
        return message.substring(0, MAX_MESSAGE);
    }
}
