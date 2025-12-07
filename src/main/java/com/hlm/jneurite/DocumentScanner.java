package com.hlm.jneurite;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class DocumentScanner {
    public static List<Document> scanDirectory(String folderPath) throws IOException {
        Path startPath = Paths.get(folderPath);
        try (Stream<Path> stream = Files.walk(startPath)) {
            return stream
                    .filter(p -> !Files.isDirectory(p)) // Ignore folders
                    .filter(p -> (p.toString().endsWith(".md") || p.toString().endsWith(".txt")))
                    .map(p -> {
                        try {
                            String content = Files.readString(p);
                            String filename = p.getFileName().toString();
                            return new Document(filename, content);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    })
                    .toList();
        }
    }
}
