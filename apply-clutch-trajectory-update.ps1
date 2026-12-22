$ErrorActionPreference = "Stop"

$file = Join-Path $PSScriptRoot "src\hot\java\com\chuckegg\hytrackhud\ClutchLogicImpl.java"
if (-not (Test-Path -LiteralPath $file)) {
    throw "Could not find ClutchLogicImpl.java at: $file. Run this script from the project folder or place it in the project root."
}

$source = [System.IO.File]::ReadAllText($file)

function Replace-ExactOnce {
    param(
        [string]$Text,
        [string]$Old,
        [string]$New,
        [string]$Description
    )
    $count = ([regex]::Matches($Text, [regex]::Escape($Old))).Count
    if ($count -ne 1) {
        throw "Expected exactly one match for '$Description', found $count. No file was written."
    }
    return $Text.Replace($Old, $New)
}

$oldImports = @'
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
'@

$newImports = @'
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

import java.util.List;
'@
$source = Replace-ExactOnce $source $oldImports $newImports "import block"

$oldPreAim = @'
                Vec3d playerPos = player.getEntityPos();
                double eyeHeight = player.getEyePos().y - playerPos.y;
                Vec3d preAimEye = eyeAt(playerPos, player.getVelocity(), eyeHeight,
                        scan.enterTicks + 0.5);
'@
$newPreAim = @'
                Vec3d preAimEye = scan.enterEye;
'@
$source = Replace-ExactOnce $source $oldPreAim $newPreAim "pre-aim eye calculation"

$oldPrediction = @'
        Vec3d vel = player.getVelocity();
        Vec3d pos = player.getEntityPos();
        Vec3d predicted = new Vec3d(
                pos.x + vel.x * predictionTicks,
                pos.y + vel.y * predictionTicks,
                pos.z + vel.z * predictionTicks
        );
'@
$newPrediction = @'
        Vec3d vel = player.getVelocity();
        Vec3d pos = player.getEntityPos();
        Trajectory trajectory = new Trajectory(world, player, 60);
        Vec3d predicted = trajectory.positionAt(Math.min(predictionTicks, 60.0));
'@
$source = Replace-ExactOnce $source $oldPrediction $newPrediction "linear future-position prediction"

$oldEntry = @'
        float enterTicks = (float) (isSideFace(best)
                ? timeToEnterFaceReach(pos, vel, eyeHeight, best, placeReach)
                : timeToEnterReach(pos, vel, eyeHeight, best.aimPoint, placeReach));
        Vec3d enterEye = eyeAt(pos, vel, eyeHeight, enterTicks);
'@
$newEntry = @'
        float enterTicks = (float) (isSideFace(best)
                ? timeToEnterFaceReach(trajectory, eyeHeight, best, placeReach)
                : timeToEnterReach(trajectory, eyeHeight, best.aimPoint, placeReach));
        Vec3d enterEye = trajectory.eyeAt(enterTicks, eyeHeight);
'@
$source = Replace-ExactOnce $source $oldEntry $newEntry "reach-entry trajectory calls"

$oldEyeAt = @'
    private static Vec3d eyeAt(Vec3d pos, Vec3d vel, double eyeHeight, double ticks) {
        return new Vec3d(
                pos.x + vel.x * ticks,
                pos.y + eyeHeight + vel.y * ticks - 0.04 * ticks * ticks,
                pos.z + vel.z * ticks
        );
    }

'@
$source = Replace-ExactOnce $source $oldEyeAt "" "old eyeAt approximation"

