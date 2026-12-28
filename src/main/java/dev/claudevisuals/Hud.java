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
        String[] lines = new String[Config.FEATURES.length];
        lines[0] = "Restore Visuals";
        lines[1] = Config.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        lines[5] = mc.getCurrentFps() + " FPS";
        lines[6] = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
        int y = (int) (12 * u);
        for (int i = 0; i < lines.length; i++) {
            if (!Config.ON[i] || lines[i] == null) continue;
            int icon = i == 0 ? (int) (32 * u) : 0;
            int x = (int) (12 * u), h = (int) (40 * u);
            Draw.rect(c, x, y, Draw.width(lines[i], 18, u) + icon + (int) (28 * u), h, (int) (8 * u), 0xE61A1A1A);
            if (i == 0) Draw.logo(c, x + (int) (8 * u), y + (h - icon) / 2, icon);
            Draw.left(c, lines[i], x + icon + (int) (14 * u), y + h / 2, 18, u, 0xFFFFFFFF);
            y += h + (int) (8 * u);
        }
        if (Config.ON[4]) {
            int cx = mc.getWindow().getFramebufferWidth() / 2, top = (int) (12 * u), half = (int) (200 * u);
            Draw.rect(c, cx - half, top, half * 2, (int) (36 * u), (int) (8 * u), 0xE61A1A1A);
            String[] sides = {"С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ"};
            float heading = mc.player.getYaw() + 180;
            for (int i = 0; i < 8; i++) {
                float diff = ((i * 45 - heading) % 360 + 540) % 360 - 180;
                if (Math.abs(diff) < 80) Draw.text(c, sides[i], cx + (int) (diff * 2.2f * u), top + (int) (18 * u),
                        18, u, i == 0 ? 0xFFFF0000 : 0xFFFFFFFF);
            }
            Draw.rect(c, cx - 1, top + (int) (36 * u), 3, (int) (8 * u), 1, 0xFFFF0000);
        }
        c.getMatrices().popMatrix();
    }
}
