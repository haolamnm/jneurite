package com.hlm.jneurite;

public class VectorMath {
    public static float cosineSimilarity(float[] vecA, float[] vecB) {
        if (vecA == vecB) {
            return 1.0f;
        }

        if (vecA == null || vecB == null) {
            throw new IllegalArgumentException("Vectors cannot be null");
        }
        if (vecA.length != vecB.length) {
            throw new IllegalArgumentException("Vectors length mismatch: " + vecA.length + " and " + vecB.length);
        }

        float dotProduct = 0.0f;
        float normA = 0.0f;
        float normB = 0.0f;

        int length = vecA.length;
        for (int i = 0; i < length; i++) {
            dotProduct += vecA[i] * vecB[i];
            normA += vecA[i] * vecA[i];
            normB += vecB[i] * vecB[i];
        }

        if (normA <= 0 || normB <= 0) {
            return 0.0f;
        }

        return (float) (dotProduct / (Math.sqrt(normA) * Math.sqrt(normB)));
    }
}
