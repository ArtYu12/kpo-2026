package vyshbuild.analysis.check;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

// Reads file names and source texts from a ZIP archive
public final class ArchiveReader {

    private static final byte[] ZIP_SIGNATURE = {'P', 'K', 3, 4};
    private static final byte[] EMPTY_ZIP_SIGNATURE = {'P', 'K', 5, 6};
    private static final int MAX_ENTRIES = 5000;
    private static final int MAX_SOURCES = 300;
    private static final int MAX_TEXT_BYTES = 100_000;
    private static final int BUFFER_SIZE = 8192;

    // Reads the uploaded file
    public SubmittedFile read(final String fileName, final byte[] content) {
        if (startsWith(content, EMPTY_ZIP_SIGNATURE)) {
            // a correct archive without files
            return new SubmittedFile(
                    fileName,
                    content.length,
                    true,
                    true,
                    List.of(),
                    Map.of()
            );
        }
        if (!startsWith(content, ZIP_SIGNATURE)) {
            return new SubmittedFile(
                    fileName,
                    content.length,
                    false,
                    false,
                    List.of(),
                    Map.of()
            );
        }

        List<String> entries = new ArrayList<>();
        Map<String, String> sources = new LinkedHashMap<>();
        boolean readable = true;
        int seen = 0;
        ZipInputStream zip = new ZipInputStream(
                new ByteArrayInputStream(content)
        );
        try {
            ZipEntry entry = zip.getNextEntry();
            while (entry != null && entries.size() < MAX_ENTRIES) {
                seen++;
                String path = entry.getName();
                if (!entry.isDirectory()) {
                    entries.add(path);
                    if (ProjectFiles.isSource(path)
                            && sources.size() < MAX_SOURCES) {
                        sources.put(path, readText(zip));
                    }
                }
                entry = zip.getNextEntry();
            }
        } catch (IOException | IllegalArgumentException exception) {
            // the archive is broken
            readable = false;
        } finally {
            close(zip);
        }
        if (seen == 0) {
            // starts like an archive, but no entry can be read
            readable = false;
        }
        return new SubmittedFile(
                fileName,
                content.length,
                true,
                readable,
                entries,
                sources
        );
    }

    private static boolean startsWith(
            final byte[] content,
            final byte[] signature
    ) {
        if (content.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (content[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    // Reads the beginning of the current entry as text
    private static String readText(final ZipInputStream zip)
            throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_SIZE];
        int read = zip.read(buffer);
        while (read != -1 && text.size() < MAX_TEXT_BYTES) {
            text.write(buffer, 0, read);
            read = zip.read(buffer);
        }
        return text.toString(StandardCharsets.UTF_8);
    }

    private static void close(final ZipInputStream zip) {
        try {
            zip.close();
        } catch (IOException exception) {
            // the data is already in memory, nothing to do
        }
    }
}
