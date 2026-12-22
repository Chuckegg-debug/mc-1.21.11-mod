package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class TracerRenderer {

private static final int COLOR_MURDERER =
        0xFFFF0000;

private static final int COLOR_BOW =
        0xFF0000FF;

private static final int COLOR_INFECTED =
        0xFFFFAA00;

private static final float LINE_THICKNESS =
        2.0F;

private TracerRenderer() {
}

public static void render(
        DrawContext context,
        float tickDelta
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.murdererFinderEnabled) {
        return;
    }

    if (HyTrackConfig.infectionMode) {

        if (!HyTrackConfig.alphaTracerEnabled &&
                !HyTrackConfig.infectedTracerEnabled) {

            return;
        }

    } else if (!HyTrackConfig.roleSpecificTracers &&
            !HyTrackConfig.murdererTracerEnabled &&
            !HyTrackConfig.bowTracerEnabled) {

        return;
    }

    if (client.player == null ||
            client.world == null) {

        return;
    }

    boolean roleMurderer = false;
    boolean roleCrew = false;
    boolean selfCrew = false;

    if (HyTrackConfig.infectionMode) {

        if (HyTrackConfig.roleDetectionEnabled) {

            selfCrew =
                    MurdererFinder.getSelfRole(client) ==
                            MurdererFinder.ROLE_CREW;
        }

    } else if (HyTrackConfig.roleSpecificTracers
            && HyTrackConfig.roleDetectionEnabled) {

        int role =
                MurdererFinder.getSelfRole(client);

        if (role == MurdererFinder.ROLE_MURDERER) {

            roleMurderer = true;

        } else if (role == MurdererFinder.ROLE_CREW) {

            roleCrew = true;
        }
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

    float centerX =
            width / 2.0F;

    float centerY =
            height / 2.0F;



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

        boolean murderer =
                MurdererFinder.MURDERERS
                        .contains(name);

        boolean bow =
                MurdererFinder.BOW_HOLDERS
                        .contains(name);

        boolean infected =
                MurdererFinder.INFECTED
                        .contains(name);

        boolean drawMurderer;
        boolean drawBow;

        if (HyTrackConfig.infectionMode) {

            drawMurderer =
                    murderer &&
                            HyTrackConfig
                                    .alphaTracerEnabled;

            drawBow =
                    infected &&
                            HyTrackConfig
                                    .infectedTracerEnabled &&
                            selfCrew;

        } else if (roleMurderer) {

            drawMurderer = false;
            drawBow = bow;

        } else if (roleCrew) {

            drawMurderer = murderer;
            drawBow = false;

        } else if (HyTrackConfig.roleSpecificTracers
                && HyTrackConfig.roleDetectionEnabled) {

            drawMurderer =
                    murderer &&
                            HyTrackConfig
                                    .murdererTracerEnabled;

            drawBow = false;

        } else {

            drawMurderer =
                    murderer &&
                            HyTrackConfig
                                    .murdererTracerEnabled;

            drawBow =
                    bow &&
                            HyTrackConfig
                                    .bowTracerEnabled;
        }

        if (!drawMurderer && !drawBow) {
            continue;
        }

        Vec3d position =
                player.getLerpedPos(tickDelta);

        float relX =
                (float) (
                        position.x
                                - cameraPos.x
                );

        float relY =
                (float) (
                        position.y
                                + player.getHeight()
                                * 0.5
                                - cameraPos.y
                );

        float relZ =
                (float) (
                        position.z
                                - cameraPos.z
                );

        Vector3f cameraSpace =
                new Vector3f(
                        relX,
                        relY,
                        relZ
                );

        cameraSpace.rotate(worldToCamera);

        float projX =
                cameraSpace.x
                        * focalLength
                        / aspect;

        float projY =
                cameraSpace.y
                        * focalLength;

        boolean inFront =
                cameraSpace.z < -0.05F;

        float ndcX;
        float ndcY;
        boolean clamped = false;

        if (inFront) {

            ndcX =
                    projX
                            / -cameraSpace.z;

            ndcY =
                    projY
                            / -cameraSpace.z;

            clamped =
                    Math.abs(ndcX) > 1.0F ||
                            Math.abs(ndcY) > 1.0F;

        } else {

            float maxAbs =
                    Math.max(
                            Math.abs(projX),
                            Math.abs(projY)
                    );

            if (maxAbs < 0.0001F) {
                continue;
            }

            ndcX = projX / maxAbs;
            ndcY = projY / maxAbs;
            clamped = true;
        }

        if (clamped) {

            float maxAbs =
                    Math.max(
                            Math.abs(ndcX),
                            Math.abs(ndcY)
                    );

            ndcX /= maxAbs;
            ndcY /= maxAbs;
        }

        float screenX =
                (ndcX * 0.5F + 0.5F)
                        * width;

        float screenY =
                (0.5F - ndcY * 0.5F)
                        * height;

        if (clamped) {

            float margin = 5.0F;

            screenX =
                    MathHelper.clamp(
                            screenX,
                            margin,
                            width - margin
                    );

            screenY =
                    MathHelper.clamp(
                            screenY,
                            margin,
                            height - margin
                    );
        }

        if (drawMurderer) {

            drawLine(
                    context,
                    centerX,
                    centerY,
                    screenX,
                    screenY,
                    COLOR_MURDERER
            );
        }

        if (drawBow) {

            drawLine(
                    context,
                    centerX,
                    centerY,
                    screenX,
                    screenY,
                    HyTrackConfig.infectionMode
                            ? COLOR_INFECTED
                            : COLOR_BOW
            );
        }
    }
}

