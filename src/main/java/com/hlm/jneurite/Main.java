package com.hlm.jneurite;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String folder = "./notes";
        String model = "nomic-embed-text";

        try {
            System.out.println("=== J-Neurite Engine ===");

            List<Document> db = Storage.load();

            if (db == null) {
                System.out.println("No cache found.");
                System.out.println("Starting full index build...");
                db = Indexer.indexDocuments(folder, model);
                Storage.save(db);
            } else {
                System.out.println("Using cached index.");
            }

            try (Scanner scanner = new Scanner(System.in)) {
                System.out.println();
                System.out.println("Engine ready.");
                System.out.println("Type 'exit' to quit.");

                while (true) {
                    System.out.print("\nQuery: ");
                    String query = scanner.nextLine();

                    if (query.equalsIgnoreCase("exit"))
                        break;
                    if (query.isBlank())
                        continue;

                    long start = System.currentTimeMillis();
                    List<SearchResult> results = SearchEngine.search(db, model, query, 5, 0.4f);
                    long end = System.currentTimeMillis();

                    System.out.println("--- Results (" + (end - start) + "ms) ---");

                    if (results.isEmpty()) {
                        System.out.println("No relevant documents found.");
                    } else {
                        for (SearchResult result : results) {
                            System.out.printf("[%.4f] %s%n", result.score(), result.doc().filename());
                            // Print a small snippet of the matched chunk
                            String content = result.doc().content().replace("\n", " ");
                            System.out.println(
                                    "         > " + content.substring(0, Math.min(512, content.length())) + "...");
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
