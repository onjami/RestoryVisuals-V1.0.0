package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Draw {
    public static float alpha = 1; // общая прозрачность для плавных появлений
    public static final Identifier LOGO = id("textures/logo.png"), BG = id("textures/bg.png"), BLUR = id("textures/bg_blur.png");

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

    public static void circle(DrawContext c, int cx, int cy, int r, int color) {
        rect(c, cx - r, cy - r, r * 2, r * 2, r, color);
    }

    /** Жидкое стекло: тень, размытый фон под панелью, блик и светлая кромка. */
    public static void glass(DrawContext c, int x, int y, int w, int h, int r, int tint, boolean backdrop) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 3; i >= 1; i--) rect(c, x - i * 3, y - i * 2 + 6, w + i * 6, h + i * 4, r + i * 3, 0x12000000);
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        var win = MinecraftClient.getInstance().getWindow();
        int fw = win.getFramebufferWidth(), fh = win.getFramebufferHeight();
        for (int row = 0; row < h; row++) {
            double in = inset(row, h, r);
            int full = (int) Math.ceil(in), yy = y + row;
            if (backdrop && alpha > 0.6f && w > full * 2) {
                c.drawTexture(RenderPipelines.GUI_TEXTURED, BLUR, x + full, yy,
                        (x + full) * 1920f / fw, yy * 1080f / fh, w - full * 2, 1,
                        Math.max(1, (w - full * 2) * 1920 / fw), 1, 1920, 1080);
            }
            float t = row / (float) h;
            span(c, x, yy, w, in, fade(tint, 1));
            span(c, x, yy, w, in, fade(0xFFFFFFFF, 0.16 * Math.pow(1 - t, 3) + 0.05 * Math.pow(t, 6)));
            double rim = 0.55 * Math.pow(Math.abs(t - 0.5) * 2, 3) + 0.12;
            if (row == 0 || row == h - 1) span(c, x, yy, w, in, fade(0xFFFFFFFF, rim));
            else {
                c.fill(x + full, yy, x + full + 2, yy + 1, fade(0xFFFFFFFF, rim));
                c.fill(x + w - full - 2, yy, x + w - full, yy + 1, fade(0xFFFFFFFF, rim * 0.7));
            }
        }
    }

    /** Переключатель как на iPhone; t от 0 до 1. */
    public static void toggle(DrawContext c, int x, int y, int w, int h, float t, int accent) {
        int off = 0x55, color = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            int to = (accent >> s) & 0xFF;
            color |= (int) (off + (to - off) * t) << s;
        }
        rect(c, x, y, w, h, h / 2, color);
        int k = h - 4;
        rect(c, x + 2 + Math.round((w - 4 - k) * t), y + 2, k, k, k / 2, 0xFFFFFFFF);
    }

    public static void logo(DrawContext c, int x, int y, int s) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0f, 0f, s, s, 128, 128, 128, 128);
    }

    public static int width(String s, int size, float u) {
        return (int) (MinecraftClient.getInstance().textRenderer.getWidth(styled(s, size)) * u);
    }

    private static Text styled(String s, int size) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(id("s" + size))));
    }

    /** По центру; size: 18, 26, 40 или 140. */
    public static void text(DrawContext c, String s, int cx, int cy, int size, float u, int color) {
        left(c, s, cx - width(s, size, u) / 2, cy, size, u, color);
    }

    public static void left(DrawContext c, String s, int x, int cy, int size, float u, int color) {
        int col = fade(color, 1);
        if ((col >>> 24) < 8) return;
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate(x, cy + size * 0.36f * u);
        m.scale(u, u);
        c.drawText(MinecraftClient.getInstance().textRenderer, styled(s, size), 0, -7, col, false);
        m.popMatrix();
    }

    /** Обычный шрифт Minecraft. */
    public static void pixel(DrawContext c, String s, int x, int y, float scale, int color) {
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(scale, scale);
        c.drawText(MinecraftClient.getInstance().textRenderer, s, 0, 0, fade(color, 1), true);
        m.popMatrix();
    }
}
