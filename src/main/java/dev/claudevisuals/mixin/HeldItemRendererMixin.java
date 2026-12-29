package dev.claudevisuals.mixin;

import dev.claudevisuals.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void restore$move(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (Config.ON[3]) {
            float side = hand == Hand.MAIN_HAND ? 1 : -1;
            matrices.translate(Config.HAND[0] * side, Config.HAND[1], Config.HAND[2]);
        }
        // Своя анимация только для мечей и топоров в основной руке
        if (Config.swing == 0 || hand != Hand.MAIN_HAND || player.isUsingItem()
                || !(item.isIn(ItemTags.SWORDS) || item.isIn(ItemTags.AXES))) return;
        boolean right = player.getMainArm() == Arm.RIGHT;
        float side = right ? 1 : -1;
        float wave = MathHelper.sin(swingProgress * (float) Math.PI);
        float drop = 0.08f * equipProgress; // не даём перезарядке атаки прятать меч
        if (Config.swing == 1) { // меч поднят, плоскостью к камере, рубящий удар
            matrices.translate(side * 0.56f, -0.38f - drop, -0.8f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (45 - 50 * wave)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-30 * wave));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 65));
        } else { // меч горизонтально, кончик ныряет вниз
            matrices.translate(side * 0.6f, -0.36f - drop - 0.05f * wave, -0.85f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-15));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (105 + 30 * wave)));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 90));
        }
        ((HeldItemRenderer) (Object) this).renderItem(player, item,
                right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                matrices, queue, light);
        matrices.pop();
        ci.cancel();
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void restore$pop(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
