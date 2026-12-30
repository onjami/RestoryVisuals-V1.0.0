package dev.claudevisuals;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/** Леденец вместо меча в первом лице. */
public final class Candy {
    public static void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, float side) {
        matrices.push();
        // то же положение, что у обычного меча в руке
        matrices.translate(side * 1.13f / 16, 3.2f / 16, 1.13f / 16);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -90));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 25));
        matrices.scale(0.68f, 0.68f, 0.68f);
        queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(Draw.id("textures/candy.png")), (entry, v) -> {
            for (int layer = -2; layer <= 2; layer++) { // несколько слоёв дают толщину
                float[][] q = {{-0.5f, 0.5f, 0, 0}, {0.5f, 0.5f, 1, 0}, {0.5f, -0.5f, 1, 1}, {-0.5f, -0.5f, 0, 1}};
                for (float[] p : q)
                    v.vertex(entry, p[0], p[1], layer * 0.015f).color(255, 255, 255, 255)
                            .texture(side > 0 ? p[2] : 1 - p[2], p[3])
                            .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
            }
        });
        matrices.pop();
    }
}
