package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/** Шапочка на своём игроке и кольцо под ударенной целью. */
public class WorldFeature<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends FeatureRenderer<S, M> {
    public WorldFeature(FeatureRendererContext<S, M> context) { super(context); }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, S state, float limbAngle, float limbDistance) {
        var mc = MinecraftClient.getInstance();
        int color = Config.THEMES[Config.theme] & 0xFFFFFF;
        if (Config.ON[18] && mc.player != null && state instanceof PlayerEntityRenderState player
                && player.id == mc.player.getId() && getContextModel() instanceof BipedEntityModel<?> model) {
            matrices.push();
            model.head.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.lightning(),
                    (entry, v) -> cone(entry, v, 0.6f, -0.48f, 0f, -0.9f, color, 170));
            matrices.pop();
        }
        long age = System.currentTimeMillis() - Effects.hitAt;
        var target = Effects.target;
        if (!Config.ON[17] || target == null || age > 700 || Math.abs(state.x - target.getX()) > 0.6
                || Math.abs(state.z - target.getZ()) > 0.6) return;
        float t = age / 700f, radius = Math.max(0.5f, target.getWidth()) * (0.8f + t);
        // в пространстве модели ноги находятся на высоте 1.5
        queue.submitCustom(matrices, RenderLayers.lightning(), (entry, v) ->
                cone(entry, v, radius, 1.46f, radius - 0.12f, 1.46f, color, (int) (230 * (1 - t))));
    }

    /** Пояс от внешнего радиуса к внутреннему: конус или плоское кольцо. */
    private static void cone(MatrixStack.Entry e, VertexConsumer v, float outer, float outerY, float inner, float innerY,
                             int color, int alpha) {
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40, n = Math.PI * 2 * (i + 1) / 40;
            float[][] q = {
                {(float) Math.cos(a) * outer, outerY, (float) Math.sin(a) * outer},
                {(float) Math.cos(n) * outer, outerY, (float) Math.sin(n) * outer},
                {(float) Math.cos(n) * inner, innerY, (float) Math.sin(n) * inner},
                {(float) Math.cos(a) * inner, innerY, (float) Math.sin(a) * inner}};
            for (int k = 0; k < 8; k++) { // обе стороны
                float[] p = q[k < 4 ? k : 7 - k];
                v.vertex(e, p[0], p[1], p[2]).color(r, g, b, alpha);
            }
        }
    }
}
