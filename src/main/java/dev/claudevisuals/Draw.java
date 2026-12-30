package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class Draw {
    public static float alpha = 1; // общая прозрачность для плавных появлений
    public static final Identifier LOGO = id("textures/logo.png");

    public static Identifier id(String path) { return Identifier.of("claudevisuals", path); }

    private static int fade(int color, double k) {
        int a = (int) Math.max(0, Math.min(255, (color >>> 24) * alpha * k));
        return (a << 24) | (color & 0xFFFFFF);
    }

    private static double inset(int row, int h, int r) {
        int i = Math.min(row, h - 1 - row);
        if (i >= r) return 0;
        double dy = r - i - 0.5;
        return r - Math.sqrt(r * r - dy * dy);
    }

    private static void span(DrawContext c, int x, int y, int w, double in, int color) {
        int full = (int) Math.ceil(in);
        c.fill(x + full, y, x + w - full, y + 1, color);
        if (full > 0) {
            int edge = ((int) ((color >>> 24) * (full - in)) << 24) | (color & 0xFFFFFF);
            c.fill(x + full - 1, y, x + full, y + 1, edge);
            c.fill(x + w - full, y, x + w - full + 1, y + 1, edge);
        }
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        int col = fade(color, 1);
        c.fill(x, y + r, x + w, y + h - r, col);
        for (int i = 0; i < r; i++) {
            span(c, x, y + i, w, inset(i, h, r), col);
            span(c, x, y + h - 1 - i, w, inset(i, h, r), col);
        }
    }

    /** Тёмное «тёплое стекло» с мягким свечением по краю; без размытия, поэтому дёшево. */
    public static void panel(DrawContext c, int x, int y, int w, int h, int r, float tint, int a) {
        int rgb = Config.accentRgb();
        for (int i = 3; i >= 1; i--) rect(c, x - i * 3, y - i * 3, w + i * 6, h + i * 6, r + i * 3, 0x10000000 | rgb);
        rect(c, x, y, w, h, r, (a << 24) | mix(0x17171A, rgb, tint));
    }

    public static int mix(int from, int to, float t) {
        int out = 0;
        for (int s = 0; s <= 16; s += 8)
            out |= (int) ((from >> s & 255) + ((to >> s & 255) - (from >> s & 255)) * t) << s;
        return out;
    }

    public static void circle(DrawContext c, int cx, int cy, int r, int color) {
        rect(c, cx - r, cy - r, r * 2, r * 2, r, color);
    }

    /** Переключатель как на iPhone; t от 0 до 1. */
    public static void toggle(DrawContext c, int x, int y, int w, int h, float t, int accent) {
        int off = 0x55, color = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            int to = (accent >> s) & 0xFF;
            color |= (int) (off + (to - off) * t) << s;
        }
        rect(c, x, y, w, h, 4, color);
        int k = h - 8;
        rect(c, x + 4 + Math.round((w - 8 - k) * t), y + 4, k, k, 2, 0xFFFFFFFF);
    }

    public static void logo(DrawContext c, int x, int y, int s) {
        int a = (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24;
        boolean shimmer = Config.logoMode == 1;
        int slices = shimmer ? 16 : 1;
        for (int i = 0; i < slices; i++) { // перелив: у каждой полоски свой оттенок
            int from = s * i / slices, to = s * (i + 1) / slices;
            int rgb = shimmer ? java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f + i / 32f, 0.8f, 1f)
                    : Config.LOGO_COLORS[Config.logoMode];
            c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x + from, y, i * 256f / slices, 0f,
                    to - from, s, 256 / slices, 256, 256, 256, a | (rgb & 0xFFFFFF));
        }
    }

    private static int scale(int size, float u) { return Math.max(1, Math.round(size * u / 9f)); }

    public static int width(String s, int size, float u) {
        return MinecraftClient.getInstance().textRenderer.getWidth(s) * scale(size, u);
    }

    /** Шрифт Minecraft, по центру. */
    public static void text(DrawContext c, String s, int cx, int cy, int size, float u, int color) {
        left(c, s, cx - width(s, size, u) / 2, cy, size, u, color);
    }

    public static void left(DrawContext c, String s, int x, int cy, int size, float u, int color) {
        int col = fade(color, 1), k = scale(size, u);
        if ((col >>> 24) < 8) return;
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate(x, cy - 4 * k);
        m.scale(k, k);
        c.drawText(MinecraftClient.getInstance().textRenderer, s, 0, 0, col, false);
        m.popMatrix();
    }
}
