package com.handana.engine.persistence;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.handana.annotations.Author;
import com.handana.engine.contracts.Savable;
import com.handana.exceptions.CorruptedSaveException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Saves and loads the game as JSON, one line per {@link Savable}, after a header line that names
 * the archetype (the player must be created before the rest can be restored). The file is always
 * closed in a finally block.
 */
@Author(name = "TBD", date = "2026-12-01")
public class SaveManager {
    public static final int VERSION = 1;
    private static final Gson GSON = new Gson();

    /** Writes a header line and one JSON line per saved object. */
    public void save(File file, String archetypeKey, Savable... targets)
            throws CorruptedSaveException {
        BufferedWriter writer = null;
        try {
            writer =
                    new BufferedWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(file), StandardCharsets.UTF_8));
            JsonObject header = new JsonObject();
            header.addProperty("version", VERSION);
            header.addProperty("archetype", archetypeKey);
            writer.write(GSON.toJson(header));
            writer.newLine();
            for (Savable s : targets) {
                writer.write(s.toJson());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CorruptedSaveException("Failed to write save file", e);
        } finally {
            closeQuietly(writer);
        }
    }

    /** Reads only the header: which archetype this save belongs to. */
    public String readArchetypeKey(File file) throws CorruptedSaveException {
        BufferedReader reader = null;
        try {
            reader = open(file);
            return parseHeader(reader.readLine()).get("archetype").getAsString();
        } catch (IOException e) {
            throw new CorruptedSaveException("Failed to read save header", e);
        } catch (JsonParseException
                | IllegalArgumentException
                | IllegalStateException
                | NullPointerException
                | ClassCastException e) {
            throw new CorruptedSaveException("Corrupted save header", e);
        } finally {
            closeQuietly(reader);
        }
    }

    /** Reads the file back into the same objects, or throws if it is corrupted. */
    public void load(File file, Savable... targets) throws CorruptedSaveException {
        BufferedReader reader = null;
        try {
            reader = open(file);
            parseHeader(reader.readLine());
            for (Savable s : targets) {
                String line = reader.readLine();
                if (line == null || !line.trim().startsWith("{")) {
                    throw new CorruptedSaveException("Corrupted save entry");
                }
                s.fromJson(line);
            }
        } catch (IOException e) {
            throw new CorruptedSaveException("Failed to read save file", e);
        } catch (JsonParseException
                | IllegalArgumentException
                | IllegalStateException
                | NullPointerException
                | ClassCastException e) {
            // Gson and the fromJson methods signal bad content with unchecked exceptions.
            throw new CorruptedSaveException("Corrupted save content", e);
        } finally {
            closeQuietly(reader);
        }
    }

    private static JsonObject parseHeader(String line) {
        if (line == null) throw new IllegalArgumentException("Empty save file");
        JsonObject header = GSON.fromJson(line, JsonObject.class);
        if (header.get("version").getAsInt() != VERSION)
            throw new IllegalArgumentException("Unsupported save version");
        return header;
    }

    private static BufferedReader open(File file) throws IOException {
        return new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
    }

    private static void closeQuietly(Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException ignored) {
                /* nothing useful to do */
            }
        }
    }
}
