package dev.claudevisuals;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends BaseScreen {
    private static final String[] TABS = {"Search", "Categories", "Visuals", "Utility", "Configs", "Themes", "Optimization", "HUD", "Cosmetics"};
    private static int tab = 2;
    private final Screen parent;
    private final float[] knob = new float[Config.FEATURES.length];
    private final List<Hit> hits = new ArrayList<>();
    private String query = "";
    private float open, pop;
    private final float[] sel = new float[9];
    private int popup; // 0 нет, 1 Ratio, 2 View model

    private record Hit(int x, int y, int w, int h, Runnable run) { }

    public MenuScreen(Screen parent) {
        this.parent = parent;
        for (int i = 0; i < knob.length; i++) knob[i] = Config.ON[i] ? 1 : 0;
    }

    private boolean opened;
    private int waiting = -1, scroll;

    private void nextLogo() { Config.logoMode = (Config.logoMode + 1) % Config.LOGO_NAMES.length; Config.save(); }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(5, scroll - (int) Math.signum(vertical)));
        return true;
    }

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
        int lift = (int) ((1 - open) * px(30));
        if (Config.style == 2) columns(c, lift);
        else if (Config.style == 1) top(c, lift);
        else side(c, lift);
        pop = ease(pop, popup == 0 ? 0 : 1, 16);
        if (popup != 0) popup(c);
    }

    private String role() { return client.getSession().getUsername().equalsIgnoreCase("pwsdq") ? "owner" : "guest"; }

    private void tabButton(DrawContext c, int i, int x, int y, int bw) {
        sel[i] = ease(sel[i], i == tab ? 1 : 0, 14);
        Draw.rect(c, x, y, bw, px(38), px(10), ((int) (255 * sel[i]) << 24) | 0xFF0000);
        hits.add(new Hit(x, y, bw, px(38), () -> { tab = i; scroll = 0; }));
    }

    private void side(DrawContext c, int lift) {
        int x = w / 2 - px(400), y = h / 2 - px(330) + lift;
        Draw.rect(c, x, y, px(800), px(660), px(24), 0xFF1A1A1A);
        Draw.rect(c, x + px(12), y + px(12), px(220), px(636), px(16), 0xFF222222);
        Draw.logo(c, x + px(92), y + px(14), px(60));
        Draw.text(c, "Restore Visuals", x + px(122), y + px(80), 18, u, 0xFFFFFFFF);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + px(100 + i * 46);
            tabButton(c, i, x + px(24), ty, px(196));
            int color = i == tab ? 0xFFFFFFFF : 0xFF999999;
            tabIcon(c, i, x + px(46), ty + px(19), color);
            Draw.left(c, TABS[i], x + px(66), ty + px(19), 18, u, color);
        }
        String name = client.getSession().getUsername();
        Draw.left(c, name, x + px(28), y + px(560), 18, u, 0xFFFFFFFF);
        Draw.left(c, role(), x + px(28), y + px(595), 18, u, 0xFFFF0000);
        Draw.left(c, TABS[tab], x + px(256), y + px(52), 40, u, 0xFFFFFFFF);
        content(c, x + px(256), y + px(96), px(520), y + px(600));
    }

    private void top(DrawContext c, int lift) {
        int x = w / 2 - px(620), y = h / 2 - px(345) + lift;
        Draw.rect(c, x, y, px(1240), px(690), px(24), 0xFF1A1A1A);
        Draw.logo(c, x + px(490), y + px(8), px(60));
        Draw.left(c, "Restore Visuals", x + px(560), y + px(38), 26, u, 0xFFFFFFFF);
        Draw.left(c, client.getSession().getUsername() + " · " + role(), x + px(24), y + px(38), 18, u, 0xFF999999);
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + px(20 + i * 135);
            tabButton(c, i, tx, y + px(80), px(132));
            Draw.text(c, TABS[i], tx + px(66), y + px(99), 18, u, 0xFFFFFFFF);
        }
        content(c, x + px(24), y + px(138), px(1192), y + px(640));
    }

    private void columns(DrawContext c, int lift) {
        String[] heads = {"Categories", "Visuals", "Utility", "Configs", "Themes", "Optimization", "HUD", "Cosmetics"};
        int x = w / 2 - px(632), y = h / 2 - px(330) + lift;
        for (int k = 0; k < heads.length; k++) {
            int cx = x + px(k * 158), row = y + px(52), skip = scroll;
            Draw.rect(c, cx, y, px(150), px(660), px(14), 0xFF1A1A1A);
            Draw.rect(c, cx + px(6), y + px(6), px(138), px(36), px(10), 0xFFFF0000);
            Draw.text(c, heads[k], cx + px(75), y + px(24), 18, u, 0xFFFFFFFF);
            if (k == 0) {
                Draw.logo(c, cx + px(45), row, px(60));
                Draw.text(c, client.getSession().getUsername(), cx + px(75), row + px(84), 18, u, 0xFFFFFFFF);
                Draw.text(c, role(), cx + px(75), row + px(112), 18, u, 0xFFFF0000);
                Draw.rect(c, cx + px(8), row + px(134), px(134), px(40), px(10), 0xFF333333);
                Draw.text(c, query.isEmpty() ? "Поиск..." : query, cx + px(75), row + px(154), 18, u, 0xFFCCCCCC);
            } else if (k == 3) {
                button(c, "Сброс", cx + px(8), row, px(134), false, this::reset);
            } else if (k == 4) {
                button(c, Config.STYLE_NAMES[Config.style], cx + px(8), row, px(134), true, this::nextStyle);
                for (int i = 0; i < Config.THEMES.length; i++) {
                    int t = i, ox = cx + px(18 + i * 28);
                    Draw.circle(c, ox, row + px(72), px(i == Config.theme ? 15 : 11), Config.THEMES[i]);
                    hits.add(new Hit(ox - px(15), row + px(57), px(30), px(30), () -> { Config.theme = t; Config.save(); }));
                }
                cell(c, 11, cx + px(6), row + px(100), px(138));
                button(c, Config.LOGO_NAMES[Config.logoMode], cx + px(8), row + px(176), px(134), false, this::nextLogo);
            } else {
                for (int i = 0; i < Config.FEATURES.length; i++)
                    if (Config.FEATURES[i][0].equals(heads[k]) && Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase()))
                        row = { if (skip-- > 0) continue; if (row < y + px(580)) row = cell(c, i, cx + px(6), row, px(138)); }
                if (k == 2) button(c, Config.ZONES[Config.zone][1], cx + px(8), row, px(134), false, () -> zoneStep(1));
            }
        }
    }

    private void content(DrawContext c, int cx, int row, int cw, int bottom) {
        if (tab == 0) {
            Draw.rect(c, cx, row, cw, px(44), px(12), 0xFF333333);
            Draw.left(c, query.isEmpty() ? "Начните печатать..." : query, cx + px(18), row + px(22), 18, u, 0xFFCCCCCC);
            row += px(54);
            for (int i = 0; i < Config.FEATURES.length; i++)
                if (row < bottom - px(50) && Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase()))
                    row = feature(c, i, cx, row, cw);
        } else if (tab == 1) {
            for (int i : new int[]{2, 8, 7, 3, 6}) {
                card(c, cx, row, cw, TABS[i], "Открыть");
                hits.add(new Hit(cx, row, cw, px(52), () -> tab = i));
                row += px(58);
            }
        } else if (tab == 4) {
            button(c, "Сбросить настройки", cx, row, cw, false, this::reset);
        } else if (tab == 5) {
            card(c, cx, row, cw, "Стиль меню", "Сейчас: " + Config.STYLE_NAMES[Config.style]);
            hits.add(new Hit(cx, row, cw, px(52), this::nextStyle));
            row += px(66);
            Draw.left(c, "Цвет переключателей", cx + px(4), row + px(10), 18, u, 0xFF999999);
            for (int i = 0; i < Config.THEMES.length; i++) {
                int t = i, ox = cx + px(30 + i * 58), oy = row + px(52);
                if (i == Config.theme) Draw.circle(c, ox, oy, px(27), 0xFFFFFFFF);
                Draw.circle(c, ox, oy, px(22), Config.THEMES[i]);
                hits.add(new Hit(ox - px(27), oy - px(27), px(54), px(54), () -> { Config.theme = t; Config.save(); }));
            }
            feature(c, 11, cx, row + px(92), cw);
            card(c, cx, row + px(148), cw, "Change UI color", "Логотип: " + Config.LOGO_NAMES[Config.logoMode]);
            hits.add(new Hit(cx, row + px(148), cw, px(52), this::nextLogo));
        } else {
            int skip = scroll, total = 0;
            for (int i = 0; i < Config.FEATURES.length; i++)
                if (Config.FEATURES[i][0].equals(TABS[tab])) {
                    total++;
                    if (skip-- > 0 || row > bottom - px(52)) continue;
                    row = feature(c, i, cx, row, cw);
                }
            if (total * px(56) > bottom - px(96)) Draw.left(c, "Крутите колесо мыши", cx, bottom + px(24), 18, u, 0xFF777777);
            if (tab == 3) {
                card(c, cx, row, cw, "Часовой пояс", Config.ZONES[Config.zone][1] + " "
                        + Config.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                button(c, "<", cx + cw - px(120), row + px(4), px(52), false, () -> zoneStep(-1));
                button(c, ">", cx + cw - px(60), row + px(4), px(52), false, () -> zoneStep(1));
            }
        }
    }

    private void nextStyle() { Config.style = (Config.style + 1) % 3; Config.save(); }

    private void zoneStep(int d) {
        Config.zone = Math.floorMod(Config.zone + d, Config.ZONES.length);
        Config.save();
    }

    private void reset() {
        for (int i = 7; i <= 10; i++) Optimizer.apply(i, false);
        java.util.Arrays.fill(Config.ON, false);
        java.util.Arrays.fill(Config.HAND, 0);
        java.util.Arrays.fill(Config.binds, 0);
        Config.ratio = Config.sky = Config.hit = Config.swing = Config.style = Config.theme = 0;
        Config.zone = 1;
        Config.pos.clear();
        Config.deathSound = Config.logoMode = 0;
        Config.snow = true;
        Config.save();
    }

    private void card(DrawContext c, int x, int y, int cw, String title, String sub) {
        Draw.rect(c, x, y, cw, px(52), px(14), over(x, y, cw, px(52)) ? 0xFF3A3A3A : 0xFF2A2A2A);
        Draw.left(c, title, x + px(16), y + px(16), 18, u, 0xFFFFFFFF);
        Draw.left(c, sub, x + px(16), y + px(38), 18, u * 0.9f, 0xFF999999);
    }

    private String value(int i) {
        return i == 2 ? Config.RATIO_NAMES[Config.ratio] : i == 11 ? Config.SKY_NAMES[Config.sky]
                : i == 12 ? Config.HIT_NAMES[Config.hit] : i == 21 ? Config.DEATH_NAMES[Config.deathSound] : Config.SWING_NAMES[Config.swing];
    }

    private void bindBox(DrawContext c, int i, int x, int y, int bw) {
        int key = Config.binds[i];
        String label = waiting == i ? "..." : key == 0 ? "bind" : keyName(key);
        Draw.rect(c, x, y, bw, px(28), px(6), waiting == i ? 0xFFFF0000 : 0xFF444444);
        Draw.text(c, label, x + bw / 2, y + px(14), 18, u * 0.8f, 0xFFFFFFFF);
        hits.add(new Hit(x, y, bw, px(28), () -> waiting = i));
    }

    private static String keyName(int key) {
        String n = GLFW.glfwGetKeyName(key, 0);
        return n != null ? n.toUpperCase() : "K" + key;
    }

    private Runnable action(int i) {
        if (i == 2) return () -> popup = 1;
        if (!Config.toggleable(i)) return () -> popup = i == 21 ? 6 : i - 8;
        return () -> { Config.flip(i); Sfx.ui(Config.ON[i] ? "on" : "off"); };
    }

    private int feature(DrawContext c, int i, int x, int y, int cw) {
        card(c, x, y, cw, Config.FEATURES[i][1], Config.toggleable(i) ? Config.FEATURES[i][2] : "Сейчас: " + value(i));
        if (!Config.toggleable(i)) {
            Draw.left(c, ">", x + cw - px(36), y + px(26), 26, u, 0xFFFFFFFF);
            hits.add(new Hit(x, y, cw, px(52), action(i)));
            return y + px(56);
        }
        knob[i] = ease(knob[i], Config.ON[i] ? 1 : 0, 16);
        Draw.toggle(c, x + cw - px(70), y + px(11), px(56), px(30), knob[i], Config.THEMES[Config.theme]);
        bindBox(c, i, x + cw - px(150), y + px(12), px(70)); // раньше в списке — важнее при клике
        if (i == 3) {
            hits.add(new Hit(x + cw - px(74), y, px(74), px(52), action(i)));
            hits.add(new Hit(x, y, cw - px(74), px(52), () -> popup = 2));
        } else hits.add(new Hit(x, y, cw, px(52), action(i)));
        return y + px(56);
    }

    /** Ячейка для стиля «Столбцы». */
    private int cell(DrawContext c, int i, int x, int y, int cw) {
        String name = Config.FEATURES[i][1];
        Draw.rect(c, x, y, cw, px(62), px(10), 0xFF2A2A2A);
        Draw.text(c, name, x + cw / 2, y + px(16), Draw.width(name, 18, u) > cw - px(6) ? 9 : 18, u, 0xFFFFFFFF);
        if (!Config.toggleable(i)) {
            Draw.text(c, value(i), x + cw / 2, y + px(45), 9, u, 0xFFFF5555);
            hits.add(new Hit(x, y, cw, px(62), action(i)));
        } else {
            knob[i] = ease(knob[i], Config.ON[i] ? 1 : 0, 16);
            Draw.toggle(c, x + px(8), y + px(31), px(50), px(26), knob[i], Config.THEMES[Config.theme]);
            bindBox(c, i, x + cw - px(78), y + px(30), px(70));
            if (i == 3) hits.add(new Hit(x, y, cw, px(28), () -> popup = 2));
            hits.add(new Hit(x, y, cw, px(62), action(i)));
        }
        return y + px(68);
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
        if (popup == 3) { skyPopup(c); return; }
        int x = w / 2 - px(200), y = h / 2 - px(150) + (int) ((1 - pop) * px(24));
        Draw.rect(c, x, y, px(400), px(300), px(20), 0xFF262626);
        Draw.text(c, popup == 1 ? "Ratio" : popup == 2 ? "View model" : popup == 3 ? "SkyBox" : popup == 4 ? "Звуки удара" : popup == 6 ? "Death Sound" : "Swing Animation", w / 2, y + px(30), 26, u, 0xFFFFFFFF);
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
        boolean death = popup == 6;
        String[] names = death ? Config.DEATH_NAMES : Config.HIT_NAMES;
        for (int i = 0; i < names.length; i++) {
            int t = i;
            button(c, names[i], x + px(30), y + px(56 + i * 46), px(340), (death ? Config.deathSound : Config.hit) == i, () -> {
                if (t == 4) Sfx.chooseFile(death);
                else if (death) { Config.deathSound = t; Sfx.death(); }
                else { Config.hit = t; Sfx.hit(); }
                Config.save();
            });
        }
    }

    private void skyPopup(DrawContext c) {
        int x = w / 2 - px(290), y = h / 2 - px(260) + (int) ((1 - pop) * px(24));
        Draw.rect(c, x, y, px(580), px(520), px(20), 0xFF262626);
        Draw.text(c, "SkyBox", w / 2, y + px(30), 26, u, 0xFFFFFFFF);
        for (int i = 0; i < Config.SKY_NAMES.length; i++) {
            int t = i, tx = x + px(20 + (i % 3) * 184), ty = y + px(60 + (i / 3) * 134);
            int tw = px(172), th = px(122);
            if (Config.sky == i) Draw.rect(c, tx - px(4), ty - px(4), tw + px(8), th + px(8), px(14), 0xFFFF0000);
            Draw.rect(c, tx, ty, tw, th, px(10), 0xFF333333);
            if (i >= 5 && i <= 7)
                c.drawTexture(RenderPipelines.GUI_TEXTURED, Draw.id("textures/sky" + (i - 4) + ".png"),
                        tx + px(6), ty + px(6), 0f, 0f, tw - px(12), px(84), 128, 128, 128, 128);
            else if (i > 0 && i < 5) Draw.rect(c, tx + px(6), ty + px(6), tw - px(12), px(84), px(8),
                    0xFF000000 | (i == 4 ? Config.skyRgb : Config.SKY_COLORS[i]));
            else Draw.text(c, i == 0 ? "X" : "+", tx + tw / 2, ty + px(46), 36, u, 0xFFAAAAAA);
            Draw.text(c, Config.SKY_NAMES[i], tx + tw / 2, ty + px(106), 18, u, 0xFFFFFFFF);
            hits.add(new Hit(tx, ty, tw, th, () -> {
                if (t == 8) Sfx.chooseSky();
                else Config.sky = t;
                Config.save();
            }));
        }
        if (Config.sky == 4) {
            String[] ch = {"R", "G", "B"};
            for (int i = 0; i < 3; i++) {
                int shift = 16 - i * 8, v = (Config.skyRgb >> shift) & 255;
                button(c, ch[i] + " " + v, x + px(20 + i * 184), y + px(462), px(172), false, () -> {
                    int next = v >= 255 ? 0 : Math.min(255, v + 17);
                    Config.skyRgb = (Config.skyRgb & ~(255 << shift)) | (next << shift);
                    Config.save();
                });
            }
        }
        hits.add(new Hit(0, 0, w, Math.max(0, y), () -> popup = 0));
        hits.add(new Hit(0, y + px(520), w, h, () -> popup = 0));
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
            case 8 -> {
                for (int d = -1; d <= 1; d += 2) {
                    Draw.rect(c, x + px(d * 6 - 5), y - px(8), px(10), px(6), px(3), col);
                    Draw.rect(c, x + px(d * 5 - 4), y - px(1), px(8), px(5), px(2), col);
                    Draw.rect(c, x + px(d * 3 - 3), y + px(5), px(6), px(4), px(2), col);
                }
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
        if ((tab == 0 || Config.style == 2) && query.length() < 30) query += new String(Character.toChars(input.codepoint()));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (waiting >= 0) { // Esc или Delete убирает бинд
            boolean clear = input.key() == GLFW.GLFW_KEY_ESCAPE || input.key() == GLFW.GLFW_KEY_DELETE;
            Config.binds[waiting] = clear ? 0 : input.key();
            waiting = -1;
            Config.save();
            return true;
        }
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
