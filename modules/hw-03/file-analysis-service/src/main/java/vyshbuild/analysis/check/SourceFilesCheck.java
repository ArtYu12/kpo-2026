package vyshbuild.analysis.check;

import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// The project must have source code
public final class SourceFilesCheck implements BuildCheck {

    private static final String NAME = "Source files";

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
        int count = 0;
        for (String path : file.entries()) {
            if (ProjectFiles.isSource(path)) {
                count++;
            }
        }
        if (count == 0) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "No source files (.java, .kt, .py, .cpp, .cs, .go, ...)"
            );
        }
        return new CheckResult(
                NAME,
                CheckStatus.PASSED,
                "Found " + count + " source files"
        );
    }
}
