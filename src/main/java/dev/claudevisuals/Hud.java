package dev.claudevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.glfw.GLFW;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import java.time.format.DateTimeFormatter;

public final class Hud {
    public static void register() {
        HudElementRegistry.addLast(Draw.id("hud"), (c, tick) -> render(c));
    }

    private static void panels(DrawContext c, MinecraftClient mc, float u, boolean edit) {
        int sw = mc.getWindow().getFramebufferWidth(), sh = mc.getWindow().getFramebufferHeight();
        int pad = (int) (12 * u), radius = (int) (8 * u), back = 0xE61A1A1A;
        if (Config.ON[14]) { // инвентарь без хотбара
            int k = Math.max(1, Math.round(2 * u)), cell = 18 * k;
            int width = cell * 9 + pad * 2, height = cell * 3 + pad * 3;
            int[] at = place(c, mc, 14, sw - width - pad, sh - height - pad, width, height, edit);
            int x = at[0], y = at[1];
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
            var lines = new java.util.ArrayList<String>();
            for (var effect : mc.player.getStatusEffects()) {
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "--:--" : String.format("%d:%02d", seconds / 60, seconds % 60);
                lines.add(Text.translatable(effect.getTranslationKey()).getString()
                        + " " + (effect.getAmplifier() + 1) + "  " + time);
            }
            if (lines.isEmpty() && edit) lines.add("Эффекты");
            if (!lines.isEmpty()) {
                int width = (int) (320 * u), height = (int) (36 * u), step = height + (int) (6 * u);
                int[] at = place(c, mc, 15, sw - width - pad, Config.ON[22] ? (int) (204 * u) : pad, width, step * lines.size(), edit);
                for (int i = 0; i < lines.size(); i++) {
                    Draw.rect(c, at[0], at[1] + i * step, width, height, radius, back);
                    Draw.left(c, lines.get(i), at[0] + pad, at[1] + i * step + height / 2, 18, u, 0xFFFFFFFF);
                }
            }
        }
        if (!Config.ON[16]) return;
        LivingEntity target = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity e && !e.isInvisible() ? e : null;
        if (target == null && !edit) return;
        String name = target == null ? "Цель" : target.getName().getString();
        float health = target == null ? 20 : target.getHealth(), max = target == null ? 20 : target.getMaxHealth();
        String info = "HP " + Math.round(health) + "/" + Math.round(max)
                + "  Броня " + (target == null ? 0 : target.getArmor());
        int width = (int) (280 * u), high = (int) (86 * u);
        int[] at = place(c, mc, 16, sw / 2 + (int) (40 * u), sh / 2 + (int) (20 * u), width, high, edit);
        int x = at[0], y = at[1];
        Draw.rect(c, x, y, width, high, radius, back);
        Draw.left(c, name, x + pad, y + (int) (20 * u), 18, u, 0xFFFFFFFF);
        Draw.left(c, info, x + pad, y + (int) (46 * u), 18, u, 0xFFBBBBBB);
        float part = Math.max(0, Math.min(1, health / max));
        Draw.rect(c, x + pad, y + (int) (66 * u), width - pad * 2, (int) (10 * u), 2, 0xFF444444);
        Draw.rect(c, x + pad, y + (int) (66 * u), (int) ((width - pad * 2) * part), (int) (10 * u), 2, Config.accent());
    }

    private static final java.util.Map<Integer, int[]> boxes = new java.util.HashMap<>();
    private static int dragged = -1, offX, offY;
    private static boolean wasDown;

    /** Место панели: сохранённое или обычное. При открытом чате рисует красную рамку. */
    private static int[] place(DrawContext c, MinecraftClient mc, int id, int x, int y, int w, int h, boolean edit) {
        int sw = mc.getWindow().getFramebufferWidth(), sh = mc.getWindow().getFramebufferHeight();
        String saved = Config.pos.getProperty("" + id);
        if (saved != null) try {
            String[] p = saved.split(",");
            x = (int) (Float.parseFloat(p[0]) * sw);
            y = (int) (Float.parseFloat(p[1]) * sh);
        } catch (RuntimeException ignored) { }
        x = Math.max(0, Math.min(sw - w, x));
        y = Math.max(0, Math.min(sh - h, y));
        boxes.put(id, new int[]{x, y, w, h});
        if (edit) Draw.rect(c, x - 3, y - 3, w + 6, h + 6, 10, 0x88000000 | Config.accentRgb());
        return new int[]{x, y};
    }

    private static void drag(MinecraftClient mc, boolean edit) {
        var window = mc.getWindow();
        boolean down = edit && GLFW.glfwGetMouseButton(window.getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        int sw = window.getFramebufferWidth(), sh = window.getFramebufferHeight();
        int mx = (int) (mc.mouse.getX() * sw / window.getWidth()), my = (int) (mc.mouse.getY() * sh / window.getHeight());
        if (down && !wasDown) for (var entry : boxes.entrySet()) {
            int[] b = entry.getValue();
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                dragged = entry.getKey();
                offX = mx - b[0];
                offY = my - b[1];
                break;
            }
        }
        if (down && dragged >= 0)
            Config.pos.setProperty("" + dragged, (mx - offX) / (float) sw + "," + (my - offY) / (float) sh);
        if (!down && dragged >= 0) {
            dragged = -1;
            Config.save();
        }
        wasDown = down;
    }

