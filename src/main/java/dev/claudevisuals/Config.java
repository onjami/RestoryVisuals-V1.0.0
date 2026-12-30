package dev.claudevisuals;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Properties;

public final class Config {
    public static final String[][] ZONES = {
        {"Europe/Kaliningrad", "Калининград"}, {"Europe/Moscow", "Москва"}, {"Europe/Samara", "Самара"},
        {"Asia/Yekaterinburg", "Екатеринбург"}, {"Asia/Omsk", "Омск"}, {"Asia/Novosibirsk", "Новосибирск"},
        {"Asia/Irkutsk", "Иркутск"}, {"Asia/Yakutsk", "Якутск"}, {"Asia/Vladivostok", "Владивосток"},
        {"Asia/Kamchatka", "Камчатка"}, {"Europe/Minsk", "Минск"}, {"Europe/Kyiv", "Киев"},
        {"Asia/Almaty", "Алматы"}, {"Europe/London", "Лондон"}, {"Europe/Berlin", "Берлин"}, {"America/New_York", "Нью-Йорк"}};
    /** категория, название, описание */
    public static final String[][] FEATURES = {
        {"Visuals", "Watermark", "Лого в углу"}, {"Visuals", "Clock HUD", "Часы на экране"},
        {"Visuals", "Ratio", ""}, {"Visuals", "View model", "Положение руки"}, {"Visuals", "Compass", "Компас сверху"},
        {"Utility", "FPS", "Счётчик кадров"}, {"Utility", "Coordinates", "Ваши координаты"},
        {"Optimization", "Potato Graphics", "Простая графика"}, {"Optimization", "FPS Optimization", "Без лимита FPS"},
        {"Optimization", "Remove Effects", "Без эффектов"}, {"Optimization", "Remove sounds", "Выключить звук"},
        {"Themes", "SkyBox", ""}, {"Visuals", "Звуки удара", ""},
        {"Visuals", "Swing Animation", ""},
        {"HUD", "Inventory", "Ваш инвентарь"}, {"HUD", "Effects", "Действующие эффекты"},
        {"HUD", "Target Info", "Цель под прицелом"},
        {"Visuals", "Hit Circle", "Круг под целью"},
        {"Cosmetics", "China Hat", "Видно от 3-го лица (F5)"}, {"HUD", "Modules", "Список включённого"},
        {"Cosmetics", "Angel Wings", "Нажмите: цвет (вид F5)"},
        {"Visuals", "Death Sound", ""}, {"Visuals", "Mini Map", "Карта справа сверху"},
        {"Themes", "Candy Sword", "Меч-леденец"},
        {"Visuals", "Jump Circles", "Нажмите: цвет кругов"}, {"Visuals", "Trails", "След за игроком (вид F5)"},
        {"HUD", "Buttons Overlay", "Нажатые клавиши на экране"},
        {"Visuals", "Air Particles", ""}, {"Visuals", "Fog", "Нажмите: цвет тумана"},
        {"Visuals", "Name Tag", "Ник над головой (F5)"},
        {"HUD", "Hotkeys", "Список ваших биндов"}};
    public static boolean smoothFont = true;
    public static final String[] PARTICLE_NAMES = {"Выкл", "Сердечки", "Точки", "Звездочки"};
    public static final String[] COLOR_NAMES = {"Радуга", "Белый", "Красный", "Оранжевый", "Желтый", "Зеленый", "Голубой", "Синий", "Розовый"};
    private static final int[] COLORS = {0, 0xFFFFFF, 0xFF3030, 0xFF9020, 0xFFE030, 0x30E060, 0x40D0FF, 0x5060FF, 0xFF60C0};
    public static int particle = 0, jumpColor = 0, wingColor = 1, fogColor = 6;

