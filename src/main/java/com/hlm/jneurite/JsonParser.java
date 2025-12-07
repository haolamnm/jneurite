package com.hlm.jneurite;

public class JsonParser {
    public static float[] parseEmbedding(String jsonResponse) {
        if (jsonResponse == null) {
            throw new IllegalArgumentException("JSON response cannot be null");
        }

        int keyIndex = jsonResponse.indexOf("\"embedding\"");
        if (keyIndex == -1) {
            throw new IllegalArgumentException("JSON does not contain 'embedding' field");
        }

        int arrayStart = jsonResponse.indexOf("[", keyIndex);
        if (arrayStart == -1) {
            throw new IllegalArgumentException("Embedding array start '[' not found");
        }

        int arrayEnd = jsonResponse.indexOf("]", arrayStart);
        if (arrayEnd == -1) {
            throw new IllegalArgumentException("Embedding array end ']' not found");
        }

        String content = jsonResponse.substring(arrayStart + 1, arrayEnd);
        String[] tokens = content.split(",");
        float[] vector = new float[tokens.length];

        for (int i = 0; i < tokens.length; i++) {
            vector[i] = Float.parseFloat(tokens[i].trim());
        }

        return vector;
    }
}
