package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class MixinClientPlayNetworkHandlerIncoming {

    @Inject(
            method = "tick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hytrack$onTick(CallbackInfo ci) {
        if (HyTrackConfig.blinkEnabled) {
            int mode = HyTrackConfig.blinkMode;
            if (mode == 1 || mode == 2) {
                ci.cancel();
            }
        }
    }
}
