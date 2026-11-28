package vyshbuild.analysis.service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import vyshbuild.analysis.check.ArchiveReader;
import vyshbuild.analysis.check.SubmittedFile;
import vyshbuild.analysis.client.StoringClient;
import vyshbuild.analysis.exception.NotFoundException;
import vyshbuild.analysis.exception.ValidationException;
import vyshbuild.analysis.model.AnalysisRequest;
import vyshbuild.analysis.model.BuildReport;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.repository.ReportRepository;

// Checks submissions and keeps their reports
@Service
public final class AnalysisService {

    private static final String DEFAULT_FILE_NAME = "file";

    private final StoringClient storingClient;
    private final ArchiveReader archiveReader;
    private final BuildAnalyzer analyzer;
    private final ReportRepository repository;
    private final Clock clock;

    // Creates the service
    public AnalysisService(
            final StoringClient storingClient,
            final ArchiveReader archiveReader,
            final BuildAnalyzer analyzer,
            final ReportRepository repository,
            final Clock clock
    ) {
        this.storingClient = storingClient;
        this.archiveReader = archiveReader;
        this.analyzer = analyzer;
        this.repository = repository;
        this.clock = clock;
    }

    // Downloads the file, runs the checks and saves the report
    public BuildReport analyze(final AnalysisRequest request) {
        AnalysisRequest checked = validate(request);
        byte[] content = storingClient.download(checked.submissionId());
        SubmittedFile file = archiveReader.read(checked.fileName(), content);
        List<CheckResult> checks = analyzer.analyze(file);
        BuildStatus status = analyzer.statusOf(checks);
        return repository.save(checked, checks, status, Instant.now(clock));
    }

    // Finds a report
    public BuildReport get(final long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Report " + id + " not found"
                ));
    }

    // Returns all reports of a submission, oldest first
    public List<BuildReport> bySubmission(final long submissionId) {
        return repository.findBySubmission(submissionId);
    }

    // Returns the last report of every submission of an assignment
    public List<BuildReport> byAssignment(final String assignmentId) {
        Map<Long, BuildReport> latest = new LinkedHashMap<>();
        for (BuildReport report : repository.findByAssignment(assignmentId)) {
            // reports are sorted by id, so a newer one replaces an older one
            latest.remove(report.submissionId());
            latest.put(report.submissionId(), report);
        }
        return new ArrayList<>(latest.values());
    }

    private static AnalysisRequest validate(final AnalysisRequest request) {
        if (request == null || request.submissionId() <= 0) {
            throw new ValidationException("Submission id required");
        }
        if (isBlank(request.studentId()) || isBlank(request.assignmentId())) {
            throw new ValidationException(
                    "Student id and assignment id required"
            );
        }
        String fileName = request.fileName();
        if (isBlank(fileName)) {
            fileName = DEFAULT_FILE_NAME;
        }
        return new AnalysisRequest(
                request.submissionId(),
                request.studentId(),
                request.assignmentId(),
                fileName
        );
    }

    private static boolean isBlank(final String text) {
        return text == null || text.isBlank();
    }
}
