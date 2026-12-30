package dev.claudevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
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
        int color = Config.accentRgb();
        if (Config.ON[18] && mc.player != null && state instanceof PlayerEntityRenderState player
                && player.id == mc.player.getId() && getContextModel() instanceof BipedEntityModel<?> model) {
            matrices.push();
            model.head.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.lightning(),
                    (entry, v) -> cone(entry, v, 0.6f, -0.48f, 0f, -0.9f, color, 170));
            matrices.pop();
        }
        if (mc.player != null && state instanceof PlayerEntityRenderState self && self.id == mc.player.getId()
                && !self.invisible && getContextModel() instanceof BipedEntityModel<?> torso) { // плащ всегда
            matrices.push();
            torso.body.applyTransform(matrices);
            float flare = (float) Math.min(0.55, mc.player.getVelocity().horizontalLength() * 2)
                    + 0.08f + 0.02f * (float) Math.sin(System.currentTimeMillis() % 2000 / 2000.0 * Math.PI * 2);
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(Draw.id("textures/cape.png")),
                    (entry, v) -> sheet(entry, v, 0.3f, 0f, 1.05f, flare, 0f, 0xFFFFFF, light));
            int tint = Config.logoMode == 1 ? Config.accentRgb() : Config.LOGO_COLORS[Config.logoMode];
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(Draw.LOGO),
                    (entry, v) -> sheet(entry, v, 0.22f, 0.22f, 0.66f, flare, 0.008f, tint, light));
            matrices.pop();
        }
        if (Config.ON[20] && mc.player != null && state instanceof PlayerEntityRenderState owner
                && owner.id == mc.player.getId() && getContextModel() instanceof BipedEntityModel<?> model) {
            matrices.push();
            model.body.applyTransform(matrices);
            float flap = (float) Math.sin(System.currentTimeMillis() % 2400 / 2400.0 * Math.PI * 2);
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(Draw.id("textures/wing.png")),
                    (entry, v) -> wings(entry, v, 0.45f + 0.25f * flap, light));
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

    /** Кусок плаща: верх у плеч, низ отходит назад на flare. */
    private static void sheet(MatrixStack.Entry e, VertexConsumer v, float half, float top, float bottom,
                              float flare, float lift, int rgb, int light) {
        float zt = 0.14f + flare * top / 1.05f + lift, zb = 0.14f + flare * bottom / 1.05f + lift;
        float[][] q = {{-half, top, zt, 1, 0}, {half, top, zt, 0, 0}, {half, bottom, zb, 0, 1}, {-half, bottom, zb, 1, 1}};
        for (float[] p : q)
            v.vertex(e, p[0], p[1], p[2]).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).texture(p[3], p[4])
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, 0, -1, 0);
    }

    /** Два крыла по два сегмента: всего 4 полигона. */
    private static void wings(MatrixStack.Entry e, VertexConsumer v, float angle, int light) {
        for (int side = -1; side <= 1; side += 2) {
            float x0 = side * 0.08f, z0 = 0.2f;
            float x1 = x0 + side * 0.7f * (float) Math.cos(angle), z1 = z0 + 0.7f * (float) Math.sin(angle);
            float x2 = x1 + side * 0.7f * (float) Math.cos(angle * 1.5f), z2 = z1 + 0.7f * (float) Math.sin(angle * 1.5f);
            quad(e, v, x0, z0, x1, z1, 0f, 0.5f, light);
            quad(e, v, x1, z1, x2, z2, 0.5f, 1f, light);
        }
    }

    private static void quad(MatrixStack.Entry e, VertexConsumer v, float xa, float za, float xb, float zb,
                             float ua, float ub, int light) {
        int tint = Config.color(Config.wingColor);
        float top = -0.35f, bottom = 1.05f;
        float[][] q = {{xa, top, za, ua, 0}, {xb, top, zb, ub, 0}, {xb, bottom, zb, ub, 1}, {xa, bottom, za, ua, 1}};
        for (float[] p : q)
            v.vertex(e, p[0], p[1], p[2]).color(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 255).texture(p[3], p[4])
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, 0, -1, 0);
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
