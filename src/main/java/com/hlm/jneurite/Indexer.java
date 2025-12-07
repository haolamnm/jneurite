package com.hlm.jneurite;

import java.util.ArrayList;
import java.util.List;

public class Indexer {
    public static List<Document> indexDocuments(String folderPath, String model) {
        System.out.println("Scanning " + folderPath + "...");

        try {
            // Scan files
            List<Document> rawDocs = DocumentScanner.scanDirectory(folderPath);
            List<Document> embeddedDocs = new ArrayList<>();

            System.out.println("Found " + rawDocs.size() + " files.");
            System.out.println("Chunking and embedding...");

            for (Document doc : rawDocs) {
                System.out.print("Processing " + doc.filename() + " ");

                // SPLIT the huge text
                List<String> chunks = TextSplitter.split(doc.content());

                int chunkId = 0;
                for (String chunkText : chunks) {
                    chunkId++;

                    try {
                        String response = EmbeddingClient.sendRequest(model, chunkText);
                        float[] embedding = JsonParser.parseEmbedding(response);

                        String chunkName = doc.filename() + " [Part " + chunkId + "]";

                        embeddedDocs.add(new Document(chunkName, chunkText, embedding));

                        System.out.print("."); // Minimal progress bar

                    } catch (Exception e) {
                        System.err.print("!"); // Skip bad chunks
                    }
                }
                System.out.println();
            }

            System.out.println("Indexing complete. Total chunks: " + embeddedDocs.size() + ".");
            return embeddedDocs;

        } catch (Exception e) {
            throw new RuntimeException("Indexing failed", e);
        }
    }
}
