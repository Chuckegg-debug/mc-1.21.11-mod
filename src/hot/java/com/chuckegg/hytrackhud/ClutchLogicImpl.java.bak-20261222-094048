package com.chuckegg.hytrackhud;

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
 
public final class ClutchLogicImpl implements ClutchLogic {

    // Gated by the "clutch_assist" toggle (debugKeyEnabled matches prefixes).
    // Separate keys matter: DebugLog throttles one message per key per 2 seconds.
    private static final String KEY = "clutch_assist";
    private static final String KEY_FOUND = "clutch_assist_found";
    private static final String KEY_LOCKED = "clutch_assist_locked";
    private static final String KEY_PLACED = "clutch_assist_placed";
    private static final String KEY_RESTORE = "clutch_assist_restore";
    private static final String KEY_PREDICT = "clutch_assist_predict";
    private static final String KEY_ABANDON = "clutch_assist_abandon";

    private enum Mode { IDLE, AIMING, RETURNING }

    private static Mode mode = Mode.IDLE;
    private static int ticksActive = 0;

    // Once the one-time aim finishes we stop touching the camera completely.
    // Re-aiming every tick from a changing eye position was the jitter source.
    private static boolean aimSettled = false;
    private static boolean suppressedUntilLanded = false;

    // Driven by /mouse for isolating the camera movement from clutch logic.
    private static boolean testMode = false;
    private static float testDuration = Float.NaN;

    // Rotation we applied on the previous FRAME.
    private static float lastAppliedYaw = Float.NaN;
    private static float lastAppliedPitch = Float.NaN;

    private static float savedYaw = Float.NaN;
    private static float savedPitch = Float.NaN;
    private static float fromYaw = 0.0f;
    private static float fromPitch = 0.0f;
    private static float toYaw = 0.0f;
    private static float toPitch = 0.0f;
    private static float progress = 0.0f;
    // One-shot ease must finish BEFORE the block enters interaction reach.
    private static float aimDurationTicks = Float.NaN;

    private static Target lockedTarget = null;

