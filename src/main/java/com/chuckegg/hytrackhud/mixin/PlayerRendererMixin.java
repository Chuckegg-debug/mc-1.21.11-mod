package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.MurdererFinder;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {

    @Inject(
            method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
            at = @At("RETURN")
    )
    private void hytrack$captureHeldItem(
            net.minecraft.entity.LivingEntity entity,
            net.minecraft.client.render.entity.state.LivingEntityRenderState state,
            float tickDelta,
            CallbackInfo ci
    ) {
        DebugLog.log("debug_mm_utils_render", "mixin fired for: " + entity.getClass().getSimpleName());

        if (!HyTrackConfig.murdererFinderEnabled) {
            return;
        }

        try {
            // Only capture for players
            if (!(entity instanceof PlayerEntity player)) return;

            // Cast to ArmedEntityRenderState to access getMainHandItemStack()
            net.minecraft.client.render.entity.state.ArmedEntityRenderState armedState = null;
            if (state instanceof net.minecraft.client.render.entity.state.ArmedEntityRenderState armed) {
                armedState = armed;
            }
            if (armedState == null) return;

            ItemStack mainHand = armedState.getMainHandItemStack();

            if (mainHand != null && !mainHand.isEmpty()) {
                UUID uuid = entity.getUuid();
                String name = entity.getName().getString().replaceAll("(?i)\\u00A7.", "").trim();
                if (name.isEmpty()) return;

                Identifier id = net.minecraft.registry.Registries.ITEM.getId(mainHand.getItem());
                String itemPath = id != null ? id.getPath() : "null";
                boolean knife = id != null && MurdererFinder.MURDER_ITEM_PATHS.contains(id.getPath());

                DebugLog.log(
                        "debug_mm_utils_render",
                        "render capture: name=" + name
                                + " heldItem=" + itemPath
                                + " knife=" + knife
                                + " uuid=" + uuid
                );

                // Store for MurdererFinder to use
                MurdererFinder.capturedHeldItems.put(uuid, mainHand.copy());
            }
        } catch (Exception e) {
            DebugLog.log(
                    "debug_mm_utils_render",
                    "render capture error: " + e.getMessage()
            );
        }
    }
}