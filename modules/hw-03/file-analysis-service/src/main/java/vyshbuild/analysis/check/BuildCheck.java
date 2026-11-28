package vyshbuild.analysis.check;

import vyshbuild.analysis.model.CheckResult;

// One rule of the build check
public interface BuildCheck {

    // Returns the name shown in the report
    String name();

    // Returns true if the check needs a readable archive
    boolean needsArchive();

    // Checks the submitted file
    CheckResult check(SubmittedFile file);
}
