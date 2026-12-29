package dev.claudevisuals;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import org.lwjgl.PointerBuffer;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.libc.LibCStdlib;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import javax.sound.sampled.*;
import java.nio.*;
import java.nio.file.*;

public final class Sfx {
    private static final String[] HITS = {null, "xp", "pay", "fnaf"};
    private static PositionedSoundInstance last;
    private static final java.util.Map<String, Clip> clips = new java.util.HashMap<>();
    private static long lastHit;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, result) -> {
            if (world.isClient() && Config.ON[17]) Effects.hit(entity);
            if (world.isClient() && System.currentTimeMillis() - lastHit > 150) hit();
            return ActionResult.PASS;
        });
    }

    private static PositionedSoundInstance sound(String name) {
        return PositionedSoundInstance.ui(SoundEvent.of(Draw.id(name)), 1f, 1f);
    }

    public static void ui(String name) { MinecraftClient.getInstance().getSoundManager().play(sound(name)); }

    public static void hit() {
        lastHit = System.currentTimeMillis();
        var manager = MinecraftClient.getInstance().getSoundManager();
        if (Config.hit > 0 && Config.hit < 4) {
            if (last != null) manager.stop(last);
            last = sound(HITS[Config.hit]);
            manager.play(last);
        } else if (Config.hit == 4) custom(Config.hitFile);
    }

    public static void death() {
        String[] names = {null, "huss", "oh", "idi"};
        if (Config.deathSound > 0 && Config.deathSound < 4) ui(names[Config.deathSound]);
        else if (Config.deathSound == 4) custom(Config.deathFile);
    }

    private static void pick(String title, String[] types, String target, java.util.function.Consumer<String> done) {
        new Thread(() -> {
            String path = TinyFileDialogs.tinyfd_openFileDialog((CharSequence) title,
                    (CharSequence) "", (PointerBuffer) null, (CharSequence) null, false);
            if (path == null) return;
            String lower = path.toLowerCase();
            for (String type : types) if (lower.endsWith(type)) try {
                String name = target + type;
                Files.copy(Path.of(path), FabricLoader.getInstance().getConfigDir().resolve(name), StandardCopyOption.REPLACE_EXISTING);
                MinecraftClient.getInstance().execute(() -> {
                    done.accept(name);
                    Config.save();
                });
            } catch (Exception e) { System.err.println("RestoreVisuals: " + e); }
        }).start();
    }

    /** Свой звук .ogg или .wav для удара или смерти. */
    public static void chooseFile(boolean death) {
        pick("Sound (.ogg / .wav)", new String[]{".ogg", ".wav"}, death ? "restorevisuals-death" : "restorevisuals-hit", name -> {
            clips.remove(name);
            if (death) { Config.deathFile = name; Config.deathSound = 4; death(); }
            else { Config.hitFile = name; Config.hit = 4; hit(); }
        });
    }

    public static void chooseSky() {
        pick("Sky image (.png)", new String[]{".png"}, "restorevisuals-sky", name -> {
            Config.sky = 8;
            SkyImage.refresh();
        });
    }

    private static void custom(String file) {
        if (file.isEmpty()) return;
        try {
            Clip clip = clips.get(file);
            if (clip == null) {
                clip = load(FabricLoader.getInstance().getConfigDir().resolve(file));
                if (clip == null) return;
                clips.put(file, clip);
            }
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception e) { System.err.println("RestoreVisuals: " + e); }
    }

    private static Clip load(Path file) throws Exception {
        Clip result = AudioSystem.getClip();
        if (file.toString().endsWith(".wav")) {
            try (var in = AudioSystem.getAudioInputStream(file.toFile())) { result.open(in); }
            return result;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer channels = stack.mallocInt(1), rate = stack.mallocInt(1);
            ShortBuffer data = STBVorbis.stb_vorbis_decode_filename(file.toString(), channels, rate);
            if (data == null) return null;
            byte[] bytes = new byte[data.remaining() * 2];
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(data);
            LibCStdlib.free(data);
            result.open(new AudioFormat(rate.get(0), 16, channels.get(0), true, false), bytes, 0, bytes.length);
            return result;
        }
    }
}
