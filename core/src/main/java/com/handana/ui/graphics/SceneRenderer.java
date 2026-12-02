package com.handana.ui.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.ui.assets.GameAssets;

/**
 * Draws backgrounds, tints, portraits and text. Everything is positioned in virtual pixels
 * (640x360); the viewport scales that to the window.
 */
@Author(name = "TBD", date = "2026-12-01")
public class SceneRenderer {
    public static final float WIDTH = 640f;
    public static final float HEIGHT = 360f;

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
}
