package photomode;

import com.badlogic.gdx.Input;
import edenmod.api.ModApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/** photomode.properties in the mod folder. Keys are libGDX key names (Input.Keys fields: F9, K, SPACE, CONTROL_LEFT ...). */
final class Config {
    private Config() {}

    static int kToggle, kPhoto, kGrid, kHelp, kPlayer, kReset, kForward, kBack, kLeft, kRight, kUp, kDown, kFast, kSlow,
            kZoomIn, kZoomOut, kTiltLeft, kTiltRight, kTimer;
    static float moveSpeed, mouseSensitivity, smoothing, maxDistance, timerSeconds;
    static boolean showPlayer, shutterSound, invertMouse;
    static String folder;

    static File file() { File d = ModApi.modFolder(PhotoModeMod.ID); return new File(d == null ? new File(".") : d, "photomode.properties"); }

    static void load() {
        Properties p = new Properties();
        File f = file();
        if (f.isFile()) {
            try (InputStream in = new FileInputStream(f)) { p.load(in); }
            catch (Exception e) { ModApi.warn(PhotoModeMod.ID, "could not read " + f + ": " + e); }
        }
        kToggle = key(p, "keyToggle", "F9");
        kPhoto = key(p, "keyPhoto", "K");
        kTimer = key(p, "keyTimer", "L");
        kGrid = key(p, "keyGrid", "B");
        kHelp = key(p, "keyHelp", "H");
        kPlayer = key(p, "keyShowPlayer", "P");
        kReset = key(p, "keyReset", "R");
        kForward = key(p, "keyForward", "W");
        kBack = key(p, "keyBack", "S");
        kLeft = key(p, "keyLeft", "A");
        kRight = key(p, "keyRight", "D");
        kUp = key(p, "keyUp", "SPACE");
        kDown = key(p, "keyDown", "CONTROL_LEFT");
        kFast = key(p, "keyFast", "SHIFT_LEFT");
        kSlow = key(p, "keySlow", "ALT_LEFT");
        kZoomIn = key(p, "keyZoomIn", "UP");
        kZoomOut = key(p, "keyZoomOut", "DOWN");
        kTiltLeft = key(p, "keyTiltLeft", "LEFT");
        kTiltRight = key(p, "keyTiltRight", "RIGHT");
        moveSpeed = num(p, "moveSpeed", 6f, 0.5f, 60f);
        mouseSensitivity = num(p, "mouseSensitivity", 0.15f, 0.01f, 2f);
        smoothing = num(p, "smoothing", 8f, 1f, 30f);
        maxDistance = num(p, "maxDistance", 250f, 10f, 2000f);
        timerSeconds = num(p, "timerSeconds", 3f, 1f, 30f);
        showPlayer = bool(p, "showPlayer", true);
        shutterSound = bool(p, "shutterSound", true);
        invertMouse = bool(p, "invertMouse", false);
        folder = p.getProperty("folder", "").trim();
    }

    static int key(Properties p, String k, String def) {
        String v = p.getProperty(k, def).trim();
        Integer c = code(v);
        if (c == null) { ModApi.warn(PhotoModeMod.ID, k + "=" + v + " is not a key name, using " + def); c = code(def); }
        return c == null ? -1 : c;
    }

    static Integer code(String name) {
        if (name == null || name.isEmpty()) return null;
        try { return com.badlogic.gdx.Input$Keys.class.getField(name.toUpperCase().replace(' ', '_').replace('-', '_')).getInt(null); }
        catch (Exception e) {
            int c = com.badlogic.gdx.Input$Keys.valueOf(name);          // libGDX display names ("Space", "L-Ctrl" ...)
            return c < 0 ? null : c;
        }
    }

    static String name(int code) { String s = com.badlogic.gdx.Input$Keys.toString(code); return s == null ? "?" : s; }

    static float num(Properties p, String k, float def, float lo, float hi) {
        try { float v = Float.parseFloat(p.getProperty(k, "" + def).trim()); return Math.max(lo, Math.min(hi, v)); }
        catch (Exception e) { return def; }
    }

    static boolean bool(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        return v == null ? def : v.trim().equalsIgnoreCase("true") || v.trim().equals("1") || v.trim().equalsIgnoreCase("yes");
    }
}