public static void renderTargetLine(
        DrawContext context,
        MinecraftClient client,
        Vec3d position,
        int color
) {

    if (client.player == null ||
            client.world == null) {
        return;
    }

    if (HyTrackConfig.debugLogging) {
        int targets = 0;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player) continue;
            String n = p.getGameProfile() != null ? p.getGameProfile().name() : null;
            if (n != null && (MurdererFinder.MURDERERS.contains(n) || MurdererFinder.BOW_HOLDERS.contains(n))) {
                targets++;
            }
        }
        DebugLog.log("tracer", "render targets=" + targets + " renderEnabled=" + HyTrackConfig.renderEnabled);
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

    float centerX =
            width / 2.0F;

    float centerY =
            height / 2.0F;

    float relX =
            (float) (position.x - cameraPos.x);

    float relY =
            (float) (position.y - cameraPos.y);

    float relZ =
            (float) (position.z - cameraPos.z);

    Vector3f cameraSpace =
            new Vector3f(
                    relX,
                    relY,
                    relZ
            );

    cameraSpace.rotate(worldToCamera);

    float projX =
            cameraSpace.x
                    * focalLength
                    / aspect;

    float projY =
            cameraSpace.y
                    * focalLength;

    boolean inFront =
            cameraSpace.z < -0.05F;

    float ndcX;
    float ndcY;
    boolean clamped = false;

    if (inFront) {

        ndcX =
                projX / -cameraSpace.z;

        ndcY =
                projY / -cameraSpace.z;

        clamped =
                Math.abs(ndcX) > 1.0F ||
                        Math.abs(ndcY) > 1.0F;

    } else {

        float maxAbs =
                Math.max(
                        Math.abs(projX),
                        Math.abs(projY)
                );

        if (maxAbs < 0.0001F) {
            return;
        }

        ndcX = projX / maxAbs;
        ndcY = projY / maxAbs;
        clamped = true;
    }

    if (clamped) {

        float maxAbs =
                Math.max(
                        Math.abs(ndcX),
                        Math.abs(ndcY)
                );

        ndcX /= maxAbs;
        ndcY /= maxAbs;
    }

    float screenX =
            (ndcX * 0.5F + 0.5F)
                    * width;

    float screenY =
            (0.5F - ndcY * 0.5F)
                    * height;

    if (clamped) {

        float margin = 5.0F;

        screenX =
                MathHelper.clamp(
                        screenX,
                        margin,
                        width - margin
                );

        screenY =
                MathHelper.clamp(
                        screenY,
                        margin,
                        height - margin
                );
    }

    drawLine(
            context,
            centerX,
            centerY,
            screenX,
            screenY,
            color
    );
}

static void drawLine(
        DrawContext context,
        float fromX,
        float fromY,
        float toX,
        float toY,
        int color
) {

    float dx =
            toX - fromX;

    float dy =
            toY - fromY;

    float length =
            (float) Math.sqrt(
                    dx * dx + dy * dy
            );

    if (length < 1.0F) {
        return;
    }

    float angle =
            (float) Math.atan2(
                    dy,
                    dx
            );

    int halfThickness =
            (int) (LINE_THICKNESS / 2.0F);

    context.getMatrices().pushMatrix();

    context.getMatrices().translate(
            fromX,
            fromY
    );

    context.getMatrices().rotate(angle);

    context.fill(
            0,
            -halfThickness,
            (int) length,
            -halfThickness
                    + (int) LINE_THICKNESS,
            color
    );

    context.getMatrices().popMatrix();
}

