package dev.claudevisuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Jump Circles и Trails: точки мира переводятся в координаты экрана. */
public final class WorldFx {
    private record Point(double x, double y, double z, long born) { }

    private static final List<Point> jumps = new ArrayList<>(), trail = new ArrayList<>();
    private static final Random random = new Random();
    private static boolean onGround;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var p = mc.player;
            if (p == null || mc.world == null) { jumps.clear(); trail.clear(); return; }
            long now = System.currentTimeMillis();
            if (Config.ON[24] && onGround && !p.isOnGround() && p.getVelocity().y > 0.2)
                jumps.add(new Point(p.getX(), p.lastY + 0.05, p.getZ(), now));
            onGround = p.isOnGround();
            if (Config.ON[25] && p.getVelocity().horizontalLength() > 0.08)
                for (int i = 0; i < 6; i++)
                    trail.add(new Point(p.getX() + random.nextGaussian() * 0.18, p.getY() + random.nextDouble() * 1.4,
                            p.getZ() + random.nextGaussian() * 0.18, now));
            jumps.removeIf(j -> now - j.born > 1900);
            trail.removeIf(t -> now - t.born > 1100);
        });
    }

    private static Vec3d camera;
    private static double sy, cy, sp, cp, fx, fy;
    private static int width, height;

    /** Экранные координаты или null, если точка за спиной. */
    private static int[] project(double x, double y, double z) {
        double dx = x - camera.x, dy = y - camera.y, dz = z - camera.z;
        double depth = -dx * sy * cp - dy * sp + dz * cy * cp;
        if (depth < 0.2) return null;
        double right = -dx * cy - dz * sy, up = -dx * sy * sp + dy * cp + dz * cy * sp;
        return new int[]{(int) (width / 2.0 + right / depth * fx), (int) (height / 2.0 - up / depth * fy)};
    }

    private static void dot(DrawContext c, int x, int y, int size, int color) {
        c.fill(x - size, y - size, x + size, y + size, color);
    }

    public static void draw(DrawContext c, MinecraftClient mc, float u) {
        if (jumps.isEmpty() && trail.isEmpty()) return;
        var cam = mc.gameRenderer.getCamera();
        camera = cam.getCameraPos();
        double yaw = Math.toRadians(cam.getYaw()), pitch = Math.toRadians(cam.getPitch());
        sy = Math.sin(yaw); cy = Math.cos(yaw); sp = Math.sin(pitch); cp = Math.cos(pitch);
        width = mc.getWindow().getFramebufferWidth();
        height = mc.getWindow().getFramebufferHeight();
        double fov = mc.options.getFov().getValue() * (mc.player.isSprinting() ? 1.15 : 1);
        fy = height / 2.0 / Math.tan(Math.toRadians(fov) / 2);
        fx = Config.ratio == 0 ? fy : width / 2.0 / (Math.tan(Math.toRadians(fov) / 2) * Config.RATIOS[Config.ratio]);
        long now = System.currentTimeMillis();
        for (Point j : jumps) worms(c, j, (now - j.born) / 1900f, u);
        if (!mc.options.getPerspective().isFirstPerson()) for (Point t : trail) {
            float life = 1 - (now - t.born) / 1100f;
            int[] s = project(t.x, t.y, t.z);
            if (s != null && life > 0) dot(c, s[0], s[1], Math.max(1, (int) (4 * u * life)),
                    ((int) (230 * life) << 24) | Config.accentRgb());
        }
    }

    /** 16 светящихся «личинок», расползающихся по земле. */
    private static void worms(DrawContext c, Point j, float t, float u) {
        if (t >= 1) return;
        float head = 1 - (1 - t) * (1 - t) * (1 - t);
        int alpha = (int) (255 * Math.min(1, (1 - t) * 2));
        for (int i = 0; i < 16; i++) {
            int rgb = java.awt.Color.HSBtoRGB(i / 16f, 0.45f, 1f) & 0xFFFFFF;
            int[] previous = null;
            for (int k = 0; k <= 6; k++) {
                double s = Math.max(0, head - 0.3 + 0.05 * k);
                double angle = Math.PI * 2 * i / 16 + Math.sin(s * 9 + i * 1.7) * 0.35, r = s * 2.1;
                int[] here = project(j.x + Math.cos(angle) * r, j.y, j.z + Math.sin(angle) * r);
                if (here != null && previous != null) for (int m = 1; m <= 4; m++) {
                    int x = previous[0] + (here[0] - previous[0]) * m / 4, y = previous[1] + (here[1] - previous[1]) * m / 4;
                    int size = Math.max(1, (int) (k * 0.6f * u));
                    dot(c, x, y, size * 3, (alpha / 10 << 24) | rgb);
                    dot(c, x, y, size, (alpha << 24) | rgb);
                }
                previous = here;
            }
        }
    }
}
