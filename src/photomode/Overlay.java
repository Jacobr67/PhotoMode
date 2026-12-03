package photomode;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** The mod's own 2D layer, drawn in onFrameEnd after the photo was read. Never part of a saved photo. */
final class Overlay {
    private Overlay() {}

    private static SpriteBatch batch;
    private static Texture white;
    private static BitmapFont font;
    private static final GlyphLayout layout = new GlyphLayout();

    static boolean grid, help = true;
    static float flash, msgTime;
    static String msg;

    /** font first (the mod's own bitmap font): without it nothing is drawn, and the batch is never half made */
    private static boolean ensure() {
        if (batch == null) {
            font = ModFont.get(PhotoModeMod.ID);
            if (font == null) return false;
            Pixmap p = new Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap$Format.RGBA8888);
            p.setColor(Color.WHITE); p.fill();
            white = new Texture(p); p.dispose();
            batch = new SpriteBatch(200);
        }
        return true;
    }

    static void message(String m) { msg = m; msgTime = 3.5f; }

    static void dispose() {
        try { if (batch != null) batch.dispose(); if (white != null) white.dispose(); } catch (Throwable ignored) {}
        batch = null; white = null;
    }

    static void draw(float dt, boolean active, float timerLeft) {
        if (!active && flash <= 0f && msgTime <= 0f) return;
        if (!ensure()) { msgTime = 0f; flash = 0f; return; }
        int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        float s = Math.max(0.8f, h / 1080f) * 1.25f, fs = s * 0.5f;   // fs: the HUD font is drawn at 30 px
        font.getData().setScale(fs);
        batch.begin();
        batch.enableBlending();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if (active && grid) {
            batch.setColor(1, 1, 1, 0.35f);
            float t = Math.max(1f, h / 1080f);
            for (int i = 1; i <= 2; i++) {
                batch.draw(white, w * i / 3f - t / 2, 0, t, h);
                batch.draw(white, 0, h * i / 3f - t / 2, w, t);
            }
            batch.setColor(1, 1, 1, 0.6f);
            batch.draw(white, w / 2f - 8 * t, h / 2f - t / 2, 16 * t, t);
            batch.draw(white, w / 2f - t / 2, h / 2f - 8 * t, t, 16 * t);
        }
        if (active && help) {
            String[] lines = {
                    "PHOTO MODE",
                    "Mouse  look      " + Config.name(Config.kForward) + Config.name(Config.kLeft) + Config.name(Config.kBack) + Config.name(Config.kRight) + "  move",
                    Config.name(Config.kUp) + " / " + Config.name(Config.kDown) + "  up / down",
                    Config.name(Config.kFast) + "  faster     " + Config.name(Config.kSlow) + "  slower",
                    Config.name(Config.kZoomIn) + " / " + Config.name(Config.kZoomOut) + "  zoom      " + Config.name(Config.kTiltLeft) + " / " + Config.name(Config.kTiltRight) + "  tilt",
                    Config.name(Config.kReset) + "  reset zoom and tilt",
                    Config.name(Config.kPhoto) + "  take photo     " + Config.name(Config.kTimer) + "  " + (int) Config.timerSeconds + " s timer",
                    Config.name(Config.kGrid) + "  grid     " + Config.name(Config.kPlayer) + "  show / hide yourself",
                    Config.name(Config.kHelp) + "  hide this help     " + Config.name(Config.kToggle) + "  leave photo mode",
            };
            float lh = font.getLineHeight() * 1.05f, pad = 14 * s, bw = 0;
            for (String l : lines) { layout.setText(font, l); bw = Math.max(bw, layout.width); }
            float bh = lines.length * lh + pad * 1.5f, x = 24 * s, y = h - 24 * s;
            batch.setColor(0.05f, 0.06f, 0.08f, 0.62f);
            batch.draw(white, x, y - bh, bw + pad * 2, bh);
            batch.setColor(1f, 0.78f, 0.3f, 0.95f);
            batch.draw(white, x, y - 3 * s, bw + pad * 2, 3 * s);
            float ty = y - pad;
            for (int i = 0; i < lines.length; i++) {
                if (i == 0) font.setColor(1f, 0.85f, 0.45f, 1f); else font.setColor(0.92f, 0.94f, 0.96f, 1f);
                font.draw(batch, lines[i], x + pad, ty);
                ty -= lh;
            }
        }
        if (active) {
            String st = "FOV " + Math.round(FreeCam.fov) + "\u00B0   tilt " + Math.round(FreeCam.roll) + "\u00B0" + (help ? "" : "   " + Config.name(Config.kHelp) + " = help");
            layout.setText(font, st);
            font.setColor(1f, 1f, 1f, 0.7f);
            font.draw(batch, st, w - layout.width - 24 * s, 24 * s + layout.height);
        }
        if (timerLeft > 0f) {
            String t = String.valueOf((int) Math.ceil(timerLeft));
            font.getData().setScale(fs * 4f);
            layout.setText(font, t);
            font.setColor(1f, 1f, 1f, 0.85f);
            font.draw(batch, t, (w - layout.width) / 2f, h * 0.72f);
            font.getData().setScale(fs);
        }
        if (msgTime > 0f && msg != null) {
            msgTime -= dt;
            layout.setText(font, msg);
            float a = Math.min(1f, msgTime * 2f), x = (w - layout.width) / 2f, y = 60 * s;
            batch.setColor(0.05f, 0.06f, 0.08f, 0.6f * a);
            batch.draw(white, x - 14 * s, y - layout.height - 10 * s, layout.width + 28 * s, layout.height + 20 * s);
            font.setColor(1f, 1f, 1f, a);
            font.draw(batch, msg, x, y);
        }
        if (flash > 0f) {
            batch.setColor(1f, 1f, 1f, Math.min(0.7f, flash * 3.5f));
            batch.draw(white, 0, 0, w, h);
            flash -= dt;
        }
        batch.setColor(Color.WHITE);
        batch.end();
    }
}
