package vyshbuild.gateway.web;

import java.util.List;
import vyshbuild.gateway.model.AssignmentSummary;
import vyshbuild.gateway.model.BuildReport;
import vyshbuild.gateway.model.CheckResult;
import vyshbuild.gateway.model.SubmissionInfo;
import vyshbuild.gateway.model.SubmissionResult;

// Builds simple HTML pages with build reports
public final class ReportPages {

    private static final String STYLE = """
            <style>
            body { font-family: sans-serif; margin: 30px; }
            table { border-collapse: collapse; }
            td, th { border: 1px solid #ccc; padding: 6px 10px; }
            .badge { padding: 2px 8px; border-radius: 4px; color: white; }
            .SUCCESS, .PASSED { background: #2e9e44; }
            .FAILED { background: #d33a2c; }
            .WARNING { background: #e39b12; }
            .SKIPPED { background: #999; }
            ul { margin: 0; padding-left: 18px; }
            </style>
            """;

    private ReportPages() {
    }

    // Page with all builds of an assignment
    public static String assignment(final AssignmentSummary summary) {
        StringBuilder html = new StringBuilder();
        start(html, "Assignment " + summary.assignmentId());
        html.append("<p>Total: ").append(summary.total())
                .append(", green: ").append(summary.successful())
                .append(", red: ").append(summary.failed())
                .append("</p>");
        if (summary.reports().isEmpty()) {
            html.append("<p>No submissions yet</p>");
        } else {
            html.append("<table><tr><th>Submission</th><th>Student</th>")
                    .append("<th>File</th><th>Checked at</th>")
                    .append("<th>Status</th><th>Checks</th></tr>");
            for (BuildReport report : summary.reports()) {
                appendRow(html, report);
            }
            html.append("</table>");
        }
        return finish(html);
    }

    // Build card of one submission
    public static String submission(final SubmissionResult result) {
        SubmissionInfo submission = result.submission();
        StringBuilder html = new StringBuilder();
        start(html, "Submission " + submission.id());
        html.append("<p>Student: ").append(escape(submission.studentId()))
                .append("<br>Assignment: ")
                .append(escape(submission.assignmentId()))
                .append("<br>File: ").append(escape(submission.fileName()))
                .append(" (").append(submission.fileSize()).append(" bytes)")
                .append("<br>Submitted at: ").append(submission.submittedAt())
                .append("</p>");
        BuildReport report = result.report();
        if (report == null) {
            html.append("<p>Not checked yet</p>");
            return finish(html);
        }
        html.append("<p>Build: ").append(badge(report.status()))
                .append("</p><table><tr><th>Check</th><th>Status</th>")
                .append("<th>Details</th></tr>");
        for (CheckResult check : report.checks()) {
            html.append("<tr><td>").append(escape(check.name()))
                    .append("</td><td>").append(badge(check.status()))
                    .append("</td><td>").append(escape(check.message()))
                    .append("</td></tr>");
        }
        html.append("</table>");
        return finish(html);
    }

    // Makes text safe to put into HTML
    public static String escape(final String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static void appendRow(
            final StringBuilder html,
            final BuildReport report
    ) {
        html.append("<tr><td><a href=\"/submissions/")
                .append(report.submissionId()).append("/card\">#")
                .append(report.submissionId()).append("</a></td><td>")
                .append(escape(report.studentId())).append("</td><td>")
                .append(escape(report.fileName())).append("</td><td>")
                .append(report.createdAt()).append("</td><td>")
                .append(badge(report.status())).append("</td><td>");
        appendChecks(html, report.checks());
        html.append("</td></tr>");
    }

    private static void appendChecks(
            final StringBuilder html,
            final List<CheckResult> checks
    ) {
        html.append("<ul>");
        for (CheckResult check : checks) {
            html.append("<li>").append(badge(check.status())).append(' ')
                    .append(escape(check.name())).append(": ")
                    .append(escape(check.message())).append("</li>");
        }
        html.append("</ul>");
    }

    private static String badge(final String status) {
        String text = escape(status);
        return "<span class=\"badge " + text + "\">" + text + "</span>";
    }

    private static void start(final StringBuilder html, final String title) {
        html.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\">")
                .append("<title>").append(escape(title)).append("</title>")
                .append(STYLE)
                .append("</head><body><h1>VyshBuild: ")
                .append(escape(title)).append("</h1>");
    }

    private static String finish(final StringBuilder html) {
        return html.append("</body></html>").toString();
    }
}
