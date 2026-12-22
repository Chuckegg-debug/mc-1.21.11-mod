package com.chuckegg.hytrackhud;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KnifeTracker {

// Path box size — armor stand hitbox; change here if needed later
public static final double PATH_BOX_HALF_WIDTH = 0.25;
public static final double PATH_BOX_HEIGHT = 1.975;

// Render-only sideways correction (screen right), blocks
public static final double PATH_LATERAL_OFFSET = -1.0;

private static final int MIN_SAMPLES = 2;
private static final int MAX_SAMPLES = 8;

private static final double MOTION_EPSILON = 0.05;
private static final int STILL_TICKS_DROP = 2;

private static final double MIN_CREDIBLE_SPEED = 0.5;
private static final double MAX_CREDIBLE_SPEED = 6.0;

private static final double STEP_DISTANCE = 0.5;
private static final double MAX_PATH_DISTANCE = 40.0;

private static final int WALL_DEPTH_STOP = 2;

private static final double SELF_HIT_EXPAND = 0.1;

private static final long BELL_INTERVAL_MS = 130;

private static final int FILL_COLOR = 0x4DFF0000;

private static final Map<Integer, Track> TRACKS =
        new HashMap<>();

private static long TICK = 0;

public static final class Track {

    int entityId;

    final List<double[]> samples =
            new ArrayList<>();

    int stillTicks;

    boolean inDanger;

    boolean firstPredictLogged;

    long lastBellTime;

    double boxHalfWidth = PATH_BOX_HALF_WIDTH;
    double boxHeight = PATH_BOX_HEIGHT;

    Vec3d pathStart = null;
    Vec3d pathEnd = null;

    long lastPredictTick = 0;
}

private static long lastEntityScanTick = 0;

private static final List<ArmorStandEntity> cachedKnifeEntities =
        new ArrayList<>();

private KnifeTracker() {
}

public static void tick(
        MinecraftClient client
) {

    TICK++;

    if (!HyTrackConfig.murdererFinderEnabled ||
            !HyTrackConfig.knifeTrackEnabled ||
            client.player == null ||
            client.world == null) {

        TRACKS.clear();
        return;
    }

    Set<Integer> seen = new HashSet<>();

    // Only scan for new armor stands every 10 ticks to avoid scanning
    // ALL entities every frame (causes freezes on busy servers)
    if (TICK - lastEntityScanTick >= 10 || TRACKS.isEmpty()) {

        cachedKnifeEntities.clear();

        for (Entity entity : client.world.getEntities()) {

            if (entity instanceof ArmorStandEntity stand &&
                    !stand.getMainHandStack().isEmpty()) {

                cachedKnifeEntities.add(stand);
            }
        }

        lastEntityScanTick = TICK;
    }

    for (Entity entity : cachedKnifeEntities) {

        seen.add(entity.getId());

        int id = entity.getId();

        Track track = TRACKS.get(id);

        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();

        Box standBox =
                entity.getBoundingBox();

        double standHalfWidth =
                (standBox.maxX - standBox.minX) * 0.5;

        double standHeight =
                standBox.maxY - standBox.minY;

        if (track == null) {

            track = new Track();

            track.entityId = id;

            track.samples.add(
                    new double[] { TICK, x, y, z }
            );

            TRACKS.put(id, track);

            continue;
        }

        if (standHalfWidth > 1.0E-4 &&
                standHeight > 1.0E-4) {

            track.boxHalfWidth = standHalfWidth;
            track.boxHeight = standHeight;
        }

        double[] last =
                track.samples.get(
                        track.samples.size() - 1
                );

        double dx = x - last[1];
        double dy = y - last[2];
        double dz = z - last[3];

        double dist =
                Math.sqrt(
                        dx * dx + dy * dy + dz * dz
                );

        if (dist < MOTION_EPSILON) {

            track.stillTicks++;

            if (track.stillTicks >= STILL_TICKS_DROP) {

                TRACKS.remove(id);
            }

            continue;
        }

        track.stillTicks = 0;

        track.samples.add(
                new double[] { TICK, x, y, z }
        );

        while (track.samples.size() > MAX_SAMPLES) {

            track.samples.remove(0);
        }

        if (track.samples.size() >= MIN_SAMPLES && TICK - track.lastPredictTick >= 3) {

            hytrack$predict(
                    track,
                    client
            );
        }
    }

    Iterator<Map.Entry<Integer, Track>> iterator =
            TRACKS.entrySet().iterator();

    while (iterator.hasNext()) {

        if (!seen.contains(
                iterator.next().getKey())) {

            iterator.remove();
        }
    }

    hytrack$ringBells(client);
}

public static double closestKnifeDistance(
        MinecraftClient client
) {

    if (client.player == null ||
            client.world == null) {

        return -1.0;
    }

    Vec3d self =
            new Vec3d(
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()
            );

    double min = Double.MAX_VALUE;

    for (Track track : TRACKS.values()) {

        Entity knife =
                client.world.getEntityById(track.entityId);

        if (knife == null) {
            continue;
        }

        Vec3d knifePos =
                new Vec3d(
                        knife.getX(),
                        knife.getY(),
                        knife.getZ()
                );

        double dist =
                knifePos.distanceTo(self);

        if (dist < min) {
            min = dist;
        }
    }

    return min == Double.MAX_VALUE
            ? -1.0
            : min;
}

public static double closestApproachingKnifeDistance(
        MinecraftClient client
) {

    if (client.player == null ||
            client.world == null) {

        return -1.0;
    }

    Vec3d selfPos =
            new Vec3d(
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()
            );

    double min = Double.MAX_VALUE;

    for (Track track : TRACKS.values()) {

        if (track.samples.size() < 2) {
            continue;
        }

        Entity knife =
                client.world.getEntityById(
                        track.entityId
                );

        if (knife == null) {
            continue;
        }

        Vec3d knifePos =
                new Vec3d(
                        knife.getX(),
                        knife.getY(),
                        knife.getZ()
                );

        double dist =
                knifePos.distanceTo(selfPos);

        if (dist >= min) {
            continue;
        }

        if (!track.inDanger) {
            continue;
        }

        min = dist;
    }

    return min == Double.MAX_VALUE
            ? -1.0
            : min;
}

private static void hytrack$predict(
        Track track,
        MinecraftClient client
) {

    track.lastPredictTick = TICK;

    List<double[]> samples =
            track.samples;

    double[] last =
            samples.get(samples.size() - 1);

    double[] prev =
            samples.get(samples.size() - 2);

    double dt =
            last[0] - prev[0];

    if (dt < 1.0E-6) {
        return;
    }

    Vec3d velocity =
            new Vec3d(
                    (last[1] - prev[1]) / dt,
                    (last[2] - prev[2]) / dt,
                    (last[3] - prev[3]) / dt
            );

    double speed = velocity.length();

    if (speed < MIN_CREDIBLE_SPEED ||
            speed > MAX_CREDIBLE_SPEED) {

        track.inDanger = false;
        return;
    }

    Vec3d direction =
            velocity.multiply(1.0 / speed);

    Vec3d start =
            new Vec3d(
                    last[1],
                    last[2],
                    last[3]
            );

    Vec3d rawStart = start;

    Vec3d tickShift =
            hytrack$lateralShift(client);

    start = start.add(tickShift);

    World world = client.world;

    Box selfBox =
            client.player.getBoundingBox()
                    .expand(SELF_HIT_EXPAND);

    Set<BlockPos> wallBlocks = new HashSet<>();

    Vec3d end = start;

    boolean hitSelf = false;

    for (double s = STEP_DISTANCE;
            s <= MAX_PATH_DISTANCE;
            s += STEP_DISTANCE) {

        Vec3d point =
                start.add(
                        direction.multiply(s)
                );

        Box knifeBox =
                new Box(
                        point.x - track.boxHalfWidth,
                        point.y,
                        point.z - track.boxHalfWidth,
                        point.x + track.boxHalfWidth,
                        point.y + track.boxHeight,
                        point.z + track.boxHalfWidth
                );

        if (knifeBox.intersects(selfBox)) {

            hitSelf = true;
        }

        BlockPos center =
                BlockPos.ofFloored(
                        point.x,
                        point.y + track.boxHeight * 0.5,
                        point.z
                );

        if (world.getBlockState(center)
                .isFullCube(world, center)) {

            wallBlocks.add(center);

            if (wallBlocks.size() >= WALL_DEPTH_STOP) {

                end = point;
                break;
            }
        }

        if (point.y < world.getBottomY()) {

            end = point;
            break;
        }

        end = point;
    }

    track.pathStart = rawStart;
    track.pathEnd = end.subtract(tickShift);
    track.inDanger = hitSelf;

    if (!track.firstPredictLogged) {

        track.firstPredictLogged = true;

        DebugLog.log(
                "knife_first_" + track.entityId,
                "knife first id=" + track.entityId
                        + " tick=" + TICK
                        + " samples=" + samples.size()
                        + " speed="
                        + String.format("%.2f", speed)
        );
    }

    DebugLog.log(
            "knife_path",
            "knife id=" + track.entityId
                    + " speed=" + String.format("%.2f", speed)
                    + " len=" + String.format("%.1f", start.distanceTo(end))
                    + " danger=" + hitSelf
    );
}

private static void hytrack$ringBells(
        MinecraftClient client
) {

    if (!HyTrackConfig.knifeAlertEnabled) {
        return;
    }

    if (HyTrackConfig.infectionMode &&
            MurdererFinder.getSelfRole(client) !=
                    MurdererFinder.ROLE_CREW) {

        return;
    }

    long now =
            System.currentTimeMillis();

    for (Track track : TRACKS.values()) {

        if (!track.inDanger) {
            continue;
        }

        if (now - track.lastBellTime
                < BELL_INTERVAL_MS) {
            continue;
        }

        track.lastBellTime = now;

        DebugLog.log(
                "knife_alert",
                "danger bell id=" + track.entityId
        );

        client.getSoundManager().play(
                PositionedSoundInstance.ui(
                        SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(),
                        2.0F,
                        1.0F
                )
        );
    }
}

    private static Vec3d hytrack$lateralShift(
            MinecraftClient client
    ) {


    Camera camera =
            client.gameRenderer.getCamera();

    Vector3f rightVec =
            new Vector3f(1.0F, 0.0F, 0.0F)
                    .rotate(camera.getRotation());

    Vec3d lateral =
            new Vec3d(
                    rightVec.x,
                    0.0,
                    rightVec.z
            );

    if (lateral.lengthSquared() < 1.0E-8) {
        return Vec3d.ZERO;
    }

    return lateral.normalize()
            .multiply(PATH_LATERAL_OFFSET);
}

public static void render(
        DrawContext context,
        float tickDelta
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.murdererFinderEnabled ||
            !HyTrackConfig.knifeTrackEnabled) {
        return;
    }

    if (client.player == null ||
            client.world == null) {
        return;
    }

    if (TRACKS.isEmpty()) {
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

    if (width <= 0 || height <= 0) {
        return;
    }

    float aspect =
            ProjectionCapture.aspect(
                    width,
                    height
            );

    int color =
            0xFF000000
                    | HyTrackConfig
                    .getOutlineMurderer();

    // Removed manual tickDelta calculation as it is now passed as an argument



    for (Track track : TRACKS.values()) {

        if (track.pathStart == null ||
                track.pathEnd == null) {
            continue;
        }

        Vec3d start = track.pathStart;
        Vec3d end = track.pathEnd;

        Entity knife =
                client.world.getEntityById(
                        track.entityId
                );

        if (knife != null) {

            Vec3d delta =
                    knife.getLerpedPos(tickDelta)
                            .subtract(start);

            start = start.add(delta);
            end = end.add(delta);
        }

        Vec3d renderShift =
                hytrack$lateralShift(client);

        start = start.add(renderShift);
        end = end.add(renderShift);

        hytrack$drawPathBox(
                context,
                track,
                start,
                end,
                color,
                cameraPos,
                worldToCamera,
                focalLength,
                aspect,
                width,
                height
        );
    }
}

private static void hytrack$drawPathBox(
        DrawContext context,
        Track track,
        Vec3d start,
        Vec3d end,
        int color,
        Vec3d cameraPos,
        Quaternionf worldToCamera,
        float focalLength,
        float aspect,
        int width,
        int height
) {

    double halfWidth = track.boxHalfWidth;
    double height3d = track.boxHeight;

    Vec3d axis =
            end.subtract(start);

    Vec3d perp =
            new Vec3d(
                    -axis.z,
                    0.0,
                    axis.x
            );

    if (perp.lengthSquared() < 1.0E-8) {

        perp = new Vec3d(1.0, 0.0, 0.0);

    } else {

        perp = perp.normalize();
    }

    perp = perp.multiply(halfWidth);

    Vector3f[] corners =
            new Vector3f[8];

    corners[0] = BoxEspRenderer.toCamera(
            start.x - perp.x,
            start.y,
            start.z - perp.z,
            cameraPos, worldToCamera
    );

    corners[1] = BoxEspRenderer.toCamera(
            start.x + perp.x,
            start.y,
            start.z + perp.z,
            cameraPos, worldToCamera
    );

    corners[2] = BoxEspRenderer.toCamera(
            start.x - perp.x,
            start.y + height3d,
            start.z - perp.z,
            cameraPos, worldToCamera
    );

    corners[3] = BoxEspRenderer.toCamera(
            start.x + perp.x,
            start.y + height3d,
            start.z + perp.z,
            cameraPos, worldToCamera
    );

    corners[4] = BoxEspRenderer.toCamera(
            end.x - perp.x,
            end.y,
            end.z - perp.z,
            cameraPos, worldToCamera
    );

    corners[5] = BoxEspRenderer.toCamera(
            end.x + perp.x,
            end.y,
            end.z + perp.z,
            cameraPos, worldToCamera
    );

    corners[6] = BoxEspRenderer.toCamera(
            end.x - perp.x,
            end.y + height3d,
            end.z - perp.z,
            cameraPos, worldToCamera
    );

    corners[7] = BoxEspRenderer.toCamera(
            end.x + perp.x,
            end.y + height3d,
            end.z + perp.z,
            cameraPos, worldToCamera
    );

    float[][] screen = new float[8][];

    for (int i = 0; i < 8; i++) {

        if (corners[i] == null) {
            continue;
        }

        screen[i] = BoxEspRenderer.project(
                corners[i],
                focalLength,
                aspect,
                width,
                height
        );
    }

    hytrack$fillQuad(
            context,
            screen[0], screen[2],
            screen[6], screen[4],
            FILL_COLOR
    );

    hytrack$fillQuad(
            context,
            screen[1], screen[3],
            screen[7], screen[5],
            FILL_COLOR
    );

    hytrack$fillQuad(
            context,
            screen[2], screen[3],
            screen[7], screen[6],
            FILL_COLOR
    );

    hytrack$fillQuad(
            context,
            screen[0], screen[1],
            screen[5], screen[4],
            FILL_COLOR
    );

    hytrack$fillQuad(
            context,
            screen[0], screen[1],
            screen[3], screen[2],
            FILL_COLOR
    );

    hytrack$fillQuad(
            context,
            screen[4], screen[5],
            screen[7], screen[6],
            FILL_COLOR
    );

    BoxEspRenderer.drawEdge(context, corners[0], corners[1], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[1], corners[3], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[3], corners[2], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[2], corners[0], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[4], corners[5], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[5], corners[7], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[7], corners[6], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[6], corners[4], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[0], corners[4], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[1], corners[5], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[2], corners[6], color,
            focalLength, aspect, width, height);

    BoxEspRenderer.drawEdge(context, corners[3], corners[7], color,
            focalLength, aspect, width, height);

    Vector3f startMid =
            BoxEspRenderer.toCamera(
                    start.x,
                    start.y + height3d * 0.5,
                    start.z,
                    cameraPos, worldToCamera
            );

    Vector3f endMid =
            BoxEspRenderer.toCamera(
                    end.x,
                    end.y + height3d * 0.5,
                    end.z,
                    cameraPos, worldToCamera
            );

    BoxEspRenderer.drawEdge(context, startMid, endMid, color,
            focalLength, aspect, width, height);
}

private static void hytrack$fillQuad(
        DrawContext context,
        float[] a,
        float[] b,
        float[] c,
        float[] d,
        int color
) {

    if (a == null || b == null ||
            c == null || d == null) {
        return;
    }

    float minY =
            Math.min(
                    Math.min(a[1], b[1]),
                    Math.min(c[1], d[1])
            );

    float maxY =
            Math.max(
                    Math.max(a[1], b[1]),
                    Math.max(c[1], d[1])
            );

    int yStart = (int) Math.floor(minY);
    int yEnd = (int) Math.ceil(maxY);

    float[][] ring = { a, b, c, d };

    for (int y = yStart; y < yEnd; y++) {

        float rowY = y + 0.5F;

        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;

        for (int i = 0; i < 4; i++) {

            float[] p0 = ring[i];
            float[] p1 = ring[(i + 1) % 4];

            if (p0[1] == p1[1]) {
                continue;
            }

            float yMin =
                    Math.min(p0[1], p1[1]);
            float yMax =
                    Math.max(p0[1], p1[1]);

            if (rowY < yMin || rowY >= yMax) {
                continue;
            }

            float t =
                    (rowY - p0[1])
                            / (p1[1] - p0[1]);

            float x =
                    p0[0] + (p1[0] - p0[0]) * t;

            if (x < minX) {
                minX = x;
            }

            if (x > maxX) {
                maxX = x;
            }
        }

        if (minX > maxX) {
            continue;
        }

        int x1 = Math.round(minX);
        int x2 = Math.round(maxX);

        if (x2 <= x1) {
            continue;
        }

        context.fill(
                x1,
                y,
                x2,
                y + 1,
                color
        );
    }
}

public static void renderWorld(WorldRenderContext context) {
    return;
}

}
