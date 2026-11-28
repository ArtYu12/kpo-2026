package vyshbuild.storing.service;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vyshbuild.storing.exception.NotFoundException;
import vyshbuild.storing.exception.StorageException;
import vyshbuild.storing.exception.ValidationException;
import vyshbuild.storing.model.Submission;
import vyshbuild.storing.repository.SubmissionRepository;

// Saves submissions and their files
@Service
public final class SubmissionService {

    private static final int MAX_STUDENT_LENGTH = 100;
    private static final String ASSIGNMENT_PATTERN = "[A-Za-z0-9_-]{1,50}";
    private static final String DEFAULT_FILE_NAME = "file";

    private final SubmissionRepository repository;
    private final FileStorage storage;
    private final Clock clock;

    // Creates the service
    public SubmissionService(
            final SubmissionRepository repository,
            final FileStorage storage,
            final Clock clock
    ) {
        this.repository = repository;
        this.storage = storage;
        this.clock = clock;
    }

    // Saves a submission and its file
    public Submission store(
            final String studentId,
            final String assignmentId,
            final MultipartFile file
    ) {
        checkStudent(studentId);
        checkAssignment(assignmentId);
        if (file == null) {
            throw new ValidationException("File required");
        }

        Submission submission = repository.save(
                studentId.trim(),
                assignmentId.trim(),
                fileNameOf(file),
                file.getSize(),
                Instant.now(clock)
        );
        try {
            storage.save(submission.id(), file.getInputStream());
        } catch (IOException | StorageException exception) {
            // without a file the submission is useless
            repository.delete(submission.id());
            throw new StorageException("Could not save the file", exception);
        }
        return submission;
    }

    // Finds a submission
    public Submission get(final long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Submission " + id + " not found"
                ));
    }

    // Returns the file of a submission
    public byte[] content(final long id) {
        get(id);
        return storage.read(id);
    }

    // Returns all submissions for an assignment
    public List<Submission> byAssignment(final String assignmentId) {
        checkAssignment(assignmentId);
        return repository.findByAssignment(assignmentId.trim());
    }

    private static void checkStudent(final String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new ValidationException("Student id required");
        }
        if (studentId.trim().length() > MAX_STUDENT_LENGTH) {
            throw new ValidationException("Student id is too long");
        }
    }

    private static void checkAssignment(final String assignmentId) {
        if (assignmentId == null
                || !assignmentId.trim().matches(ASSIGNMENT_PATTERN)) {
            throw new ValidationException(
                    "Assignment id must contain only letters, digits, - and _"
            );
        }
    }

    private static String fileNameOf(final MultipartFile file) {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            return DEFAULT_FILE_NAME;
        }
        return name.trim();
    }
}
