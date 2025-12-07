package com.hlm.jneurite;

public record SearchResult(Document doc, float score) implements Comparable<SearchResult> {
    @Override
    public int compareTo(SearchResult other) {
        // We want DESC order (1.0 is better than 0.5 score)
        // So we compare "other" vs "this"
        return Float.compare(other.score, this.score);
    }
}
