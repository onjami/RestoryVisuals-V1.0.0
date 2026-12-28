package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.sound.SoundCategory;

/** Меняет настройки игры и возвращает прежние при выключении. Прорисовку чанков не трогает. */
public final class Optimizer {
    public static void apply(int feature, boolean on) {
        GameOptions o = MinecraftClient.getInstance().options;
        switch (feature) {
            case 7 -> {
                set("clouds", o.getCloudRenderMode(), constant(o.getCloudRenderMode(), 0), on);
                set("shadows", o.getEntityShadows(), false, on);
                set("ao", o.getAo(), false, on);
                set("blend", o.getBiomeBlendRadius(), 0, on);
            }
            case 8 -> {
                set("vsync", o.getEnableVsync(), false, on);
                set("maxfps", o.getMaxFps(), 260, on);
                set("simulation", o.getSimulationDistance(), 5, on);
                set("entities", o.getEntityDistanceScaling(), 0.75, on);
            }
            case 9 -> {
                set("particles", o.getParticles(), constant(o.getParticles(), 2), on);
                set("distortion", o.getDistortionEffectScale(), 0.0, on);
                set("tilt", o.getDamageTiltStrength(), 0.0, on);
                set("darkness", o.getDarknessEffectScale(), 0.0, on);
                set("glint", o.getGlintStrength(), 0.0, on);
                set("fov", o.getFovEffectScale(), 0.0, on);
            }
            case 10 -> set("sound", o.getSoundVolumeOption(SoundCategory.MASTER), 0.0, on);
            default -> { }
        }
        o.write();
    }

    private static Object constant(SimpleOption<?> option, int index) {
        return ((Enum<?>) option.getValue()).getDeclaringClass().getEnumConstants()[index];
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void set(String key, SimpleOption<T> option, Object value, boolean on) {
        Object current = option.getValue();
        if (on) {
            if (!Config.orig.containsKey(key))
                Config.orig.setProperty(key, current instanceof Enum<?> e ? e.name() : current.toString());
            option.setValue((T) value);
            return;
        }
        String old = (String) Config.orig.remove(key);
        if (old == null) return;
        Object back;
        if (current instanceof Boolean) back = Boolean.valueOf(old);
        else if (current instanceof Integer) back = Integer.valueOf(old);
        else if (current instanceof Double) back = Double.valueOf(old);
        else back = Enum.valueOf((Class) ((Enum<?>) current).getDeclaringClass(), old);
        option.setValue((T) back);
    }
}
