package vyshbuild.analysis.client;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import vyshbuild.analysis.exception.NotFoundException;
import vyshbuild.analysis.exception.ServiceUnavailableException;

// Downloads submission files from the file storing service
public final class StoringClient {

    private final RestClient restClient;

    // Creates the client
    public StoringClient(final RestClient restClient) {
        this.restClient = restClient;
    }

    // Returns the file of a submission
    public byte[] download(final long submissionId) {
        try {
            byte[] content = restClient.get()
                    .uri("/submissions/{id}/file", submissionId)
                    .retrieve()
                    .body(byte[].class);
            if (content == null) {
                return new byte[0];
            }
            return content;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new NotFoundException(
                    "Submission " + submissionId + " not found in storage"
            );
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new ServiceUnavailableException(
                    "File storing service is unavailable"
            );
        }
    }
}
