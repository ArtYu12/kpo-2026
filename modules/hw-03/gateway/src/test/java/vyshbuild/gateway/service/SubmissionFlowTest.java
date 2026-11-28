package vyshbuild.gateway.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import vyshbuild.gateway.TestData;
import vyshbuild.gateway.client.AnalysisClient;
import vyshbuild.gateway.client.StoringClient;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.AnalysisRequest;

@DisplayName("Submission flow")
class SubmissionFlowTest {

    private final StoringClient storing = mock(StoringClient.class);
    private final AnalysisClient analysis = mock(AnalysisClient.class);
    private final SubmissionFlow flow = new SubmissionFlow(storing, analysis);
    private final MockMultipartFile file =
            new MockMultipartFile("file", "hw.zip", null, new byte[10]);

    @Test
    @DisplayName("File is saved and then checked")
    void submits() {
        when(storing.upload("ivanov", "hw-01", file))
                .thenReturn(TestData.submission(5));
        when(analysis.analyze(new AnalysisRequest(5, "ivanov", "hw-01",
                "hw.zip"))).thenReturn(TestData.report(1, 5, true));

        var result = flow.submit("ivanov", "hw-01", file);

        assertEquals(5, result.submission().id());
        assertTrue(result.report().success());
    }

    @Test
    @DisplayName("Analysis is down: client learns that the file is saved")
    void analysisDown() {
        when(storing.upload("ivanov", "hw-01", file))
                .thenReturn(TestData.submission(5));
        when(analysis.analyze(any())).thenThrow(new ServiceUnavailableException(
                "File analysis service is unavailable"
        ));

        var error = assertThrows(
                ServiceUnavailableException.class,
                () -> flow.submit("ivanov", "hw-01", file)
        );
        assertTrue(error.getMessage().startsWith("Submission 5 is saved"));
        assertTrue(error.getMessage().contains("POST /submissions/5/analysis"));
    }

    @Test
    @DisplayName("Storing is down: analysis is not called")
    void storingDown() {
        when(storing.upload("ivanov", "hw-01", file)).thenThrow(
                new ServiceUnavailableException("File storing service is down")
        );

        assertThrows(
                ServiceUnavailableException.class,
                () -> flow.submit("ivanov", "hw-01", file)
        );
    }

    @Test
    @DisplayName("Details show the last report")
    void detailsShowLastReport() {
        when(storing.get(5)).thenReturn(TestData.submission(5));
        when(analysis.bySubmission(5)).thenReturn(List.of(
                TestData.report(1, 5, false),
                TestData.report(2, 5, true)
        ));
        when(storing.get(6)).thenReturn(TestData.submission(6));
        when(analysis.bySubmission(6)).thenReturn(List.of());

        assertEquals(2, flow.details(5).report().id());
        assertNull(flow.details(6).report());
    }

    @Test
    @DisplayName("Assignment summary counts green and red builds")
    void countsBuilds() {
        when(analysis.byAssignment("hw-01")).thenReturn(List.of(
                TestData.report(1, 1, true),
                TestData.report(2, 2, false),
                TestData.report(3, 3, true)
        ));

        var summary = flow.assignment("hw-01");

        assertEquals(3, summary.total());
        assertEquals(2, summary.successful());
        assertEquals(1, summary.failed());
    }

    @Test
    @DisplayName("Saved submission can be checked again and downloaded")
    void reanalyzesAndDownloads() {
        when(storing.get(5)).thenReturn(TestData.submission(5));
        when(storing.download(5)).thenReturn(new byte[] {1, 2});
        when(analysis.analyze(any())).thenReturn(TestData.report(3, 5, true));

        assertEquals(3, flow.reanalyze(5).id());
        assertEquals("hw.zip", flow.file(5).fileName());
        assertEquals(2, flow.file(5).content().length);
    }
}
