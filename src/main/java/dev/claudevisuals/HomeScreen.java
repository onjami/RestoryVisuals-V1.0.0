package dev.claudevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Приветствие -> часы -> круглые кнопки. */
public class HomeScreen extends BaseScreen {
    private static final long GREETING = 2600;
    private static boolean greeted, unlocked;
    private long start;
    private final java.util.List<float[]> flakes = new java.util.ArrayList<>(); // x, y, скорость, фаза
    private final float[][] piles = new float[5][12];
    private final java.util.Random random = new java.util.Random();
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
        c.fillGradient(0, 0, w, h, 0xFF000000 | Draw.mix(0x101014, Config.accentRgb(), 0.28f), 0xFF0B0B0E);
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
            String[] labels = {"Играть", "Сеть", "Визуалы", "Настройки", "Выход"};
            Draw.panel(c, w / 2 - px(330), h / 2 - px(80), px(660), px(178), px(24), 0.2f, 0xB0);
            for (int i = 0; i < 5; i++) {
                int x = buttonX(i), y = h / 2 + (int) ((1 - lift) * px(30)), r = px(52);
                hov[i] = ease(hov[i], over(x - r, h / 2 - r, r * 2, r * 2) ? 1 : 0, 14);
                int bg = 0xFF000000 | Draw.mix(0x26262B, Config.accentRgb(), 0.15f + 0.85f * hov[i]);
                Draw.rect(c, x - r, y - r, r * 2, r * 2, px(18), bg);
                icon(c, i, x, y, bg);
                Draw.text(c, labels[i], x, y + px(72), 18, u, 0xFFFFFFFF);
            }
            snow(c);
            Draw.rect(c, px(24), h - px(70), px(200), px(46), px(10), 0xFF2A2A2A);
            Draw.text(c, Config.snow ? "Снег: вкл" : "Снег: выкл", px(124), h - px(47), 18, u, 0xFFFFFFFF);
            Draw.rect(c, w / 2 - px(90), h - px(30), px(180), Math.max(2, px(6)), px(3), 0xCCFFFFFF);
        }
        Draw.alpha = 1;
    }

    private void snow(DrawContext c) {
        if (!Config.snow) return;
        if (flakes.size() < 70 && random.nextFloat() < dt * 25)
            flakes.add(new float[]{random.nextFloat() * w, -5, 80 + random.nextFloat() * 90, random.nextFloat() * 6});
        int r = px(52), top = h / 2 - r, size = Math.max(2, px(5));
        for (var it = flakes.iterator(); it.hasNext(); ) {
            float[] f = it.next();
            f[1] += f[2] * u * dt;
            boolean landed = f[1] > h;
            if (!landed && Math.abs(f[1] - top) < px(30)) for (int i = 0; i < 5; i++) {
                float dx = f[0] - buttonX(i);
                if (Math.abs(dx) >= r * 0.9f) continue;
                int col = (int) ((dx + r) / (2f * r) * 12);
                float surface = top - piles[i][col];
                if (f[1] >= surface && f[1] < surface + px(14)) {
                    for (int n = Math.max(1, col - 1); n <= Math.min(10, col + 1); n++)
                        piles[i][n] = Math.min(px(16), piles[i][n] + (n == col ? 2 : 1) * u);
                    landed = true;
                }
            }
            if (landed) it.remove();
            else c.fill((int) f[0], (int) f[1], (int) f[0] + size, (int) f[1] + size, 0xCCFFFFFF);
        }
        for (int i = 0; i < 5; i++)
            for (int col = 0; col < 12; col++) {
                if (piles[i][col] < 1) continue;
                int x0 = buttonX(i) - r + col * 2 * r / 12, x1 = buttonX(i) - r + (col + 1) * 2 * r / 12;
                c.fill(x0, top - (int) piles[i][col], x1, top + px(3), 0xFFF4F8FF);
            }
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
        if (over(px(24), h - px(70), px(200), px(46))) {
            Config.snow = !Config.snow;
            Config.save();
            return;
        }
        for (int i = 0; i < 5; i++) {
            if (!over(buttonX(i) - px(52), h / 2 - px(52), px(104), px(104))) continue;
            Sfx.ui("click");
            switch (i) {
                case 0 -> client.setScreen(new SubScreen(this, 0));
                case 1 -> client.setScreen(new SubScreen(this, 1));
                case 2 -> client.setScreen(new MenuScreen(this));
                case 3 -> client.setScreen(new SubScreen(this, 2));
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
