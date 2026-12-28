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
        {"Optimization", "Remove Effects", "Без эффектов"}, {"Optimization", "Remove sounds", "Выключить звук"}};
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
        for (String k : p.stringPropertyNames()) if (k.startsWith("orig.")) orig.setProperty(k.substring(5), p.getProperty(k));
        for (int i = 0; i < ON.length; i++) ON[i] = Boolean.parseBoolean(p.getProperty(FEATURES[i][1], "false"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("zone", "" + zone);
        p.setProperty("ratio", "" + ratio);
        for (int i = 0; i < 3; i++) p.setProperty("hand" + i, "" + HAND[i]);
        for (String k : orig.stringPropertyNames()) p.setProperty("orig." + k, orig.getProperty(k));
        p.setProperty("theme", "" + theme);
        for (int i = 0; i < ON.length; i++) p.setProperty(FEATURES[i][1], "" + ON[i]);
        try (var out = Files.newBufferedWriter(file())) { p.store(out, null); }
        catch (Exception e) { System.err.println("ClaudeVisuals: не сохранено: " + e); }
    }

    public static ZonedDateTime now() { return ZonedDateTime.now(ZoneId.of(ZONES[zone][0])); }
}
