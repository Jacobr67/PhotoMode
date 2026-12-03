package photomode;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import edenmod.api.ModApi;

import java.io.File;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean photos: the finished frame is read in onFrameEnd BEFORE this mod draws its own overlay, so photos never contain
 * the HUD, the help panel, the grid or the flash. The PNG is written on a background thread so the game does not stall.
 */
final class Capture {
    private Capture() {}

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "photo-mode-writer"); t.setDaemon(true); return t; });
    static volatile String lastSaved, lastError;

    static File folder() {
        if (Config.folder != null && !Config.folder.isEmpty()) return new File(Config.folder);
        File mod = ModApi.modFolder(PhotoModeMod.ID);                        // C:\EdenMods\mods\photo-mode
        File home = mod == null ? null : mod.getParentFile() == null ? null : mod.getParentFile().getParentFile();
        return new File(home == null ? new File(".") : home, "photos");     // C:\EdenMods\photos
    }

    /** read the back buffer now (game thread) and save it as PNG in the background. Returns the file name. */
    static String take() {
        int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
        if (w <= 0 || h <= 0) return null;
        Gdx.gl.glPixelStorei(com.badlogic.gdx.graphics.GL20.GL_PACK_ALIGNMENT, 1);
        final Pixmap px = Pixmap.createFromFrameBuffer(0, 0, w, h);
        File dir = folder();
        String stamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        File f = new File(dir, "photo-" + stamp + ".png");
        for (int i = 2; f.exists(); i++) f = new File(dir, "photo-" + stamp + "-" + i + ".png");
        final File out = f;
        IO.submit(() -> {
            try {
                dir.mkdirs();
                ByteBuffer b = px.getPixels();                                      // the frame's alpha is not meaningful: make it opaque
                for (int i = 3; i < b.limit(); i += 4) b.put(i, (byte) 0xFF);
                PixmapIO.writePNG(Gdx.files.absolute(out.getAbsolutePath()), px, -1, true);   // GL rows are bottom-up: flip
                lastSaved = out.getAbsolutePath();
                ModApi.log(PhotoModeMod.ID, "saved " + out.getAbsolutePath() + " (" + px.getWidth() + "x" + px.getHeight() + ")");
            } catch (Throwable t) {
                lastError = String.valueOf(t);
                ModApi.error(PhotoModeMod.ID, "could not save " + out, t);
            } finally {
                Gdx.app.postRunnable(px::dispose);                                // dispose on the game thread
            }
        });
        return out.getName();
    }
}
