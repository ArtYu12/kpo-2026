package vyshbuild.gateway.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vyshbuild.gateway.TestData;
import vyshbuild.gateway.model.AssignmentSummary;
import vyshbuild.gateway.model.SubmissionResult;

@DisplayName("Report pages")
class ReportPagesTest {

    @Test
    @DisplayName("Text is escaped")
    void escapesText() {
        assertEquals(
                "&lt;b&gt; &amp; &quot;x&quot;",
                ReportPages.escape("<b> & \"x\"")
        );
        assertEquals("", ReportPages.escape(null));
    }

    @Test
    @DisplayName("Dashboard shows a row per submission")
    void dashboard() {
        var page = ReportPages.assignment(new AssignmentSummary(
                "hw-01",
                2,
                1,
                1,
                List.of(
                        TestData.report(1, 5, true),
                        TestData.report(2, 6, false)
                )
        ));

        assertTrue(page.contains("Total: 2, green: 1, red: 1"));
        assertTrue(page.contains("/submissions/5/card"));
        assertTrue(page.contains("badge SUCCESS"));
        assertTrue(page.contains("badge FAILED"));
    }

    @Test
    @DisplayName("Empty assignment and unchecked submission")
    void emptyPages() {
        var dashboard = ReportPages.assignment(
                new AssignmentSummary("hw-09", 0, 0, 0, List.of())
        );
        var card = ReportPages.submission(
                new SubmissionResult(TestData.submission(5), null)
        );

        assertTrue(dashboard.contains("No submissions yet"));
        assertTrue(card.contains("Not checked yet"));
    }
}
