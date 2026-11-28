package vyshbuild.analysis.check;

import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// The file must not be empty or too large
public final class FileSizeCheck implements BuildCheck {

    private static final long MAX_SIZE = 20L * 1024 * 1024;
    private static final String NAME = "File size";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public boolean needsArchive() {
        return false;
    }

    @Override
    public CheckResult check(final SubmittedFile file) {
        if (file.size() == 0) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "File is empty (0 bytes)"
            );
        }
        if (file.size() > MAX_SIZE) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "File is larger than 20 MB"
            );
        }
        return new CheckResult(
                NAME,
                CheckStatus.PASSED,
                "File size is " + file.size() + " bytes"
        );
    }
}
