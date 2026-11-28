package vyshbuild.storing.repository;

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
import vyshbuild.storing.model.Submission;

// Stores submissions in the service's own database
@Component
public final class SubmissionRepository {

    private final JdbcClient jdbcClient;

    // Creates the repository
    public SubmissionRepository(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Saves a new submission and returns it with the id
    public Submission save(
            final String studentId,
            final String assignmentId,
            final String fileName,
            final long fileSize,
            final Instant submittedAt
    ) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("""
                INSERT INTO submissions (student_id, assignment_id,
                    file_name, file_size, submitted_at)
                VALUES (:studentId, :assignmentId,
                    :fileName, :fileSize, :submittedAt)
                """)
                .param("studentId", studentId)
                .param("assignmentId", assignmentId)
                .param("fileName", fileName)
                .param("fileSize", fileSize)
                .param("submittedAt", Timestamp.from(submittedAt))
                .update(keyHolder);
        long id = keyHolder.getKey().longValue();
        return new Submission(
                id,
                studentId,
                assignmentId,
                fileName,
                fileSize,
                submittedAt
        );
    }

    // Finds a submission by id
    public Optional<Submission> findById(final long id) {
        return jdbcClient.sql("SELECT * FROM submissions WHERE id = :id")
                .param("id", id)
                .query(SubmissionRepository::mapRow)
                .optional();
    }

    // Finds all submissions for an assignment
    public List<Submission> findByAssignment(final String assignmentId) {
        return jdbcClient.sql("""
                SELECT * FROM submissions
                WHERE assignment_id = :assignmentId
                ORDER BY id
                """)
                .param("assignmentId", assignmentId)
                .query(SubmissionRepository::mapRow)
                .list();
    }

    // Deletes a submission
    public void delete(final long id) {
        jdbcClient.sql("DELETE FROM submissions WHERE id = :id")
                .param("id", id)
                .update();
    }

    private static Submission mapRow(final ResultSet row, final int number)
            throws SQLException {
        return new Submission(
                row.getLong("id"),
                row.getString("student_id"),
                row.getString("assignment_id"),
                row.getString("file_name"),
                row.getLong("file_size"),
                row.getTimestamp("submitted_at").toInstant()
        );
    }
}