    @Override
    public void tick(MinecraftClient client) {
        if (!HyTrackConfig.clutchAssistEnabled || client.player == null || client.world == null) {
            suppressedUntilLanded = false;
            hardReset();
            return;
        }

        // /mouse owns the camera while a test is running. This MUST come before
        // the creative/spectator check, which calls hardReset() every tick.
        if (testMode) {
            return;
        }

        PlayerEntity player = client.player;
        World world = client.world;

        if (player.isCreative() || player.isSpectator()) {
            suppressedUntilLanded = false;
            hardReset();
            return;
        }

        float currentYaw = player.getYaw();
        float currentPitch = player.getPitch();

        if (player.isOnGround() || player.isClimbing()) {
            suppressedUntilLanded = false;
            if (mode == Mode.AIMING) {
                beginReturn(currentYaw, currentPitch);
            }
            return;
        }

        if (suppressedUntilLanded) {
            // Target was abandoned; do not start another camera move mid-fall.
            return;
        }

        if (mode == Mode.RETURNING) {
            return; // onFrame owns the one-time return
        }

        if (mode == Mode.AIMING && lockedTarget != null &&
                !world.getBlockState(lockedTarget.placePos).isAir()) {
            DebugLog.log(
                    KEY_PLACED,
                    "clutch block placed into %s - easing view back".formatted(lockedTarget.placePos)
            );
            beginReturn(currentYaw, currentPitch);
            return;
        }

        float speed = HyTrackConfig.clutchAssistSpeed;
        double minFallDistance = HyTrackConfig.clutchAssistMinFall;
        double maxReach = HyTrackConfig.clutchAssistMaxReach;
        // Use the game's actual block interaction range (4.5 by default;
        // 3.0 is the ENTITY range). Guessing 3.0 made held right-click fire
        // ~1.5 blocks BEFORE our predicted reach entry, hitting the block above.
        double placeReach = player.getBlockInteractionRange();
        int scanDepth = Math.max(1, HyTrackConfig.clutchAssistScanDepth);
        int predictionTicks = Math.max(0, HyTrackConfig.clutchAssistPredictionTicks);

        if (player.fallDistance < minFallDistance) {
            DebugLog.log(KEY, "fall too low: %.2f < %.2f".formatted(player.fallDistance, minFallDistance));
            hardReset();
            return;
        }

        if (!isHoldingPlaceableBlock(player)) {
            DebugLog.log(KEY, "not holding a placeable block");
            hardReset();
            return;
        }

        Vec3d eyePos = player.getEyePos();

        if (mode == Mode.AIMING && lockedTarget != null) {
            // If the player has fallen past the block, or it went out of reach,
            // give up on this clutch rather than correcting the camera again.
            if (player.getY() < lockedTarget.placePos.getY()) {
                DebugLog.log(
                        KEY_ABANDON,
                        "player passed block at y=%d (feet %.2f) - abandoning clutch"
                                .formatted(lockedTarget.placePos.getY(), player.getY())
                );
                suppressedUntilLanded = true;
                hardReset();
                return;
            }
            // Do NOT gate on maxReach here: at acquisition the target is 7-14
            // blocks away, and with Max Reach set low that abandoned every lock.
            if (!isStillValid(world, lockedTarget)) {
                DebugLog.log(KEY_ABANDON, "locked block became unusable - abandoning clutch");
                suppressedUntilLanded = true;
                hardReset();
                return;
            }
        }

        if (lockedTarget == null) {
            ScanResult scan = findClutchTarget(world, player, scanDepth, maxReach, placeReach, predictionTicks);
            Target target = scan.target;
            if (target == null) {
                DebugLog.log(
                        KEY,
                        "no landable block in 3x%d x3 area (scanned=%d solid=%d usable=%d offColumn=%d)"
                                .formatted(scanDepth, scan.scanned, scan.solid, scan.airFacing, scan.offColumn)
                );
                hardReset();
                return;
            }
            lockedTarget = target;

            // Pre-aim for a point shortly after the target face first enters
            // reach. The exact valid pitch interval is recalculated during the
            // fall by onFrame(), rather than aiming at the face centre.
            if (isSideFace(target)) {
                Vec3d preAimEye = scan.enterEye;
                AimSolution aim = calculateSideFaceAim(target, preAimEye, placeReach);
                toYaw = aim.valid ? aim.yaw : target.yawDegrees;
                if (aim.valid) {
                    toPitch = aim.pitch;
                } else {
                    toPitch = pitchToPoint(preAimEye, target.aimPoint);
                }
            } else {
                toYaw = currentYaw;
                toPitch = pitchToPoint(scan.enterEye, target.aimPoint);
            }

            fromYaw = currentYaw;
            fromPitch = currentPitch;
            progress = 0.0f;
            aimSettled = false;

            // Finish the single camera move ~1.5 ticks before the face enters
            // reach, so a held right-click sees the FINAL angle when it fires.
            float configDuration = 6.0f + (1.0f - speed) * 6.0f;
            aimDurationTicks = Math.min(configDuration, Math.max(0.5f, scan.enterTicks - 1.5f));

            DebugLog.log(
                    KEY_PREDICT,
                    "focus=%s vel=(%.2f %.2f %.2f) scanTicks=%d reach=%.1f enterTicks=%.1f aimTicks=%.1f enterEye=(%.2f %.2f %.2f) scanned=%d solid=%d usable=%d offColumn=%d"
                            .formatted(
                                    scan.focus, scan.vel.x, scan.vel.y, scan.vel.z, predictionTicks,
                                    placeReach, scan.enterTicks, aimDurationTicks,
                                    scan.enterEye.x, scan.enterEye.y, scan.enterEye.z,
                                    scan.scanned, scan.solid, scan.airFacing, scan.offColumn
                            )
            );
            DebugLog.log(
                    KEY_FOUND,
                    "solid=%s %s face air -> placing into %s, aim=(%.2f %.2f %.2f), dist=%.2f"
                            .formatted(
                                    target.solid, target.face, target.placePos,
                                    target.aimPoint.x, target.aimPoint.y, target.aimPoint.z,
                                    eyePos.distanceTo(target.aimPoint)
                            )
            );
        }

        if (mode != Mode.AIMING) {
            savedYaw = currentYaw;
            savedPitch = currentPitch;
            fromYaw = currentYaw;
            fromPitch = currentPitch;
            progress = 0.0f;
            aimSettled = false;
            mode = Mode.AIMING;
        }

        ticksActive++;
    }

