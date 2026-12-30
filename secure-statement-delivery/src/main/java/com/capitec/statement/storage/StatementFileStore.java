package com.capitec.statement.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StatementFileStore {
    private final Path root;

    public StatementFileStore(@Value("${statement.storage-directory:./statement-data}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    public Path store(UUID statementId, InputStream content) throws IOException {
        Files.createDirectories(root);
        Path destination = root.resolve(statementId + ".pdf").normalize();
        if (!destination.startsWith(root)) throw new IOException("Invalid storage key");
        Files.copy(content, destination);
        return destination;
    }

    public Path resolve(UUID statementId) throws IOException {
        Path file = root.resolve(statementId + ".pdf").normalize();
        if (!file.startsWith(root)) throw new IOException("Invalid storage key");
        if (!Files.isRegularFile(file)) throw new java.nio.file.NoSuchFileException(file.toString());
        return file;
    }

    public void delete(UUID statementId) throws IOException {
        Path file = root.resolve(statementId + ".pdf").normalize();
        if (file.startsWith(root)) Files.deleteIfExists(file);
    }
}