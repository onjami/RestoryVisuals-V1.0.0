package dev.claudevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.sound.SoundCategory;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

/** Свои экраны: 0 одиночная игра, 1 сеть, 2 настройки. */
public class SubScreen extends BaseScreen {
    private static final String[] TITLES = {"Одиночная игра", "Сетевая игра", "Настройки"};
    private final Screen parent;
    private final int kind;
    private final List<String[]> rows = new ArrayList<>(); // подпись, ключ
    private final List<Hit> hits = new ArrayList<>();
    private ServerList servers;
    private String address = "";
    private int page;
    private float open;

    private record Hit(int x, int y, int w, int h, Runnable run) { }

    public SubScreen(Screen parent, int kind) {
        this.parent = parent;
        this.kind = kind;
    }

    @Override
    protected void init() {
        rows.clear();
        if (kind == 1) {
            servers = new ServerList(client);
            servers.loadFile();
            for (int i = 0; i < servers.size(); i++) rows.add(new String[]{servers.get(i).name, servers.get(i).address});
        }
        if (kind == 0) try {
            var storage = client.getLevelStorage();
            storage.loadSummaries(storage.getLevelList()).thenAccept(list -> client.execute(() -> {
                rows.clear();
                for (var s : list) rows.add(new String[]{s.getDisplayName(), s.getName()});
            }));
        } catch (Exception e) { System.err.println("RestoreVisuals: " + e); }
    }

    private void button(DrawContext c, String label, int x, int y, int bw, int bh, int color, Runnable run) {
        if (over(x, y, bw, bh)) Draw.rect(c, x - 3, y - 3, bw + 6, bh + 6, px(14), 0x66FFFFFF);
        Draw.rect(c, x, y, bw, bh, px(12), color);
        Draw.text(c, label, x + bw / 2, y + bh / 2, 18, u, 0xFFFFFFFF);
        hits.add(new Hit(x, y, bw, bh, run));
    }

    @Override
    protected void draw(DrawContext c) {
        hits.clear();
        c.fill(0, 0, w, h, 0xFF1A1A1A);
        open = ease(open, 1, 10);
        Draw.alpha = open;
        int x = w / 2 - px(360), y = (int) ((1 - open) * px(30));
        Draw.logo(c, x, y + px(50), px(80));
        Draw.left(c, TITLES[kind], x + px(100), y + px(90), 36, u, 0xFFFFFFFF);
        if (kind == 2) settings(c, x, y + px(170));
        else list(c, x, y + px(170));
        button(c, "Назад", x, h - px(90), px(220), px(56), 0xFF333333, this::close);
        Runnable vanilla = () -> client.setScreen(kind == 0 ? new SelectWorldScreen(this)
                : kind == 1 ? new MultiplayerScreen(this) : new OptionsScreen(this, client.options));
        button(c, kind == 0 ? "Создать мир" : kind == 1 ? "Управление" : "Все настройки",
                x + px(500), h - px(90), px(220), px(56), Config.accent(), vanilla);
    }

