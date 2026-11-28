package vyshbuild.analysis.service;

import java.util.ArrayList;
import java.util.List;
import vyshbuild.analysis.check.BuildCheck;
import vyshbuild.analysis.check.SubmittedFile;
import vyshbuild.analysis.model.BuildStatus;
import vyshbuild.analysis.model.CheckResult;
import vyshbuild.analysis.model.CheckStatus;

// Runs all checks one by one
public final class BuildAnalyzer {

    private final List<BuildCheck> checks;

    // Creates the analyzer
    public BuildAnalyzer(final List<BuildCheck> checks) {
        this.checks = List.copyOf(checks);
    }

    // Returns results of all checks
    public List<CheckResult> analyze(final SubmittedFile file) {
        List<CheckResult> results = new ArrayList<>();
        for (BuildCheck check : checks) {
            if (check.needsArchive() && !file.readable()) {
                results.add(new CheckResult(
                        check.name(),
                        CheckStatus.SKIPPED,
                        "Skipped, the archive could not be read"
                ));
            } else {
                results.add(check.check(file));
            }
        }
        return results;
    }

    // Build is successful when no check failed, warnings are allowed
    public BuildStatus statusOf(final List<CheckResult> results) {
        for (CheckResult result : results) {
            if (result.status() == CheckStatus.FAILED) {
                return BuildStatus.FAILED;
            }
        }
        return BuildStatus.SUCCESS;
    }
}
