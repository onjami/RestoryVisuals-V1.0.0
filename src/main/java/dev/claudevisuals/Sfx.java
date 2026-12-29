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
    private static Clip clip;
    private static String loaded = "";
    private static long lastHit;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, result) -> {
            if (world.isClient() && Config.ON[17]) HitCircle.add(entity);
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
        } else if (Config.hit == 4) custom();
    }

    /** Выбор своего файла .ogg или .wav; копия хранится в папке config. */
    public static void chooseFile() {
        new Thread(() -> {
            String path = TinyFileDialogs.tinyfd_openFileDialog((CharSequence) "Sound (.ogg / .wav)",
                    (CharSequence) "", (PointerBuffer) null, (CharSequence) null, false);
            if (path == null) return;
            String lower = path.toLowerCase();
            if (!lower.endsWith(".ogg") && !lower.endsWith(".wav")) return;
            try {
                String name = "restorevisuals-hit" + lower.substring(lower.length() - 4);
                Path to = FabricLoader.getInstance().getConfigDir().resolve(name);
                Files.copy(Path.of(path), to, StandardCopyOption.REPLACE_EXISTING);
                MinecraftClient.getInstance().execute(() -> {
                    Config.hitFile = name;
                    Config.hit = 4;
                    loaded = "";
                    Config.save();
                    hit();
                });
            } catch (Exception e) { System.err.println("RestoreVisuals: " + e); }
        }).start();
    }

    private static void custom() {
        if (Config.hitFile.isEmpty()) return;
        try {
            if (!loaded.equals(Config.hitFile)) {
                if (clip != null) clip.close();
                clip = load(FabricLoader.getInstance().getConfigDir().resolve(Config.hitFile));
                loaded = Config.hitFile;
            }
            if (clip == null) return;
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
