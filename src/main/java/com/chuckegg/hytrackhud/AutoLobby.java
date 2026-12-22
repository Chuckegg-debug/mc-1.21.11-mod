package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AutoLobby {

    private static final int FALL_TICKS_THRESHOLD =
            8;

    private static final double FALL_VELOCITY =
            -0.2;

    private static final double ARROW_GRAVITY =
            0.05;

    private static final double ARROW_DRAG =
            0.99;

    private static final int ARROW_MAX_STEPS =
            60;

    private static final Set<String> seenMurderers =
            new HashSet<>();

    private static int fallTicks = 0;

    private static ClientWorld lastWorld = null;

    private static final List<Vec3d[]> arrowPredictionCache =
            new ArrayList<>();

    private AutoLobby() {
    }

    public static void reset() {

        seenMurderers.clear();
        fallTicks = 0;
        arrowPredictionCache.clear();
    }

    public static void lobby(
            MinecraftClient client
    ) {

        hytrack$sendLobby(
                client,
                "keybind"
        );
    }

    private static void hytrack$sendLobby(
            MinecraftClient client,
            String reason
    ) {

        if (client.player == null) {
            return;
        }

        String command =
                HyTrackConfig.lobbyCommand;

        if (command == null ||
                command.isBlank()) {

            return;
        }

        String commandText =
                command.startsWith("/")
                        ? command.substring(1)
                        : command;

        String displayText =
                command.startsWith("/")
                        ? command
                        : "/" + command;

        client.player.sendMessage(
                Text.literal(
                        "[AutoLobby] Sending: " + displayText
                ),
                false
        );

        client.player.networkHandler
                .sendChatCommand(commandText);

        DebugLog.log(
                "auto_lobby",
                "sent lobby command: "
                        + displayText
                        + " reason="
                        + reason
        );
    }

    public static void tick(
            MinecraftClient client
    ) {

        if (client.world != lastWorld) {

            lastWorld = client.world;

            reset();
        }

        if (client.player == null ||
                client.world == null) {

            return;
        }

        if (!HyTrackConfig.murdererFinderEnabled) {
            return;
        }

        boolean isMurderer =
                MurdererFinder.getSelfRole(client)
                        == MurdererFinder.ROLE_MURDERER;

        if (isMurderer) {

            hytrack$checkFall(client);

            hytrack$checkArrows(client);

            return;
        }

        hytrack$checkMurdererSpawn(client);

        hytrack$checkMurdererClose(client);

        hytrack$checkKnife(client);

        hytrack$checkFall(client);

        hytrack$checkArrows(client);
    }

    private static void hytrack$checkMurdererSpawn(
            MinecraftClient client
    ) {

        if (!HyTrackConfig.autoLobbyMurdererSpawn) {

            seenMurderers.clear();
            return;
        }

        Set<String> current =
                MurdererFinder.MURDERERS;

        double radius =
                HyTrackConfig.autoLobbyMurdererSpawnDist;

        for (String name : current) {

            if (seenMurderers.contains(name)) {
                continue;
            }

            seenMurderers.add(name);

            PlayerEntity player =
                    hytrack$findPlayer(
                            client,
                            name
                    );

            if (player == null) {
                continue;
            }

            double dist =
                    client.player.distanceTo(player);

            DebugLog.log(
                    "auto_lobby_murderer",
                    "first murderer "
                            + name
                            + " dist="
                            + String.format("%.2f", dist)
            );

            if (dist < radius) {

                hytrack$sendLobby(
                        client,
                        "murderer spawn"
                );
            }
        }

        seenMurderers.retainAll(current);
    }

    private static void hytrack$checkMurdererClose(
            MinecraftClient client
    ) {

        if (!HyTrackConfig.autoLobbyMurdererClose) {
            return;
        }

        double radius =
                HyTrackConfig.autoLobbyMurdererCloseDist;

        for (String name :
                MurdererFinder.MURDERERS) {

            PlayerEntity player =
                    hytrack$findPlayer(
                            client,
                            name
                    );

            if (player == null) {
                continue;
            }

            double dist =
                    client.player.distanceTo(player);

            if (dist < radius) {

                DebugLog.log(
                        "auto_lobby_murderer",
                        "murderer close "
                                + name
                                + " dist="
                                + String.format("%.2f", dist)
                );

                hytrack$sendLobby(
                        client,
                        "murderer close"
                );

                return;
            }
        }
    }

    private static void hytrack$checkKnife(
            MinecraftClient client
    ) {

        if (!HyTrackConfig.autoLobbyKnife) {
            return;
        }

        double dist =
                KnifeTracker.closestApproachingKnifeDistance(
                        client
                );

        if (dist < 0.0) {
            return;
        }

        DebugLog.log(
                "auto_lobby_knife",
                "knife dist="
                        + String.format("%.2f", dist)
        );

        if (dist < HyTrackConfig.autoLobbyKnifeDist) {

            DebugLog.log(
                    "auto_lobby_knife",
                    "knife within radius dist="
                            + String.format("%.2f", dist)
                            + " radius="
                            + String.format("%.2f",
                            HyTrackConfig.autoLobbyKnifeDist)
            );

            hytrack$sendLobby(
                    client,
                    "knife close"
            );
        }
    }

    private static void hytrack$checkFall(
            MinecraftClient client
    ) {

        if (!HyTrackConfig.autoLobbyFall) {

            fallTicks = 0;
            return;
        }

        PlayerEntity self = client.player;

        boolean falling =
                !self.isOnGround()
                        && self.getVelocity().y
                        < FALL_VELOCITY;

        if (falling &&
                hytrack$noGroundBelow(client)) {

            fallTicks++;

        } else {

            fallTicks = 0;
        }

        if (fallTicks >= FALL_TICKS_THRESHOLD) {

            fallTicks = 0;

            DebugLog.log(
                    "auto_lobby_fall",
                    "fell off map after "
                            + FALL_TICKS_THRESHOLD
                            + " ticks"
            );

            hytrack$sendLobby(
                    client,
                    "fell off map"
            );
        }
    }

    private static boolean hytrack$noGroundBelow(
            MinecraftClient client
    ) {

        PlayerEntity self = client.player;

        double scan =
                HyTrackConfig.autoLobbyFallDist;

        boolean waterSeen = false;

        for (double dy = 0.5;
                dy <= scan;
                dy += 0.5) {

            BlockPos pos =
                    BlockPos.ofFloored(
                            self.getX(),
                            self.getY() - dy,
                            self.getZ()
                    );

            if (pos.getY()
                    < client.world.getBottomY()) {

                break;
            }

            if (client.world
                    .getBlockState(pos)
                    .isSolidBlock(
                            client.world,
                            pos
                    )) {

                return false;
            }

            if (client.world
                    .getFluidState(pos)
                    .getFluid()
                    == Fluids.WATER) {

                waterSeen = true;
            }
        }

        DebugLog.log(
                "auto_lobby_fall",
                "no ground below scan="
                        + String.format("%.1f", scan)
                        + " waterSeen="
                        + waterSeen
        );

        return true;
    }

    private static void hytrack$checkArrows(
            MinecraftClient client
    ) {

        if (!HyTrackConfig.autoLobbyArrow) {
            arrowPredictionCache.clear();
            return;
        }

        PlayerEntity self = client.player;

        double radius =
                HyTrackConfig.autoLobbyArrowDist;

        arrowPredictionCache.clear();

        int arrowCount = 0;
        int nearCount = 0;

        for (Entity entity :
                client.world.getEntities()) {

            if (!(entity instanceof
                    ArrowEntity arrow)) {

                continue;
            }

            arrowCount++;

            Vec3d pos =
                    new Vec3d(
                            arrow.getX(),
                            arrow.getY(),
                            arrow.getZ()
                    );

            double dist =
                    arrow.distanceTo(self);

            DebugLog.log(
                    "auto_lobby_arrow",
                    "arrow id="
                            + arrow.getId()
                            + " dist="
                            + String.format("%.2f", dist)
            );

            List<Vec3d> trajectory =
                    hytrack$buildArrowTrajectory(
                            client,
                            arrow
                    );

            // Add full trajectory to render cache (all arrows draw)
            for (Vec3d p : trajectory) {

                arrowPredictionCache.add(
                        new Vec3d[] { p }
                );
            }

            arrowPredictionCache.add(null);

            Box playerBox =
                    self.getBoundingBox()
                            .expand(0.6);

            boolean collision = false;

            double minDist = Double.MAX_VALUE;

            for (Vec3d p : trajectory) {

                double d =
                        p.squaredDistanceTo(
                                self.getX(),
                                self.getY(),
                                self.getZ()
                        );

                if (d < minDist) {
                    minDist = d;
                }

                if (playerBox.contains(p.x, p.y, p.z)) {

                    collision = true;

                    break;
                }
            }

            DebugLog.log(
                    "auto_lobby_arrow",
                    "arrow near id="
                            + arrow.getId()
                            + " dist="
                            + String.format("%.2f", dist)
                            + " minDist="
                            + String.format("%.3f", minDist)
                            + " collision="
                            + collision
            );

            // Only lobby if arrow is within radius AND on collision course
            if (!collision || dist > radius) {
                continue;
            }

            hytrack$sendLobby(
                    client,
                    "arrow close"
            );

            return;
        }

        if (arrowCount > 0) {
            DebugLog.log(
                    "auto_lobby_arrow",
                    "arrows found="
                            + arrowCount
                            + " radius="
                            + String.format("%.1f", radius)
            );
        }
    }

    private static List<Vec3d> hytrack$buildArrowTrajectory(
            MinecraftClient client,
            ArrowEntity arrow
    ) {

        List<Vec3d> points =
                new ArrayList<>();

        Vec3d pos =
                new Vec3d(
                        arrow.getX(),
                        arrow.getY(),
                        arrow.getZ()
                );

        Vec3d vel = arrow.getVelocity();

        double speed = vel.length();

        if (speed < 1.0E-4) {
            return points;
        }

        Vec3d curPos = pos;

        Vec3d curVel = vel;

        for (int step = 0;
                step < ARROW_MAX_STEPS;
                step++) {

            points.add(curPos);

            BlockPos blockPos =
                    BlockPos.ofFloored(
                            curPos.x,
                            curPos.y,
                            curPos.z
                    );

            if (client.world
                    .getBlockState(blockPos)
                    .isSolidBlock(
                            client.world,
                            blockPos
                    )) {

                break;
            }

            curVel = curVel.add(
                    0.0,
                    -ARROW_GRAVITY,
                    0.0
            );

            curVel = curVel.multiply(ARROW_DRAG);

            curPos = curPos.add(curVel);
        }

        return points;
    }

    private static PlayerEntity hytrack$findPlayer(
            MinecraftClient client,
            String name
    ) {

        for (PlayerEntity player :
                client.world.getPlayers()) {

            if (player == client.player) {
                continue;
            }

            GameProfile profile =
                    player.getGameProfile();

            if (profile != null &&
                    name.equals(profile.name())) {

                return player;
            }
        }

        return null;
    }

    public static void render(
            DrawContext context,
            float tickDelta
    ) {

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.player == null ||
                client.world == null) {

            return;
        }

        if (arrowPredictionCache.isEmpty()) {
            return;
        }

        Camera camera =
                client.gameRenderer.getCamera();

        Vec3d cameraPos =
                camera.getCameraPos();

        Quaternionf worldToCamera =
                new Quaternionf(
                        camera.getRotation()
                ).conjugate();

        float tanHalfFov =
                ProjectionCapture.tanHalfFov();

        if (tanHalfFov <= 0.0001F) {
            return;
        }

        float focalLength =
                1.0F / tanHalfFov;

        int width =
                context.getScaledWindowWidth();

        int height =
                context.getScaledWindowHeight();

        float aspect =
                ProjectionCapture.aspect(
                        width,
                        height
                );

        int color =
                0xFF0000FF;

        Vector3f prev = null;

        for (Vec3d[] pointGroup :
                arrowPredictionCache) {

            if (pointGroup == null ||
                    pointGroup.length == 0) {

                prev = null;
                continue;
            }

            Vec3d p =
                    pointGroup[0];

            Vector3f cam =
                    BoxEspRenderer.toCamera(
                            p.x,
                            p.y,
                            p.z,
                            cameraPos,
                            worldToCamera
                    );

            if (prev != null) {

                BoxEspRenderer.drawEdge(
                        context,
                        prev,
                        cam,
                        color,
                        focalLength,
                        aspect,
                        width,
                        height
                );
            }

            prev = cam;
        }
    }

    public static void renderWorld(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        return;
    }
}