    /**
     * Called once per render frame. Eases to the ONE precomputed angle, then
     * stops touching the camera. There are no per-frame/per-tick corrections.
     */
    @Override
    public void onFrame(float deltaTicks) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null || !client.options.useKey.isPressed()) {
            return; // Never move the camera while any GUI/menu is open.
        }
        if (mode == Mode.IDLE) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }

        if (viewMovedByPlayer(player.getYaw(), player.getPitch())) {
            DebugLog.log(
                    KEY,
                    "view changed externally (yaw %.2f pitch %.2f vs applied %.2f %.2f) - aborting"
                            .formatted(
                                    normalizeYaw(player.getYaw()), player.getPitch(),
                                    normalizeYaw(lastAppliedYaw), lastAppliedPitch
                            )
            );
            hardReset();
            return;
        }

        if (!testMode && mode == Mode.AIMING && HyTrackConfig.clutchAssistTrackTarget) {
            // For side faces, aim at the CENTER of the currently valid angular
            // interval. Its lower bound is the face's top edge; its upper bound
            // is whichever comes first: the bottom edge or interaction reach.
            // This is the key to keeping the ray on the face for as long as
            // possible while the player falls.
            Target t = lockedTarget;
            if (t != null && isSideFace(t)) {
                AimSolution aim = calculateSideFaceAim(t, player.getEyePos(),
                        player.getBlockInteractionRange());
                if (aim.valid) {
                    applyLikeMouse(player, aim.yaw, aim.pitch);
                    return;
                }
            } else if (t != null) {
                applyLikeMouse(player, player.getYaw(), pitchToPoint(player.getEyePos(), t.aimPoint));
                return;
            }
            // Before the face enters reach, let the normal easing finish its
            // pre-aim. Once it enters reach this branch takes over.
        }

        if (mode == Mode.AIMING && aimSettled) {
            return; // one-shot hands off - no further camera writes of any kind
        }

        float dt = Math.max(0.0f, Math.min(deltaTicks, 1.0f));
        float duration = mode == Mode.AIMING
                ? (testMode && !Float.isNaN(testDuration)
                        ? testDuration
                        : Float.isNaN(aimDurationTicks)
                                ? 6.0f + (1.0f - HyTrackConfig.clutchAssistSpeed) * 6.0f
                                : aimDurationTicks)
                : 8.0f + (1.0f - HyTrackConfig.clutchAssistSpeed) * 6.0f;

        progress = Math.min(1.0f, progress + dt / duration);
        float alpha = ease(progress);

        float desiredYaw = mode == Mode.AIMING
                ? lerpAngle(fromYaw, toYaw, alpha)
                : lerpAngle(fromYaw, savedYaw, alpha);
        float desiredPitch = mode == Mode.AIMING
                ? fromPitch + (toPitch - fromPitch) * alpha
                : fromPitch + (savedPitch - fromPitch) * alpha;

        applyLikeMouse(player, desiredYaw, desiredPitch);

        if (progress >= 1.0f) {
            if (mode == Mode.RETURNING) {
                applyLikeMouse(player, savedYaw, savedPitch);
                DebugLog.log(
                        KEY_RESTORE,
                        "view restored to yaw %.2f pitch %.2f".formatted(normalizeYaw(savedYaw), savedPitch)
                );
                hardReset();
            } else {
                aimSettled = true;
                if (testMode) {
                    DebugLog.log(
                            KEY_LOCKED,
                            "/mouse test finished at yaw %.2f pitch %.2f"
                                    .formatted(normalizeYaw(toYaw), toPitch)
                    );
                } else if (HyTrackConfig.clutchAssistTrackTarget && lockedTarget != null) {
                    DebugLog.log(
                            KEY_LOCKED,
                            "tracking locked target %s %s - smooth per-frame aim"
                                    .formatted(lockedTarget.solid, lockedTarget.face)
                    );
                } else {
                    DebugLog.log(
                            KEY_LOCKED,
                            "aim locked at yaw %.2f pitch %.2f - no further camera changes"
                                    .formatted(normalizeYaw(toYaw), toPitch)
                    );
                }
            }
        }
    }

    /** Starts the /mouse camera test using the exact same easing as the clutch. */
    @Override
    public void startTestAim(float yaw, float pitch, float durationTicks) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }
        hardReset();
        testMode = true;
        testDuration = durationTicks > 0 ? durationTicks : Float.NaN;
        savedYaw = player.getYaw();
        savedPitch = player.getPitch();
        fromYaw = savedYaw;
        fromPitch = savedPitch;
        toYaw = (float) normalizeYaw(yaw);
        toPitch = (float) clamp(pitch, -89.0, 89.0);
        progress = 0.0f;
        aimSettled = false;
        lastAppliedYaw = savedYaw;
        lastAppliedPitch = savedPitch;
        mode = Mode.AIMING;
        DebugLog.log(
                KEY_LOCKED,
                "/mouse test from yaw %.2f pitch %.2f -> yaw %.2f pitch %.2f (duration %s)"
                        .formatted(normalizeYaw(fromYaw), fromPitch, toYaw, toPitch,
                                Float.isNaN(durationTicks) ? "auto" : durationTicks + " ticks")
        );
    }

    @Override
    public void stopTest(boolean restoreView) {
        if (!testMode) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (restoreView && player != null && !Float.isNaN(savedYaw)) {
            beginReturn(player.getYaw(), player.getPitch());
        } else {
            hardReset();
        }
    }

    public static boolean isTestMode() {
        return testMode;
    }

    private static void beginReturn(float yaw, float pitch) {
        mode = Mode.RETURNING;
        fromYaw = yaw;
        fromPitch = pitch;
        progress = 0.0f;
    }

    /**
     * Rotates through the same path real mouse input uses. changeLookDirection
     * multiplies its arguments by 0.15f (verified in Entity's bytecode).
     */
    private static void applyLikeMouse(PlayerEntity player, float yaw, float pitch) {
        float deltaYaw = (float) normalizeYaw(yaw - player.getYaw());
        float deltaPitch = pitch - player.getPitch();
        player.changeLookDirection(deltaYaw / 0.15f, deltaPitch / 0.15f);
        lastAppliedYaw = player.getYaw();
        lastAppliedPitch = player.getPitch();
    }

    private static boolean viewMovedByPlayer(float yaw, float pitch) {
        return !Float.isNaN(lastAppliedYaw) &&
                (Math.abs(normalizeYaw(yaw - lastAppliedYaw)) > 3.0 ||
                        Math.abs(pitch - lastAppliedPitch) > 3.0);
    }

    private static float ease(float t) {
        return t < 0.5f ? 4.0f * t * t * t : 1.0f - (float) Math.pow(-2.0f * t + 2.0f, 3) / 2.0f;
    }

    private static float lerpAngle(float from, float to, float t) {
        return (float) normalizeYaw(from + normalizeYaw(to - from) * t);
    }

    /**
     * Scans 3 x depth x 3 around the player's predicted FUTURE position, and
     * accepts only blocks whose face puts the new block in that column.
     */
    private static ScanResult findClutchTarget(
            World world, PlayerEntity player, int depth, double maxReach,
            double placeReach, int predictionTicks
    ) {
        Vec3d vel = player.getVelocity();
        Vec3d pos = player.getEntityPos();
        Trajectory trajectory = new Trajectory(world, player, 60);
        Vec3d predicted = trajectory.positionAt(Math.min(predictionTicks, 60.0));
        BlockPos focus = new BlockPos(
                (int) Math.floor(predicted.x),
                (int) Math.floor(predicted.y),
                (int) Math.floor(predicted.z)
        );
        double eyeHeight = player.getEyePos().y - pos.y;
        Vec3d eyePos = player.getEyePos();

        Target best = null;
        double bestDist = Double.MAX_VALUE;
        int scanned = 0;
        int solid = 0;
        int airFacing = 0;
        int offColumn = 0;

        for (int dy = -1; dy >= -depth; dy--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    scanned++;

                    BlockPos solidPos = focus.add(dx, dy, dz);
                    BlockState state = world.getBlockState(solidPos);
                    if (!state.isSolidBlock(world, solidPos)) {
                        continue;
                    }
                    solid++;

                    Target candidate = facingPlayerTarget(world, solidPos, focus);
                    if (candidate == null) {
                        continue;
                    }
                    airFacing++;

                    if (candidate.placePos.getX() != focus.getX() ||
                            candidate.placePos.getZ() != focus.getZ()) {
                        offColumn++;
                        continue;
                    }

                    // Do NOT filter by distance from the current eye: at
                    // acquisition the block is usually 7-9 blocks down, and the
                    // player falls into interaction reach before placing.
                    double dist = eyePos.distanceTo(candidate.aimPoint);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = candidate;
                    }
                }
            }
        }

        if (best == null) {
            return new ScanResult(null, focus, vel, null, 0.0f,
                    scanned, solid, airFacing, offColumn);
        }

        // Predict when ANY point on the actual face first enters interaction
        // reach. Using the face centre here was too conservative: the upper
        // edge can be reachable substantially earlier than the centre.
        float enterTicks = (float) (isSideFace(best)
                ? timeToEnterFaceReach(trajectory, eyeHeight, best, placeReach)
                : timeToEnterReach(trajectory, eyeHeight, best.aimPoint, placeReach));
        Vec3d enterEye = trajectory.eyeAt(enterTicks, eyeHeight);

        // No maxReach gate: the target is chosen by the 3 x depth x 3 scan and
        // placement is governed solely by the game's block interaction range.
        return new ScanResult(best, focus, vel, enterEye, enterTicks,
                scanned, solid, airFacing, offColumn);
    }


    private static boolean isSideFace(Target target) {
        return target != null && (target.face.equals("+X") || target.face.equals("-X")
                || target.face.equals("+Z") || target.face.equals("-Z"));
    }

    private static float pitchToPoint(Vec3d eye, Vec3d point) {
        double dx = point.x - eye.x;
        double dy = point.y - eye.y;
        double dz = point.z - eye.z;
        return (float) clamp(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))), -89.0, 89.0);
    }

    /**
     * Finds the widest-margin aim angle for the currently reachable portion
     * of a vertical block face. Yaw stays perpendicular to the face whenever
     * the player's projection is already inside its width; otherwise it aims
     * at the nearest point along that width.
     */
    private static AimSolution calculateSideFaceAim(Target target, Vec3d eye, double reach) {
        BlockPos block = target.solid;
        double minX = block.getX();
        double maxX = minX + 1.0;
        double minZ = block.getZ();
        double maxZ = minZ + 1.0;
        double hitX = eye.x;
        double hitZ = eye.z;
        switch (target.face) {
            case "+X" -> {
                hitX = maxX;
                hitZ = clamp(eye.z, minZ + 1.0e-4, maxZ - 1.0e-4);
            }
            case "-X" -> {
                hitX = minX;
                hitZ = clamp(eye.z, minZ + 1.0e-4, maxZ - 1.0e-4);
            }
            case "+Z" -> {
                hitZ = maxZ;
                hitX = clamp(eye.x, minX + 1.0e-4, maxX - 1.0e-4);
            }
            case "-Z" -> {
                hitZ = minZ;
                hitX = clamp(eye.x, minX + 1.0e-4, maxX - 1.0e-4);
            }
            default -> { return AimSolution.invalid(); }
        }

        double dx = hitX - eye.x;
        double dz = hitZ - eye.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 1.0e-6 || horizontalDistance >= reach) {
            return AimSolution.invalid();
        }

        double topY = block.getY() + 1.0;
        double bottomY = block.getY();
        // Positive Minecraft pitch looks downward.
        double pitchAtTop = Math.toDegrees(Math.atan2(eye.y - topY, horizontalDistance));
        double pitchAtBottom = Math.toDegrees(Math.atan2(eye.y - bottomY, horizontalDistance));
        double maxVerticalFromReach = Math.sqrt(Math.max(0.0,
                reach * reach - horizontalDistance * horizontalDistance));
        double pitchAtReach = Math.toDegrees(Math.atan2(maxVerticalFromReach, horizontalDistance));

        double lowerPitch = Math.max(-89.0, pitchAtTop);
        double upperPitch = Math.min(pitchAtBottom, pitchAtReach);
        if (lowerPitch > upperPitch || upperPitch < -89.0 || lowerPitch > 89.0) {
            return AimSolution.invalid();
        }

        float yaw = (float) normalizeYaw(Math.toDegrees(Math.atan2(-dx, dz)));
        float pitch = (float) clamp((lowerPitch + upperPitch) * 0.5, -89.0, 89.0);
        return new AimSolution(yaw, pitch, true);
    }

    /** First predicted tick at which the reach sphere intersects any part of a side face. */
    private static double timeToEnterFaceReach(
            Trajectory trajectory, double eyeHeight, Target target, double reach) {
        BlockPos block = target.solid;
        double minX = block.getX();
        double maxX = minX + 1.0;
        double minZ = block.getZ();
        double maxZ = minZ + 1.0;
        double bottomY = block.getY();
        double topY = bottomY + 1.0;
        for (int i = 0; i <= 600; i++) {
            double t = i * 0.1;
            Vec3d eye = trajectory.eyeAt(t, eyeHeight);
            double dx;
            double dz;
            switch (target.face) {
                case "+X" -> {
                    dx = maxX - eye.x;
                    dz = clamp(eye.z, minZ, maxZ) - eye.z;
                }
                case "-X" -> {
                    dx = minX - eye.x;
                    dz = clamp(eye.z, minZ, maxZ) - eye.z;
                }
                case "+Z" -> {
                    dx = clamp(eye.x, minX, maxX) - eye.x;
                    dz = maxZ - eye.z;
                }
                case "-Z" -> {
                    dx = clamp(eye.x, minX, maxX) - eye.x;
                    dz = minZ - eye.z;
                }
                default -> { return 60.0; }
            }
            double dy = eye.y > topY ? eye.y - topY : eye.y < bottomY ? bottomY - eye.y : 0.0;
            if (dx * dx + dy * dy + dz * dz <= reach * reach) {
                return t;
            }
            // Once the eye has fallen below the face, it cannot re-enter from above.
            if (eye.y < bottomY - 0.5) {
                break;
            }
        }
        return 60.0;
    }

    /** First t (ticks) at which the falling eye is within reach of the face. */
    private static double timeToEnterReach(
            Trajectory trajectory, double eyeHeight, Vec3d aimPoint, double reach
    ) {
        for (int i = 0; i <= 600; i++) {
            double t = i * 0.1;
            if (trajectory.eyeAt(t, eyeHeight).distanceTo(aimPoint) <= reach) {
                return t;
            }
        }
        return 60.0;
    }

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
    private static Target facingPlayerTarget(World world, BlockPos solidPos, BlockPos playerBlock) {
        int toX = playerBlock.getX() - solidPos.getX();
        int toZ = playerBlock.getZ() - solidPos.getZ();

        if (toX == 0 && toZ == 0) {
            BlockPos placePos = solidPos.up();
            if (!world.getBlockState(placePos).isAir()) {
                return null;
            }
            Vec3d aimPoint = new Vec3d(
                    solidPos.getX() + 0.5,
                    solidPos.getY() + 1.0,
                    solidPos.getZ() + 0.5
            );
            return new Target(solidPos, placePos, aimPoint, "top", Float.NaN);
        }

        Target best = null;

        if (toX != 0) {
            int sign = Integer.signum(toX);
            BlockPos placePos = solidPos.add(sign, 0, 0);
            if (world.getBlockState(placePos).isAir()) {
                Vec3d aimPoint = new Vec3d(
                        solidPos.getX() + 0.5 + sign * 0.5,
                        solidPos.getY() + 0.5,
                        solidPos.getZ() + 0.5
                );
                float faceYaw = sign > 0 ? 90.0f : -90.0f;
                best = new Target(solidPos, placePos, aimPoint, sign > 0 ? "+X" : "-X", faceYaw);
            }
        }

        if (toZ != 0) {
            int sign = Integer.signum(toZ);
            BlockPos placePos = solidPos.add(0, 0, sign);
            if (world.getBlockState(placePos).isAir()) {
                Vec3d aimPoint = new Vec3d(
                        solidPos.getX() + 0.5,
                        solidPos.getY() + 0.5,
                        solidPos.getZ() + 0.5 + sign * 0.5
                );
                float faceYaw = sign > 0 ? 180.0f : 0.0f;
                Target candidate = new Target(
                        solidPos, placePos, aimPoint, sign > 0 ? "+Z" : "-Z", faceYaw
                );
                if (best == null || Math.abs(toZ) > Math.abs(toX)) {
                    best = candidate;
                }
            }
        }

        return best;
    }

    private static boolean isStillValid(World world, Target target) {
        return world.getBlockState(target.solid).isSolidBlock(world, target.solid)
                && world.getBlockState(target.placePos).isAir();
    }

    private static boolean isHoldingPlaceableBlock(PlayerEntity player) {
        return isBlockItem(player.getMainHandStack()) || isBlockItem(player.getOffHandStack());
    }

    private static boolean isBlockItem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    private static double normalizeYaw(double yaw) {
        yaw %= 360.0;
        if (yaw < -180.0) yaw += 360.0;
        if (yaw > 180.0) yaw -= 360.0;
        return yaw;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void hardReset() {
        mode = Mode.IDLE;
        ticksActive = 0;
        aimSettled = false;
        testMode = false;
        testDuration = Float.NaN;
        lastAppliedYaw = Float.NaN;
        lastAppliedPitch = Float.NaN;
        savedYaw = Float.NaN;
        savedPitch = Float.NaN;
        progress = 0.0f;
        aimDurationTicks = Float.NaN;
        lockedTarget = null;
    }

    @Override
    public boolean isActive() {
        return mode != Mode.IDLE;
    }

    @Override
    public int getTicksActive() {
        return ticksActive;
    }

    @Override
    public void reset() {
        hardReset();
    }

    private static final class AimSolution {
        final float yaw;
        final float pitch;
        final boolean valid;

        AimSolution(float yaw, float pitch, boolean valid) {
            this.yaw = yaw;
            this.pitch = pitch;
            this.valid = valid;
        }

        static AimSolution invalid() {
            return new AimSolution(0.0f, 0.0f, false);
        }
    }

    private static final class Target {
        final BlockPos solid;
        final BlockPos placePos;
        final Vec3d aimPoint;
        final String face;
        final float yawDegrees;

        Target(BlockPos solid, BlockPos placePos, Vec3d aimPoint, String face, float yawDegrees) {
            this.solid = solid;
            this.placePos = placePos;
            this.aimPoint = aimPoint;
            this.face = face;
            this.yawDegrees = yawDegrees;
        }
    }

    private static final class ScanResult {
        final Target target;
        final BlockPos focus;
        final Vec3d vel;
        final Vec3d enterEye;
        final float enterTicks;
        final int scanned;
        final int solid;
        final int airFacing;
        final int offColumn;

        ScanResult(Target target, BlockPos focus, Vec3d vel, Vec3d enterEye, float enterTicks,
                   int scanned, int solid, int airFacing, int offColumn) {
            this.target = target;
            this.focus = focus;
            this.vel = vel;
            this.enterEye = enterEye;
            this.enterTicks = enterTicks;
            this.scanned = scanned;
            this.solid = solid;
            this.airFacing = airFacing;
            this.offColumn = offColumn;
        }
    }
}
