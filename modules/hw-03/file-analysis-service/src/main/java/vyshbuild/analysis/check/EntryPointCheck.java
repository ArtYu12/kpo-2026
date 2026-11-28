package vyshbuild.analysis.check;

import java.util.List;
import java.util.Map;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// The project must have a main function
public final class EntryPointCheck implements BuildCheck {

    private static final String NAME = "Entry point";
    private static final List<String> MAIN_MARKERS = List.of(
            "void main(",
            "fun main(",
            "int main(",
            "__main__",
            "static void Main(",
            "static async Task Main(",
            "func main()",
            "fn main()"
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
        if (file.sources().isEmpty()) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "No source files to search for main"
            );
        }
        for (Map.Entry<String, String> source : file.sources().entrySet()) {
            if (hasMain(source.getValue())) {
                return new CheckResult(
                        NAME,
                        CheckStatus.PASSED,
                        "Main function found in " + source.getKey()
                );
            }
        }
        if (onlyScripts(file)) {
            // JavaScript projects start from package.json scripts
            return new CheckResult(
                    NAME,
                    CheckStatus.WARNING,
                    "Main is not checked for JavaScript and TypeScript"
            );
        }
        return new CheckResult(
                NAME,
                CheckStatus.FAILED,
                "No main function found"
        );
    }

    private static boolean hasMain(final String text) {
        for (String marker : MAIN_MARKERS) {
            if (text.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    private static boolean onlyScripts(final SubmittedFile file) {
        for (String path : file.sources().keySet()) {
            if (!ProjectFiles.isScript(path)) {
                return false;
            }
        }
        return true;
    }
}