    public static int color(int index) {
        return index == 0 ? java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 5000) / 5000f, 0.7f, 1f) & 0xFFFFFF : COLORS[index];
    }
    public static boolean menuMusic = true;
    public static int musicVolume = 50;
    public static final String[] DEATH_NAMES = {"Выкл", "Huss huss huss", "Oh shit", "Иди нафиг", "Свой звук"};
    public static final String[] LOGO_NAMES = {"Красный", "Перелив", "Белый", "Голубой", "Фиолетовый", "Зеленый", "Желтый", "Оранжевый"};
    public static final int[] LOGO_COLORS = {0xFF0000, 0, 0xFFFFFF, 0x40D0FF, 0xB060FF, 0x34C759, 0xFFCC00, 0xFF8A3D};
    public static int deathSound = 0, logoMode = 0;
    public static String deathFile = "";
    public static boolean snow = true;
    public static final String[] STYLE_NAMES = {"Default", "Сверху", "Столбцы"};
    public static final int[] binds = new int[FEATURES.length];
    public static int style = 0;
    public static String death = "";
    public static final Properties pos = new Properties(); // места панелей HUD
    public static final String[] SWING_NAMES = {"Default", "Mode 1", "Mode 2"};
    public static int swing = 0;
    public static final String[] SKY_NAMES = {"Выкл", "Черный", "Красный", "Зеленый", "Свой цвет", "Волны", "Лед", "Неон", "Своя PNG"};
    public static final int[] SKY_COLORS = {0, 0x000000, 0xB00000, 0x008A20, 0, 0x4A4A4A, 0x1D424B, 0x3A1451, 0x202020};
    public static final String[] HIT_NAMES = {"Выкл", "WindowsXP Error", "Apple Pay", "FNaF 2", "Свой звук"};
    public static int sky = 0, skyRgb = 0x5030A0, hit = 0;
    public static String hitFile = "";
    public static final boolean[] ON = new boolean[FEATURES.length];
    public static final int[] THEMES = {0xFFFF0000, 0xFF34C759, 0xFF0A84FF, 0xFFBF5AF2, 0xFFFF9F0A};
    public static final String[] RATIO_NAMES = {"Выкл", "4:3", "16:9", "16:10"};
    public static final float[] RATIOS = {0, 4 / 3f, 16 / 9f, 16 / 10f};
    public static final float[] HAND = new float[3];
    public static final Properties orig = new Properties();
    public static int ratio = 0;
    public static int zone = 1, theme = 0;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("claudevisuals.properties"); }

    public static void load() {
        Properties p = new Properties();
        try (var in = Files.newBufferedReader(file())) {
            p.load(in);
            zone = Math.floorMod(Integer.parseInt(p.getProperty("zone", "1")), ZONES.length);
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEMES.length);
        } catch (Exception ignored) { }
        try {
            ratio = Math.floorMod(Integer.parseInt(p.getProperty("ratio", "0")), RATIOS.length);
            for (int i = 0; i < 3; i++) HAND[i] = Float.parseFloat(p.getProperty("hand" + i, "0"));
        } catch (NumberFormatException ignored) { }
        try {
            sky = Math.floorMod(Integer.parseInt(p.getProperty("sky", "0")), SKY_NAMES.length);
            skyRgb = Integer.parseInt(p.getProperty("skyRgb", "" + 0x5030A0)) & 0xFFFFFF;
            hit = Math.floorMod(Integer.parseInt(p.getProperty("hit", "0")), HIT_NAMES.length);
        } catch (NumberFormatException ignored) { }
        hitFile = p.getProperty("hitFile", "");
        try { swing = Math.floorMod(Integer.parseInt(p.getProperty("swing", "0")), SWING_NAMES.length); }
        catch (NumberFormatException ignored) { }
        for (String k : p.stringPropertyNames()) if (k.startsWith("orig.")) orig.setProperty(k.substring(5), p.getProperty(k));
        for (String k : p.stringPropertyNames()) if (k.startsWith("pos.")) pos.setProperty(k.substring(4), p.getProperty(k));
        try {
            style = Math.floorMod(Integer.parseInt(p.getProperty("style", "0")), 3);
            for (int i = 0; i < binds.length; i++) binds[i] = Integer.parseInt(p.getProperty("bind" + i, "0"));
        } catch (NumberFormatException ignored) { }
        try {
            particle = Math.floorMod(Integer.parseInt(p.getProperty("particle", "0")), 4);
            jumpColor = Math.floorMod(Integer.parseInt(p.getProperty("jumpColor", "0")), 9);
            wingColor = Math.floorMod(Integer.parseInt(p.getProperty("wingColor", "1")), 9);
            fogColor = Math.floorMod(Integer.parseInt(p.getProperty("fogColor", "6")), 9);
        } catch (NumberFormatException ignored) { }
        death = p.getProperty("death", "");
        deathFile = p.getProperty("deathFile", "");
        menuMusic = Boolean.parseBoolean(p.getProperty("menuMusic", "true"));
        try { musicVolume = Math.max(0, Math.min(100, Integer.parseInt(p.getProperty("musicVolume", "50")))); }
        catch (NumberFormatException ignored) { }
        smoothFont = Boolean.parseBoolean(p.getProperty("smoothFont", "true"));
        snow = Boolean.parseBoolean(p.getProperty("snow", "true"));
        try {
            deathSound = Math.floorMod(Integer.parseInt(p.getProperty("deathSound", "0")), DEATH_NAMES.length);
            logoMode = Math.floorMod(Integer.parseInt(p.getProperty("logoMode", "0")), LOGO_NAMES.length);
        } catch (NumberFormatException ignored) { }
        for (int i = 0; i < ON.length; i++) ON[i] = Boolean.parseBoolean(p.getProperty(FEATURES[i][1], "false"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("zone", "" + zone);
        p.setProperty("style", "" + style);
        p.setProperty("death", death);
        p.setProperty("particle", "" + particle);
        p.setProperty("jumpColor", "" + jumpColor);
        p.setProperty("wingColor", "" + wingColor);
        p.setProperty("fogColor", "" + fogColor);
        p.setProperty("deathFile", deathFile);
        p.setProperty("snow", "" + snow);
        p.setProperty("smoothFont", "" + smoothFont);
        p.setProperty("menuMusic", "" + menuMusic);
        p.setProperty("musicVolume", "" + musicVolume);
        p.setProperty("deathSound", "" + deathSound);
        p.setProperty("logoMode", "" + logoMode);
        for (int i = 0; i < binds.length; i++) p.setProperty("bind" + i, "" + binds[i]);
        p.setProperty("ratio", "" + ratio);
        p.setProperty("sky", "" + sky);
        p.setProperty("skyRgb", "" + skyRgb);
        p.setProperty("hit", "" + hit);
        p.setProperty("hitFile", hitFile);
        p.setProperty("swing", "" + swing);
        for (int i = 0; i < 3; i++) p.setProperty("hand" + i, "" + HAND[i]);
        for (String k : pos.stringPropertyNames()) p.setProperty("pos." + k, pos.getProperty(k));
        for (String k : orig.stringPropertyNames()) p.setProperty("orig." + k, orig.getProperty(k));
        p.setProperty("theme", "" + theme);
        for (int i = 0; i < ON.length; i++) p.setProperty(FEATURES[i][1], "" + ON[i]);
        try (var out = Files.newBufferedWriter(file())) { p.store(out, null); }
        catch (Exception e) { System.err.println("ClaudeVisuals: не сохранено: " + e); }
    }

    public static boolean toggleable(int i) { return i != 2 && (i < 11 || i > 13) && i != 21 && i != 27; }

    public static void flip(int i) {
        ON[i] = !ON[i];
        if (i >= 7 && i <= 10) Optimizer.apply(i, ON[i]);
        save();
    }

    /** Цвет всего интерфейса берётся из цвета логотипа. */
    public static int accentRgb() {
        if (logoMode == 1) return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.8f, 0.95f) & 0xFFFFFF;
        if (logoMode == 2) return 0x8C8C94; // белый текст должен читаться
        if (logoMode == 6) return 0xC99400;
        return LOGO_COLORS[logoMode];
    }

    public static int accent() { return 0xFF000000 | accentRgb(); }

    public static int skyColor() { return sky == 4 ? skyRgb : SKY_COLORS[sky]; }

    public static ZonedDateTime now() { return ZonedDateTime.now(ZoneId.of(ZONES[zone][0])); }
}
