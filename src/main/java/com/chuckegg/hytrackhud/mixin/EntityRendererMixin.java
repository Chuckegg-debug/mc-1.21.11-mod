package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.MurdererFinder;
import com.chuckegg.hytrackhud.SheepWars;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

@Inject(
        method = "getDisplayName(Lnet/minecraft/entity/Entity;)Lnet/minecraft/text/Text;",
        at = @At("RETURN"),
        cancellable = true
)
private void hytrack$decorateNametag(
        Entity entity,
        CallbackInfoReturnable<Text> cir
) {

    Text original = cir.getReturnValue();

    if (original == null) {
        return;
    }

    if (HyTrackConfig.renderEnabled &&
            HyTrackConfig.nametagEnabled) {

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (entity == client.player) {

            return;
        }

        if (!(entity instanceof PlayerEntity)) {

            return;
        }

        String flat =
                original.getString();

        String[] lines =
                flat.split("\n", -1);

        if (lines.length <= 1) {

            cir.setReturnValue(Text.empty());

            return;
        }

        int blankIndex =
                lines.length - 2;

        lines[blankIndex] = "";

        StringBuilder rebuilt =
                new StringBuilder();

        for (int i = 0; i < lines.length; i++) {

            if (i > 0) {
                rebuilt.append("\n");
            }

            rebuilt.append(lines[i]);
        }

        Text result =
                Text.literal(rebuilt.toString())
                        .setStyle(original.getStyle());

        GameProfile profile =
                ((PlayerEntity) entity)
                        .getGameProfile();

        if (profile != null &&
                profile.name() != null) {

            result = SheepWars.decorateOnbSuffix(
                    profile.name(),
                    result
            );
        }

        cir.setReturnValue(result);

        return;
    }

    if (!(entity instanceof PlayerEntity player)) {
        return;
    }

    GameProfile profile = player.getGameProfile();

    if (profile == null || profile.name() == null) {
        return;
    }

    Text decorated =
            MurdererFinder.decorateTabName(
                    profile.name(),
                    original
            );

    if (decorated != original) {

        cir.setReturnValue(decorated);
    }
}

@Inject(
        method = "updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V",
        at = @At("RETURN")
)
private void hytrack$forceOutline(
        Entity entity,
        EntityRenderState state,
        float tickDelta,
        CallbackInfo ci
) {

    if (!HyTrackConfig.renderEnabled) {
        return;
    }

    if (!(entity instanceof PlayerEntity player)) {

        if (entity instanceof ItemEntity itemEntity) {

            if (!HyTrackConfig.itemEspEnabled) {
                return;
            }

            if (itemEntity.getStack().isEmpty()) {
                return;
            }

            state.outlineColor =
                    HyTrackConfig.getItemOutlineRgb();

            DebugLog.log(
                    "state-item-"
                            + itemEntity.getStack()
                            .getItem()
                            .toString(),
                    "ITEM reached updateRenderState: item="
                            + itemEntity.getStack().getItem().toString()
                            + " dist="
                            + Math.sqrt(state.squaredDistanceToCamera)
                            + " mult="
                            + Entity.getRenderDistanceMultiplier()
                            + " outlineColor="
                            + Integer.toHexString(state.outlineColor)
            );
        }

        // Ender Dragon (boss) - chams/glow support
        if (entity instanceof net.minecraft.entity.boss.dragon.EnderDragonEntity dragonEntity) {

            if (!HyTrackConfig.includeMobsEnabled) {
                return;
            }

            state.outlineColor = 0xFFFF5555;

            DebugLog.log(
                    "state-dragon",
                    "DRAGON reached updateRenderState: dist="
                            + Math.sqrt(state.squaredDistanceToCamera)
                            + " outlineColor="
                            + Integer.toHexString(state.outlineColor)
            );
        }

        // Mobs (passive, hostile, ambient like bats, neutral) - exclude non-moving entities
        // (armor stands, item frames, dropped items handled separately)
        if (entity instanceof net.minecraft.entity.mob.MobEntity mobEntity
                && !(entity instanceof net.minecraft.entity.decoration.ArmorStandEntity)) {

            boolean hostile = entity instanceof net.minecraft.entity.mob.HostileEntity
                    || entity instanceof net.minecraft.entity.mob.Monster;

            if (hostile) {

                if (!HyTrackConfig.includeMobsEnabled) {
                    return;
                }

                state.outlineColor = 0xFFFF5555;

            } else {

                if (!HyTrackConfig.includeMobsEnabled &&
                        !HyTrackConfig.passiveMobEspEnabled) {
                    return;
                }

                state.outlineColor =
                        HyTrackConfig.getOutlinePassiveMob();
            }

            DebugLog.log(
                    "state-mob",
                    (hostile ? "HOSTILE" : "PASSIVE")
                            + " reached updateRenderState: type="
                            + mobEntity.getType()
                            .getName()
                            .getString()
                            + " dist="
                            + Math.sqrt(state.squaredDistanceToCamera)
                            + " mult="
                            + Entity.getRenderDistanceMultiplier()
                            + " outlineColor="
                            + Integer.toHexString(state.outlineColor)
            );
        }

        return;
    }

    // Capture held item from render state for replay detection
    try {
        if (state instanceof net.minecraft.client.render.entity.state.ArmedEntityRenderState armedState) {
            net.minecraft.item.ItemStack mainHand = armedState.getMainHandItemStack();
            if (mainHand != null && !mainHand.isEmpty()) {
                java.util.UUID uuid = player.getUuid();
                String name = player.getName().getString().replaceAll("(?i)\\u00A7.", "").trim();
                if (!name.isEmpty()) {
                    MurdererFinder.capturedHeldItems.put(uuid, mainHand.copy());
                }
            }
        }
    } catch (Exception ignored) {
    }

    GameProfile profile = player.getGameProfile();

    if (profile == null || profile.name() == null) {
        return;
    }

    boolean roleDetect =
            HyTrackConfig.murdererFinderEnabled &&
                    HyTrackConfig.roleDetectionEnabled;

    boolean murderer =
            roleDetect &&
                    MurdererFinder.MURDERERS.contains(
                    profile.name()
            );

    boolean bow =
            roleDetect &&
                    MurdererFinder.BOW_HOLDERS.contains(
                    profile.name()
            );

    boolean infected =
            roleDetect &&
                    MurdererFinder.INFECTED.contains(
                    profile.name()
            );

    String category;

    if (murderer && bow) {

        state.outlineColor =
                HyTrackConfig.getOutlineBoth();

        category = "MURD+BOW";

    } else if (murderer) {

        state.outlineColor =
                HyTrackConfig.getOutlineMurderer();

        category = "MURD";

    } else if (bow) {

        state.outlineColor =
                HyTrackConfig.getOutlineBow();

        category = "BOW";

    } else if (infected) {

        state.outlineColor =
                HyTrackConfig.getOutlineBoth();

        category = "INFECTED";

    } else {

        state.outlineColor =
                HyTrackConfig.getOutlineRegular();

        category = "regular";
    }

    DebugLog.log(
            "state-player-" + profile.name(),
            "PLAYER reached updateRenderState: name="
                    + profile.name()
                    + " cat="
                    + category
                    + " dist="
                    + Math.sqrt(state.squaredDistanceToCamera)
                    + " mult="
                    + Entity.getRenderDistanceMultiplier()
                    + " outlineColor="
                    + Integer.toHexString(state.outlineColor)
    );
}

}
