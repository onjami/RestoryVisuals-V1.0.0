package dev.claudevisuals.mixin;

import dev.claudevisuals.Config;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void restore$ratio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (Config.ratio == 0) return;
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m11() / Config.RATIOS[Config.ratio]);
    }
}
