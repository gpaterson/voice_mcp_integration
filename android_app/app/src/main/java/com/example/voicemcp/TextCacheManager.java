package com.example.voicemcp;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages a local flat-file cache of transcript lines.
 * Text is appended to voice_cache.txt in internal storage when the server
 * is unavailable, and can be replayed to the server later.
 */
public class TextCacheManager {

    private static final String CACHE_FILE = "voice_cache.txt";
    private final File cacheFile;

    public TextCacheManager(Context context) {
        cacheFile = new File(context.getFilesDir(), CACHE_FILE);
    }

    /** Appends a single line of text to the cache file. */
    public synchronized void append(String text) {
        if (text == null || text.trim().isEmpty()) return;
        try (PrintWriter writer = new PrintWriter(new FileWriter(cacheFile, true))) {
            writer.println(text.trim());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Returns all non-empty lines currently stored in the cache. */
    public synchronized List<String> readLines() {
        List<String> lines = new ArrayList<>();
        if (!cacheFile.exists()) return lines;
        try (BufferedReader reader = new BufferedReader(new FileReader(cacheFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    lines.add(trimmed);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lines;
    }

    /** Deletes the cache file. */
    public synchronized void clear() {
        if (cacheFile.exists()) {
            cacheFile.delete();
        }
    }

    /** Returns the number of lines currently in the cache. */
    public synchronized int getLineCount() {
        return readLines().size();
    }

    /** Returns true if there is at least one cached line. */
    public synchronized boolean hasEntries() {
        return getLineCount() > 0;
    }
}
