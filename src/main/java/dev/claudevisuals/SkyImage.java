package dev.claudevisuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.nio.file.Files;

/** Записывает выбранную картинку в текстуру неба Края (128x128). */
public final class SkyImage {
    private static final Identifier END_SKY = Identifier.ofVanilla("textures/environment/end_sky.png");
    private static String applied = "";

    public static void refresh() { applied = ""; }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.world == null) { applied = ""; return; }
            String key = Config.sky >= 5 ? "" + Config.sky : "vanilla";
            if (key.equals(applied)) return;
            applied = key;
            try { upload(mc); }
            catch (Exception e) { System.err.println("RestoreVisuals: sky: " + e); }
        });
    }

    private static void upload(MinecraftClient mc) throws Exception {
        boolean custom = Config.sky >= 5;
        InputStream in = Config.sky == 8
                ? Files.newInputStream(FabricLoader.getInstance().getConfigDir().resolve("restorevisuals-sky.png"))
                : mc.getResourceManager().open(custom ? Draw.id("textures/sky" + (Config.sky - 4) + ".png") : END_SKY);
        try (in; NativeImage source = NativeImage.read(in); NativeImage out = new NativeImage(128, 128, false)) {
            for (int x = 0; x < 128; x++)
                for (int y = 0; y < 128; y++) {
                    int c = source.getColorArgb(x * source.getWidth() / 128, y * source.getHeight() / 128);
                    if (!custom) // обычное небо Края остаётся тёмным
                        c = ((c >> 16 & 255) * 40 / 255) << 16 | ((c >> 8 & 255) * 40 / 255) << 8 | (c & 255) * 40 / 255;
                    out.setColorArgb(x, y, 0xFF000000 | c);
                }
            var texture = mc.getTextureManager().getTexture(END_SKY).getGlTexture();
            if (texture.getWidth(0) == 128 && texture.getHeight(0) == 128)
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, out);
        }
    }
}
