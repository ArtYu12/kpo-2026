package vyshbuild.storing.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import vyshbuild.storing.TestDatabase;
import vyshbuild.storing.exception.NotFoundException;
import vyshbuild.storing.exception.ValidationException;
import vyshbuild.storing.repository.SubmissionRepository;

@DisplayName("Submission service")
class SubmissionServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-18T10:00:00Z");

    private SubmissionService service;

    @BeforeEach
    void setUp(@TempDir final Path folder) {
        service = new SubmissionService(
                new SubmissionRepository(TestDatabase.create()),
                new FileStorage(folder.toString()),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    @DisplayName("Submission and file are saved")
    void storesSubmission() {
        var content = "zip".getBytes(StandardCharsets.UTF_8);
        var file = new MockMultipartFile("file", "hw.zip", null, content);

        var submission = service.store(" ivanov ", "hw-01", file);

        assertEquals(1, submission.id());
        assertEquals("ivanov", submission.studentId());
        assertEquals("hw-01", submission.assignmentId());
        assertEquals("hw.zip", submission.fileName());
        assertEquals(3, submission.fileSize());
        assertEquals(NOW, submission.submittedAt());
        assertEquals(submission, service.get(1));
        assertArrayEquals(content, service.content(1));
    }

    @Test
    @DisplayName("Empty file is saved, analysis decides about it")
    void storesEmptyFile() {
        var file = new MockMultipartFile(
                "file", "empty.zip", null, new byte[0]);

        var submission = service.store("ivanov", "hw-01", file);

        assertEquals(0, submission.fileSize());
        assertEquals(0, service.content(submission.id()).length);
    }

    @Test
    @DisplayName("Submissions are listed by assignment")
    void listsByAssignment() {
        var file = new MockMultipartFile("file", "a.zip", null, new byte[1]);
        service.store("ivanov", "hw-01", file);
        service.store("petrov", "hw-02", file);
        service.store("sidorov", "hw-01", file);

        var result = service.byAssignment("hw-01");

        assertEquals(2, result.size());
        assertEquals("ivanov", result.get(0).studentId());
        assertEquals("sidorov", result.get(1).studentId());
    }

    @Test
    @DisplayName("Student and assignment are checked")
    void checksRequest() {
        var file = new MockMultipartFile("file", "a.zip", null, new byte[1]);

        assertThrows(
                ValidationException.class,
                () -> service.store(" ", "hw-01", file)
        );
        assertThrows(
                ValidationException.class,
                () -> service.store("ivanov", "hw 01/../", file)
        );
        assertThrows(
                ValidationException.class,
                () -> service.store("ivanov", "hw-01", null)
        );
    }

    @Test
    @DisplayName("Unknown submission is not found")
    void unknownSubmission() {
        assertThrows(NotFoundException.class, () -> service.get(42));
        assertThrows(NotFoundException.class, () -> service.content(42));
    }
}
