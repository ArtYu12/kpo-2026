package vyshbuild.analysis.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vyshbuild.analysis.exception.NotFoundException;
import vyshbuild.analysis.exception.ServiceUnavailableException;
import vyshbuild.analysis.model.BuildReport;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;
import vyshbuild.analysis.service.AnalysisService;

@DisplayName("Report API")
class ReportControllerTest {

    private static final String REQUEST = """
            {"submissionId": 1, "studentId": "ivanov",
             "assignmentId": "hw-01", "fileName": "hw.zip"}
            """;

    private final AnalysisService service = mock(AnalysisService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportController(service))
                .setControllerAdvice(new ErrorHandler())
                .build();
    }

    @Test
    @DisplayName("Analysis returns 201 with the report")
    void analyzes() throws Exception {
        when(service.analyze(any())).thenReturn(report());

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.checks[0].name").value("File size"));
    }

    @Test
    @DisplayName("Storing service down gives 503 with a message")
    void storingDown() throws Exception {
        when(service.analyze(any())).thenThrow(new ServiceUnavailableException(
                "File storing service is unavailable"
        ));

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("File storing service is unavailable"));
    }

    @Test
    @DisplayName("Reports are returned by assignment and submission")
    void listsReports() throws Exception {
        when(service.byAssignment("hw-01")).thenReturn(List.of(report()));
        when(service.bySubmission(1)).thenReturn(List.of(report()));
        when(service.get(5)).thenThrow(new NotFoundException("Report 5"));

        mockMvc.perform(get("/assignments/hw-01/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value("ivanov"));
        mockMvc.perform(get("/submissions/1/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
        mockMvc.perform(get("/reports/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Broken JSON gives 400")
    void brokenJson() throws Exception {
        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());
    }

    private static BuildReport report() {
        return new BuildReport(
                1,
                1,
                "ivanov",
                "hw-01",
                "hw.zip",
                BuildStatus.SUCCESS,
                true,
                List.of(new CheckResult(
                        "File size",
                        CheckStatus.PASSED,
                        "File size is 10 bytes"
                )),
                Instant.parse("2026-11-18T10:00:00Z")
        );
    }
}
