package vyshbuild.analysis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import vyshbuild.analysis.TestArchives;
import vyshbuild.analysis.TestDatabase;
import vyshbuild.analysis.check.ArchiveReader;
import vyshbuild.analysis.client.StoringClient;
import vyshbuild.analysis.config.AnalysisConfiguration;
import vyshbuild.analysis.exception.NotFoundException;
import vyshbuild.analysis.exception.ServiceUnavailableException;
import vyshbuild.analysis.exception.ValidationException;
import vyshbuild.analysis.model.AnalysisRequest;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.repository.ReportRepository;

@DisplayName("Analysis service")
class AnalysisServiceTest {

    private static final String STORING = "http://storing";

    private MockRestServiceServer storingServer;
    private AnalysisService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(STORING);
        storingServer = MockRestServiceServer.bindTo(builder)
                .ignoreExpectOrder(true)
                .build();
        service = new AnalysisService(
                new StoringClient(builder.build()),
                new ArchiveReader(),
                new AnalysisConfiguration().buildAnalyzer(),
                new ReportRepository(TestDatabase.create()),
                Clock.systemUTC()
        );
    }

    @Test
    @DisplayName("Report is created and saved")
    void createsReport() {
        storingServer.expect(requestTo(STORING + "/submissions/1/file"))
                .andRespond(withSuccess(
                        TestArchives.javaProject(),
                        MediaType.APPLICATION_OCTET_STREAM
                ));

        var report = service.analyze(request(1, "hw-01"));

        assertEquals(1, report.id());
        assertEquals(BuildStatus.SUCCESS, report.status());
        assertTrue(report.success());
        assertEquals(6, report.checks().size());
        assertEquals(report, service.get(1));
        assertEquals(1, service.bySubmission(1).size());
    }

    @Test
    @DisplayName("Assignment summary keeps only the last report")
    void lastReportPerSubmission() {
        storingServer.expect(
                        ExpectedCount.times(2),
                        requestTo(STORING + "/submissions/1/file"))
                .andRespond(withSuccess(new byte[0], null));
        storingServer.expect(requestTo(STORING + "/submissions/2/file"))
                .andRespond(withSuccess(
                        TestArchives.javaProject(),
                        MediaType.APPLICATION_OCTET_STREAM
                ));

        service.analyze(request(1, "hw-01"));
        service.analyze(request(2, "hw-01"));
        var second = service.analyze(request(1, "hw-01"));

        var reports = service.byAssignment("hw-01");
        assertEquals(2, reports.size());
        assertEquals(2, reports.get(0).submissionId());
        assertEquals(second, reports.get(1));
        assertEquals(2, service.bySubmission(1).size());
    }

    @Test
    @DisplayName("Storing service is down")
    void storingUnavailable() {
        storingServer.expect(requestTo(STORING + "/submissions/1/file"))
                .andRespond(withException(new IOException("refused")));

        var error = assertThrows(
                ServiceUnavailableException.class,
                () -> service.analyze(request(1, "hw-01"))
        );
        assertEquals("File storing service is unavailable", error.getMessage());
    }

    @Test
    @DisplayName("Unknown submission in storage")
    void unknownSubmission() {
        storingServer.expect(requestTo(STORING + "/submissions/7/file"))
                .andRespond(withResourceNotFound());

        assertThrows(
                NotFoundException.class,
                () -> service.analyze(request(7, "hw-01"))
        );
        assertThrows(NotFoundException.class, () -> service.get(1));
    }

    @Test
    @DisplayName("Request is checked")
    void checksRequest() {
        assertThrows(
                ValidationException.class,
                () -> service.analyze(request(0, "hw-01"))
        );
        assertThrows(
                ValidationException.class,
                () -> service.analyze(new AnalysisRequest(1, "", "hw", "a"))
        );
    }

    private static AnalysisRequest request(
            final long submissionId,
            final String assignmentId
    ) {
        return new AnalysisRequest(
                submissionId,
                "ivanov",
                assignmentId,
                "hw.zip"
        );
    }
}
