package dev.claudevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.time.format.DateTimeFormatter;

public final class Hud {
    public static void register() {
        HudElementRegistry.addLast(Draw.id("hud"), (c, tick) -> render(c));
    }

    private static void render(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        float s = (float) mc.getWindow().getScaleFactor();
        float u = mc.getWindow().getFramebufferHeight() / 1080f;
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / s, 1 / s);
        String[] lines = {"Claude Visuals", Config.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                mc.getCurrentFps() + " FPS",
                "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ()};
        int y = (int) (12 * u);
        for (int i = 0; i < lines.length; i++) {
            if (!Config.ON[i]) continue;
            int icon = i == 0 ? (int) (32 * u) : 0;
            int x = (int) (12 * u), h = (int) (40 * u);
            Draw.glass(c, x, y, Draw.width(lines[i], 18, u) + icon + (int) (28 * u), h, h / 2, 0x90000000, false);
            if (i == 0) Draw.logo(c, x + (int) (10 * u), y + (h - icon) / 2, icon);
            Draw.left(c, lines[i], x + icon + (int) (14 * u), y + h / 2, 18, u, 0xFFFFFFFF);
            y += h + (int) (10 * u);
        }
        c.getMatrices().popMatrix();
    }
}
