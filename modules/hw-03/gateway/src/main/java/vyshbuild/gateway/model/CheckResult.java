package vyshbuild.gateway.model;

// One line of a build report
public record CheckResult(String name, String status, String message) { }
