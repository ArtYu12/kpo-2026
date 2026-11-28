package vyshbuild.analysis.model;

// One line of the build report
public record CheckResult(String name, CheckStatus status, String message) { }
