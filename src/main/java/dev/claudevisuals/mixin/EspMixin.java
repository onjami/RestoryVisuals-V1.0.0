package dev.claudevisuals.mixin;

import dev.claudevisuals.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ванильная подсветка существ: только владелец и только одиночный мир (не LAN и не сервер). */
@Mixin(MinecraftClient.class)
public class EspMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void restore$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient mc = (MinecraftClient) (Object) this;
        if (Config.ON[20] && Config.visible(20) && mc.isInSingleplayer()
                && entity instanceof LivingEntity && entity != mc.player)
            cir.setReturnValue(true);
    }
}
