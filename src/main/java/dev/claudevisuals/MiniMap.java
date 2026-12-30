package dev.claudevisuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** Карта 96x96 блоков, обновляется дважды в секунду; север сверху. */
public final class MiniMap {
    private static final int SIZE = 96;
    private static NativeImageBackedTexture texture;
    private static int ticks;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!Config.ON[22] || mc.world == null || mc.player == null || ticks++ % 10 != 0) return;
            if (texture == null) {
                texture = new NativeImageBackedTexture(() -> "restorevisuals-map", new NativeImage(SIZE, SIZE, true));
                mc.getTextureManager().registerTexture(Draw.id("minimap"), texture);
            }
            var image = texture.getImage();
            var pos = new BlockPos.Mutable();
            int px = mc.player.getBlockX() - SIZE / 2, pz = mc.player.getBlockZ() - SIZE / 2;
            for (int x = 0; x < SIZE; x++) {
                int previous = 0;
                for (int z = 0; z < SIZE; z++) {
                    int y = mc.world.getTopY(Heightmap.Type.WORLD_SURFACE, px + x, pz + z) - 1;
                    pos.set(px + x, y, pz + z);
                    int c = mc.world.getBlockState(pos).getMapColor(mc.world, pos).color;
                    int k = z == 0 || y == previous ? 220 : y > previous ? 255 : 180;
                    previous = y;
                    image.setColorArgb(x, z, 0xFF000000 | (c >> 16 & 255) * k / 255 << 16
                            | (c >> 8 & 255) * k / 255 << 8 | (c & 255) * k / 255);
                }
            }
            texture.upload();
        });
    }

    public static void draw(DrawContext c, MinecraftClient mc, int x, int y, int size, float u) {
        Draw.rect(c, x - 4, y - 4, size + 8, size + 8, (int) (8 * u), 0xE61A1A1A);
        if (texture == null) return;
        c.drawTexture(RenderPipelines.GUI_TEXTURED, Draw.id("minimap"), x, y, 0f, 0f, size, size, SIZE, SIZE, SIZE, SIZE);
        int cx = x + size / 2, cy = y + size / 2;
        double yaw = Math.toRadians(mc.player.getYaw());
        for (int i = 1; i <= 3; i++)
            Draw.circle(c, cx - (int) (Math.sin(yaw) * i * 5 * u), cy + (int) (Math.cos(yaw) * i * 5 * u),
                    Math.max(1, (int) (2 * u)), 0xFFFFFFFF);
        Draw.circle(c, cx, cy, Math.max(2, (int) (5 * u)), Config.accent());
    }
}
