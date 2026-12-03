package photomode;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

/**
 * The free photo camera. State is kept in WORLD coordinates; onCamera() writes it into the game's camera in render
 * space (world + floating origin). Input is read in onFrame (start of the frame), applied in onCamera (after the
 * game positioned its camera, before camera.update(true)).
 */
final class FreeCam {
    private FreeCam() {}

    static final Vector3 pos = new Vector3();
    private static final Vector3 vel = new Vector3();
    static float yaw, pitch, roll, fov = 67f;
    private static float baseFov = 67f, targetFov = 67f, targetRoll;
    private static boolean fovSaved;
    private static float savedFov;

    private static final Vector3 dir = new Vector3(), right = new Vector3(), up = new Vector3(), want = new Vector3(), tmp = new Vector3();

    /** start from where the game's camera is now */
    static void start(PerspectiveCamera cam) {
        Vector3 o = GameBridge.origin();
        pos.set(cam.position).sub(o);
        vel.setZero();
        Vector3 d = cam.direction;
        yaw = MathUtils.atan2(d.x, d.z) * MathUtils.radiansToDegrees;
        pitch = (float) Math.toDegrees(Math.asin(MathUtils.clamp(d.y, -1f, 1f)));
        roll = targetRoll = 0f;
        savedFov = cam.fieldOfView; fovSaved = true;
        baseFov = fov = targetFov = cam.fieldOfView;
    }

    static void resetLens() { targetFov = baseFov; targetRoll = 0f; }

    /** per frame input (only while the game has the mouse: no menu, no chat) */
    static void input(float dt) {
        float sens = Config.mouseSensitivity * (fov / Math.max(1f, baseFov));     // slower look when zoomed in
        float dx = Gdx.input.getDeltaX(), dy = Gdx.input.getDeltaY();
        yaw -= dx * sens;
        pitch += (Config.invertMouse ? dy : -dy) * sens;
        pitch = MathUtils.clamp(pitch, -89f, 89f);
        if (yaw > 360f) yaw -= 360f; else if (yaw < -360f) yaw += 360f;

        float speed = Config.moveSpeed;
        if (Gdx.input.isKeyPressed(Config.kFast)) speed *= 4f;
        if (Gdx.input.isKeyPressed(Config.kSlow)) speed *= 0.25f;
        direction(dir);
        right.set(dir).crs(Vector3.Y);
        if (right.len2() < 1e-6f) right.set(1, 0, 0); else right.nor();
        want.setZero();
        if (Gdx.input.isKeyPressed(Config.kForward)) want.add(dir);
        if (Gdx.input.isKeyPressed(Config.kBack)) want.sub(dir);
        if (Gdx.input.isKeyPressed(Config.kRight)) want.add(right);
        if (Gdx.input.isKeyPressed(Config.kLeft)) want.sub(right);
        if (Gdx.input.isKeyPressed(Config.kUp)) want.add(0, 1, 0);
        if (Gdx.input.isKeyPressed(Config.kDown)) want.sub(0, 1, 0);
        if (want.len2() > 0f) want.nor().scl(speed);

        float zoomRate = 1f + dt * 1.5f;
        if (Gdx.input.isKeyPressed(Config.kZoomIn)) targetFov /= zoomRate;
        if (Gdx.input.isKeyPressed(Config.kZoomOut)) targetFov *= zoomRate;
        targetFov = MathUtils.clamp(targetFov, 8f, 110f);
        if (Gdx.input.isKeyPressed(Config.kTiltLeft)) targetRoll -= 30f * dt;
        if (Gdx.input.isKeyPressed(Config.kTiltRight)) targetRoll += 30f * dt;
        targetRoll = MathUtils.clamp(targetRoll, -45f, 45f);
    }

    /** smooth motion; called every frame while photo mode is on (also while a menu is open: then want = 0) */
    static void step(float dt, boolean hasInput) {
        if (!hasInput) want.setZero();
        float k = Math.min(1f, dt * Config.smoothing);
        vel.lerp(want, k);
        pos.mulAdd(vel, dt);
        fov += (targetFov - fov) * k;
        roll += (targetRoll - roll) * k;
        // keep near the player (terrain far away is not loaded) and above the ground
        float[] p = GameBridge.playerPos();
        if (p != null) {
            tmp.set(pos).sub(p[0], p[1], p[2]);
            if (tmp.len() > Config.maxDistance) { tmp.nor().scl(Config.maxDistance); pos.set(p[0], p[1], p[2]).add(tmp); vel.setZero(); }
        }
        float g = GameBridge.groundBelow(pos.x, pos.y + 0.5f, pos.z);
        if (!Float.isNaN(g) && pos.y < g + 0.25f && pos.y > g - 3f) pos.y = g + 0.25f;
    }

    static Vector3 direction(Vector3 out) {
        float cp = MathUtils.cosDeg(pitch);
        return out.set(cp * MathUtils.sinDeg(yaw), MathUtils.sinDeg(pitch), cp * MathUtils.cosDeg(yaw)).nor();
    }

    /** write into the game's camera (render space); camera.update(true) follows in the game code */
    static void apply(PerspectiveCamera cam) {
        direction(dir);
        cam.position.set(pos).add(GameBridge.origin());
        cam.direction.set(dir);
        up.set(Vector3.Y);
        if (Math.abs(roll) > 0.01f) up.rotate(dir, roll);
        cam.up.set(up);
        cam.fieldOfView = fov;
    }

    /** give the game its field of view back (it does not set it every frame) */
    static void restore(PerspectiveCamera cam) {
        if (fovSaved && cam != null) { cam.fieldOfView = savedFov; cam.up.set(Vector3.Y); }
        fovSaved = false;
    }
}
