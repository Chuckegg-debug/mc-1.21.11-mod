package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.Chams;
import com.chuckegg.hytrackhud.ClutchAssist;
import com.chuckegg.hytrackhud.ProjectionCapture;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

@Unique
private boolean hytrack$capturedWorldProjection = false;

@Inject(
        method = "renderWorld",
        at = @At("HEAD")
)
private void hytrack$resetCapture(
        net.minecraft.client.render.RenderTickCounter tickCounter,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci
) {

    this.hytrack$capturedWorldProjection = false;

    Chams.beginFrame();
}

// The client player ignores partialTicks in getYaw/getPitch, so easing in the
// 20 Hz client tick produces visible stepping. Advance the camera easing once
// per render frame instead.
@Inject(
        method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
        at = @At("HEAD")
)
private void hytrack$clutchSmoothCamera(
        net.minecraft.client.render.RenderTickCounter tickCounter,
        boolean renderInWorld,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci
) {
    ClutchAssist.onFrame(tickCounter.getDynamicDeltaTicks());
}

@Inject(
        method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;",
        at = @At("RETURN")
)
private void hytrack$captureProjection(
        float fovDegrees,
        CallbackInfoReturnable<Matrix4f> cir
) {

    if (this.hytrack$capturedWorldProjection) {
        return;
    }

    Matrix4f projection =
            cir.getReturnValue();

    if (projection != null) {

        ProjectionCapture.set(projection);

        this.hytrack$capturedWorldProjection = true;
    }
}

}
