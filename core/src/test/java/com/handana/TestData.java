package com.handana;

import com.handana.data.GameData;
import com.handana.data.GameDataLoader;
import com.handana.data.source.FileResourceOpener;

import java.nio.file.Path;

/** Loads the real data files once. Gradle runs tests with the core/ folder as working directory. */
public final class TestData {
    private static GameData cached;

    private TestData() {}

    public static synchronized GameData get() {
        if (cached == null)
            cached = GameDataLoader.load(new FileResourceOpener(Path.of("..", "assets")));
        return cached;
    }
}
