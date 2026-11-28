package vyshbuild.gateway.client;

import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import vyshbuild.gateway.model.AnalysisRequest;
import vyshbuild.gateway.model.BuildReport;

// Client of the file analysis service
public final class AnalysisClient {

    private static final String SERVICE = "File analysis service";
    private static final ParameterizedTypeReference<List<BuildReport>>
            REPORT_LIST = new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    // Creates the client
    public AnalysisClient(final RestClient restClient) {
        this.restClient = restClient;
    }

    // Checks a submission and returns the new report
    public BuildReport analyze(final AnalysisRequest request) {
        return RemoteCall.call(SERVICE, () -> restClient.post()
                .uri("/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(BuildReport.class));
    }

    // Returns all reports of a submission, oldest first
    public List<BuildReport> bySubmission(final long submissionId) {
        return listOrEmpty(RemoteCall.call(SERVICE, () -> restClient.get()
                .uri("/submissions/{id}/reports", submissionId)
                .retrieve()
                .body(REPORT_LIST)));
    }

    // Returns the last report of every submission of an assignment
    public List<BuildReport> byAssignment(final String assignmentId) {
        return listOrEmpty(RemoteCall.call(SERVICE, () -> restClient.get()
                .uri("/assignments/{id}/reports", assignmentId)
                .retrieve()
                .body(REPORT_LIST)));
    }

    private static List<BuildReport> listOrEmpty(
            final List<BuildReport> reports
    ) {
        if (reports == null) {
            return List.of();
        }
        return reports;
    }
}
