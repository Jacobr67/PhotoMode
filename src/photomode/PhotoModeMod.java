package photomode;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import edenmod.api.EdenMod;
import edenmod.api.ModApi;

/**
 * Photo Mode: F9 hides the HUD, freezes your character and gives you a free camera; K saves a clean PNG photo.
 * Needs Eden Mod Loader 0.8.0+ (loader API 3: onFrameEnd + onCamera).
 */
public final class PhotoModeMod implements EdenMod {
    public static final String ID = "photo-mode";
    static final String MIN_LOADER = "0.8.0";

    private static boolean active;
    private static boolean savedHud = true;
    private static int savedViewMode;
    private static float savedYaw, savedPitch;
    private static boolean wantPhoto, startPending;
    private static float timer;
    private static boolean warnedHooks, warnedFrameEnd;
    private static final java.util.Set<String> loggedRefusals = new java.util.HashSet<>();
    private static long lastOffHint;

    public PhotoModeMod() { ModApi.log(ID, "Photo Mode loaded (loader " + ModApi.loaderVersion() + ")"); }

    @Override
    public void onDescriptorsLoaded() {
        Config.load();
        if (versionNumber(ModApi.loaderVersion()) < versionNumber(MIN_LOADER))
            ModApi.warn(ID, "needs Eden Mod Loader " + MIN_LOADER + " or newer (this is " + ModApi.loaderVersion() + ")");
    }

    // ------------------------------------------------------------------ frame start: keys, camera motion, HUD, freeze
    @Override
    public void onFrame() {
        try { frame(); } catch (Throwable t) { ModApi.error(ID, "frame", t); leave(false); }
    }

    /**
     * The player is looking at the world (no chat line, no game window). 1.0.0 also demanded a captured mouse
     * cursor, which the game releases now and then (Esc, alt-tab), and then F9 silently did nothing.
     */
    private static boolean gameHasInput() {
        if (Gdx.input == null || GameBridge.typing()) return false;
        return Gdx.input.isCursorCatched() || GameBridge.gameView();
    }

    /** a reason F9 did nothing: always told in chat, logged once per reason */
    private static void refuse(String reason, String chat) {
        if (loggedRefusals.add(reason)) ModApi.log(ID, "F9 refused: " + reason);
        if (chat != null) GameBridge.say(chat);
    }

    private void frame() {
        boolean world = GameBridge.inWorld();
        boolean on = ModApi.isOn(ID);
        if (active && (!world || !on)) { leave(world); return; }
        if (!world) return;
        if (!on) {
            // switched off in the F8 menu: F9 says so instead of doing nothing (switching it on works at once, no restart)
            if (Gdx.input != null && !GameBridge.typing() && Gdx.input.isKeyJustPressed(Config.kToggle)) {
                long now = System.currentTimeMillis();
                if (now - lastOffHint > 1500) { lastOffHint = now; refuse("switched off in the F8 menu", "Photo Mode is switched off. Press F8 and switch it on, then press " + Config.name(Config.kToggle) + " again."); }
            }
            return;
        }
        boolean input = gameHasInput();
        if (Gdx.input != null && Gdx.input.isKeyJustPressed(Config.kToggle)) {
            if (active) { leave(true); return; }
            if (input) { enter(); return; }
            if (!GameBridge.typing()) refuse("a game window is open", "Close the open window first, then press " + Config.name(Config.kToggle) + " for Photo Mode.");
            return;
        }
        if (!active) return;
        float dt = Math.min(0.1f, Gdx.graphics.getDeltaTime());
        if (input) {
            FreeCam.input(dt);
            if (Gdx.input.isKeyJustPressed(Config.kPhoto)) wantPhoto = true;
            if (Gdx.input.isKeyJustPressed(Config.kTimer) && timer <= 0f) { timer = Config.timerSeconds; Shutter.beep(); }
            if (Gdx.input.isKeyJustPressed(Config.kGrid)) Overlay.grid = !Overlay.grid;
            if (Gdx.input.isKeyJustPressed(Config.kHelp)) Overlay.help = !Overlay.help;
            if (Gdx.input.isKeyJustPressed(Config.kReset)) FreeCam.resetLens();
            if (Gdx.input.isKeyJustPressed(Config.kPlayer)) {
                boolean show = GameBridge.viewMode() == 0;
                GameBridge.setViewMode(show ? 1 : 0);
                Overlay.message(show ? "Your character is visible" : "Your character is hidden");
            }
        }
        if (timer > 0f) {
            int before = (int) Math.ceil(timer);
            timer -= dt;
            if (timer <= 0f) { timer = 0f; wantPhoto = true; }
            else if ((int) Math.ceil(timer) != before) Shutter.beep();
        }
        FreeCam.step(dt, input);
        // HUD off while the player is in the photo view; menus (Esc, inventory, chat) still work normally
        GameBridge.setHud(!input && !wantPhoto && timer <= 0f ? savedHud : false);
        GameBridge.freezePlayer();
        GameBridge.setView(savedYaw, savedPitch);                 // the mouse moves the photo camera, not your character
    }

