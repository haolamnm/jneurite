package com.hlm.jneurite;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private static final String INDEX_DIR = "./index";
    private static final String DB_FILE = INDEX_DIR + "/jneurite.bin";

    public static void save(List<Document> docs) {
        System.out.println("Saving index to disk...");

        // Ensure index directory exists
        File indexDir = new File(INDEX_DIR);
        if (!indexDir.exists()) {
            indexDir.mkdirs();
        }

        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(DB_FILE))) {
            // Header: How many docs do we have?
            out.writeInt(docs.size());

            for (Document doc : docs) {
                // Write filename
                out.writeUTF(doc.filename());

                // Write content
                out.writeUTF(doc.content());

                // Write vector size - safety check
                out.writeInt(doc.embedding().length);

                // Write embedding data
                for (float val : doc.embedding()) {
                    out.writeFloat(val);
                }
            }
            System.out.println("Index saved.");

        } catch (IOException e) {
            System.err.println("Failed to save index: " + e.getMessage());
        }
    }

    public static List<Document> load() {
        File file = new File(DB_FILE);
        if (!file.exists()) {
            return null; // No cache exists
        }

        System.out.println("Loading index from disk...");
        List<Document> docs = new ArrayList<>();

        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            // Read header - number of docs
            int count = in.readInt();

            for (int i = 0; i < count; i++) {
                String filename = in.readUTF();
                String content = in.readUTF();

                int dimension = in.readInt();
                float[] embedding = new float[dimension];

                for (int j = 0; j < dimension; j++) {
                    embedding[j] = in.readFloat();
                }

                docs.add(new Document(filename, content, embedding));
            }
            System.out.println("Loaded " + docs.size() + " documents from cache.");
            return docs;

        } catch (IOException e) {
            System.out.println("Warning: Corrupt index file, re-indexing required.");
            return null;
        }
    }

    public static boolean cacheExists() {
        return new File(DB_FILE).exists();
    }
}
