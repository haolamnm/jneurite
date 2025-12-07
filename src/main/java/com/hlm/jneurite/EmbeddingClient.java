package com.hlm.jneurite;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class EmbeddingClient {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final String OLLAMA_URL = "http://localhost:11434/api/embeddings";

    public static String sendRequest(String model, String prompt) throws IOException, InterruptedException {
        // We manually escape quotes in the prompt to prevent breaking the JSON
        String safePrompt = prompt
                .replace("\\", "\\\\") // Escape backslashes
                .replace("\"", "\\\"") // Escape quotes
                .replace("\r", "") // Kill Windows CR (Ollama hates it)
                .replace("\n", "\\n"); // Escape Unix LF
        String jsonBody = """
                    {"model": "%s", "prompt": "%s"}
                """.formatted(model, safePrompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        // Systems Check: Did the server actually accept it?
        if (response.statusCode() != 200) {
            throw new IOException("Ollama API Error: " + response.statusCode() + " " + response.body());
        }

        return response.body();
    }
}
