package com.chuckegg.hytrackhud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

public final class ProjectionCapture {

private static float hytrack$tanHalfFov = -1.0F;
private static float hytrack$aspect = -1.0F;

private ProjectionCapture() {
}

public static void set(
        Matrix4f projection
) {

    float m11 = projection.m11();
    float m00 = projection.m00();

    if (m11 == 0.0F || m00 == 0.0F) {
        return;
    }

    hytrack$tanHalfFov = 1.0F / m11;
    hytrack$aspect = m11 / m00;
}

public static float tanHalfFov() {

    if (hytrack$tanHalfFov > 0.0001F) {
        return hytrack$tanHalfFov;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    float fovDegrees =
            client.options.getFov().getValue();

    return (float) Math.tan(
            (fovDegrees
                    * MathHelper.RADIANS_PER_DEGREE)
                    / 2.0F
    );
}

public static float aspect(
        int width,
        int height
) {

    if (hytrack$aspect > 0.0001F) {
        return hytrack$aspect;
    }

    if (height <= 0) {
        return 1.0F;
    }

    return (float) width / (float) height;
}

}
