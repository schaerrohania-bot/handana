package com.handana.data.source;

import com.handana.annotations.Author;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads from a folder on disk, e.g. the project's assets directory. */
@Author(name = "TBD", date = "2026-12-01")
public class FileResourceOpener implements ResourceOpener {
    private final Path root;

    public FileResourceOpener(Path root) {
        this.root = root;
    }

    @Override
    public Reader open(String path) throws IOException {
        return Files.newBufferedReader(root.resolve(path), StandardCharsets.UTF_8);
    }
}
