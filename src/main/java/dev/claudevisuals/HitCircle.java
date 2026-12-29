package dev.claudevisuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import java.util.ArrayList;
import java.util.List;

/** Расходящийся круг из частиц под ударенной сущностью. */
public final class HitCircle {
    private static final class Ring {
        double x, y, z, radius;
        int age;
    }
    private static final List<Ring> rings = new ArrayList<>();

    public static void add(Entity target) {
        Ring r = new Ring();
        r.x = target.getX();
        r.y = target.getY() + 0.05;
        r.z = target.getZ();
        r.radius = Math.max(0.5, target.getWidth());
        rings.add(r);
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null) { rings.clear(); return; }
            var dust = new DustParticleEffect(Config.THEMES[Config.theme] & 0xFFFFFF, 0.6f);
            for (Ring r : rings) {
                if (r.age % 2 == 0) {
                    double radius = r.radius * (0.8 + r.age * 0.12);
                    for (int i = 0; i < 48; i++) {
                        double a = Math.PI * 2 * i / 48;
                        client.particleManager.addParticle(dust, r.x + Math.cos(a) * radius, r.y,
                                r.z + Math.sin(a) * radius, 0, 0, 0);
                    }
                }
                r.age++;
            }
            rings.removeIf(r -> r.age > 6);
        });
    }
}
