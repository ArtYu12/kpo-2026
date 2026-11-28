package vyshbuild.analysis.check;

import java.util.List;
import java.util.Locale;

// Helpers for file names inside an archive
public final class ProjectFiles {

    private static final List<String> SOURCE_EXTENSIONS = List.of(
            ".java", ".kt", ".py", ".c", ".cpp", ".cc", ".h", ".hpp",
            ".cs", ".go", ".rs", ".js", ".ts", ".jsx", ".tsx"
    );
    private static final List<String> SCRIPT_EXTENSIONS = List.of(
            ".js", ".ts", ".jsx", ".tsx"
    );

    private ProjectFiles() {
    }

    // Returns the file name without folders
    public static String baseName(final String path) {
        int slash = path.lastIndexOf('/');
        return path.substring(slash + 1);
    }

    // Returns true for source code files
    public static boolean isSource(final String path) {
        return endsWithAny(path, SOURCE_EXTENSIONS);
    }

    // Returns true for JavaScript and TypeScript files
    public static boolean isScript(final String path) {
        return endsWithAny(path, SCRIPT_EXTENSIONS);
    }

    private static boolean endsWithAny(
            final String path,
            final List<String> extensions
    ) {
        String lower = path.toLowerCase(Locale.ROOT);
        for (String extension : extensions) {
            if (lower.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
