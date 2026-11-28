package vyshbuild.analysis.check;

import java.util.List;
import java.util.Map;

// Uploaded file prepared for the checks
public final class SubmittedFile {

    private final String fileName;
    private final long size;
    private final boolean archive;
    private final boolean readable;
    private final List<String> entries;
    private final Map<String, String> sources;

    // Creates the file description
    public SubmittedFile(
            final String fileName,
            final long size,
            final boolean archive,
            final boolean readable,
            final List<String> entries,
            final Map<String, String> sources
    ) {
        this.fileName = fileName;
        this.size = size;
        this.archive = archive;
        this.readable = readable;
        this.entries = List.copyOf(entries);
        this.sources = Map.copyOf(sources);
    }

    // Returns the original file name
    public String fileName() {
        return fileName;
    }

    // Returns the size in bytes
    public long size() {
        return size;
    }

    // Returns true if the file starts like a ZIP archive
    public boolean archive() {
        return archive;
    }

    // Returns true if the archive was read without errors
    public boolean readable() {
        return readable;
    }

    // Returns paths of all files in the archive
    public List<String> entries() {
        return entries;
    }

    // Returns texts of source files by their paths
    public Map<String, String> sources() {
        return sources;
    }
}
