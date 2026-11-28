package vyshbuild.storing.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vyshbuild.storing.TestDatabase;
import vyshbuild.storing.repository.SubmissionRepository;
import vyshbuild.storing.service.FileStorage;
import vyshbuild.storing.service.SubmissionService;

@DisplayName("Submission API")
class SubmissionControllerTest {

    private static final byte[] CONTENT = {1, 2, 3};

    private MockMvc mockMvc;

    @BeforeEach
    void setUp(@TempDir final Path folder) {
        var service = new SubmissionService(
                new SubmissionRepository(TestDatabase.create()),
                new FileStorage(folder.toString()),
                Clock.systemUTC()
        );
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SubmissionController(service))
                .setControllerAdvice(new ErrorHandler())
                .build();
    }

    @Test
    @DisplayName("Upload returns 201 and the file can be downloaded")
    void uploadsAndDownloads() throws Exception {
        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile(
                                "file", "hw.zip", null, CONTENT))
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-01"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fileName").value("hw.zip"))
                .andExpect(jsonPath("$.fileSize").value(3));

        mockMvc.perform(get("/submissions/1/file"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(CONTENT))
                .andExpect(header().string(
                        "Content-Disposition",
                        containsString("hw.zip")));

        mockMvc.perform(get("/submissions").param("assignmentId", "hw-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value("ivanov"));
    }

    @Test
    @DisplayName("Missing file gives 400 with a message")
    void missingFile() throws Exception {
        mockMvc.perform(multipart("/submissions")
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad request"));
    }

    @Test
    @DisplayName("Unknown submission gives 404 with a message")
    void unknownSubmission() throws Exception {
        mockMvc.perform(get("/submissions/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Submission 42 not found"));
    }
}
