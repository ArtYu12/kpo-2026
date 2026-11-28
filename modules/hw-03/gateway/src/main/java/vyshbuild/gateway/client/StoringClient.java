package vyshbuild.gateway.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import vyshbuild.gateway.model.SubmissionInfo;

// Client of the file storing service
public final class StoringClient {

    private static final String SERVICE = "File storing service";
    private static final String DEFAULT_FILE_NAME = "file";

    private final RestClient restClient;

    // Creates the client
    public StoringClient(final RestClient restClient) {
        this.restClient = restClient;
    }

    // Saves a submission with its file
    public SubmissionInfo upload(
            final String studentId,
            final String assignmentId,
            final MultipartFile file
    ) {
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentDispositionFormData("file", fileNameOf(file));
        fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("studentId", studentId);
        body.add("assignmentId", assignmentId);
        body.add("file", new HttpEntity<>(file.getResource(), fileHeaders));
        return RemoteCall.call(SERVICE, () -> restClient.post()
                .uri("/submissions")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(SubmissionInfo.class));
    }

    // Returns submission data
    public SubmissionInfo get(final long id) {
        return RemoteCall.call(SERVICE, () -> restClient.get()
                .uri("/submissions/{id}", id)
                .retrieve()
                .body(SubmissionInfo.class));
    }

    // Returns the submitted file
    public byte[] download(final long id) {
        byte[] content = RemoteCall.call(SERVICE, () -> restClient.get()
                .uri("/submissions/{id}/file", id)
                .retrieve()
                .body(byte[].class));
        if (content == null) {
            return new byte[0];
        }
        return content;
    }

    private static String fileNameOf(final MultipartFile file) {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            return DEFAULT_FILE_NAME;
        }
        return name;
    }
}
