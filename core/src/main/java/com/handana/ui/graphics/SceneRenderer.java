package com.handana.ui.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.assets.GameAssets;
import com.handana.ui.layout.Rect;
import com.handana.ui.layout.ScreenSpec;

/**
 * Draws backgrounds, tints, portraits and text. Everything is positioned in virtual pixels
 * (800x600, 4:3); the viewport scales that to the window.
 */
@Author(name = "TBD", date = "2026-12-01")
public class SceneRenderer {
    public static final float WIDTH = ScreenSpec.WIDTH;
    public static final float HEIGHT = ScreenSpec.HEIGHT;

    private final SpriteBatch batch = new SpriteBatch();
    private final GameAssets assets;
    private float alpha =
            1.0f; // whole-scene fade, used by TintLayer through SceneRenderer.this.alpha

    public SceneRenderer(GameAssets assets) {
        this.assets = assets;
    }

    /** One background with three colour overlays: warm morning, bright noon, dark blue night. */
    public class TintLayer {
        private float alpha; // shadows SceneRenderer.alpha on purpose (design doc 5.8)
        private final Color color;

        public TintLayer(Phase phase) {
            switch (phase) {
                case MORNING -> {
                    color = new Color(1.0f, 0.78f, 0.45f, 1f);
                    alpha = 0.22f;
                }
                case NOON -> {
                    color = new Color(1.0f, 1.0f, 0.9f, 1f);
                    alpha = 0.06f;
                }
                default -> {
                    color = new Color(0.05f, 0.10f, 0.35f, 1f);
                    alpha = 0.55f;
                }
            }
        }

        public float getLayerAlpha() {
            return alpha;
        }

        public float getRendererAlpha() {
            return SceneRenderer.this.alpha;
        }

        public void draw() {
            batch.setColor(color.r, color.g, color.b, alpha * SceneRenderer.this.alpha);
            batch.draw(assets.whitePixel(), 0, 0, WIDTH, HEIGHT);
            batch.setColor(Color.WHITE);
        }
    }

    public void begin(Matrix4 projection) {
        batch.setProjectionMatrix(projection);
        batch.begin();
    }

    public void end() {
        batch.end();
    }

    public void drawFullscreen(String artPath) {
        batch.setColor(1, 1, 1, alpha);
        batch.draw(assets.texture(artPath), 0, 0, WIDTH, HEIGHT);
        batch.setColor(Color.WHITE);
    }

    /**
     * A place background with the tint for the current phase, plus a grey-blue rain veil when it is
     * stormy.
     */
    public void drawPlace(String artPath, Phase phase, boolean rainy) {
        drawFullscreen(artPath);
        new TintLayer(phase).draw();
        if (rainy) {
            batch.setColor(0.35f, 0.4f, 0.5f, 0.28f * alpha);
            batch.draw(assets.whitePixel(), 0, 0, WIDTH, HEIGHT);
            batch.setColor(Color.WHITE);
        }
    }

    public void drawImage(String artPath, float x, float y, float w, float h) {
        Texture t = assets.texture(artPath);
        batch.setColor(1, 1, 1, alpha);
        batch.draw(t, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    public void drawBox(float x, float y, float w, float h, float r, float g, float b, float a) {
        batch.setColor(r, g, b, a * alpha);
        batch.draw(assets.whitePixel(), x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    public void drawText(String text, float x, float y) {
        assets.font().setColor(Color.WHITE);
        assets.font().draw(batch, text, x, y);
    }

    public void drawText(String text, float x, float y, Color color) {
        assets.font().setColor(color);
        assets.font().draw(batch, text, x, y);
    }

    public void setAlpha(float alpha) {
        this.alpha = Math.max(0f, Math.min(1f, alpha));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public GameAssets getAssets() {
        return assets;
    }

    public void dispose() {
        batch.dispose();
    }

    public static final Color TEXT_DARK = new Color(0.30f, 0.17f, 0.10f, 1f);
    public static final Color TEXT_BAD = new Color(0.75f, 0.15f, 0.10f, 1f);
    public static final Color TEXT_DISABLED = new Color(0.50f, 0.42f, 0.35f, 1f);

    /**
     * A message window (9-patch from the UI pack, or a plain tan box if the picture is missing).
     */
    public void drawWindow(Rect r) {
        drawFrame(ArtCatalog.UI_WINDOW, 8, r, 1f, 0.91f, 0.80f, 0.62f);
    }

    /** An item frame. */
    public void drawSlot(Rect r) {
        drawFrame(ArtCatalog.UI_SLOT, 6, r, 1f, 0.88f, 0.75f, 0.55f);
    }

    /** A clickable button. Hovered buttons get the darker frame; disabled ones are faded. */
    public void drawButton(Rect r, String label, boolean hovered, boolean enabled) {
        if (hovered && enabled) {
            drawFrame(ArtCatalog.UI_BUTTON_HOVER, 6, r, 1f, 0.78f, 0.62f, 0.42f);
        } else {
            drawFrame(ArtCatalog.UI_BUTTON, 6, r, enabled ? 1f : 0.6f, 0.85f, 0.72f, 0.52f);
        }
        drawTextCentered(label, r, enabled ? TEXT_DARK : TEXT_DISABLED);
    }

    private void drawFrame(
            String path, int inset, Rect r, float opacity, float fr, float fg, float fb) {
        NinePatch patch = assets.ninePatch(path, inset);
        if (patch == null) {
            drawBox(r.x(), r.y(), r.w(), r.h(), fr, fg, fb, opacity);
            return;
        }
        batch.setColor(1, 1, 1, opacity * alpha);
        patch.draw(batch, r.x(), r.y(), r.w(), r.h());
        batch.setColor(Color.WHITE);
    }

    /**
     * Draws a picture. If the file does not exist yet, a coloured placeholder is drawn with the
     * label written on it, so missing art is easy to spot and name.
     */
    public void drawSprite(String artPath, String label, Rect r) {
        drawImage(artPath, r.x(), r.y(), r.w(), r.h());
        if (assets.isPlaceholder(artPath)) {
            assets.font().setColor(Color.WHITE);
            assets.font()
                    .draw(
                            batch,
                            label,
                            r.x() + 2,
                            r.y() + r.h() / 2 + 8,
                            r.w() - 4,
                            Align.center,
                            true);
        }
    }

    /** Text centred horizontally and vertically in a rectangle. */
    public void drawTextCentered(String text, Rect r, Color color) {
        assets.font().setColor(color);
        assets.font().draw(batch, text, r.x(), r.y() + r.h() / 2 + 8, r.w(), Align.center, false);
    }

    /** Text that wraps at the given width. y is the top of the first line. */
    public void drawWrapped(String text, float x, float y, float width, Color color) {
        assets.font().setColor(color);
        assets.font().draw(batch, text, x, y, width, Align.left, true);
    }
}
