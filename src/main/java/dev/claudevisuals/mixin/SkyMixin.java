package dev.claudevisuals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.claudevisuals.Config;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    /** Убираем затемнение неба Края, яркость задаётся самой текстурой. */
    @ModifyConstant(method = "createEndSky", constant = @Constant(intValue = -14145496), require = 0)
    private static int restore$tint(int color) { return -1; }

    @ModifyConstant(method = "createEndSky", constant = @Constant(floatValue = 16.0f), require = 0)
    private static float restore$tile(float uv) { return 3.0f; }

    @Inject(method = "updateRenderState", at = @At("RETURN"), require = 0)
    private void restore$sky(CallbackInfo ci, @Local(argsOnly = true) SkyRenderState state) {
        if (Config.sky == 0) return;
        if (Config.sky >= 5) { // картинка: рисуем через куб неба Края
            if (!state.skybox.name().equals("NONE")) state.skybox = Enum.valueOf(state.skybox.getDeclaringClass(), "END");
            return;
        }
        state.skyColor = 0xFF000000 | Config.skyColor();
        state.sunriseAndSunsetColor = 0;
        state.starBrightness = 0;
    }
}
