package photomode;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import edenmod.api.ModApi;

import java.io.File;

/** sounds/shutter.ogg and sounds/beep.ogg (synthesized for this mod by sound/gen_sounds.py), following the game's sound switch and volume */
final class Shutter {
    private Shutter() {}
    private static Sound shutter, beep;
    private static boolean loaded;

    private static Sound load(String name) {
        try {
            File d = ModApi.modFolder(PhotoModeMod.ID);
            File f = d == null ? null : new File(d, "sounds/" + name);
            if (f != null && f.isFile() && Gdx.audio != null) return Gdx.audio.newSound(Gdx.files.absolute(f.getAbsolutePath()));
        } catch (Throwable t) { ModApi.warn(PhotoModeMod.ID, "sound " + name + ": " + t); }
        return null;
    }

    private static void ensure() { if (!loaded) { loaded = true; shutter = load("shutter.ogg"); beep = load("beep.ogg"); } }

    static void shutter() { play(true); }
    static void beep() { play(false); }

    private static void play(boolean s) {
        if (!Config.shutterSound || !GameBridge.soundOn()) return;
        ensure();
        Sound snd = s ? shutter : beep;
        if (snd != null) try { snd.play(0.8f * GameBridge.soundVolume()); } catch (Throwable ignored) {}
    }
}
