package com.handana.ui.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.handana.annotations.Author;

import java.util.HashMap;
import java.util.Map;

/**
 * Loads pictures by path and never fails because art is missing: a missing file becomes a coloured
 * placeholder block, so the whole game is playable before any art exists. Textures use
 * nearest-neighbour filtering to keep pixel art crisp.
 */
@Author(name = "TBD", date = "2026-12-01")
public class GameAssets {
    private final AssetManager manager = new AssetManager();
    private final Map<String, Texture> placeholders = new HashMap<>();
    private final Map<String, NinePatch> patches = new HashMap<>();
    private Texture whitePixel;
    private BitmapFont font;

    /** The texture at {@code path}, or a placeholder if the file does not exist (yet). */
    public Texture texture(String path) {
        if (Gdx.files.internal(path).exists()) {
            if (!manager.isLoaded(path, Texture.class)) {
                manager.load(path, Texture.class);
                manager.finishLoadingAsset(path);
                manager.get(path, Texture.class)
                        .setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
            return manager.get(path, Texture.class);
        }
        return placeholders.computeIfAbsent(path, GameAssets::makePlaceholder);
    }

    /**
     * A stretchable frame from a small picture, drawn at 2x like all the art. Returns null if the
     * picture does not exist, so the caller can draw a plain box instead.
     */
    public NinePatch ninePatch(String path, int inset) {
        if (isPlaceholder(path)) {
            return null;
        }
        return patches.computeIfAbsent(
                path,
                p -> {
                    NinePatch patch = new NinePatch(texture(p), inset, inset, inset, inset);
                    patch.scale(2f, 2f);
                    return patch;
                });
    }

    public boolean isPlaceholder(String path) {
        return !Gdx.files.internal(path).exists();
    }

    /** A 1x1 white texture; tint it with the batch colour to draw solid rectangles. */
    public Texture whitePixel() {
        if (whitePixel == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            whitePixel = new Texture(pm);
            pm.dispose();
        }
        return whitePixel;
    }

    /** The pixel font if art/fonts/pixel.fnt exists, otherwise libGDX's built-in font. */
    public BitmapFont font() {
        if (font == null) {
            font =
                    Gdx.files.internal(ArtCatalog.PIXEL_FONT).exists()
                            ? new BitmapFont(Gdx.files.internal(ArtCatalog.PIXEL_FONT))
                            : new BitmapFont();
        }
        return font;
    }

    private static Texture makePlaceholder(String path) {
        // Same path always gives the same colour, so a placeholder is recognisable between screens.
        float hue = (Math.abs(path.hashCode()) % 360) / 360f;
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(
                new Color(0.35f + 0.3f * hue, 0.45f + 0.25f * (1 - hue), 0.5f + 0.2f * hue, 1f));
        pm.fill();
        pm.setColor(Color.WHITE);
        pm.drawRectangle(0, 0, 64, 64);
        Texture t = new Texture(pm);
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    public void dispose() {
        manager.dispose();
        placeholders.values().forEach(Texture::dispose);
        if (whitePixel != null) whitePixel.dispose();
        if (font != null) font.dispose();
    }
}
