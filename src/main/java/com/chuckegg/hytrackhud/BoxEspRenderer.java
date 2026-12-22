package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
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

    private static final RenderLayer LINES_NO_DEPTH = createNoDepthLines();

    private static RenderLayer createNoDepthLines() {
        var orig = RenderPipelines.RENDERTYPE_LINES_SNIPPET;
        var noDepth = new RenderPipeline.Snippet(
                orig.vertexShader(), orig.fragmentShader(), orig.shaderDefines(),
                orig.samplers(), orig.uniforms(), orig.blendFunction(),
                Optional.of(DepthTestFunction.NO_DEPTH_TEST),
                orig.polygonMode(), orig.cull(), orig.writeColor(), orig.writeAlpha(), orig.writeDepth(),
                orig.colorLogic(), orig.vertexFormat(), orig.vertexFormatMode()
        );
        var pipeline = RenderPipeline.builder(noDepth, RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
                .withLocation("pipeline/hytrack_lines_no_depth")
                .build();
        return RenderLayer.of("hytrack_lines_no_depth",
                RenderSetup.builder(pipeline)
                        .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                        .outputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                        .build());
    }

    public static RenderLayer getLinesNoDepth() { return LINES_NO_DEPTH; }

private BoxEspRenderer() {
}

public static void render(
        DrawContext context,
        float tickDelta
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.renderEnabled) {
        return;
    }

    if (!false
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

    // Removed manual tickDelta calculation as it is now passed as an argument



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

    if (!false) {
        return;
    }

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        GameProfile profile =
                player.getGameProfile();

        String name =
                profile != null && profile.name() != null
                        ? profile.name()
                        : player.getName().getString().replaceAll("(?i)\\u00A7.", "").trim();

        if (name.isEmpty()) {
            continue;
        }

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

    Box lerped = box;
    if (entity != null) {
        Vec3d position =
                entity.getLerpedPos(tickDelta);

        lerped =
                box.offset(
                        position.x - entity.getX(),
                        position.y - entity.getY(),
                        position.z - entity.getZ()
                );
    }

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

public static void renderWorld(WorldRenderContext context) {
    if (!HyTrackConfig.useWorldSpaceRendering) return;
    MinecraftClient client = MinecraftClient.getInstance();
    if (!HyTrackConfig.renderEnabled || client.player == null || client.world == null) return;
    if (!false && !HyTrackConfig.droppedBowBoxEnabled) return;

    float tickDelta = client.getRenderTickCounter().getTickProgress(false);
    Vec3d cameraPos = context.worldState().cameraRenderState.pos;
    var matrices = context.matrices();
    matrices.push();
    if (false) {
    for (PlayerEntity player : client.world.getPlayers()) {
        if (player == client.player || !player.isAlive() || player.isSpectator()) continue;
        Vec3d pos = player.getLerpedPos(tickDelta);
        Box box = new Box(pos.x - 0.6, pos.y, pos.z - 0.6, pos.x + 0.6, pos.y + 1.8, pos.z + 0.6);
        // Shift box to camera-relative space for submitCustom (matrices already contain camera offset via worldState)
        Box rel = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        int color = MurdererFinder.MURDERERS.contains(player.getGameProfile().name()) ? 0xFFFF5555 : 0xFFFFFFFF;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        context.commandQueue().submitCustom(matrices, LINES_NO_DEPTH, (entry, vc) -> {
            // Draw 12 edges via lines
            // Bottom rectangle
            drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.minZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.maxZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.maxZ, r, g, b);
            drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.minZ, r, g, b);
            // Top rectangle
            drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.maxZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, r, g, b);
            drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.minZ, r, g, b);
            // Verticals
            drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.minX, rel.maxY, rel.minZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, r, g, b);
            drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.maxX, rel.maxY, rel.maxZ, r, g, b);
            drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, r, g, b);
        });
    }
    }
    matrices.pop();
    // Dropped bow boxes (armor stands holding bows, dropped bow items) - world space mode
    if (HyTrackConfig.droppedBowBoxEnabled) {
        int bowColor = 0xFF000000 | HyTrackConfig.getBowBoxOutline();
        float br = ((bowColor >> 16) & 255) / 255f;
        float bg = ((bowColor >> 8) & 255) / 255f;
        float bb = (bowColor & 255) / 255f;

        for (Entity entity : client.world.getEntities()) {
            Box bowBox = hytrack$droppedBowBox(entity);
            if (bowBox == null) continue;

            Box rel = bowBox.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            matrices.push();
            context.commandQueue().submitCustom(matrices, LINES_NO_DEPTH, (entry, vc) -> {
                drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.maxZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.maxZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.maxZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.minX, rel.maxY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.maxX, rel.maxY, rel.maxZ, br, bg, bb);
                drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, br, bg, bb);
            });
            matrices.pop();
        }
    }
}

public static void drawLineWorld(net.minecraft.client.util.math.MatrixStack.Entry entry, VertexConsumer vc, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b) {
    vc.vertex(entry, (float)x1, (float)y1, (float)z1).color(r, g, b, 1.0f).light(15728880).normal(entry, (float)(x1-x2), (float)(y1-y2), (float)(z1-z2)).lineWidth(2.0f);
    vc.vertex(entry, (float)x2, (float)y2, (float)z2).color(r, g, b, 1.0f).light(15728880).normal(entry, (float)(x1-x2), (float)(y1-y2), (float)(z1-z2)).lineWidth(2.0f);
}

}
