package com.hlm.jneurite;

public record Document(String filename, String content, float[] embedding) {
    public Document(String filename, String content) {
        this(filename, content, null); // When we don't have the embedding yet
    }
}
