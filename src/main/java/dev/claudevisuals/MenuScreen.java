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
    private static final String[] TABS = {"Search", "Categories", "Visuals", "Utility", "Configs", "Themes"};
    private static int tab = 2;
    private final Screen parent;
    private final float[] knob = new float[Config.FEATURES.length];
    private final List<Hit> hits = new ArrayList<>();
    private String query = "";
    private float open, pill = -1;

    private record Hit(int x, int y, int w, int h, Runnable run) { }

    public MenuScreen(Screen parent) {
        this.parent = parent;
        for (int i = 0; i < knob.length; i++) knob[i] = Config.ON[i] ? 1 : 0;
    }

    @Override
    protected void before(DrawContext c) {
        if (parent == null) c.applyBlur(); // настоящее размытие мира
    }

    @Override
    protected void draw(DrawContext c) {
        hits.clear();
        if (parent != null) background(c);
        open = ease(open, 1, 14);
        Draw.alpha = open;
        boolean bd = parent != null;
        int x = w / 2 - px(400), y = h / 2 - px(260) + (int) ((1 - open) * px(30));
        Draw.glass(c, x, y, px(800), px(520), px(36), 0x8C08080C, bd);
        Draw.rect(c, x + px(12), y + px(12), px(220), px(496), px(26), 0x1CFFFFFF);
        Draw.logo(c, x + px(22), y + px(24), px(52));
        Draw.left(c, "Claude Visuals", x + px(80), y + px(50), 18, u * 1.1f, 0xFFFFFFFF);

        pill = pill < 0 ? tab : ease(pill, tab, 16);
        Draw.rect(c, x + px(22), y + (int) ((96 + pill * 50) * u), px(200), px(44), px(16), 0x33FFFFFF);
        for (int i = 0; i < TABS.length; i++) {
            int t = i, ty = y + px(96 + i * 50);
            Draw.left(c, TABS[i], x + px(42), ty + px(22), 18, u * 1.15f, i == tab ? 0xFFFFFFFF : 0x99FFFFFF);
            hits.add(new Hit(x + px(22), ty, px(200), px(44), () -> tab = t));
        }

        String name = client.getSession().getUsername();
        boolean owner = name.equalsIgnoreCase("pwsdq");
        String role = owner ? "owner" : "guest";
        float ps = Math.max(1, Math.round(2 * u));
        Draw.pixel(c, name, x + px(28), y + px(436), ps, 0xFFFFFFFF);
        int bw = Draw.width(role, 18, u) + px(20);
        Draw.rect(c, x + px(28), y + px(466), bw, px(26), px(13), owner ? 0xFFE0A020 : 0x55FFFFFF);
        Draw.text(c, role, x + px(28) + bw / 2, y + px(479), 18, u, 0xFFFFFFFF);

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
                    if (Config.FEATURES[i][1].toLowerCase().contains(query.toLowerCase())) row = feature(c, i, cx, row, cw);
            }
            case 1 -> {
                for (int i = 2; i <= 3; i++) {
                    int t = i;
                    card(c, cx, row, cw, TABS[i], i == 2 ? "Элементы на экране" : "Полезная информация и время");
                    hits.add(new Hit(cx, row, cw, px(68), () -> tab = t));
                    row += px(78);
                }
            }
            case 2, 3 -> {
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
                hits.add(new Hit(cx, row, cw, px(68), () -> {
                    java.util.Arrays.fill(Config.ON, false);
                    Config.zone = 1;
                    Config.theme = 0;
                    Config.save();
                }));
            }
            default -> {
                card(c, cx, row, cw, "Цвет переключателей", "");
                for (int i = 0; i < Config.THEMES.length; i++) {
                    int t = i, ox = cx + px(34 + i * 58), oy = row + px(112);
                    if (i == Config.theme) Draw.circle(c, ox, oy, px(27), 0xFFFFFFFF);
                    Draw.circle(c, ox, oy, px(22), Config.THEMES[i]);
                    hits.add(new Hit(ox - px(27), oy - px(27), px(54), px(54), () -> { Config.theme = t; Config.save(); }));
                }
            }
        }
    }

    private void card(DrawContext c, int x, int y, int cw, String title, String sub) {
        Draw.rect(c, x, y, cw, px(68), px(20), over(x, y, cw, px(68)) ? 0x2EFFFFFF : 0x1CFFFFFF);
        Draw.left(c, title, x + px(18), y + px(23), 18, u * 1.1f, 0xFFFFFFFF);
        Draw.left(c, sub, x + px(18), y + px(48), 18, u * 0.9f, 0x99FFFFFF);
    }

    private int feature(DrawContext c, int i, int x, int y, int cw) {
        card(c, x, y, cw, Config.FEATURES[i][1], Config.FEATURES[i][2]);
        knob[i] = ease(knob[i], Config.ON[i] ? 1 : 0, 16);
        Draw.toggle(c, x + cw - px(82), y + px(18), px(62), px(34), knob[i], Config.THEMES[Config.theme]);
        hits.add(new Hit(x, y, cw, px(68), () -> { Config.ON[i] = !Config.ON[i]; Config.save(); }));
        return y + px(78);
    }

    @Override
    protected void click() {
        for (Hit hit : hits)
            if (over(hit.x, hit.y, hit.w, hit.h)) { hit.run.run(); return; }
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (tab == 0 && query.length() < 30) query += new String(Character.toChars(input.codepoint()));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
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
