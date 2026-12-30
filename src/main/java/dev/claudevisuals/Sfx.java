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
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryUtil;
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

    private static MenuMusic music;

    /** Музыка меню идёт через звуковую систему игры потоком. */
    public static void registerMusic() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var sounds = mc.getSoundManager();
            if (!Config.menuMusic || Config.musicVolume == 0 || mc.world != null || mc.getOverlay() != null) {
                if (music != null) sounds.stop(music);
                music = null;
                return;
            }
            mc.getMusicTracker().stop(); // чтобы не играли две мелодии сразу
            if (music == null || !sounds.isPlaying(music)) {
                music = new MenuMusic();
                sounds.play(music);
            }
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
            IntBuffer error = stack.mallocInt(1);
            long vorbis = STBVorbis.stb_vorbis_open_filename(file.toString(), error, null);
            if (vorbis == 0L) return null;
            ShortBuffer data = null;
            try {
                STBVorbisInfo info = STBVorbisInfo.malloc(stack);
                STBVorbis.stb_vorbis_get_info(vorbis, info);
                int channels = info.channels();
                int samples = STBVorbis.stb_vorbis_stream_length_in_samples(vorbis);
                if (samples <= 0 || samples > info.sample_rate() * 60) return null; // не длиннее минуты
                data = MemoryUtil.memAllocShort(samples * channels);
                int got = STBVorbis.stb_vorbis_get_samples_short_interleaved(vorbis, channels, data);
                byte[] bytes = new byte[got * channels * 2];
                ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(data.limit(got * channels));
                result.open(new AudioFormat(info.sample_rate(), 16, channels, true, false), bytes, 0, bytes.length);
                return result;
            } finally {
                if (data != null) MemoryUtil.memFree(data);
                STBVorbis.stb_vorbis_close(vorbis);
            }
        }
    }
}
