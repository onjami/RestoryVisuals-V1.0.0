package dev.claudevisuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Круг под целью, бинды и место смерти. */
public final class Effects {
    static Entity target;
    static long hitAt;
    private static final boolean[] held = new boolean[Config.FEATURES.length];
    private static boolean dead;

    public static void hit(Entity entity) {
        target = entity;
        hitAt = System.currentTimeMillis();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            helper.register(new WorldFeature((LivingEntityRenderer) renderer));
        });
        ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);
    }

    private static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen == null) for (int i = 0; i < held.length; i++) {
            boolean down = Config.binds[i] > 0 && Config.toggleable(i)
                    && GLFW.glfwGetKey(mc.getWindow().getHandle(), Config.binds[i]) == GLFW.GLFW_PRESS;
            if (down && !held[i]) Config.flip(i);
            held[i] = down;
        }
        // запасной способ поймать удар
        if (Config.ON[17] && mc.options.attackKey.isPressed() && mc.crosshairTarget instanceof EntityHitResult result
                && result.getEntity() instanceof LivingEntity && System.currentTimeMillis() - hitAt > 500)
            hit(result.getEntity());
        boolean now = mc.player.getHealth() <= 0;
        if (now && !dead) {
            Config.death = mc.player.getX() + "," + mc.player.getZ() + "," + mc.world.getRegistryKey().getValue();
            Config.save();
            Sfx.death();
        }
        dead = now;
    }
}
