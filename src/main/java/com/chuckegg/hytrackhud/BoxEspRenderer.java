package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BoxEspRenderer {

private BoxEspRenderer() {
}

public static void render(
        DrawContext context
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.renderEnabled) {
        return;
    }

    if (!HyTrackConfig.boxEspEnabled
            && !HyTrackConfig.droppedBowBoxEnabled) {
        return;
    }

    if (client.player == null ||
            client.world == null) {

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

    float tickDelta =
            client.getRenderTickCounter()
                    .getTickProgress(false);



    if (HyTrackConfig.droppedBowBoxEnabled) {

        int bowColor =
                0xFF000000
                        | HyTrackConfig
                        .getBowBoxOutline();

        for (Entity entity :
                client.world.getEntities()) {

            Box bowBox =
                    hytrack$droppedBowBox(entity);

            if (bowBox == null) {
                continue;
            }

            drawBoxEdges(
                    context,
                    bowBox,
                    entity,
                    cameraPos,
                    worldToCamera,
                    tickDelta,
                    bowColor,
                    focalLength,
                    aspect,
                    width,
                    height
            );
        }
    }

    if (!HyTrackConfig.boxEspEnabled) {
        return;
    }

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        GameProfile profile =
                player.getGameProfile();

        if (profile == null ||
                profile.name() == null) {

            continue;
        }

        String name =
                profile.name();

        boolean roleDetect =
                HyTrackConfig.murdererFinderEnabled &&
                        HyTrackConfig.roleDetectionEnabled;

        boolean murderer =
                roleDetect &&
                        MurdererFinder.MURDERERS
                                .contains(name);

        boolean bow =
                roleDetect &&
                        MurdererFinder.BOW_HOLDERS
                                .contains(name);

        if (roleDetect && !murderer && !bow) {
            continue;
        }

        Vec3d position =
                player.getLerpedPos(tickDelta);

        Box box =
                player.getBoundingBox()
                        .offset(
                                position.x
                                        - player.getX(),
                                position.y
                                        - player.getY(),
                                position.z
                                        - player.getZ()
                        );

        Vector3f[] corners =
                new Vector3f[8];

        corners[0] = toCamera(
                box.minX, box.minY, box.minZ,
                cameraPos, worldToCamera
        );

        corners[1] = toCamera(
                box.maxX, box.minY, box.minZ,
                cameraPos, worldToCamera
        );

        corners[2] = toCamera(
                box.minX, box.maxY, box.minZ,
                cameraPos, worldToCamera
        );

        corners[3] = toCamera(
                box.maxX, box.maxY, box.minZ,
                cameraPos, worldToCamera
        );

        corners[4] = toCamera(
                box.minX, box.minY, box.maxZ,
                cameraPos, worldToCamera
        );

        corners[5] = toCamera(
                box.maxX, box.minY, box.maxZ,
                cameraPos, worldToCamera
        );

        corners[6] = toCamera(
                box.minX, box.maxY, box.maxZ,
                cameraPos, worldToCamera
        );

        corners[7] = toCamera(
                box.maxX, box.maxY, box.maxZ,
                cameraPos, worldToCamera
        );

        int color;

        if (!roleDetect) {

            color =
                    0xFF000000
                            | HyTrackConfig
                            .getOutlineRegular();

        } else if (murderer && bow) {

            color =
                    0xFF000000
                            | HyTrackConfig
                            .getOutlineBoth();

        } else if (murderer) {

            color =
                    0xFF000000
                            | HyTrackConfig
                            .getOutlineMurderer();

        } else {

            color =
                    0xFF000000
                            | HyTrackConfig
                            .getOutlineBow();
        }

        drawEdge(context, corners[0], corners[1], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[1], corners[3], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[3], corners[2], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[2], corners[0], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[4], corners[5], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[5], corners[7], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[7], corners[6], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[6], corners[4], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[0], corners[4], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[1], corners[5], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[2], corners[6], color,
                focalLength, aspect, width, height);

        drawEdge(context, corners[3], corners[7], color,
                focalLength, aspect, width, height);
    }
}

static Vector3f toCamera(
        double x,
        double y,
        double z,
        Vec3d cameraPos,
        Quaternionf worldToCamera
) {

    Vector3f result =
            new Vector3f(
                    (float) (x - cameraPos.x),
                    (float) (y - cameraPos.y),
                    (float) (z - cameraPos.z)
            );

    result.rotate(worldToCamera);

    return result;
}

