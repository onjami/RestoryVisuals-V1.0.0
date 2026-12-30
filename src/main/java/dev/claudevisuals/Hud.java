package dev.claudevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class Hud {
    private static float u;
    private static int sw, sh;
    private static boolean edit;
    private static DrawContext c;
    private static MinecraftClient mc;

    public static void register() {
        HudElementRegistry.addLast(Draw.id("hud"), (context, tick) -> render(context));
    }

    private static int px(double v) { return (int) Math.round(v * u); }

    private static void render(DrawContext context) {
        mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        c = context;
        float s = (float) mc.getWindow().getScaleFactor();
        sw = mc.getWindow().getFramebufferWidth();
        sh = mc.getWindow().getFramebufferHeight();
        u = sh / 1080f;
        edit = mc.currentScreen instanceof ChatScreen;
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / s, 1 / s);
        drag();
        boxes.clear();
        WorldFx.draw(c, mc, u);
        if (Config.ON[0]) watermark();
        if (Config.ON[30]) hotkeys();
        if (Config.ON[1]) chip(1, Config.now().format(DateTimeFormatter.ofPattern("HH:mm")), px(12), sh - px(150));
        if (Config.ON[5]) chip(5, "FPS " + mc.getCurrentFps(), sw - px(130), sh - px(52));
        if (Config.ON[6]) chip(6, "XYZ " + mc.player.getBlockX() + ", " + mc.player.getBlockY() + ", " + mc.player.getBlockZ(),
                px(12), sh - px(52));
        if (Config.ON[19]) modules();
        if (Config.ON[14]) inventory();
        if (Config.ON[15]) effects();
        if (Config.ON[16]) target();
        if (Config.ON[26]) keys();
        if (Config.ON[22]) {
            int size = px(180);
            int[] at = place(22, sw - size - px(14), px(14), size, size);
            MiniMap.draw(c, mc, at[0], at[1], size, u);
        }
        if (Config.ON[4]) compass();
        c.getMatrices().popMatrix();
    }

    /** Общая тёплая плашка в стиле меню. */
    private static void box(int x, int y, int w, int h) {
        Draw.panel(c, x, y, w, h, px(10), 0.34f, 0xC8);
    }

    private static void header(int x, int y, int w, String title) {
        Draw.left(c, title, x + px(14), y + px(20), 18, u, 0xFFFFFFFF);
        Draw.rect(c, x + w - px(28), y + px(13), px(14), px(14), px(4), Config.accent());
        c.fill(x + px(14), y + px(38), x + w - px(14), y + px(38) + 2, 0x40FFFFFF);
    }

    private static void chip(int id, String text, int x, int y) {
        int w = Draw.width(text, 18, u) + px(28), h = px(36);
        int[] at = place(id, x, y, w, h);
        box(at[0], at[1], w, h);
        Draw.left(c, text, at[0] + px(14), at[1] + h / 2, 18, u, 0xFFFFFFFF);
    }

    private static void watermark() {
        String text = "Restore Visuals  •  " + mc.player.getName().getString() + "  •  "
                + Config.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        int w = Draw.width(text, 18, u) + px(60), h = px(40);
        int[] at = place(0, px(14), px(14), w, h);
        box(at[0], at[1], w, h);
        Draw.logo(c, at[0] + px(10), at[1] + px(6), px(28));
        Draw.left(c, text, at[0] + px(46), at[1] + h / 2, 18, u, 0xFFFFFFFF);
    }

    private static void hotkeys() {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < Config.FEATURES.length; i++) {
            if (Config.binds[i] <= 0) continue;
            String key = GLFW.glfwGetKeyName(Config.binds[i], 0);
            rows.add(new String[]{Config.FEATURES[i][1], "[" + (key == null ? "K" + Config.binds[i] : key.toUpperCase()) + "]"});
        }
        int w = px(240), h = px(48) + rows.size() * px(28);
        int[] at = place(30, px(14), px(70), w, h);
        box(at[0], at[1], w, h);
        header(at[0], at[1], w, "Hotkeys");
        for (int i = 0; i < rows.size(); i++) {
            int y = at[1] + px(56) + i * px(28);
            Draw.left(c, rows.get(i)[0], at[0] + px(14), y, 18, u, 0xFFE8DDD6);
            Draw.left(c, rows.get(i)[1], at[0] + w - px(14) - Draw.width(rows.get(i)[1], 18, u), y, 18, u, 0xFFB8AAA2);
        }
    }

    /** Список включённого справа, от длинного к короткому. */
    private static void modules() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < Config.FEATURES.length; i++)
            if (i != 19 && Config.toggleable(i) && Config.ON[i]) names.add(Config.FEATURES[i][1]);
        names.sort(Comparator.comparingInt((String n) -> -Draw.width(n, 18, u)));
        int w = px(230), line = px(26), h = Math.max(1, names.size()) * line;
        int[] at = place(19, sw - w - px(6), Config.ON[22] ? px(210) : px(8), w, h);
        boolean right = at[0] + w / 2 > sw / 2;
        for (int i = 0; i < names.size(); i++) {
            int tw = Draw.width(names.get(i), 18, u) + px(16);
            int x = right ? at[0] + w - tw : at[0], y = at[1] + i * line;
            Draw.rect(c, x, y, tw, line, px(6), 0x70000000 | Draw.mix(0x1E1815, Config.accentRgb(), 0.3f));
            Draw.left(c, names.get(i), x + px(8), y + line / 2, 18, u, Config.accent());
        }
    }

    private static void inventory() {
        int k = Math.max(1, Math.round(1.6f * u)), cell = 18 * k;
        int w = cell * 9 + px(28), h = cell * 3 + px(56);
        int[] at = place(14, (int) (sw * 0.52f), px(14), w, h);
        box(at[0], at[1], w, h);
        header(at[0], at[1], w, "Inventory");
        for (int i = 0; i < 27; i++) {
            var stack = mc.player.getInventory().getStack(9 + i);
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(at[0] + px(14) + (i % 9) * cell, at[1] + px(46) + (i / 9) * cell);
            c.getMatrices().scale(k, k);
            c.drawItem(stack, 1, 1);
            c.drawStackOverlay(mc.textRenderer, stack, 1, 1);
            c.getMatrices().popMatrix();
        }
    }

    private static void effects() {
        List<String> lines = new ArrayList<>();
        for (var effect : mc.player.getStatusEffects()) {
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "--:--" : String.format("%d:%02d", seconds / 60, seconds % 60);
            lines.add(Text.translatable(effect.getTranslationKey()).getString() + " " + (effect.getAmplifier() + 1) + "  " + time);
        }
        if (lines.isEmpty() && !edit) return;
        int w = px(280), h = px(48) + lines.size() * px(28);
        int[] at = place(15, px(14), px(320), w, h);
        box(at[0], at[1], w, h);
        header(at[0], at[1], w, "Effects");
        for (int i = 0; i < lines.size(); i++)
            Draw.left(c, lines.get(i), at[0] + px(14), at[1] + px(56) + i * px(28), 18, u, 0xFFE8DDD6);
    }

    private static void target() {
        LivingEntity target = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity e && !e.isInvisible() ? e : null;
        if (target == null && !edit) return;
        String name = target == null ? "Цель" : target.getName().getString();
        float health = target == null ? 20 : target.getHealth(), max = target == null ? 20 : target.getMaxHealth();
        int w = px(280), h = px(86);
        int[] at = place(16, sw / 2 + px(40), sh / 2 + px(20), w, h);
        int x = at[0], y = at[1];
        box(x, y, w, h);
        Draw.left(c, name, x + px(14), y + px(20), 18, u, 0xFFFFFFFF);
        Draw.left(c, "HP " + Math.round(health) + "/" + Math.round(max) + "  Броня " + (target == null ? 0 : target.getArmor()),
                x + px(14), y + px(46), 18, u, 0xFFB8AAA2);
        float part = Math.max(0, Math.min(1, health / max));
        Draw.rect(c, x + px(14), y + px(66), w - px(28), px(8), px(4), 0x60000000);
        Draw.rect(c, x + px(14), y + px(66), (int) ((w - px(28)) * part), px(8), px(4), Config.accent());
    }

    private static void keys() {
        var o = mc.options;
        int k = px(46), g = px(6), w = k * 3 + g * 2, h = k * 4 + g * 3, half = (w - g) / 2;
        int[] at = place(26, (int) (sw * 0.76f), px(20), w, h);
        int x = at[0], y = at[1];
        key("W", x + k + g, y, k, k, o.forwardKey.isPressed());
        key("A", x, y + k + g, k, k, o.leftKey.isPressed());
        key("S", x + k + g, y + k + g, k, k, o.backKey.isPressed());
        key("D", x + (k + g) * 2, y + k + g, k, k, o.rightKey.isPressed());
        key("LMB", x, y + (k + g) * 2, half, k, o.attackKey.isPressed());
        key("RMB", x + half + g, y + (k + g) * 2, half, k, o.useKey.isPressed());
        key("", x, y + (k + g) * 3, w, k, o.jumpKey.isPressed());
        Draw.rect(c, x + w / 2 - px(26), y + (k + g) * 3 + k / 2 - px(3), px(52), px(6), px(3), 0xFFFFFFFF);
    }

    private static void key(String label, int x, int y, int w, int h, boolean down) {
        Draw.rect(c, x, y, w, h, px(10), down ? 0xE0000000 | Config.accentRgb() : 0xB015161C);
        Draw.text(c, label, x + w / 2, y + h / 2, 18, u, 0xFFFFFFFF);
    }

    private static void compass() {
        int half = px(200);
        int[] at = place(4, sw / 2 - half, px(200), half * 2, px(62));
        int cx = at[0] + half, top = at[1];
        box(at[0], top, half * 2, px(36));
        String[] sides = {"С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ"};
        float heading = mc.player.getYaw() + 180;
        for (int i = 0; i < 8; i++) {
            float diff = ((i * 45 - heading) % 360 + 540) % 360 - 180;
            if (Math.abs(diff) < 80) Draw.text(c, sides[i], cx + (int) (diff * 2.2f * u), top + px(18), 18, u,
                    i == 0 ? Config.accent() : 0xFFFFFFFF);
        }
        String[] dead = Config.death.split(",");
        if (dead.length == 3 && dead[2].equals(mc.world.getRegistryKey().getValue().toString())) {
            double dx = Double.parseDouble(dead[0]) - mc.player.getX(), dz = Double.parseDouble(dead[1]) - mc.player.getZ();
            float diff = (((float) Math.toDegrees(Math.atan2(dx, -dz)) - heading) % 360 + 540) % 360 - 180;
            Draw.text(c, "X " + (int) Math.hypot(dx, dz) + "м", cx + (int) (Math.max(-80, Math.min(80, diff)) * 2.2f * u),
                    top + px(52), 18, u, Config.accent());
        }
    }

    private static final Map<Integer, int[]> boxes = new HashMap<>();
    private static int dragged = -1, offX, offY;
    private static boolean wasDown;

    /** Место панели: сохранённое или обычное. При открытом чате рисует рамку. */
    private static int[] place(int id, int x, int y, int w, int h) {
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

    private static void drag() {
        var window = mc.getWindow();
        boolean down = edit && GLFW.glfwGetMouseButton(window.getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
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
}
