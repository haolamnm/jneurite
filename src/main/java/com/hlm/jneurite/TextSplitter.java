package com.hlm.jneurite;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextSplitter {
    private static final int MAX_CHUNK_SIZE = 2048;

    // Matches Wikipedia-style headers: == Header == or === Subheader ===
    private static final Pattern HEADER_PATTERN = Pattern.compile("(?m)^(=+\\s+.+?\\s+=+)$");

    public static List<String> split(String text) {
        List<String> chunks = new ArrayList<>();

        // First, split by headers to preserve section structure
        List<Section> sections = splitBySections(text);

        for (Section section : sections) {
            String content = section.content.trim();
            if (content.isEmpty()) {
                continue;
            }

            // If section fits in one chunk, add it directly
            if (content.length() <= MAX_CHUNK_SIZE) {
                chunks.add(content);
            } else {
                // Section too large, split by paragraphs but keep header
                chunks.addAll(splitLargeSection(section));
            }
        }

        return chunks;
    }

    /**
     * Split text into sections based on Wikipedia-style headers.
     * Each section includes its header (if any) and content until next header.
     */
    private static List<Section> splitBySections(String text) {
        List<Section> sections = new ArrayList<>();
        Matcher matcher = HEADER_PATTERN.matcher(text);

        int lastEnd = 0;
        String currentHeader = null;

        while (matcher.find()) {
            // Content before this header belongs to previous section
            if (lastEnd < matcher.start()) {
                String content = text.substring(lastEnd, matcher.start()).trim();
                if (!content.isEmpty() || currentHeader != null) {
                    String fullContent = currentHeader != null
                            ? currentHeader + "\n\n" + content
                            : content;
                    if (!fullContent.trim().isEmpty()) {
                        sections.add(new Section(currentHeader, fullContent));
                    }
                }
            }

            currentHeader = matcher.group(1);
            lastEnd = matcher.end();
        }

        // Add final section (content after last header)
        if (lastEnd < text.length()) {
            String content = text.substring(lastEnd).trim();
            String fullContent = currentHeader != null
                    ? currentHeader + "\n\n" + content
                    : content;
            if (!fullContent.trim().isEmpty()) {
                sections.add(new Section(currentHeader, fullContent));
            }
        }

        // Handle case where there are no headers at all
        if (sections.isEmpty() && !text.trim().isEmpty()) {
            sections.add(new Section(null, text.trim()));
        }

        return sections;
    }

    /**
     * Split a large section by paragraphs, prepending header to each chunk.
     */
    private static List<String> splitLargeSection(Section section) {
        List<String> chunks = new ArrayList<>();
        String header = section.header;
        String content = section.content;

        // Remove header from content since we'll prepend it to each chunk
        if (header != null && content.startsWith(header)) {
            content = content.substring(header.length()).trim();
        }

        String[] paragraphs = content.split("\\n\\s*\\n");
        StringBuilder currentChunk = new StringBuilder();

        // Reserve space for header in each chunk
        int headerSize = header != null ? header.length() + 2 : 0;
        int effectiveMax = MAX_CHUNK_SIZE - headerSize;

        for (String paragraph : paragraphs) {
            String cleanParagraph = paragraph.trim();
            if (cleanParagraph.isEmpty()) {
                continue;
            }

            // Check if adding paragraph exceeds limit
            int newLength = currentChunk.length() + cleanParagraph.length();
            if (currentChunk.length() > 0) {
                newLength += 2; // For "\n\n" separator
            }

            if (newLength > effectiveMax && currentChunk.length() > 0) {
                // Save current chunk with header
                String chunk = header != null
                        ? header + "\n\n" + currentChunk.toString()
                        : currentChunk.toString();
                chunks.add(chunk);
                currentChunk.setLength(0);
            }

            // Add paragraph to buffer
            if (currentChunk.length() > 0) {
                currentChunk.append("\n\n");
            }
            currentChunk.append(cleanParagraph);
        }

        // Add leftover
        if (currentChunk.length() > 0) {
            String chunk = header != null
                    ? header + "\n\n" + currentChunk.toString()
                    : currentChunk.toString();
            chunks.add(chunk);
        }

        return chunks;
    }

    /**
     * Simple container for a section with optional header.
     */
    private record Section(String header, String content) {
    }
}
