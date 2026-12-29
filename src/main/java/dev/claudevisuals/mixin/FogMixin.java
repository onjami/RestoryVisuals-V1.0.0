package dev.claudevisuals.mixin;

import dev.claudevisuals.Config;
import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), require = 0)
    private void restore$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (Config.sky == 0) return;
        int c = Config.skyColor();
        cir.getReturnValue().set(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f);
    }
}
