package vyshmarket.gateway.client;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// Forwards a request and preserves the downstream status and body
public final class ServiceClient {

    private final RestClient restClient;

    public ServiceClient(final RestClient restClient) {
        this.restClient = restClient;
    }

    public ResponseEntity<byte[]> forward(
            final HttpMethod method, final String path, final String userId,
            final String contentType, final byte[] body
    ) {
        var request = restClient.method(method).uri(path);
        if (userId != null) {
            request.header("user_id", userId);
        }

        if (body != null) {
            if (contentType != null) {
                request.header("Content-Type", contentType);
            }
            request.body(body);
        }

        try {
            return request.exchange((sent, response) -> {
                var reply = ResponseEntity.status(response.getStatusCode());
                var responseType = response.getHeaders().getContentType();
                if (responseType != null) {
                    reply.contentType(responseType);
                }
                return reply.body(response.getBody().readAllBytes());
            });
        } catch (ResourceAccessException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .build();
        }
    }
}
