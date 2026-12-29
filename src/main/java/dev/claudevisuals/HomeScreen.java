package dev.claudevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Приветствие -> часы -> круглые кнопки. */
public class HomeScreen extends BaseScreen {
    private static final long GREETING = 2600;
    private static boolean greeted, unlocked;
    private long start;
    private float lift, show;
    private final float[] hov = new float[5];

    @Override
    protected void init() {
        if (start == 0) start = System.currentTimeMillis();
    }

    private boolean greeting() {
        return !greeted && System.currentTimeMillis() - start < GREETING;
    }

    private int buttonX(int i) { return w / 2 + px((i - 2) * 124); }

    @Override
    protected void draw(DrawContext c) {
        c.fill(0, 0, w, h, 0xFF1A1A1A);
        if (greeting()) {
            float t = (System.currentTimeMillis() - start) / (float) GREETING;
            int a = (int) (255 * Math.max(0.02f, Math.min(1, Math.min(t * 3, (1 - t) * 3))));
            Draw.text(c, "Здравствуйте, " + client.getSession().getUsername(),
                    w / 2, h / 2, 40, u, (a << 24) | 0xFFFFFF);
            return;
        }
        greeted = true;

        var now = Config.now();
        String date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")));
        String time = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        show = ease(show, 1, 4);
        lift = ease(lift, unlocked ? 1 : 0, 7);
        Draw.alpha = show;
        int top = (int) (h / 2 - px(120) + (px(90) - (h / 2 - px(120))) * lift);
        Draw.text(c, date, w / 2, top, 26, u, 0xDDFFFFFF);
        Draw.text(c, time, w / 2, top + px(105), 140, u, 0xFFFFFFFF);

        Draw.alpha = show * Math.max(0, 1 - lift * 2);
        Draw.text(c, "Нажмите, чтобы разблокировать", w / 2, h - px(80), 18, u, 0xDDFFFFFF);
        Draw.alpha = lift;
        if (unlocked) {
            int ls = px(120), gap = px(24);
            int lx = w / 2 - (ls + gap + Draw.width("Restore Visuals", 36, u)) / 2;
            Draw.logo(c, lx, h / 2 - px(215), ls);
            Draw.left(c, "Restore Visuals", lx + ls + gap, h / 2 - px(155), 36, u, 0xFFFFFFFF);
            for (int i = 0; i < 5; i++) {
                int x = buttonX(i), y = h / 2 + (int) ((1 - lift) * px(60));
                boolean hover = Math.hypot(mx - x, my - y) <= px(46);
                hov[i] = ease(hov[i], hover ? 1 : 0, 14);
                int r = px(46 + 8 * hov[i]);
                int red = 0xFFFF0000;
                if (hov[i] > 0.01f) Draw.circle(c, x, y, r + px(5 * hov[i]), 0x55FF0000);
                Draw.circle(c, x, y, r, red);
                icon(c, i, x, y, red);
            }
            Draw.rect(c, w / 2 - px(90), h - px(30), px(180), Math.max(2, px(6)), px(3), 0xCCFFFFFF);
        }
        Draw.alpha = 1;
    }

    /** 0 одиночная, 1 сеть, 2 визуалы, 3 настройки, 4 выход. */
    private void icon(DrawContext c, int i, int x, int y, int bg) {
        int white = 0xFFFFFFFF;
        switch (i) {
            case 0 -> { // треугольник "играть"
                int k = px(17);
                for (int d = -k; d <= k; d++)
                    c.fill(x - px(10), y + d, x - px(10) + (k - Math.abs(d)) * 3 / 2 + 1, y + d + 1, white);
            }
            case 1 -> { // два игрока
                for (int s : new int[]{-1, 1}) {
                    Draw.circle(c, x + px(s * 11), y - px(8), px(8), white);
                    Draw.rect(c, x + px(s * 11 - 9), y + px(3), px(18), px(15), px(8), white);
                }
            }
            case 2 -> { // ползунки
                for (int j = -1; j <= 1; j++) {
                    Draw.rect(c, x - px(18), y + px(j * 12 - 2), px(36), px(4), px(2), white);
                    Draw.circle(c, x + px(j == 0 ? 8 : -7), y + px(j * 12), px(5), white);
                }
            }
            case 3 -> { // шестерёнка
                for (int j = 0; j < 8; j++) {
                    double a = j * Math.PI / 4;
                    Draw.circle(c, x + px(Math.cos(a) * 15), y + px(Math.sin(a) * 15), px(5), white);
                }
                Draw.circle(c, x, y, px(15), white);
                Draw.circle(c, x, y, px(7), bg);
            }
            default -> { // крестик
                for (int d = -px(13); d <= px(13); d++) {
                    Draw.circle(c, x + d, y + d, Math.max(1, px(3)), white);
                    Draw.circle(c, x + d, y - d, Math.max(1, px(3)), white);
                }
            }
        }
    }

    private boolean advance() {
        if (greeting()) { greeted = true; return true; }
        if (!unlocked) { unlocked = true; return true; }
        return false;
    }

    @Override
    protected void click() {
        if (advance()) return;
        for (int i = 0; i < 5; i++) {
            if (Math.hypot(mx - buttonX(i), my - h / 2) > px(46)) continue;
            Sfx.ui("click");
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new MenuScreen(this));
                case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
            return;
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            client.setScreen(new MenuScreen(this));
            return true;
        }
        advance();
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
