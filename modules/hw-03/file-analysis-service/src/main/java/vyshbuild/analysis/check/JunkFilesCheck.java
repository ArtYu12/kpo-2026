package vyshbuild.analysis.check;

import java.util.ArrayList;
import java.util.List;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// Build output and IDE files should not be in the archive
public final class JunkFilesCheck implements BuildCheck {

    private static final String NAME = "Generated files";
    private static final int MAX_SHOWN = 3;
    private static final List<String> JUNK_FOLDERS = List.of(
            "build/", "out/", "target/", "node_modules/", ".idea/",
            ".gradle/", "__pycache__/", ".vscode/", "__MACOSX/"
    );
    private static final List<String> JUNK_FILES = List.of(
            ".class", ".DS_Store"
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
        List<String> junk = new ArrayList<>();
        for (String path : file.entries()) {
            if (isJunk(path)) {
                junk.add(path);
            }
        }
        if (junk.isEmpty()) {
            return new CheckResult(
                    NAME,
                    CheckStatus.PASSED,
                    "No build output or IDE files"
            );
        }
        List<String> shown = junk.subList(0, Math.min(MAX_SHOWN, junk.size()));
        return new CheckResult(
                NAME,
                CheckStatus.WARNING,
                junk.size() + " build output or IDE files, for example: "
                        + String.join(", ", shown)
        );
    }

    private static boolean isJunk(final String path) {
        String withSlash = "/" + path;
        for (String folder : JUNK_FOLDERS) {
            if (withSlash.contains("/" + folder)) {
                return true;
            }
        }
        for (String ending : JUNK_FILES) {
            if (path.endsWith(ending)) {
                return true;
            }
        }
        return false;
    }
}
