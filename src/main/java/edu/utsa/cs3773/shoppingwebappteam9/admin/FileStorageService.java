package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDirProperty) {
        this.uploadDir = Paths.get(uploadDirProperty).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create upload directory: " + this.uploadDir, e);
        }
    }

    /**
     * Saves the uploaded file under a generated name and returns that
     * generated filename (not the full path) so it can be persisted and
     * later served from /uploads/{filename}.
     */
    public String store(MultipartFile file) throws IOException {
        String original = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");

        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            extension = original.substring(dot);
        }

        String storedFilename = UUID.randomUUID() + extension;
        Path target = this.uploadDir.resolve(storedFilename);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        return storedFilename;
    }

    /** Best-effort removal of a stored photo; a missing file is not an error. */
    public void delete(String storedFilename) {
        Path target = this.uploadDir.resolve(storedFilename).normalize();
        if (!target.startsWith(this.uploadDir)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            // Leave the orphaned file; the listing no longer points at it.
        }
    }

}