    private static void render(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        float s = (float) mc.getWindow().getScaleFactor();
        float u = mc.getWindow().getFramebufferHeight() / 1080f;
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / s, 1 / s);
        boolean edit = mc.currentScreen instanceof ChatScreen;
        drag(mc, edit);
        boxes.clear();
        String[] lines = new String[Config.FEATURES.length];
        lines[0] = "Restore Visuals";
        lines[1] = Config.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        lines[5] = mc.getCurrentFps() + " FPS";
        lines[6] = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
        int y = (int) (12 * u);
        for (int i = 0; i < 7; i++) {
            if (!Config.ON[i] || lines[i] == null) continue;
            int icon = i == 0 ? (int) (32 * u) : 0;
            int h = (int) (40 * u), width = Draw.width(lines[i], 18, u) + icon + (int) (28 * u);
            int[] at = place(c, mc, i, (int) (12 * u), y, width, h, edit);
            Draw.rect(c, at[0], at[1], width, h, (int) (8 * u), 0xE61A1A1A);
            if (i == 0) Draw.logo(c, at[0] + (int) (8 * u), at[1] + (h - icon) / 2, icon);
            Draw.left(c, lines[i], at[0] + icon + (int) (14 * u), at[1] + h / 2, 18, u, 0xFFFFFFFF);
            y += h + (int) (8 * u);
        }
        if (Config.ON[19]) {
            var names = new java.util.ArrayList<String>();
            for (int i = 0; i < Config.FEATURES.length; i++)
                if (i != 19 && Config.toggleable(i) && Config.ON[i]) names.add(Config.FEATURES[i][1]);
            int width = (int) (250 * u), line = (int) (26 * u), high = line * Math.max(1, names.size()) + (int) (12 * u);
            int[] at = place(c, mc, 19, (int) (12 * u), (int) (320 * u), width, high, edit);
            Draw.rect(c, at[0], at[1], width, high, (int) (8 * u), 0xE61A1A1A);
            for (int i = 0; i < names.size(); i++) {
                Draw.rect(c, at[0], at[1] + (int) (6 * u) + i * line, (int) (4 * u), line, 0, Config.accent());
                Draw.left(c, names.get(i), at[0] + (int) (14 * u), at[1] + (int) (6 * u) + i * line + line / 2, 18, u, 0xFFFFFFFF);
            }
        }
        if (Config.ON[22]) {
            int size = (int) (180 * u);
            int[] at = place(c, mc, 22, mc.getWindow().getFramebufferWidth() - size - (int) (12 * u), (int) (12 * u), size, size, edit);
            MiniMap.draw(c, mc, at[0], at[1], size, u);
        }
        if (Config.ON[4]) {
            int half = (int) (200 * u), high = (int) (44 * u);
            int[] at = place(c, mc, 4, mc.getWindow().getFramebufferWidth() / 2 - half, (int) (12 * u), half * 2, high, edit);
            int cx = at[0] + half, top = at[1];
            Draw.rect(c, at[0], top, half * 2, (int) (36 * u), (int) (8 * u), 0xE61A1A1A);
            String[] sides = {"С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ"};
            float heading = mc.player.getYaw() + 180;
            for (int i = 0; i < 8; i++) {
                float diff = ((i * 45 - heading) % 360 + 540) % 360 - 180;
                if (Math.abs(diff) < 80) Draw.text(c, sides[i], cx + (int) (diff * 2.2f * u), top + (int) (18 * u),
                        18, u, i == 0 ? Config.accent() : 0xFFFFFFFF);
            }
            String[] dead = Config.death.split(",");
            if (dead.length == 3 && dead[2].equals(mc.world.getRegistryKey().getValue().toString())) {
                double dx = Double.parseDouble(dead[0]) - mc.player.getX(), dz = Double.parseDouble(dead[1]) - mc.player.getZ();
                float bearing = (float) Math.toDegrees(Math.atan2(dx, -dz));
                float diff = ((bearing - heading) % 360 + 540) % 360 - 180;
                int mx = cx + (int) (Math.max(-80, Math.min(80, diff)) * 2.2f * u);
                Draw.text(c, "X " + (int) Math.hypot(dx, dz) + "м", mx, top + (int) (54 * u), 18, u, Config.accent());
            }
            Draw.rect(c, cx - 1, top + (int) (36 * u), 3, (int) (8 * u), 1, Config.accent());
        }
        panels(c, mc, u, edit);
        c.getMatrices().popMatrix();
    }
}
