package dev.claudevisuals.mixin;

import dev.claudevisuals.Config;
import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogMixin {
    /** Еле заметный туман: начинается близко и растянут далеко. */
    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float restore$fogStart(float start) { return Config.ON[28] ? Math.min(start, 4f) : start; }

    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float restore$fogEnd(float end) { return Config.ON[28] ? Math.min(end, 110f) : end; }

    @Inject(method = "getFogColor", at = @At("RETURN"), require = 0)
    private void restore$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (Config.sky == 0 && !Config.ON[28]) return;
        int c = Config.ON[28] ? Config.color(Config.fogColor) : Config.skyColor();
        cir.getReturnValue().set(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f);
    }
}
