package vyshbuild.analysis.config;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import vyshbuild.analysis.check.ArchiveCheck;
import vyshbuild.analysis.check.ArchiveReader;
import vyshbuild.analysis.check.BuildCheck;
import vyshbuild.analysis.check.BuildFileCheck;
import vyshbuild.analysis.check.EntryPointCheck;
import vyshbuild.analysis.check.FileSizeCheck;
import vyshbuild.analysis.check.JunkFilesCheck;
import vyshbuild.analysis.check.SourceFilesCheck;
import vyshbuild.analysis.client.StoringClient;
import vyshbuild.analysis.service.BuildAnalyzer;

// Registers the checks and the client of the storing service
@Configuration(proxyBeanMethods = false)
public final class AnalysisConfiguration {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);

    // Returns the system clock for report dates
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    // Returns the analyzer with all checks in the order they are run
    @Bean
    public BuildAnalyzer buildAnalyzer() {
        List<BuildCheck> checks = List.of(
                new FileSizeCheck(),
                new ArchiveCheck(),
                new BuildFileCheck(),
                new SourceFilesCheck(),
                new EntryPointCheck(),
                new JunkFilesCheck()
        );
        return new BuildAnalyzer(checks);
    }

    // Returns the reader of uploaded archives
    @Bean
    public ArchiveReader archiveReader() {
        return new ArchiveReader();
    }

    // Returns the client of the file storing service
    @Bean
    public StoringClient storingClient(
            @Value("${services.storing-url}") final String storingUrl
    ) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        RestClient restClient = RestClient.builder()
                .baseUrl(storingUrl)
                .requestFactory(factory)
                .build();
        return new StoringClient(restClient);
    }
}