public static void renderWorld(WorldRenderContext context) {
    if (!HyTrackConfig.useWorldSpaceRendering) return;
    MinecraftClient client = MinecraftClient.getInstance();
    if (client.player == null || client.world == null) return;
    if (!HyTrackConfig.murdererFinderEnabled) return;
    if (HyTrackConfig.infectionMode) {
        if (!HyTrackConfig.alphaTracerEnabled && !HyTrackConfig.infectedTracerEnabled) return;
    } else if (!HyTrackConfig.roleSpecificTracers && !HyTrackConfig.murdererTracerEnabled && !HyTrackConfig.bowTracerEnabled) {
        return;
    }
    float tickDelta = client.getRenderTickCounter().getTickProgress(false);
    Vec3d cameraPos = context.worldState().cameraRenderState.pos;
    var matrices = context.matrices();
    matrices.push();
    Vec3d eyeRaw = client.player.getLerpedPos(tickDelta).add(0, client.player.getEyeHeight(client.player.getPose()), 0).subtract(cameraPos);
    Vec3d forward = client.player.getRotationVec(tickDelta);
    final Vec3d eye = eyeRaw.add(forward.multiply(0.6));
    boolean roleMurderer = false, roleCrew = false, selfCrew = false;
    if (HyTrackConfig.infectionMode) {
        if (HyTrackConfig.roleDetectionEnabled) selfCrew = MurdererFinder.getSelfRole(client) == MurdererFinder.ROLE_CREW;
    } else if (HyTrackConfig.roleSpecificTracers && HyTrackConfig.roleDetectionEnabled) {
        int role = MurdererFinder.getSelfRole(client);
        if (role == MurdererFinder.ROLE_MURDERER) roleMurderer = true;
        else if (role == MurdererFinder.ROLE_CREW) roleCrew = true;
    }
    for (PlayerEntity player : client.world.getPlayers()) {
        if (player == client.player || !player.isAlive() || player.isSpectator()) continue;
        GameProfile profile = player.getGameProfile();
        if (profile == null || profile.name() == null) continue;
        String name = profile.name();
        boolean murderer = MurdererFinder.MURDERERS.contains(name);
        boolean bow = MurdererFinder.BOW_HOLDERS.contains(name);
        boolean infected = MurdererFinder.INFECTED.contains(name);
        boolean drawMurderer, drawBow;
        if (HyTrackConfig.infectionMode) {
            drawMurderer = murderer && HyTrackConfig.alphaTracerEnabled;
            drawBow = infected && HyTrackConfig.infectedTracerEnabled && selfCrew;
        } else if (roleMurderer) {
            drawMurderer = false; drawBow = bow;
        } else if (roleCrew) {
            drawMurderer = murderer; drawBow = false;
        } else if (HyTrackConfig.roleSpecificTracers && HyTrackConfig.roleDetectionEnabled) {
            drawMurderer = murderer && HyTrackConfig.murdererTracerEnabled; drawBow = false;
        } else {
            drawMurderer = murderer && HyTrackConfig.murdererTracerEnabled;
            drawBow = bow && HyTrackConfig.bowTracerEnabled;
        }
        if (!drawMurderer && !drawBow) continue;
        Vec3d target = player.getLerpedPos(tickDelta).add(0, 1.0, 0).subtract(cameraPos);
        int color = drawMurderer ? COLOR_MURDERER : COLOR_BOW;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        context.commandQueue().submitCustom(matrices, BoxEspRenderer.getLinesNoDepth(), (entry, vc) -> {
            vc.vertex(entry, (float)eye.x, (float)eye.y, (float)eye.z).color(r, g, b, 1.0f).light(15728880).normal(entry, (float)(eye.x-target.x), (float)(eye.y-target.y), (float)(eye.z-target.z)).lineWidth(2.0f);
            vc.vertex(entry, (float)target.x, (float)target.y, (float)target.z).color(r, g, b, 1.0f).light(15728880).normal(entry, (float)(eye.x-target.x), (float)(eye.y-target.y), (float)(eye.z-target.z)).lineWidth(2.0f);
        });
    }
    matrices.pop();
}

}
