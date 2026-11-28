package vyshbuild.analysis.check;

import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// The file must be a readable ZIP archive with files
public final class ArchiveCheck implements BuildCheck {

    private static final String NAME = "ZIP archive";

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
        if (!file.archive()) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "File is not a ZIP archive"
            );
        }
        if (!file.readable()) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "ZIP archive is broken"
            );
        }
        if (file.entries().isEmpty()) {
            return new CheckResult(
                    NAME,
                    CheckStatus.FAILED,
                    "Archive has no files"
            );
        }
        return new CheckResult(
                NAME,
                CheckStatus.PASSED,
                "Archive has " + file.entries().size() + " files"
        );
    }
}
