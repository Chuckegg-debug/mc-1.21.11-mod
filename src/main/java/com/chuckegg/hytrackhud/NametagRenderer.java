package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NametagRenderer {

private static final Identifier FONT =
        Identifier.of(
                "hytrack",
                "doomsday"
        );

private NametagRenderer() {
}

public static void render(
        DrawContext context
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.renderEnabled ||
            !HyTrackConfig.nametagEnabled) {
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



    float scale =
            (float) HyTrackConfig.nametagScale;

    boolean shadow =
            HyTrackConfig.nametagShadow;

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        if (!player.isAlive()
                || player.isSpectator()) {
            continue;
        }

        Vec3d position =
                player.getLerpedPos(tickDelta);

        String name =
                hytrack$name(player);

        int color =
                hytrack$color(player);

        Text base =
                hytrack$displayName(
                        client,
                        player,
                        name
                );

        MutableText text =
                base.copy()
                        .styled(style ->
                                style.withFont(
                                        new StyleSpriteSource.Font(
                                                FONT
                                        )
                                )
                        );

        float health =
                player.getHealth();

        int healthColor;

        if (health < 5.0F) {

            healthColor = 0xFFFF5555;

        } else if (health < 10.0F) {

            healthColor = 0xFFFFFF55;

        } else {

            healthColor = 0xFF55FF55;
        }

        text.append(
                Text.literal(
                        String.format(
                                " %.1f",
                                health
                        )
                ).styled(style ->
                        style.withColor(healthColor)
                                .withBold(true)
                )
        );

        int textWidth =
                client.textRenderer.getWidth(text);

        int textHeight =
                client.textRenderer.fontHeight;

        double headX =
                position.x;

        double headY =
                position.y
                        + player.getHeight()
                        + 0.4;

        double headZ =
                position.z;

        Vector3f cameraSpace =
                toCamera(
                        headX,
                        headY,
                        headZ,
                        cameraPos,
                        worldToCamera
                );

        if (cameraSpace.z > -0.05F) {
            continue;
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

        float screenX =
                (ndcX * 0.5F + 0.5F) * width;

        float screenY =
                (0.5F - ndcY * 0.5F) * height;

        context.getMatrices().pushMatrix();

        context.getMatrices().translate(
                screenX,
                screenY
        );

        context.getMatrices().scale(
                scale,
                scale
        );

        if (shadow) {

            context.getMatrices().pushMatrix();

            context.getMatrices().translate(
                    0.5F,
                    0.5F
            );

            context.drawText(
                    client.textRenderer,
                    Text.literal(
                            base.getString()
                    ).styled(style ->
                            style.withFont(
                                    new StyleSpriteSource.Font(
                                            FONT
                                    )
                            ).withColor(0x000000)
                    ),
                    -textWidth / 2,
                    -textHeight,
                    0xFF000000,
                    false
            );

            context.getMatrices().popMatrix();
        }

        context.drawText(
                client.textRenderer,
                text,
                -textWidth / 2,
                -textHeight,
                color,
                false
        );

        context.getMatrices().popMatrix();
    }
}

private static Vector3f toCamera(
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

private static String hytrack$name(
        PlayerEntity player
) {

    GameProfile profile =
            player.getGameProfile();

    if (profile != null &&
            profile.name() != null) {

        return profile.name();
    }

    return player.getName().getString();
}

private static Text hytrack$displayName(
        MinecraftClient client,
        PlayerEntity player,
        String fallbackName
) {

    if (client.getNetworkHandler() != null) {

        PlayerListEntry entry =
                client.getNetworkHandler()
                        .getPlayerListEntry(
                                player.getUuid()
                        );

        if (entry != null) {

            Text tabName =
                    client.inGameHud
                            .getPlayerListHud()
                            .getPlayerName(entry);

            if (tabName != null) {
                return tabName;
            }
        }
    }

    return Text.literal(fallbackName);
}

private static int hytrack$color(
        PlayerEntity player
) {

    String profileName =
            hytrack$name(player);

    boolean murderer =
            MurdererFinder.MURDERERS
                    .contains(profileName);

    boolean bow =
            MurdererFinder.BOW_HOLDERS
                    .contains(profileName);

    if (murderer && bow) {
        return 0xFFFFAA00;
    }

    if (murderer) {
        return 0xFFFF5555;
    }

    if (bow) {
        return 0xFF5555FF;
    }

    boolean infected =
            MurdererFinder.INFECTED
                    .contains(profileName);

    if (infected) {
        return 0xFFFFAA00;
    }

    Team team =
            player.getScoreboardTeam();

    if (team != null) {

        Integer rgb =
                team.getColor()
                        .getColorValue();

        if (rgb != null) {
            return 0xFF000000 | rgb;
        }
    }

    return 0xFFFFFFFF;
}

}
