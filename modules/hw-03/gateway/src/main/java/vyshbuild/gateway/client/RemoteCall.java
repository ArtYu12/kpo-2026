package vyshbuild.gateway.client;

import java.util.function.Supplier;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import vyshbuild.gateway.exception.DownstreamException;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.ErrorResponse;

// Runs a request to a service and turns its errors into our exceptions
public final class RemoteCall {

    private RemoteCall() {
    }

    // Calls a service, service is the name for error messages
    public static <T> T call(final String service, final Supplier<T> request) {
        try {
            return request.get();
        } catch (ResourceAccessException exception) {
            // connection refused or timeout
            throw new ServiceUnavailableException(service + " is unavailable");
        } catch (RestClientResponseException exception) {
            throw new DownstreamException(
                    exception.getStatusCode().value(),
                    messageOf(exception)
            );
        }
    }

    private static String messageOf(
            final RestClientResponseException exception
    ) {
        try {
            ErrorResponse body =
                    exception.getResponseBodyAs(ErrorResponse.class);
            if (body != null && body.message() != null) {
                return body.message();
            }
        } catch (RuntimeException notJson) {
            // the body is not our error JSON
            return exception.getStatusText();
        }
        return exception.getStatusText();
    }
}
