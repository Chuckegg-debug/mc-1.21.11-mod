package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.Chams;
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