    private void list(DrawContext c, int x, int y) {
        if (kind == 1) { // прямое подключение
            Draw.rect(c, x, y, px(500), px(56), px(12), 0xFF2A2A2A);
            Draw.left(c, address.isEmpty() ? "Введите IP сервера" : address, x + px(18), y + px(28), 18, u,
                    address.isEmpty() ? 0xFF777777 : 0xFFFFFFFF);
            button(c, "Войти", x + px(520), y, px(95), px(56), Config.accent(), () -> connect(address, address));
            button(c, "+", x + px(630), y, px(90), px(56), 0xFF333333, () -> {
                if (address.isBlank()) return;
                servers.add(new ServerInfo(address, address, ServerInfo.ServerType.OTHER), false);
                servers.saveFile();
                address = "";
                init();
            });
            y += px(76);
        }
        int perPage = 6, pages = Math.max(1, (rows.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        for (int i = page * perPage; i < Math.min(rows.size(), (page + 1) * perPage); i++) {
            String[] row = rows.get(i);
            button(c, row[0], x, y + (i % perPage) * px(78), px(720), px(66), 0xFF2A2A2A, () -> {
                if (kind == 1) connect(row[0], row[1]);
                else client.createIntegratedServerLoader().start(row[1], () -> client.setScreen(this));
            });
        }
        if (pages > 1) button(c, (page + 1) + " / " + pages, x + px(260), h - px(90), px(200), px(56), 0xFF333333,
                () -> page = (page + 1) % pages);
    }

    private void connect(String name, String ip) {
        if (ip.isBlank() || !ServerAddress.isValid(ip)) return;
        ConnectScreen.connect(this, client, ServerAddress.parse(ip),
                new ServerInfo(name, ip, ServerInfo.ServerType.OTHER), false, null);
    }

    private void settings(DrawContext c, int x, int y) {
        var o = client.options;
        number(c, x, y, "Угол обзора", o.getFov(), 5, 30, 110);
        number(c, x, y + px(78), "Прорисовка (чанки)", o.getViewDistance(), 1, 2, 32);
        percent(c, x, y + px(156), "Громкость", o.getSoundVolumeOption(SoundCategory.MASTER));
        percent(c, x, y + px(234), "Музыка", o.getSoundVolumeOption(SoundCategory.MUSIC));
        percent(c, x, y + px(312), "Чувствительность", o.getMouseSensitivity());
        flag(c, x, y + px(390), "Полный экран", o.getFullscreen());
        flag(c, x, y + px(468), "Вертикальная синхронизация", o.getEnableVsync());
        row(c, x, y + px(546), "Музыка в главном меню");
        Draw.toggle(c, x + px(640), y + px(562), px(62), px(34), Config.menuMusic ? 1 : 0, Config.accent());
        hits.add(new Hit(x, y + px(546), px(720), px(66), () -> { Config.menuMusic = !Config.menuMusic; Config.save(); }));
        row(c, x, y + px(624), "Громкость музыки меню: " + Config.musicVolume + "%");
        button(c, "-", x + px(580), y + px(635), px(56), px(44), 0xFF444444, () -> volume(-10));
        button(c, "+", x + px(650), y + px(635), px(56), px(44), Config.accent(), () -> volume(10));
    }

    private void volume(int step) {
        Config.musicVolume = Math.max(0, Math.min(100, Config.musicVolume + step));
        Config.save();
    }

    private void row(DrawContext c, int x, int y, String text) {
        Draw.rect(c, x, y, px(720), px(66), px(12), 0xFF2A2A2A);
        Draw.left(c, text, x + px(20), y + px(33), 18, u, 0xFFFFFFFF);
    }

    private <T> void apply(SimpleOption<T> option, T value) {
        option.setValue(value);
        client.options.write();
    }

    private void number(DrawContext c, int x, int y, String name, SimpleOption<Integer> o, int step, int min, int max) {
        row(c, x, y, name + ": " + o.getValue());
        button(c, "-", x + px(580), y + px(11), px(56), px(44), 0xFF444444, () -> apply(o, Math.max(min, o.getValue() - step)));
        button(c, "+", x + px(650), y + px(11), px(56), px(44), Config.accent(), () -> apply(o, Math.min(max, o.getValue() + step)));
    }

    private void percent(DrawContext c, int x, int y, String name, SimpleOption<Double> o) {
        row(c, x, y, name + ": " + Math.round(o.getValue() * 100) + "%");
        button(c, "-", x + px(580), y + px(11), px(56), px(44), 0xFF444444, () -> apply(o, Math.max(0.0, o.getValue() - 0.05)));
        button(c, "+", x + px(650), y + px(11), px(56), px(44), Config.accent(), () -> apply(o, Math.min(1.0, o.getValue() + 0.05)));
    }

    private void flag(DrawContext c, int x, int y, String name, SimpleOption<Boolean> o) {
        row(c, x, y, name);
        Draw.toggle(c, x + px(640), y + px(16), px(62), px(34), o.getValue() ? 1 : 0, Config.accent());
        hits.add(new Hit(x, y, px(720), px(66), () -> apply(o, !o.getValue())));
    }

    @Override
    protected void click() {
        for (Hit hit : hits)
            if (over(hit.x, hit.y, hit.w, hit.h)) { Sfx.ui("click"); hit.run.run(); return; }
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (kind == 1 && address.length() < 60) address += new String(Character.toChars(input.codepoint())).trim();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (kind == 1 && input.key() == GLFW.GLFW_KEY_BACKSPACE && !address.isEmpty()) {
            address = address.substring(0, address.length() - 1);
            return true;
        }
        if (kind == 1 && input.key() == GLFW.GLFW_KEY_V && (input.modifiers() & GLFW.GLFW_MOD_CONTROL) != 0) {
            address += client.keyboard.getClipboard().trim();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
