package com.jobpilot.service;

import com.jobpilot.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Stores resume files on disk under random names, outside any web-served directory. */
@Service
public class StorageService {
    private final Path root;

    public StorageService(@Value("${app.storage.resume-dir}") String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    /** Returns the stored path relative to the storage root. */
    public String store(Long userId, String extension, byte[] data) {
        try {
            Path userDir = root.resolve(String.valueOf(userId)).normalize();
            Files.createDirectories(userDir);
            Path target = userDir.resolve(UUID.randomUUID() + "." + extension).normalize();
            if (!target.startsWith(root)) throw new IOException("Invalid storage path");
            Path tmp = Files.createTempFile(userDir, "upload", ".tmp");
            Files.write(tmp, data);
            Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE);
            return root.relativize(target).toString();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the file");
        }
    }

    public void delete(String relativePath) {
        try {
            Path p = root.resolve(relativePath).normalize();
            if (p.startsWith(root)) Files.deleteIfExists(p);
        } catch (IOException ignored) {
            // best effort: the database row is removed either way
        }
    }
}
