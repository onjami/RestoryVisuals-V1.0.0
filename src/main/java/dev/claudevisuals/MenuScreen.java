package dev.claudevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends BaseScreen {
    private static final String[] TABS = {"Search", "Categories", "Visuals", "Utility", "Configs", "Themes", "Optimization", "HUD"};
    private static int tab = 2;
    private final Screen parent;
    private final float[] knob = new float[Config.FEATURES.length];
    private final List<Hit> hits = new ArrayList<>();
    private String query = "";
    private float open, pop;
    private final float[] sel = new float[8];
    private int popup; // 0 нет, 1 Ratio, 2 View model

    private record Hit(int x, int y, int w, int h, Runnable run) { }

    public MenuScreen(Screen parent) {
        this.parent = parent;
        for (int i = 0; i < knob.length; i++) knob[i] = Config.ON[i] ? 1 : 0;
    }

    private boolean opened;

    @Override
    protected void init() {
        if (!opened) Sfx.ui("open");
        opened = true;
    }

    @Override
    protected void draw(DrawContext c) {
        hits.clear();
        c.fill(0, 0, w, h, parent != null ? 0xFF1A1A1A : 0x88000000);
        open = ease(open, 1, 14);
        Draw.alpha = open;
        int x = w / 2 - px(400), y = h / 2 - px(330) + (int) ((1 - open) * px(30));
        Draw.rect(c, x, y, px(800), px(660), px(24), 0xFF1A1A1A);
        Draw.rect(c, x + px(12), y + px(12), px(220), px(636), px(16), 0xFF222222);
        Draw.logo(c, x + px(92), y + px(14), px(60));
        Draw.text(c, "Restore Visuals", x + px(122), y + px(80), 18, u, 0xFFFFFFFF);
        for (int i = 0; i < TABS.length; i++) {
            int t = i, ty = y + px(100 + i * 46);
            sel[i] = ease(sel[i], i == tab ? 1 : 0, 14);
            Draw.rect(c, x + px(24), ty, px(196), px(38), px(10), ((int) (255 * sel[i]) << 24) | 0xFF0000);
            int color = i == tab ? 0xFFFFFFFF : 0xFF999999;
            tabIcon(c, i, x + px(46), ty + px(19), color);
            Draw.left(c, TABS[i], x + px(66), ty + px(19), 18, u, color);
            hits.add(new Hit(x + px(24), ty, px(196), px(38), () -> tab = t));
        }

        String name = client.getSession().getUsername();
        boolean owner = name.equalsIgnoreCase("pwsdq");
        String role = owner ? "owner" : "guest";
        Draw.left(c, name, x + px(28), y + px(516), 18, u, 0xFFFFFFFF);
        int bw = Draw.width(role, 18, u) + px(20);
        Draw.rect(c, x + px(28), y + px(546), bw, px(26), px(13), owner ? 0xFFE0A020 : 0x55FFFFFF);
        Draw.text(c, role, x + px(28) + bw / 2, y + px(559), 18, u, 0xFFFFFFFF);

        int cx = x + px(256), cw = px(520);
        Draw.left(c, TABS[tab], cx, y + px(52), 40, u, 0xFFFFFFFF);
        int row = y + px(96);
        switch (tab) {
            case 0 -> {
                Draw.rect(c, cx, row, cw, px(46), px(16), 0x26FFFFFF);
                Draw.left(c, query.isEmpty() ? "Начните печатать..." : query, cx + px(18), row + px(23), 18, u,
                        query.isEmpty() ? 0x80FFFFFF : 0xFFFFFFFF);
                row += px(58);
                for (int i = 0; i < Config.FEATURES.length; i++)
                    if (row < y + px(520) && Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase())) row = feature(c, i, cx, row, cw);
            }
            case 1 -> {
                for (int i : new int[]{2, 7, 3, 6}) {
                    int t = i;
                    card(c, cx, row, cw, TABS[i], i == 2 ? "Внешний вид" : i == 3 ? "Информация" : i == 7 ? "Панели на экране" : "Производительность");
                    hits.add(new Hit(cx, row, cw, px(60), () -> tab = t));
                    row += px(70);
                }
            }
            case 2, 3, 6, 7 -> {
                for (int i = 0; i < Config.FEATURES.length; i++)
                    if (Config.FEATURES[i][0].equals(TABS[tab])) row = feature(c, i, cx, row, cw);
                if (tab == 3) {
                    var now = Config.now();
                    card(c, cx, row, cw, "Часовой пояс", Config.ZONES[Config.zone][1] + ", UTC"
                            + now.format(DateTimeFormatter.ofPattern("xxx")) + ", " + now.format(DateTimeFormatter.ofPattern("HH:mm")));
                    for (int d : new int[]{-1, 1}) {
                        int bx = cx + cw - px(d < 0 ? 108 : 56), by = row + px(12), sz = px(44);
                        Draw.rect(c, bx, by, sz, sz, sz / 2, over(bx, by, sz, sz) ? 0x55FFFFFF : 0x2AFFFFFF);
                        Draw.text(c, d < 0 ? "‹" : "›", bx + sz / 2, by + sz / 2 - px(2), 40, u, 0xFFFFFFFF);
                        hits.add(new Hit(bx, by, sz, sz, () -> { Config.zone = Math.floorMod(Config.zone + d, Config.ZONES.length); Config.save(); }));
                    }
                }
            }
            case 4 -> {
                card(c, cx, row, cw, "Сбросить настройки", "Нажмите: всё вернётся по умолчанию");
                hits.add(new Hit(cx, row, cw, px(60), () -> {
                    for (int i = 7; i <= 10; i++) Optimizer.apply(i, false);
                    java.util.Arrays.fill(Config.ON, false);
                    Config.ratio = 0;
                    Config.sky = 0;
                    Config.hit = 0;
                    Config.swing = 0;
                    Config.pos.clear();
                    java.util.Arrays.fill(Config.HAND, 0);
                    Config.zone = 1;
                    Config.theme = 0;
                    Config.save();
                }));
            }
            case 5 -> {
                card(c, cx, row, cw, "Цвет переключателей", "");
                for (int i = 0; i < Config.THEMES.length; i++) {
                    int t = i, ox = cx + px(34 + i * 58), oy = row + px(112);
                    if (i == Config.theme) Draw.circle(c, ox, oy, px(27), 0xFFFFFFFF);
                    Draw.circle(c, ox, oy, px(22), Config.THEMES[i]);
                    hits.add(new Hit(ox - px(27), oy - px(27), px(54), px(54), () -> { Config.theme = t; Config.save(); }));
                }
                feature(c, 11, cx, row + px(160), cw);
            }
            default -> { }
        }
        pop = ease(pop, popup == 0 ? 0 : 1, 16);
        if (popup != 0) popup(c);
    }

    private void card(DrawContext c, int x, int y, int cw, String title, String sub) {
        Draw.rect(c, x, y, cw, px(60), px(20), over(x, y, cw, px(60)) ? 0x2EFFFFFF : 0x1CFFFFFF);
        Draw.left(c, title, x + px(18), y + px(19), 18, u * 1.1f, 0xFFFFFFFF);
        Draw.left(c, sub, x + px(18), y + px(42), 18, u * 0.9f, 0x99FFFFFF);
    }

    private int feature(DrawContext c, int i, int x, int y, int cw) {
        card(c, x, y, cw, Config.FEATURES[i][1], i == 2 ? "Сейчас: " + Config.RATIO_NAMES[Config.ratio]
                : i == 11 ? "Сейчас: " + Config.SKY_NAMES[Config.sky]
                : i == 12 ? "Сейчас: " + Config.HIT_NAMES[Config.hit]
                : i == 13 ? "Сейчас: " + Config.SWING_NAMES[Config.swing] : Config.FEATURES[i][2]);
        if (i == 2 || (i >= 11 && i <= 13)) {
            Draw.left(c, "›", x + cw - px(40), y + px(30), 36, u, 0xFFFFFFFF);
            hits.add(new Hit(x, y, cw, px(60), () -> popup = i == 2 ? 1 : i - 8));
            return y + px(66);
        }
        knob[i] = ease(knob[i], Config.ON[i] ? 1 : 0, 16);
        Draw.toggle(c, x + cw - px(82), y + px(13), px(62), px(34), knob[i], Config.THEMES[Config.theme]);
        Runnable flip = () -> {
            Config.ON[i] = !Config.ON[i];
            Sfx.ui(Config.ON[i] ? "on" : "off");
            if (i >= 7) Optimizer.apply(i, Config.ON[i]);
            Config.save();
        };
        if (i == 3) { // переключатель отдельно, остальная карточка открывает настройки
            hits.add(new Hit(x + cw - px(90), y, px(90), px(60), flip));
            hits.add(new Hit(x, y, cw - px(90), px(60), () -> popup = 2));
        } else hits.add(new Hit(x, y, cw, px(60), flip));
        return y + px(66);
    }

    private void button(DrawContext c, String label, int x, int y, int bw, boolean active, Runnable run) {
        Draw.rect(c, x, y, bw, px(44), px(10), active ? 0xFFFF0000 : over(x, y, bw, px(44)) ? 0xFF4A4A4A : 0xFF333333);
        Draw.text(c, label, x + bw / 2, y + px(22), 18, u, 0xFFFFFFFF);
        hits.add(new Hit(x, y, bw, px(44), run));
    }

    private void popup(DrawContext c) {
        hits.clear(); // пока окно открыто, меню под ним не нажимается
        Draw.alpha = pop;
        c.fill(0, 0, w, h, 0x99000000);
        int x = w / 2 - px(200), y = h / 2 - px(150) + (int) ((1 - pop) * px(24));
        Draw.rect(c, x, y, px(400), px(300), px(20), 0xFF262626);
        Draw.text(c, popup == 1 ? "Ratio" : popup == 2 ? "View model" : popup == 3 ? "SkyBox" : popup == 4 ? "Звуки удара" : "Swing Animation", w / 2, y + px(30), 26, u, 0xFFFFFFFF);
        if (popup == 1) {
            for (int i = 0; i < Config.RATIO_NAMES.length; i++) {
                int t = i;
                button(c, Config.RATIO_NAMES[i], x + px(40), y + px(64 + i * 54), px(320), Config.ratio == i,
                        () -> { Config.ratio = t; Config.save(); popup = 0; });
            }
        } else if (popup == 5) {
            for (int i = 0; i < Config.SWING_NAMES.length; i++) {
                int t = i;
                button(c, Config.SWING_NAMES[i], x + px(40), y + px(64 + i * 54), px(320), Config.swing == i,
                        () -> { Config.swing = t; Config.save(); popup = 0; });
            }
        } else if (popup >= 3) {
            chooser(c, x, y);
        } else {
            String[] names = {"X", "Y", "Z"};
            for (int i = 0; i < 3; i++) {
                int t = i, ry = y + px(64 + i * 54);
                button(c, "-", x + px(40), ry, px(60), false, () -> hand(t, -0.05f));
                Draw.text(c, names[i] + ": " + Math.round(Config.HAND[i] * 100), w / 2, ry + px(22), 18, u, 0xFFFFFFFF);
                button(c, "+", x + px(300), ry, px(60), false, () -> hand(t, 0.05f));
            }
            button(c, "Сброс", x + px(40), y + px(232), px(150), false,
                    () -> { java.util.Arrays.fill(Config.HAND, 0); Config.save(); });
            button(c, "Готово", x + px(210), y + px(232), px(150), true, () -> popup = 0);
        }
        hits.add(new Hit(0, 0, w, Math.max(0, y), () -> popup = 0));
        hits.add(new Hit(0, y + px(300), w, h, () -> popup = 0));
    }

    private void chooser(DrawContext c, int x, int y) {
        boolean sky = popup == 3;
        String[] names = sky ? Config.SKY_NAMES : Config.HIT_NAMES;
        for (int i = 0; i < names.length; i++) {
            int t = i, by = y + px(56 + i * 36);
            boolean active = (sky ? Config.sky : Config.hit) == i;
            Draw.rect(c, x + px(30), by, px(340), px(32), px(8), active ? 0xFFFF0000 : 0xFF333333);
            Draw.text(c, names[i], w / 2, by + px(16), 18, u, 0xFFFFFFFF);
            if (sky && i > 0) Draw.rect(c, x + px(36), by + px(4), px(24), px(24), px(4),
                    0xFF000000 | (i == 4 ? Config.skyRgb : Config.SKY_COLORS[i]));
            hits.add(new Hit(x + px(30), by, px(340), px(32), () -> {
                if (sky) Config.sky = t;
                else if (t == 4) Sfx.chooseFile();
                else { Config.hit = t; Sfx.hit(); }
                Config.save();
            }));
        }
        if (sky && Config.sky == 4) { // свой цвет: нажатие прибавляет канал по кругу
            String[] ch = {"R", "G", "B"};
            for (int i = 0; i < 3; i++) {
                int shift = 16 - i * 8, v = (Config.skyRgb >> shift) & 255;
                button(c, ch[i] + " " + v, x + px(30 + i * 115), y + px(244), px(110), false, () -> {
                    int next = v >= 255 ? 0 : Math.min(255, v + 17);
                    Config.skyRgb = (Config.skyRgb & ~(255 << shift)) | (next << shift);
                    Config.save();
                });
            }
        }
    }

    private void hand(int axis, float step) {
        Config.HAND[axis] = Math.max(-1, Math.min(1, Config.HAND[axis] + step));
        Config.save();
    }

    private void tabIcon(DrawContext c, int i, int x, int y, int col) {
        int bg = i == tab ? 0xFFFF0000 : 0xFF222222;
        switch (i) {
            case 0 -> {
                Draw.circle(c, x - px(2), y - px(2), px(7), col);
                Draw.circle(c, x - px(2), y - px(2), px(4), bg);
                for (int d = px(3); d <= px(8); d++) Draw.rect(c, x + d, y + d, px(3), px(3), 1, col);
            }
            case 1 -> {
                for (int a : new int[]{-8, 1}) for (int b : new int[]{-8, 1})
                    Draw.rect(c, x + px(a), y + px(b), px(7), px(7), px(2), col);
            }
            case 2 -> {
                Draw.rect(c, x - px(10), y - px(6), px(20), px(12), px(6), col);
                Draw.circle(c, x, y, px(3), bg);
            }
            case 3 -> {
                for (int j = -1; j <= 1; j++) {
                    Draw.rect(c, x - px(9), y + px(j * 6 - 1), px(18), px(2), 1, col);
                    Draw.circle(c, x + px(j == 0 ? 4 : -4), y + px(j * 6), px(3), col);
                }
            }
            case 4 -> {
                Draw.rect(c, x - px(7), y - px(9), px(14), px(18), px(3), col);
                for (int j = -1; j <= 1; j++) Draw.rect(c, x - px(4), y + px(j * 5 - 1), px(8), px(2), 1, bg);
            }
            case 5 -> {
                Draw.circle(c, x, y - px(5), px(4), col);
                Draw.circle(c, x - px(5), y + px(4), px(4), col);
                Draw.circle(c, x + px(5), y + px(4), px(4), col);
            }
            case 7 -> {
                Draw.rect(c, x - px(10), y - px(8), px(20), px(13), px(3), col);
                Draw.rect(c, x - px(7), y - px(5), px(14), px(7), 1, bg);
                Draw.rect(c, x - px(6), y + px(7), px(12), px(3), 1, col);
            }
            default -> {
                for (int d = 0; d <= px(10); d++) {
                    c.fill(x + px(3) - d / 2, y - px(10) + d, x + px(6) - d / 2, y - px(9) + d, col);
                    c.fill(x + px(1) - d / 2, y + d, x + px(4) - d / 2, y + d + 1, col);
                }
                Draw.rect(c, x - px(4), y - px(1), px(10), px(3), 1, col);
            }
        }
    }

    @Override
    protected void click() {
        for (Hit hit : hits)
            if (over(hit.x, hit.y, hit.w, hit.h)) { Sfx.ui("click"); hit.run.run(); return; }
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (tab == 0 && query.length() < 30) query += new String(Character.toChars(input.codepoint()));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE && popup != 0) { popup = 0; return true; }
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
