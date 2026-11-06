package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.mixin.LivingEntityAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {

    @Shadow
    private int ticksToNextAutoJump;

    @Inject(
            method = "tickMovement",
            at = @At("HEAD")
    )
    private void hytrack$noJumpDelay(
            CallbackInfo ci
    ) {
        if (!HyTrackConfig.noJumpDelay) {
            return;
        }

        ClientPlayerEntity self =
                (ClientPlayerEntity) (Object) this;

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null
                && mc.options.jumpKey.isPressed()
                && self.isOnGround()) {

            ((LivingEntityAccessor) (Object) this)
                    .setJumpingCooldown(0);

            this.ticksToNextAutoJump = 0;
        }
    }

    @Inject(
            method = "getCrosshairTarget(F Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/hit/HitResult;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void hytrack$prioritizeBlackHoles(
            float tickDelta,
            Entity entity,
            CallbackInfoReturnable<HitResult> cir
    ) {

        if (!HyTrackConfig.prioritizeBlackHoles) {
            return;
        }

        ClientPlayerEntity self =
                (ClientPlayerEntity) (Object) this;

        HitResult original =
                cir.getReturnValue();

        if (original.getType() == HitResult.Type.ENTITY) {

            EntityHitResult entityHit =
                    (EntityHitResult) original;

            if (entityHit.getEntity() instanceof SheepEntity &&
                    ((SheepEntity) entityHit.getEntity()).getColor() == DyeColor.BLACK) {

                return;
            }
        }

        Entity target =
                hytrack$findBlackHoleSheep(
                        self,
                        tickDelta
                );

        if (target != null) {

            cir.setReturnValue(
                    new EntityHitResult(
                            target,
                            new Vec3d(
                                    target.getX(),
                                    target.getY(),
                                    target.getZ()
                            )
                    )
            );
        }
    }

    private static Entity hytrack$findBlackHoleSheep(
            ClientPlayerEntity self,
            float tickDelta
    ) {

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.world == null) {
            return null;
        }

        Vec3d eyePos = self.getEyePos();

        Vec3d lookVec = self.getRotationVec(tickDelta);

        double maxReach =
                self.getEntityInteractionRange();

        Entity closest = null;

        double closestDist = maxReach;

        for (Entity target :
                client.world.getEntities()) {

            if (!(target instanceof SheepEntity sheep)) {
                continue;
            }

            if (sheep.getColor() != DyeColor.BLACK) {
                continue;
            }

            Box box = target.getBoundingBox();

            double step = 0.05;

            for (double d = 0.05;
                    d <= maxReach;
                    d += step) {

                Vec3d point =
                        eyePos.add(
                                lookVec.x * d,
                                lookVec.y * d,
                                lookVec.z * d
                        );

                if (box.contains(
                        point.x,
                        point.y,
                        point.z)) {

                    double dist =
                            eyePos.distanceTo(point);

                    if (dist < closestDist) {

                        closestDist = dist;
                        closest = target;
                    }

                    break;
                }
            }
        }

        return closest;
    }
}
