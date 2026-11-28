package vyshbuild.analysis.check;

import java.util.List;
import java.util.Locale;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// The project must have a build file
public final class BuildFileCheck implements BuildCheck {

    private static final String NAME = "Build file";
    private static final List<String> BUILD_FILES = List.of(
            "build.gradle", "build.gradle.kts", "pom.xml",
            "cmakelists.txt", "makefile", "package.json",
            "pyproject.toml", "requirements.txt", "setup.py",
            "go.mod", "cargo.toml"
    );
    private static final List<String> BUILD_EXTENSIONS = List.of(
            ".csproj", ".sln"
    );

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public boolean needsArchive() {
        return true;
    }

    @Override
    public CheckResult check(final SubmittedFile file) {
        for (String path : file.entries()) {
            if (isBuildFile(path)) {
                return new CheckResult(
                        NAME,
                        CheckStatus.PASSED,
                        "Build file found: " + path
                );
            }
        }
        return new CheckResult(
                NAME,
                CheckStatus.FAILED,
                "No build file (Gradle, Maven, CMake, Makefile, npm, ...)"
        );
    }

    private static boolean isBuildFile(final String path) {
        String name = ProjectFiles.baseName(path).toLowerCase(Locale.ROOT);
        if (BUILD_FILES.contains(name)) {
            return true;
        }
        for (String extension : BUILD_EXTENSIONS) {
            if (name.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
