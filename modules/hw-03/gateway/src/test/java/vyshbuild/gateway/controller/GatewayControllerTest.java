package vyshbuild.gateway.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vyshbuild.gateway.TestData;
import vyshbuild.gateway.exception.DownstreamException;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.AssignmentSummary;
import vyshbuild.gateway.model.FileDownload;
import vyshbuild.gateway.model.SubmissionResult;
import vyshbuild.gateway.service.SubmissionFlow;

@DisplayName("Gateway API")
class GatewayControllerTest {

    private final SubmissionFlow flow = mock(SubmissionFlow.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new GatewayController(flow),
                        new PageController(flow)
                )
                .setControllerAdvice(new ErrorHandler())
                .build();
    }

    @Test
    @DisplayName("Submission returns 201 with the report")
    void submits() throws Exception {
        when(flow.submit(eq("ivanov"), eq("hw-01"), any()))
                .thenReturn(new SubmissionResult(
                        TestData.submission(5),
                        TestData.report(1, 5, true)
                ));

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile(
                                "file", "hw.zip", null, new byte[10]))
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-01"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.submission.id").value(5))
                .andExpect(jsonPath("$.report.success").value(true));
    }

    @Test
    @DisplayName("Stopped service gives 503 with a message")
    void serviceDown() throws Exception {
        when(flow.submit(any(), any(), any())).thenThrow(
                new ServiceUnavailableException("Submission 5 is saved")
        );

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile(
                                "file", "hw.zip", null, new byte[10]))
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-01"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("Service unavailable"))
                .andExpect(jsonPath("$.message")
                        .value("Submission 5 is saved"));
    }

    @Test
    @DisplayName("Missing file gives 400")
    void missingFile() throws Exception {
        mockMvc.perform(multipart("/submissions")
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Error of a service is passed with its status")
    void downstreamError() throws Exception {
        when(flow.details(7)).thenThrow(
                new DownstreamException(404, "Submission 7 not found")
        );

        mockMvc.perform(get("/submissions/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Submission 7 not found"));
    }

    @Test
    @DisplayName("Teacher gets the summary and the dashboard")
    void assignmentReports() throws Exception {
        var summary = new AssignmentSummary(
                "hw-01",
                1,
                1,
                0,
                List.of(TestData.report(1, 5, true))
        );
        when(flow.assignment("hw-01")).thenReturn(summary);

        mockMvc.perform(get("/assignments/hw-01/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successful").value(1))
                .andExpect(jsonPath("$.reports[0].status").value("SUCCESS"));
        mockMvc.perform(get("/assignments/hw-01/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("green: 1")));
    }

    @Test
    @DisplayName("Card, file and new check of a submission")
    void submissionPages() throws Exception {
        when(flow.details(5)).thenReturn(new SubmissionResult(
                TestData.submission(5),
                TestData.report(1, 5, false)
        ));
        when(flow.file(5)).thenReturn(new FileDownload(
                "hw.zip",
                new byte[] {1, 2, 3}
        ));
        when(flow.reanalyze(5)).thenReturn(TestData.report(2, 5, true));

        mockMvc.perform(get("/submissions/5/card"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FAILED")));
        mockMvc.perform(get("/submissions/5/file"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[] {1, 2, 3}));
        mockMvc.perform(post("/submissions/5/analysis"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }
}
