package vyshbuild.gateway.client;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import vyshbuild.gateway.exception.DownstreamException;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.AnalysisRequest;

@DisplayName("Clients of services")
class ClientsTest {

    private static final String URL = "http://service";
    private static final String SUBMISSION = """
            {"id": 5, "studentId": "ivanov", "assignmentId": "hw-01",
             "fileName": "hw.zip", "fileSize": 10,
             "submittedAt": "2026-11-18T10:00:00Z"}
            """;
    private static final String REPORT = """
            {"id": 1, "submissionId": 5, "studentId": "ivanov",
             "assignmentId": "hw-01", "fileName": "hw.zip",
             "status": "SUCCESS", "success": true,
             "checks": [{"name": "File size", "status": "PASSED",
                         "message": "10 bytes"}],
             "createdAt": "2026-11-18T10:00:00Z"}
            """;

    private final RestClient.Builder builder =
            RestClient.builder().baseUrl(URL);
    private final MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();

    @Test
    @DisplayName("Upload sends the file and reads the submission")
    void uploads() {
        server.expect(requestTo(URL + "/submissions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString(
                        "filename=\"hw.zip\"")))
                .andRespond(withSuccess(
                        SUBMISSION,
                        MediaType.APPLICATION_JSON
                ));
        var client = new StoringClient(builder.build());

        var submission = client.upload(
                "ivanov",
                "hw-01",
                new MockMultipartFile("file", "hw.zip", null, new byte[10])
        );

        assertEquals(5, submission.id());
        assertEquals("hw.zip", submission.fileName());
        server.verify();
    }

    @Test
    @DisplayName("Stopped service gives a clear error")
    void serviceDown() {
        server.expect(requestTo(URL + "/submissions/5"))
                .andRespond(withException(new IOException("refused")));
        var client = new StoringClient(builder.build());

        var error = assertThrows(
                ServiceUnavailableException.class,
                () -> client.get(5)
        );
        assertEquals("File storing service is unavailable", error.getMessage());
    }

    @Test
    @DisplayName("Error answer of a service is passed on")
    void errorIsPassed() {
        server.expect(requestTo(URL + "/submissions/7"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\": \"Not found\","
                                + " \"message\": \"Submission 7 not found\"}"));
        var client = new StoringClient(builder.build());

        var error = assertThrows(
                DownstreamException.class,
                () -> client.get(7)
        );
        assertEquals(404, error.status());
        assertEquals("Submission 7 not found", error.getMessage());
    }

    @Test
    @DisplayName("Analysis client reads reports")
    void readsReports() {
        server.expect(requestTo(URL + "/reports"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(REPORT, MediaType.APPLICATION_JSON));
        server.expect(requestTo(URL + "/assignments/hw-01/reports"))
                .andRespond(withSuccess(
                        "[" + REPORT + "]",
                        MediaType.APPLICATION_JSON
                ));
        server.expect(requestTo(URL + "/submissions/5/reports"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        var client = new AnalysisClient(builder.build());

        var report = client.analyze(
                new AnalysisRequest(5, "ivanov", "hw-01", "hw.zip")
        );

        assertEquals("SUCCESS", report.status());
        assertEquals("PASSED", report.checks().get(0).status());
        assertEquals(1, client.byAssignment("hw-01").size());
        assertEquals(0, client.bySubmission(5).size());
    }

    @Test
    @DisplayName("File is downloaded")
    void downloads() {
        server.expect(requestTo(URL + "/submissions/5/file"))
                .andRespond(withSuccess(
                        new byte[] {1, 2, 3},
                        MediaType.APPLICATION_OCTET_STREAM
                ));
        var client = new StoringClient(builder.build());

        assertEquals(3, client.download(5).length);
    }
}
