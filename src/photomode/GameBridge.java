package photomode;

import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.Vector3;

/**
 * ALL use of the game's own (obfuscated) classes in one place. Names are for game build be41d0ea... and are
 * re-checked offline by tools/CheckRefs.java at build time.
 *
 *   net.osaris.alchemist.u.Z      local player (c.x): .ak position, .al velocity, .e pending click action, .aZ removed, .bY chat
 *   net.osaris.alchemist.u.fT     the running world (null in menus)
 *   net.osaris.alchemist.u.F      floating-origin offset: render position = world position + F
 *   net.osaris.alchemist.l.e      the main PerspectiveCamera (positioned in l.b(float), hooked by loader 0.8.0 "camera")
 *   net.osaris.alchemist.l.f      IntIntMap of held keys the player controller reads (movement, sprint, crouch)
 *   net.osaris.alchemist.l.G      HUD visible (u.l(float) skips the 2D HUD and the held tool when false)
 *   net.osaris.alchemist.l.o / p  view yaw / pitch of the player (degrees)
 *   net.osaris.alchemist.l.y      on-foot view mode (0 first person, 1 third person; F5 toggles it)
 *   net.osaris.alchemist.l.aE     chat line open (typing)
 *   net.osaris.alchemist.aj.A / a game sound on / volume
 *   net.osaris.alchemist.a (a_K here)  .R the game (getScreen()), .v the in-world screen
 *   net.osaris.alchemist.i.l.m  the open in-game window (inventory, build menu ...), null when none
 */
final class GameBridge {
    private GameBridge() {}

    static net.osaris.alchemist.c.x player() {
        net.osaris.alchemist.c.x p = net.osaris.alchemist.u.Z;
        return p == null || p.aZ ? null : p;
    }

    static boolean inWorld() {
        return net.osaris.alchemist.u.fT != null && player() != null && net.osaris.alchemist.l.e != null;
    }

    static PerspectiveCamera camera() { return net.osaris.alchemist.l.e; }

    /** render-space offset: render = world + origin() */
    static Vector3 origin() { Vector3 f = net.osaris.alchemist.u.F; return f == null ? Vector3.Zero : f; }

    static boolean hud() { return net.osaris.alchemist.l.G; }
    static void setHud(boolean on) { net.osaris.alchemist.l.G = on; }

    static float yaw() { return net.osaris.alchemist.l.o; }
    static float pitch() { return net.osaris.alchemist.l.p; }
    static void setView(float yaw, float pitch) { net.osaris.alchemist.l.o = yaw; net.osaris.alchemist.l.p = pitch; }

    static int viewMode() { return net.osaris.alchemist.l.y; }
    static void setViewMode(int m) { net.osaris.alchemist.l.y = m; }

    static boolean typing() { return net.osaris.alchemist.l.aE; }

    /** the plain in-world view: the world screen is showing, no game window is open and the chat line is closed */
    static boolean gameView() {
        try {
            if (typing()) return false;
            net.osaris.alchemist.a_K g = net.osaris.alchemist.a_K.R;
            return g != null && g.getScreen() == net.osaris.alchemist.a_K.v && net.osaris.alchemist.i.l.m == null;
        } catch (Throwable t) { return false; }
    }

    /** the player stands still: no held movement keys reach the controller, no pending click action */
    static void freezePlayer() {
        try { net.osaris.alchemist.l.f.clear(); } catch (Throwable ignored) {}
        net.osaris.alchemist.c.x p = player();
        if (p != null) p.e = 0;
    }

    static float[] playerPos() {
        net.osaris.alchemist.c.x p = player();
        return p == null ? null : new float[]{p.ak.x, p.ak.y, p.ak.z};
    }

    /** ground (terrain, blocks) height under a world point, NaN when unknown */
    static float groundBelow(float x, float yFrom, float z) {
        try {
            net.osaris.alchemist.world.ae w = net.osaris.alchemist.u.fT;
            return w == null ? Float.NaN : w.getHauteurAt(x, yFrom, z);
        } catch (Throwable t) { return Float.NaN; }
    }

    static void say(String msg) {
        try {
            net.osaris.alchemist.c.x p = net.osaris.alchemist.u.Z;
            if (p != null && p.bY != null) p.bY.message(msg); else net.osaris.alchemist.i.g.e(msg);
        } catch (Throwable ignored) {}
    }

    static boolean soundOn() { try { return net.osaris.alchemist.aj.A; } catch (Throwable t) { return true; } }
    static float soundVolume() { try { return net.osaris.alchemist.aj.a; } catch (Throwable t) { return 1f; } }
}
