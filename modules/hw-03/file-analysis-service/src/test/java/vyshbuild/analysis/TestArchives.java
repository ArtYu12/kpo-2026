package vyshbuild.analysis;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

// Builds ZIP archives for tests
public final class TestArchives {

    private TestArchives() {
    }

    // Returns a ZIP archive with the given files
    public static byte[] zip(final Map<String, String> files) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(bytes);
        try {
            for (Map.Entry<String, String> file : files.entrySet()) {
                zip.putNextEntry(new ZipEntry(file.getKey()));
                zip.write(file.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            zip.close();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return bytes.toByteArray();
    }

    // Returns a small correct Java project
    public static byte[] javaProject() {
        return zip(Map.of(
                "hw/build.gradle.kts", "plugins { java }",
                "hw/src/main/java/Main.java",
                "class Main { public static void main(String[] a) { } }"
        ));
    }
}