static void drawEdge(
        DrawContext context,
        Vector3f from,
        Vector3f to,
        int color,
        float focalLength,
        float aspect,
        int width,
        int height
) {

    float[] a =
            project(
                    from,
                    focalLength,
                    aspect,
                    width,
                    height
            );

    float[] b =
            project(
                    to,
                    focalLength,
                    aspect,
                    width,
                    height
            );

    if (a == null || b == null) {
        return;
    }

    TracerRenderer.drawLine(
            context,
            a[0],
            a[1],
            b[0],
            b[1],
            color
    );
}

static float[] project(
        Vector3f cameraSpace,
        float focalLength,
        float aspect,
        int width,
        int height
) {

    if (cameraSpace.z > -0.05F) {
        return null;
    }

    float ndcX =
            (cameraSpace.x
                    * focalLength
                    / aspect)
                    / -cameraSpace.z;

    float ndcY =
            (cameraSpace.y
                    * focalLength)
                    / -cameraSpace.z;

    return new float[] {
            (ndcX * 0.5F + 0.5F) * width,
            (0.5F - ndcY * 0.5F) * height
    };
}

private static Box hytrack$droppedBowBox(
        Entity entity
) {

    if (entity instanceof ArmorStandEntity stand) {

        if (!stand.getOffHandStack().isEmpty()) return null;
        if (!stand.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) return null;
        if (!stand.getEquippedStack(EquipmentSlot.CHEST).isEmpty()) return null;
        if (!stand.getEquippedStack(EquipmentSlot.LEGS).isEmpty()) return null;
        if (!stand.getEquippedStack(EquipmentSlot.FEET).isEmpty()) return null;

        if (stand.getMainHandStack().isOf(
                Items.BOW)) {

            return new Box(
                    stand.getX() - 0.6,
                    stand.getY(),
                    stand.getZ() - 0.6,
                    stand.getX() + 0.6,
                    stand.getY() + 2.5,
                    stand.getZ() + 0.6
            );
        }

        return null;
    }

    if (entity instanceof ItemEntity item) {

        if (item.getStack().isOf(Items.BOW)) {

            return item.getBoundingBox()
                    .expand(0.5);
        }

        return null;
    }

    return null;
}

static void drawBoxEdges(
        DrawContext context,
        Box box,
        Entity entity,
        Vec3d cameraPos,
        Quaternionf worldToCamera,
        float tickDelta,
        int color,
        float focalLength,
        float aspect,
        int width,
        int height
) {

    Vec3d position =
            entity.getLerpedPos(tickDelta);

    Box lerped =
            box.offset(
                    position.x - entity.getX(),
                    position.y - entity.getY(),
                    position.z - entity.getZ()
            );

    Vector3f[] corners =
            new Vector3f[8];

    corners[0] = toCamera(
            lerped.minX, lerped.minY, lerped.minZ,
            cameraPos, worldToCamera
    );

    corners[1] = toCamera(
            lerped.maxX, lerped.minY, lerped.minZ,
            cameraPos, worldToCamera
    );

    corners[2] = toCamera(
            lerped.minX, lerped.maxY, lerped.minZ,
            cameraPos, worldToCamera
    );

    corners[3] = toCamera(
            lerped.maxX, lerped.maxY, lerped.minZ,
            cameraPos, worldToCamera
    );

    corners[4] = toCamera(
            lerped.minX, lerped.minY, lerped.maxZ,
            cameraPos, worldToCamera
    );

    corners[5] = toCamera(
            lerped.maxX, lerped.minY, lerped.maxZ,
            cameraPos, worldToCamera
    );

    corners[6] = toCamera(
            lerped.minX, lerped.maxY, lerped.maxZ,
            cameraPos, worldToCamera
    );

    corners[7] = toCamera(
            lerped.maxX, lerped.maxY, lerped.maxZ,
            cameraPos, worldToCamera
    );

    drawEdge(context, corners[0], corners[1], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[1], corners[3], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[3], corners[2], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[2], corners[0], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[4], corners[5], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[5], corners[7], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[7], corners[6], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[6], corners[4], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[0], corners[4], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[1], corners[5], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[2], corners[6], color,
            focalLength, aspect, width, height);

    drawEdge(context, corners[3], corners[7], color,
            focalLength, aspect, width, height);
}

}