$oldSideSignature = @'
    private static double timeToEnterFaceReach(
            Vec3d pos, Vec3d vel, double eyeHeight, Target target, double reach) {
'@
$newSideSignature = @'
    private static double timeToEnterFaceReach(
            Trajectory trajectory, double eyeHeight, Target target, double reach) {
'@
$source = Replace-ExactOnce $source $oldSideSignature $newSideSignature "side-face reach method signature"

$oldPointSignature = @'
    private static double timeToEnterReach(
            Vec3d pos, Vec3d vel, double eyeHeight, Vec3d aimPoint, double reach
    ) {
'@
$newPointSignature = @'
    private static double timeToEnterReach(
            Trajectory trajectory, double eyeHeight, Vec3d aimPoint, double reach
    ) {
'@
$source = Replace-ExactOnce $source $oldPointSignature $newPointSignature "point reach method signature"

$source = Replace-ExactOnce $source `
    'Vec3d eye = eyeAt(pos, vel, eyeHeight, t);' `
    'Vec3d eye = trajectory.eyeAt(t, eyeHeight);' `
    "side-face eye sampling"

$source = Replace-ExactOnce $source `
    'if (eyeAt(pos, vel, eyeHeight, t).distanceTo(aimPoint) <= reach) {' `
    'if (trajectory.eyeAt(t, eyeHeight).distanceTo(aimPoint) <= reach) {' `
    "point eye sampling"

$trajectoryClass = @'
    /**
     * Predicts future movement using the normal airborne travel order:
     * add movement acceleration, resolve movement against the current world's
     * collision shapes, apply gravity, then apply air drag.
     *
     * The current speed-adjusted input is held constant over the horizon.
     * Future key changes and server corrections cannot be predicted.
     */
    private static final class Trajectory {
        private static final int MAX_TICKS = 60;
        private final Vec3d[] positions = new Vec3d[MAX_TICKS + 1];

        Trajectory(World world, PlayerEntity player, int ticks) {
            Vec3d position = player.getEntityPos();
            Vec3d velocity = player.getVelocity();
            Box box = player.getBoundingBox();
            positions[0] = position;

            // Vanilla's ordinary-player off-ground movement speed is 0.02F.
            // These fields already include the client-side input speed factors.
            Vec3d input = new Vec3d(player.sidewaysSpeed, 0.0, player.forwardSpeed);
            if (input.lengthSquared() > 1.0) {
                input = input.normalize();
            }
            input = input.multiply(0.02F);

            double yaw = Math.toRadians(player.getYaw());
            double sin = Math.sin(yaw);
            double cos = Math.cos(yaw);
            Vec3d acceleration = new Vec3d(
                    input.x * cos - input.z * sin,
                    0.0,
                    input.z * cos + input.x * sin
            );

            int count = Math.min(ticks, MAX_TICKS);
            for (int tick = 1; tick <= count; tick++) {
                // LivingEntity.updateVelocity adds the input acceleration
                // before moving the entity.
                velocity = velocity.add(acceleration);

                Vec3d requestedMovement = velocity;
                List<VoxelShape> collisions = world.getEntityCollisions(
                        player, box.stretch(requestedMovement));
                Vec3d actualMovement = Entity.adjustMovementForCollisions(
                        player, requestedMovement, box, world, collisions);

                position = position.add(actualMovement);
                box = box.offset(actualMovement);

                // Entity.move cancels velocity on axes blocked by collision.
                if (actualMovement.x != requestedMovement.x) {
                    velocity = velocity.withAxis(Direction.Axis.X, 0.0);
                }
                if (actualMovement.y != requestedMovement.y) {
                    velocity = velocity.withAxis(Direction.Axis.Y, 0.0);
                }
                if (actualMovement.z != requestedMovement.z) {
                    velocity = velocity.withAxis(Direction.Axis.Z, 0.0);
                }

                // LivingEntity.travelMidAir applies gravity after movement.
                if (player.hasStatusEffect(StatusEffects.LEVITATION)) {
                    int amplifier = player.getStatusEffect(StatusEffects.LEVITATION).getAmplifier();
                    velocity = velocity.add(0.0,
                            (0.05 * (amplifier + 1) - velocity.y) * 0.2, 0.0);
                } else {
                    double gravity = player.getFinalGravity();
                    if (velocity.y <= 0.0 && player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
                        gravity = Math.min(gravity, 0.01);
                    }
                    velocity = velocity.add(0.0, -gravity, 0.0);
                }

                // Normal player airborne drag: 0.91 horizontally, 0.98 vertically.
                velocity = new Vec3d(
                        velocity.x * 0.91,
                        velocity.y * 0.98,
                        velocity.z * 0.91
                );
                positions[tick] = position;
            }

            for (int tick = count + 1; tick <= MAX_TICKS; tick++) {
                positions[tick] = position;
            }
        }

        Vec3d positionAt(double ticks) {
            double clamped = Math.max(0.0, Math.min(MAX_TICKS, ticks));
            int wholeTicks = (int) Math.floor(clamped);
            int nextTick = Math.min(MAX_TICKS, wholeTicks + 1);
            double fraction = clamped - wholeTicks;
            return positions[wholeTicks].lerp(positions[nextTick], fraction);
        }

        Vec3d eyeAt(double ticks, double eyeHeight) {
            return positionAt(ticks).add(0.0, eyeHeight, 0.0);
        }
    }

'@

$marker = '    private static Target facingPlayerTarget(World world, BlockPos solidPos, BlockPos playerBlock) {'
$source = Replace-ExactOnce $source $marker ($trajectoryClass + $marker) "trajectory class insertion"

# Write only after every expected source block has matched exactly once.
[System.IO.File]::WriteAllText($file, $source, [System.Text.UTF8Encoding]::new($false))
Write-Host "Updated ClutchLogicImpl.java with tick-by-tick airborne prediction."
Write-Host "Next: .\gradlew build"
