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
        scroll = Math.max(0, Math.min(20, scroll - (int) Math.signum(vertical)));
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
        Draw.rect(c, x, y, bw, px(38), px(10), ((int) (255 * sel[i]) << 24) | Config.accentRgb());
        hits.add(new Hit(x, y, bw, px(38), () -> { tab = i; scroll = 0; }));
    }

    private record Entry(String title, String desc, int feature, Runnable run) { }

    private static final int[] ORDER = {2, 7, 8, 3, 6, 5, 4};

    private int count(int t) {
        int n = 0;
        for (String[] f : Config.FEATURES) if (f[0].equals(TABS[t])) n++;
        return n;
    }

    private Entry entry(int i) {
        return new Entry(Config.FEATURES[i][1], Config.toggleable(i) ? Config.FEATURES[i][2] : "Сейчас: " + value(i), i, action(i));
    }

    private void side(DrawContext c, int lift) {
        if (tab < 2) tab = 2;
        int x = w / 2 - px(450), y = h / 2 - px(310) + lift;
        Draw.panel(c, x, y, px(900), px(600), px(22), 0.34f, 0xD8);
        // боковая колонка с логотипом
        Draw.rect(c, x + px(8), y + px(8), px(232), px(584), px(16), 0x30000000);
        Draw.rect(c, x + px(16), y + px(16), px(216), px(54), px(12), 0x40000000);
        Draw.logo(c, x + px(34), y + px(22), px(42));
        Draw.left(c, "Restore Visuals", x + px(84), y + px(43), 18, u, 0xFFFFFFFF);
        int ty = y + px(86);
        for (int k = 0; k < ORDER.length; k++) {
            int i = ORDER[k];
            if (k == 0 || k == 5) {
                if (k == 0) Draw.rect(c, x + px(18), ty, px(212), px(36), px(9), 0x22FFFFFF);
                Draw.rect(c, x + px(30), ty + px(11), px(14), px(14), px(4), Config.accent());
                Draw.left(c, k == 0 ? "Modules" : "Client", x + px(56), ty + px(18), 18, u, 0xFFFFFFFF);
                ty += px(42);
            }
            sel[i] = ease(sel[i], i == tab && query.isEmpty() ? 1 : 0, 14);
            Draw.rect(c, x + px(44), ty, px(186), px(36), px(9), ((int) (90 * sel[i]) << 24) | Config.accentRgb());
            c.fill(x + px(34), ty, x + px(34) + 2, ty + px(36), 0x40FFFFFF); // линия ветки
            int color = i == tab && query.isEmpty() ? 0xFFFFFFFF : 0xFFC4B8B2;
            tabIcon(c, i, x + px(62), ty + px(18), color);
            Draw.left(c, TABS[i], x + px(82), ty + px(18), 18, u, color);
            int n = count(i);
            if (n > 0) Draw.left(c, "" + n, x + px(206), ty + px(18), 18, u, 0xFF9A8C84);
            hits.add(new Hit(x + px(18), ty, px(212), px(36), () -> { tab = i; scroll = 0; query = ""; }));
            ty += px(40);
        }
        // верхняя строка: поиск, ник, роль
        int cx = x + px(254);
        Draw.rect(c, cx, y + px(16), px(470), px(40), px(10), 0x40000000);
        Draw.circle(c, cx + px(22), y + px(35), px(7), 0xFF9A8C84);
        Draw.circle(c, cx + px(22), y + px(35), px(4), 0xFF2A201C);
        Draw.left(c, query.isEmpty() ? "Поиск..." : query, cx + px(42), y + px(36), 18, u, query.isEmpty() ? 0xFF9A8C84 : 0xFFFFFFFF);
        String name = client.getSession().getUsername();
        int av = x + px(866);
        Draw.circle(c, av, y + px(36), px(20), Config.accent());
        Draw.text(c, name.substring(0, 1).toUpperCase(), av, y + px(36), 18, u, 0xFFFFFFFF);
        Draw.left(c, name, av - px(30) - Draw.width(name, 18, u), y + px(27), 18, u, 0xFFFFFFFF);
        Draw.left(c, role().toUpperCase(), av - px(30) - Draw.width(role().toUpperCase(), 14, u), y + px(47), 14, u, 0xFF9A8C84);

        var list = new ArrayList<Entry>();
        for (int i = 0; i < Config.FEATURES.length; i++) {
            boolean show = query.isEmpty() ? Config.FEATURES[i][0].equals(TABS[tab])
                    : Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase());
            if (show) list.add(entry(i));
        }
        if (query.isEmpty()) {
            if (tab == 5) {
                list.add(0, new Entry("Стиль меню", "Сейчас: " + Config.STYLE_NAMES[Config.style], -1, this::nextStyle));
                list.add(1, new Entry("Change UI color", "Сейчас: " + Config.LOGO_NAMES[Config.logoMode], -1, this::nextLogo));
                list.add(2, new Entry("Шрифт", Config.smoothFont ? "Сейчас: гладкий" : "Сейчас: Minecraft", -1,
                        () -> { Config.smoothFont = !Config.smoothFont; Config.save(); }));
            }
            if (tab == 4) list.add(new Entry("Сбросить всё", "Вернуть настройки по умолчанию", -1, this::reset));
            if (tab == 3) list.add(new Entry("Часовой пояс", Config.ZONES[Config.zone][1] + " "
                    + Config.now().format(DateTimeFormatter.ofPattern("HH:mm")), -1, () -> zoneStep(1)));
        }
        scroll = Math.max(0, Math.min(scroll, (list.size() + 1) / 2 - 5));
        for (int n = scroll * 2; n < Math.min(list.size(), scroll * 2 + 10); n++) {
            int slot = n - scroll * 2;
            tile(c, list.get(n), cx + px((slot % 2) * 320), y + px(70 + (slot / 2) * 103));
        }
    }

    private void tile(DrawContext c, Entry e, int x, int y) {
        int tw = px(310), th = px(94), i = e.feature;
        boolean toggle = i >= 0 && Config.toggleable(i), on = toggle && Config.ON[i];
        Draw.rect(c, x, y, tw, th, px(12), on ? 0x50000000 | Config.accentRgb() : over(x, y, tw, th) ? 0x28FFFFFF : 0x12FFFFFF);
        Draw.left(c, e.title, x + px(14), y + px(20), 18, u, on ? 0xFFFFFFFF : 0xFFD8CCC6);
        String line = "";
        int row = 0;
        for (String word : e.desc.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (Draw.width(next, 14, u) > tw - px(100) && !line.isEmpty()) {
                if (row == 0) Draw.left(c, line, x + px(14), y + px(48), 14, u, 0xFF9A8C84);
                row++;
                line = word;
            } else line = next;
        }
        if (row < 2) Draw.left(c, line, x + px(14), y + px(48 + row * 20), 14, u, 0xFF9A8C84);
        if (toggle) {
            knob[i] = ease(knob[i], on ? 1 : 0, 16);
            int ox = x + tw - px(22), oy = y + px(21);
            Draw.rect(c, ox - px(11), oy - px(11), px(22), px(22), px(8), 0x60000000);
            if (knob[i] > 0.02f) {
                int r = Math.round(px(11) * knob[i]);
                Draw.rect(c, ox - r, oy - r, r * 2, r * 2, px(8), Config.accent());
                Draw.circle(c, ox, oy, Math.round(px(4) * knob[i]), 0xFFFFFFFF);
            }
            if (settings(i) != null) { // значок настроек: четыре уголка
                int gx = x + tw - px(52), a = px(8), t = Math.max(1, px(2)), g = px(3);
                for (int dx : new int[]{-1, 1}) for (int dy : new int[]{-1, 1}) {
                    c.fill(Math.min(gx + dx * g, gx + dx * a), oy + dy * g, Math.max(gx + dx * g, gx + dx * a), oy + dy * g + t, 0xFFB8AAA2);
                    c.fill(gx + dx * g, Math.min(oy + dy * g, oy + dy * a), gx + dx * g + t, Math.max(oy + dy * g, oy + dy * a), 0xFFB8AAA2);
                }
            }
            bindBox(c, i, x + tw - px(70), y + th - px(34), px(60));
            if (settings(i) != null) {
                hits.add(new Hit(x + tw - px(38), y, px(38), px(40), e.run));
                hits.add(new Hit(x, y, tw, th, settings(i)));
                return;
            }
        } else if (i >= 0) Draw.left(c, ">", x + tw - px(26), y + px(21), 26, u, 0xFFD8CCC6);
        hits.add(new Hit(x, y, tw, th, e.run));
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
            Draw.rect(c, cx + px(6), y + px(6), px(138), px(36), px(10), Config.accent());
            Draw.text(c, heads[k], cx + px(75), y + px(24), 18, u, 0xFFFFFFFF);
            if (k == 0) {
                Draw.logo(c, cx + px(45), row, px(60));
                Draw.text(c, client.getSession().getUsername(), cx + px(75), row + px(84), 18, u, 0xFFFFFFFF);
                Draw.text(c, role(), cx + px(75), row + px(112), 18, u, Config.accent());
                Draw.rect(c, cx + px(8), row + px(134), px(134), px(40), px(10), 0xFF333333);
                Draw.text(c, query.isEmpty() ? "Поиск..." : query, cx + px(75), row + px(154), 18, u, 0xFFCCCCCC);
            } else if (k == 3) {
                button(c, "Сброс", cx + px(8), row, px(134), false, this::reset);
            } else if (k == 4) {
                button(c, Config.STYLE_NAMES[Config.style], cx + px(8), row, px(134), true, this::nextStyle);
                cell(c, 11, cx + px(6), row + px(104), px(138));
                cell(c, 23, cx + px(6), row + px(172), px(138));
                button(c, Config.LOGO_NAMES[Config.logoMode], cx + px(8), row + px(52), px(134), false, this::nextLogo);
            } else {
                for (int i = 0; i < Config.FEATURES.length; i++)
                    if (Config.FEATURES[i][0].equals(heads[k]) && Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase()))
                        { if (skip-- > 0) continue; if (row < y + px(580)) row = cell(c, i, cx + px(6), row, px(138)); }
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
            feature(c, 11, cx, row + px(56), cw);
            feature(c, 23, cx, row + px(168), cw);
            card(c, cx, row + px(112), cw, "Change UI color", "Цвет: " + Config.LOGO_NAMES[Config.logoMode]);
            hits.add(new Hit(cx, row + px(112), cw, px(52), this::nextLogo));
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
        Config.deathSound = Config.logoMode = Config.particle = Config.jumpColor = 0;
        Config.wingColor = 1;
        Config.fogColor = 6;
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
                : i == 12 ? Config.HIT_NAMES[Config.hit] : i == 21 ? Config.DEATH_NAMES[Config.deathSound] : i == 27 ? Config.PARTICLE_NAMES[Config.particle] : Config.SWING_NAMES[Config.swing];
    }

    private void bindBox(DrawContext c, int i, int x, int y, int bw) {
        int key = Config.binds[i];
        String label = waiting == i ? "..." : key == 0 ? "bind" : keyName(key);
        Draw.rect(c, x, y, bw, px(28), px(6), waiting == i ? Config.accent() : 0xFF444444);
        Draw.text(c, label, x + bw / 2, y + px(14), 18, u * 0.8f, 0xFFFFFFFF);
        hits.add(new Hit(x, y, bw, px(28), () -> waiting = i));
    }

    private static String keyName(int key) {
        String n = GLFW.glfwGetKeyName(key, 0);
        return n != null ? n.toUpperCase() : "K" + key;
    }

    private Runnable action(int i) {
        if (i == 2) return () -> popup = 1;
        if (!Config.toggleable(i)) return () -> popup = i == 27 ? 8 : i == 21 ? 6 : i - 8;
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
        Draw.toggle(c, x + cw - px(70), y + px(11), px(56), px(30), knob[i], Config.accent());
        bindBox(c, i, x + cw - px(150), y + px(12), px(70)); // раньше в списке — важнее при клике
        if (settings(i) != null) {
            hits.add(new Hit(x + cw - px(74), y, px(74), px(52), action(i)));
            hits.add(new Hit(x, y, cw - px(74), px(52), settings(i)));
        } else hits.add(new Hit(x, y, cw, px(52), action(i)));
        return y + px(56);
    }

    /** Ячейка для стиля «Столбцы». */
    private int cell(DrawContext c, int i, int x, int y, int cw) {
        String name = Config.FEATURES[i][1];
        Draw.rect(c, x, y, cw, px(62), px(10), 0xFF2A2A2A);
        Draw.text(c, name, x + cw / 2, y + px(16), Draw.width(name, 18, u) > cw - px(6) ? 9 : 18, u, 0xFFFFFFFF);
        if (!Config.toggleable(i)) {
            Draw.text(c, value(i), x + cw / 2, y + px(45), 9, u, Config.accent());
            hits.add(new Hit(x, y, cw, px(62), action(i)));
        } else {
            knob[i] = ease(knob[i], Config.ON[i] ? 1 : 0, 16);
            Draw.toggle(c, x + px(8), y + px(31), px(50), px(26), knob[i], Config.accent());
            bindBox(c, i, x + cw - px(78), y + px(30), px(70));
            if (settings(i) != null) hits.add(new Hit(x, y, cw, px(28), settings(i)));
            hits.add(new Hit(x, y, cw, px(62), action(i)));
        }
        return y + px(68);
    }

    private void button(DrawContext c, String label, int x, int y, int bw, boolean active, Runnable run) {
        Draw.rect(c, x, y, bw, px(44), px(10), active ? Config.accent() : over(x, y, bw, px(44)) ? 0xFF4A4A4A : 0xFF333333);
        Draw.text(c, label, x + bw / 2, y + px(22), 18, u, 0xFFFFFFFF);
        hits.add(new Hit(x, y, bw, px(44), run));
    }

    private void popup(DrawContext c) {
        hits.clear(); // пока окно открыто, меню под ним не нажимается
        Draw.alpha = pop;
        c.fill(0, 0, w, h, 0x99000000);
        if (popup == 3) { skyPopup(c); return; }
        if (popup >= 7) { picker(c); return; }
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

    private int colorTarget;

    /** Есть ли у функции отдельное окно настроек (клик по карточке). */
    private Runnable settings(int i) {
        if (i == 3) return () -> popup = 2;
        if (i == 20 || i == 24 || i == 28) return () -> { colorTarget = i; popup = 7; };
        return null;
    }

    private void picker(DrawContext c) {
        int x = w / 2 - px(200), y = h / 2 - px(150) + (int) ((1 - pop) * px(24));
        Draw.rect(c, x, y, px(400), px(300), px(20), 0xFF262626);
        if (popup == 8) {
            Draw.text(c, "Air Particles", w / 2, y + px(30), 26, u, 0xFFFFFFFF);
            for (int i = 0; i < 4; i++) {
                int t = i;
                button(c, Config.PARTICLE_NAMES[i], x + px(40), y + px(64 + i * 54), px(320), Config.particle == i,
                        () -> { Config.particle = t; Config.save(); popup = 0; });
            }
        } else {
            Draw.text(c, colorTarget == 20 ? "Цвет крыльев" : colorTarget == 24 ? "Цвет кругов" : "Цвет тумана",
                    w / 2, y + px(30), 26, u, 0xFFFFFFFF);
            int current = colorTarget == 20 ? Config.wingColor : colorTarget == 24 ? Config.jumpColor : Config.fogColor;
            for (int i = 0; i < 9; i++) {
                int t = i, bx = x + px(20 + (i % 3) * 122), by = y + px(60 + (i / 3) * 76);
                if (current == i) Draw.rect(c, bx - px(4), by - px(4), px(124), px(74), px(14), 0xFFFFFFFF);
                Draw.rect(c, bx, by, px(116), px(66), px(12), 0xFF333333);
                Draw.rect(c, bx + px(8), by + px(8), px(100), px(26), px(8), 0xFF000000 | Config.color(i));
                Draw.text(c, Config.COLOR_NAMES[i], bx + px(58), by + px(50), 18, u * 0.8f, 0xFFFFFFFF);
                hits.add(new Hit(bx, by, px(116), px(66), () -> {
                    if (colorTarget == 20) Config.wingColor = t;
                    else if (colorTarget == 24) Config.jumpColor = t;
                    else Config.fogColor = t;
                    Config.save();
                }));
            }
        }
        hits.add(new Hit(0, 0, w, Math.max(0, y), () -> popup = 0));
        hits.add(new Hit(0, y + px(300), w, h, () -> popup = 0));
    }

    private void skyPopup(DrawContext c) {
        int x = w / 2 - px(290), y = h / 2 - px(260) + (int) ((1 - pop) * px(24));
        Draw.rect(c, x, y, px(580), px(520), px(20), 0xFF262626);
        Draw.text(c, "SkyBox", w / 2, y + px(30), 26, u, 0xFFFFFFFF);
        for (int i = 0; i < Config.SKY_NAMES.length; i++) {
            int t = i, tx = x + px(20 + (i % 3) * 184), ty = y + px(60 + (i / 3) * 134);
            int tw = px(172), th = px(122);
            if (Config.sky == i) Draw.rect(c, tx - px(4), ty - px(4), tw + px(8), th + px(8), px(14), Config.accent());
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
        int bg = i == tab ? Config.accent() : 0xFF222222;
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
        if ((tab == 0 || Config.style != 1) && query.length() < 30) query += new String(Character.toChars(input.codepoint()));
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
