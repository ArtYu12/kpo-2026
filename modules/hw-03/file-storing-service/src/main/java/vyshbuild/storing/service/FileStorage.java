package vyshbuild.storing.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import vyshbuild.storing.exception.NotFoundException;
import vyshbuild.storing.exception.StorageException;

// Keeps files in a local folder, one file per submission
@Component
public final class FileStorage {

    private final Path folder;

    // Creates the storage and its folder
    public FileStorage(@Value("${storage.dir}") final String folder) {
        this.folder = Path.of(folder);
        try {
            Files.createDirectories(this.folder);
        } catch (IOException exception) {
            throw new StorageException("Could not create " + folder, exception);
        }
    }

    // Saves the content of a submission file
    public void save(final long id, final InputStream content) {
        try {
            Files.copy(
                    content,
                    fileOf(id),
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException exception) {
            throw new StorageException("Could not save file " + id, exception);
        } finally {
            close(content);
        }
    }

    // Reads the content of a submission file
    public byte[] read(final long id) {
        try {
            return Files.readAllBytes(fileOf(id));
        } catch (NoSuchFileException exception) {
            throw new NotFoundException("File of submission " + id
                    + " not found");
        } catch (IOException exception) {
            throw new StorageException("Could not read file " + id, exception);
        }
    }

    private Path fileOf(final long id) {
        return folder.resolve(String.valueOf(id));
    }

    private static void close(final InputStream content) {
        try {
            content.close();
        } catch (IOException exception) {
            throw new StorageException("Could not close the upload", exception);
        }
    }
}
