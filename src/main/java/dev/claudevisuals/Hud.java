package dev.claudevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import java.time.format.DateTimeFormatter;

public final class Hud {
    public static void register() {
        HudElementRegistry.addLast(Draw.id("hud"), (c, tick) -> render(c));
    }

    private static void panels(DrawContext c, MinecraftClient mc, float u) {
        int sw = mc.getWindow().getFramebufferWidth(), sh = mc.getWindow().getFramebufferHeight();
        int pad = (int) (12 * u), radius = (int) (8 * u), back = 0xE61A1A1A;
        if (Config.ON[14]) { // инвентарь без хотбара
            int k = Math.max(1, Math.round(2 * u)), cell = 18 * k;
            int width = cell * 9 + pad * 2, height = cell * 3 + pad * 3;
            int x = sw - width - pad, y = sh - height - pad;
            Draw.rect(c, x, y, width, height, radius, back);
            Draw.left(c, "Инвентарь", x + pad, y + pad, 18, u, 0xFFFFFFFF);
            for (int i = 0; i < 27; i++) {
                var stack = mc.player.getInventory().getStack(9 + i);
                c.getMatrices().pushMatrix();
                c.getMatrices().translate(x + pad + (i % 9) * cell, y + pad * 2 + (i / 9) * cell);
                c.getMatrices().scale(k, k);
                c.drawItem(stack, 1, 1);
                c.drawStackOverlay(mc.textRenderer, stack, 1, 1);
                c.getMatrices().popMatrix();
            }
        }
        if (Config.ON[15]) {
            int y = pad;
            for (var effect : mc.player.getStatusEffects()) {
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "--:--" : String.format("%d:%02d", seconds / 60, seconds % 60);
                String line = Text.translatable(effect.getTranslationKey()).getString()
                        + " " + (effect.getAmplifier() + 1) + "  " + time;
                int width = Draw.width(line, 18, u) + pad * 2, height = (int) (36 * u);
                Draw.rect(c, sw - width - pad, y, width, height, radius, back);
                Draw.left(c, line, sw - width, y + height / 2, 18, u, 0xFFFFFFFF);
                y += height + (int) (6 * u);
            }
        }
        if (Config.ON[16] && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && !target.isInvisible()) {
            String name = target.getName().getString();
            String info = "HP " + Math.round(target.getHealth()) + "/" + Math.round(target.getMaxHealth())
                    + "  Броня " + target.getArmor();
            int width = Math.max((int) (240 * u), Math.max(Draw.width(name, 18, u), Draw.width(info, 18, u)) + pad * 2);
            int x = sw / 2 + (int) (40 * u), y = sh / 2 + (int) (20 * u);
            Draw.rect(c, x, y, width, (int) (86 * u), radius, back);
            Draw.left(c, name, x + pad, y + (int) (20 * u), 18, u, 0xFFFFFFFF);
            Draw.left(c, info, x + pad, y + (int) (46 * u), 18, u, 0xFFBBBBBB);
            float part = Math.max(0, Math.min(1, target.getHealth() / target.getMaxHealth()));
            Draw.rect(c, x + pad, y + (int) (66 * u), width - pad * 2, (int) (10 * u), 2, 0xFF444444);
            Draw.rect(c, x + pad, y + (int) (66 * u), (int) ((width - pad * 2) * part), (int) (10 * u), 2, 0xFFFF0000);
        }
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
        panels(c, mc, u);
        c.getMatrices().popMatrix();
    }
}
