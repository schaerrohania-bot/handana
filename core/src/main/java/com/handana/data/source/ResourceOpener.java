package com.handana.data.source;

import com.handana.annotations.Author;

import java.io.IOException;
import java.io.Reader;

/**
 * Opens a file under the assets root ("data/items.json"). Keeps the data layer free of libGDX: the
 * game uses GdxResourceOpener, tests and tools use FileResourceOpener.
 */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface ResourceOpener {
    Reader open(String path) throws IOException;
}
