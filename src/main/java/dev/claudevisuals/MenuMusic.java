package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

/** Зацикленный трек, громкость меняется на ходу. */
public class MenuMusic extends MovingSoundInstance {
    public MenuMusic() {
        super(SoundEvent.of(Draw.id("menu")), SoundCategory.MASTER, SoundInstance.createRandom());
        this.repeat = true;
        this.repeatDelay = 0;
        this.relative = true;
        this.attenuationType = SoundInstance.AttenuationType.NONE;
        this.volume = Config.musicVolume / 100f;
    }

    @Override
    public void tick() {
        this.volume = Config.musicVolume / 100f;
        if (MinecraftClient.getInstance().world != null) setDone();
    }
}
