package com.hlm.jneurite;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SearchEngine {
    public static List<SearchResult> search(List<Document> database, String model, String query, int topK,
            float threshold)
            throws IOException, InterruptedException {
        if (topK <= 0) {
            throw new IllegalArgumentException("Top K value must be positive");
        }
        if (threshold < 0 || threshold > 1) {
            throw new IllegalArgumentException("Threshold must be in the range of 0 to 1");
        }

        String response = EmbeddingClient.sendRequest(model, query);
        float[] queryEmbedding = JsonParser.parseEmbedding(response);

        List<SearchResult> results = new ArrayList<>();

        for (Document doc : database) {
            float score = VectorMath.cosineSimilarity(queryEmbedding, doc.embedding());
            if (score >= threshold) {
                results.add(new SearchResult(doc, score));
            }
        }

        // Sort descending (best matches first)
        Collections.sort(results);

        // Safe slicing
        int safeLimit = Math.min(results.size(), topK);

        // Turn the "view" of subList method into an actual ArrayList
        return new ArrayList<>(results.subList(0, safeLimit));
    }
}
