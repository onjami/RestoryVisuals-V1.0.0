package dev.claudevisuals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.claudevisuals.Config;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "updateRenderState", at = @At("RETURN"), require = 0)
    private void restore$sky(CallbackInfo ci, @Local(argsOnly = true) SkyRenderState state) {
        if (Config.sky == 0) return;
        state.skyColor = 0xFF000000 | Config.skyColor();
        state.sunriseAndSunsetColor = 0;
        state.starBrightness = 0;
    }
}
