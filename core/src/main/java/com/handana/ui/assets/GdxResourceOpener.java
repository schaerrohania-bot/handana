package com.handana.ui.assets;

import com.badlogic.gdx.Gdx;
import com.handana.annotations.Author;
import com.handana.data.source.ResourceOpener;

import java.io.IOException;
import java.io.Reader;

/** Reads data files through libGDX, so the same code works on desktop and (later) Android. */
@Author(name = "TBD", date = "2026-12-01")
public class GdxResourceOpener implements ResourceOpener {
    @Override
    public Reader open(String path) throws IOException {
        if (!Gdx.files.internal(path).exists()) throw new IOException("Missing asset: " + path);
        return Gdx.files.internal(path).reader("UTF-8");
    }
}
