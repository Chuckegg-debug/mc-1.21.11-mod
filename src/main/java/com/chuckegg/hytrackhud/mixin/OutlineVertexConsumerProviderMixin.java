package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OutlineVertexConsumerProvider.class)
public class OutlineVertexConsumerProviderMixin {

@Inject(
        method = "draw",
        at = @At("HEAD")
)
private void hytrack$logDraw(CallbackInfo ci) {

    DebugLog.log(
            "outline_draw",
            "OutlineVertexConsumerProvider.draw()"
    );
}

}
