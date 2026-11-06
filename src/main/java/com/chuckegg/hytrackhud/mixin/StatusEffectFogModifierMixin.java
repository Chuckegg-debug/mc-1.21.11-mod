package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.fog.BlindnessEffectFogModifier;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StatusEffectFogModifier.class)
public class StatusEffectFogModifierMixin {

@Inject(
        method = "shouldApply",
        at = @At("HEAD"),
        cancellable = true
)
private void hytrack$antiBlind(
        CameraSubmersionType submersionType,
        Entity entity,
        CallbackInfoReturnable<Boolean> cir
) {

    if (!HyTrackConfig.antiBlindEnabled) {
        return;
    }

    if (!((Object) this
            instanceof BlindnessEffectFogModifier)) {
        return;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.player == null
            || entity != client.player) {
        return;
    }

    cir.setReturnValue(false);
}

}
