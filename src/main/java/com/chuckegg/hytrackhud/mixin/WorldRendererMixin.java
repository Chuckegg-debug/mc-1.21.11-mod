package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.MurdererFinder;
import com.chuckegg.hytrackhud.TurboBypass;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

private static final double MAX_RENDER_DISTANCE_MULTIPLIER =
        1.0E9;

private static long hytrack$readyForcedCount = 0;
private static long hytrack$readyForcedWindowStart = 0;

@Inject(
        method = "fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V",
        at = @At("HEAD")
)
private void hytrack$clearTurboBeforeGather(
        Camera camera,
        Frustum frustum,
        RenderTickCounter renderTickCounter,
        WorldRenderState worldRenderState,
        CallbackInfo ci
) {

    TurboBypass.tick();
}

@Redirect(
        method = "fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/entity/Entity;setRenderDistanceMultiplier(D)V"
        )
)
private void hytrack$boostEntityRenderDistance(
        double vanillaMultiplier
) {

    // Always boost render distance for players/tracers, even when render is off
    // (players must remain visible for tracers to function)
    // Keep the boost active regardless of renderEnabled

    if (HyTrackConfig.debugLogging) {
        DebugLog.log(
                "boost",
                "fillEntityRenderStates multiplier: vanilla="
                        + vanillaMultiplier
                        + " -> boosted="
                        + MAX_RENDER_DISTANCE_MULTIPLIER
        );
    }

    Entity.setRenderDistanceMultiplier(
            MAX_RENDER_DISTANCE_MULTIPLIER
    );
}

@Redirect(
        method = "fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/render/WorldRenderer;isRenderingReady(Lnet/minecraft/util/math/BlockPos;)Z"
        )
)
private boolean hytrack$alwaysRenderingReady(
        WorldRenderer worldRenderer,
        BlockPos pos
) {

    // Always ready, even when render is off, so tracers/entities remain visible
    boolean ready =
            worldRenderer.isRenderingReady(pos);

    if (!ready) {

        hytrack$readyForcedCount++;

        long now =
                System.currentTimeMillis();

        if (hytrack$readyForcedWindowStart == 0) {
            hytrack$readyForcedWindowStart = now;
        }

        if (now - hytrack$readyForcedWindowStart > 5000L) {

            DebugLog.log(
                    "ready",
                    "isRenderingReady=false forced to true for "
                            + hytrack$readyForcedCount
                            + " entity checks in last "
                            + (now - hytrack$readyForcedWindowStart)
                            + "ms"
            );

            hytrack$readyForcedCount = 0;
            hytrack$readyForcedWindowStart = now;
        }
    }

    return true;
}

@Redirect(
        method = "fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"
        )
)
private boolean hytrack$forceEntityVisible(
        EntityRenderManager manager,
        Entity entity,
        Frustum frustum,
        double x,
        double y,
        double z
) {

    if (entity instanceof PlayerEntity) {
        return true;
    }

    if (!HyTrackConfig.renderEnabled) {
        return manager.shouldRender(
                entity,
                frustum,
                x,
                y,
                z
        );
    }

    if (entity instanceof ItemEntity
            && HyTrackConfig.itemEspEnabled) {
        return true;
    }

    if (entity instanceof PassiveEntity
            && HyTrackConfig.passiveMobEspEnabled) {
        return true;
    }

    return manager.shouldRender(
            entity,
            frustum,
            x,
            y,
            z
    );
}

}