    private static void enter() {
        if (!ModApi.hookReady("camera")) {
            refuse("camera hook missing", "Photo Mode needs Eden Mod Loader " + MIN_LOADER + " or newer on a supported game version (the camera hook is missing, see the loader log).");
            if (!warnedHooks) { warnedHooks = true; ModApi.warn(ID, "hooks: camera=" + ModApi.hookReady("camera") + " frameEnd=" + ModApi.hookReady("frameEnd")); }
            return;
        }
        if (!ModApi.hookReady("frameEnd") && !warnedFrameEnd) {
            warnedFrameEnd = true;
            ModApi.warn(ID, "frameEnd hook missing: the free camera works, photos and the help panel do not");
            GameBridge.say("Photo Mode: the frame-end hook is missing, so photos cannot be saved on this setup (see the loader log).");
        }
        PerspectiveCamera cam = GameBridge.camera();
        if (cam == null) { refuse("no game camera yet", "Photo Mode: the game camera is not ready yet, try again in a moment."); return; }
        savedHud = GameBridge.hud();
        savedViewMode = GameBridge.viewMode();
        savedYaw = GameBridge.yaw();
        savedPitch = GameBridge.pitch();
        startPending = true;                                      // start from the game's camera in the next onCamera
        FreeCam.start(cam);
        if (Config.showPlayer) GameBridge.setViewMode(1);
        Overlay.flash = 0f;
        Overlay.message("Photo Mode  -  " + Config.name(Config.kPhoto) + " takes a photo, " + Config.name(Config.kToggle) + " leaves");
        GameBridge.say("Photo Mode on: mouse + " + Config.name(Config.kForward) + Config.name(Config.kLeft) + Config.name(Config.kBack) + Config.name(Config.kRight)
                + " fly the camera, " + Config.name(Config.kPhoto) + " saves a photo, " + Config.name(Config.kToggle) + " leaves.");
        try { if (!Gdx.input.isCursorCatched()) Gdx.input.setCursorCatched(true); } catch (Throwable ignored) {}
        active = true;
        System.setProperty("edenmods.photomode.active", "1");   // other mods (Movement Gear) stay out of the way
        timer = 0f; wantPhoto = false;
        ModApi.log(ID, "photo mode on");
    }

    private static void leave(boolean world) {
        if (!active) return;
        active = false;
        System.setProperty("edenmods.photomode.active", "0");
        timer = 0f; wantPhoto = false;
        try {
            if (world) {
                GameBridge.setHud(savedHud);
                GameBridge.setViewMode(savedViewMode);
                GameBridge.setView(savedYaw, savedPitch);
            }
            FreeCam.restore(GameBridge.camera());
        } catch (Throwable ignored) {}
        ModApi.log(ID, "photo mode off");
    }

    // ------------------------------------------------------------------ camera (loader API 3)
    @Override
    public void onCamera(Object camera) {
        // never let an error escape: the loader would switch this callback off for the whole session
        try {
            if (!active || !(camera instanceof PerspectiveCamera)) return;
            PerspectiveCamera cam = (PerspectiveCamera) camera;
            if (startPending) { startPending = false; FreeCam.start(cam); ModApi.log(ID, "free camera took over the game camera"); }
            FreeCam.apply(cam);
        } catch (Throwable t) { ModApi.error(ID, "camera", t); leave(true); }
    }

    // ------------------------------------------------------------------ frame end (loader API 3): photo, then overlay
    @Override
    public void onFrameEnd() {
        // never let an error escape (1.0.0: a font error here switched photos and the overlay off until a restart)
        try { frameEnd(); } catch (Throwable t) { ModApi.error(ID, "frame end", t); }
    }

    private static void frameEnd() {
        float dt = Math.min(0.1f, Gdx.graphics.getDeltaTime());
        if (active && wantPhoto) {
            wantPhoto = false;
            String name = null;
            try { name = Capture.take(); } catch (Throwable t) { ModApi.error(ID, "photo", t); }
            if (name != null) {
                Shutter.shutter();
                Overlay.flash = 0.2f;
                Overlay.message("Saved " + name + "  in  " + Capture.folder().getAbsolutePath());
            } else Overlay.message("Could not take the photo (see the loader log)");
        }
        Overlay.draw(dt, active, timer);
    }

    // ------------------------------------------------------------------ chat
    @Override
    public boolean onChatCommand(String cmd) {
        String c = cmd.trim().toLowerCase();
        if (!c.equals("photo") && !c.startsWith("photo ")) return false;
        String arg = c.length() > 5 ? c.substring(6).trim() : "";
        if (arg.equals("reload")) { Config.load(); GameBridge.say("Photo Mode settings reloaded."); return true; }
        if (arg.equals("folder")) { GameBridge.say("Photos are saved in " + Capture.folder().getAbsolutePath()); return true; }
        if (arg.equals("status")) {
            GameBridge.say("Photo Mode: loader " + ModApi.loaderVersion() + ", camera hook " + ModApi.hookReady("camera")
                    + ", frameEnd hook " + ModApi.hookReady("frameEnd") + ", on " + ModApi.isOn(ID) + ", active " + active + ", photos in " + Capture.folder().getAbsolutePath());
            return true;
        }
        GameBridge.say("Photo Mode: press " + Config.name(Config.kToggle) + " to start or stop. /photo folder, /photo status, /photo reload");
        return true;
    }

    static int versionNumber(String v) {
        int r = 0;
        String[] p = (v == null ? "0" : v).split("[^0-9]+");
        for (int i = 0; i < 3; i++) r = r * 1000 + (i < p.length && !p[i].isEmpty() ? Integer.parseInt(p[i]) : 0);
        return r;
    }
}
