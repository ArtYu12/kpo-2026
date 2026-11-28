package vyshbuild.analysis.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vyshbuild.analysis.TestArchives;
import vyshbuild.analysis.config.AnalysisConfiguration;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;
import vyshbuild.analysis.service.BuildAnalyzer;

@DisplayName("Build checks")
class BuildAnalyzerTest {

    private final ArchiveReader reader = new ArchiveReader();
    private final BuildAnalyzer analyzer =
            new AnalysisConfiguration().buildAnalyzer();

    @Test
    @DisplayName("Correct Java project passes all checks")
    void javaProjectPasses() {
        var results = run(TestArchives.javaProject());

        assertEquals(BuildStatus.SUCCESS, analyzer.statusOf(results));
        assertEquals(6, results.size());
        for (CheckResult result : results) {
            assertEquals(CheckStatus.PASSED, result.status(), result.name());
        }
    }

    @Test
    @DisplayName("Empty file fails and other checks are skipped")
    void emptyFileFails() {
        var results = run(new byte[0]);

        assertEquals(BuildStatus.FAILED, analyzer.statusOf(results));
        assertEquals(CheckStatus.FAILED, results.get(0).status());
        assertEquals("File is empty (0 bytes)", results.get(0).message());
        assertEquals(CheckStatus.FAILED, results.get(1).status());
        assertEquals(CheckStatus.SKIPPED, results.get(2).status());
        assertEquals(CheckStatus.SKIPPED, results.get(5).status());
    }

    @Test
    @DisplayName("Text file is not an archive")
    void notArchiveFails() {
        var results = run("hello".getBytes(StandardCharsets.UTF_8));

        assertEquals(CheckStatus.PASSED, results.get(0).status());
        assertEquals("File is not a ZIP archive", results.get(1).message());
        assertEquals(BuildStatus.FAILED, analyzer.statusOf(results));
    }

    @Test
    @DisplayName("Broken archive fails")
    void brokenArchiveFails() {
        var results = run(new byte[] {'P', 'K', 3, 4, 0, 0, 0, 0});

        assertEquals("ZIP archive is broken", results.get(1).message());
        assertEquals(CheckStatus.SKIPPED, results.get(2).status());
    }

    @Test
    @DisplayName("Empty archive has no files")
    void emptyArchiveFails() {
        var results = run(TestArchives.zip(Map.of()));

        assertEquals("Archive has no files", results.get(1).message());
        assertEquals(CheckStatus.FAILED, results.get(2).status());
    }

    @Test
    @DisplayName("Archive with only README fails")
    void readmeOnlyFails() {
        var results = run(TestArchives.zip(Map.of("README.md", "# hw")));

        assertEquals(BuildStatus.FAILED, analyzer.statusOf(results));
        assertEquals(CheckStatus.PASSED, results.get(1).status());
        assertEquals(CheckStatus.FAILED, results.get(2).status());
        assertEquals(CheckStatus.FAILED, results.get(3).status());
        assertEquals(CheckStatus.FAILED, results.get(4).status());
    }

    @Test
    @DisplayName("Project without main fails")
    void noMainFails() {
        var results = run(TestArchives.zip(Map.of(
                "pom.xml", "<project/>",
                "src/Lib.java", "class Lib { }"
        )));

        assertEquals("No main function found", results.get(4).message());
        assertEquals(BuildStatus.FAILED, analyzer.statusOf(results));
    }

    @Test
    @DisplayName("Build output gives a warning but the build passes")
    void junkGivesWarning() {
        var results = run(TestArchives.zip(Map.of(
                "CMakeLists.txt", "project(hw)",
                "main.cpp", "int main() { return 0; }",
                "build/main.o", "binary",
                ".idea/workspace.xml", "<xml/>"
        )));

        assertEquals(CheckStatus.WARNING, results.get(5).status());
        assertTrue(results.get(5).message().startsWith("2 build output"));
        assertEquals(BuildStatus.SUCCESS, analyzer.statusOf(results));
    }

    @Test
    @DisplayName("JavaScript project without main only gets a warning")
    void scriptProjectWarning() {
        var results = run(TestArchives.zip(Map.of(
                "package.json", "{}",
                "src/index.js", "console.log('hi')"
        )));

        assertEquals(CheckStatus.WARNING, results.get(4).status());
        assertEquals(BuildStatus.SUCCESS, analyzer.statusOf(results));
    }

    @Test
    @DisplayName("Python main is found")
    void pythonMain() {
        var results = run(TestArchives.zip(Map.of(
                "requirements.txt", "",
                "app/main.py", "if __name__ == '__main__':\n    run()"
        )));

        assertEquals(BuildStatus.SUCCESS, analyzer.statusOf(results));
    }

    private List<CheckResult> run(final byte[] content) {
        return analyzer.analyze(reader.read("hw.zip", content));
    }
}
