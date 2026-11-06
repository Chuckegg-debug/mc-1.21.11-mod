package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.Chams;
import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.HyTrackConfig;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.TextureTransform;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelCommandRenderer.class)
public class ModelCommandRendererMixin {

@Inject(
        method = "render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V",
        at = @At("HEAD")
)
private void hytrack$logOutlineCommand(
        OrderedRenderCommandQueueImpl.ModelCommand<?> command,
        RenderLayer layer,
        VertexConsumer vertices,
        OutlineVertexConsumerProvider outline,
        VertexConsumerProvider.Immediate fallback,
        CallbackInfo ci
) {

    hytrack$chams(
            command,
            layer
    );

    int outlineColor =
            command.outlineColor();

    if (outlineColor == 0) {
        return;
    }

    MatrixStack.Entry matrices =
            command.matricesEntry();

    float x =
            matrices.getPositionMatrix().m30();

    float y =
            matrices.getPositionMatrix().m31();

    float z =
            matrices.getPositionMatrix().m32();

    double distance =
            Math.sqrt(
                    x * x + y * y + z * z
            );

    DebugLog.log(
            "outline_cmd",
            "outline cmd dist="
                    + String.format(
                    "%.1f",
                    distance
            )
                    + " color="
                    + Integer.toHexString(outlineColor)
    );
}

private static <S> void hytrack$chams(
        OrderedRenderCommandQueueImpl.ModelCommand<S> command,
        RenderLayer layer
) {

    if (!HyTrackConfig.renderEnabled ||
            !HyTrackConfig.chamsEnabled) {
        return;
    }

    if (command.outlineColor() == 0) {
        return;
    }

    if (!(command.state()
            instanceof PlayerEntityRenderState state)) {
        return;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.player != null
            && state.id == client.player.getId()) {
        return;
    }

    if (layer == null) {
        return;
    }

    if (layer.isOutline()) {

        DebugLog.log(
                "chams_err",
                "skipped outline layer "
                        + layer.toString()
                        .toLowerCase(Locale.ROOT)
        );

        return;
    }

    TextureTransform transform =
            hytrack$layerTransform(layer);

    String layerName =
            layer.toString().toLowerCase(Locale.ROOT);

    if (layerName.contains("glint")
            && transform == null) {
        return;
    }

    Identifier texture =
            hytrack$layerTexture(
                    layer,
                    state.skinTextures
                            .body()
                            .texturePath()
            );

    DebugLog.log(
            "chams_tex",
            layerName + " -> " + texture
                    + " outline="
                    + Integer.toHexString(
                    command.outlineColor()
            )
                    + " tint="
                    + Integer.toHexString(
                    command.tintedColor()
            )
    );

    Chams.capture(
            command.matricesEntry(),
            command.model(),
            command.state(),
            layer,
            state.skinTextures
                    .body()
                    .texturePath(),
            command.lightCoords(),
            command.overlayCoords(),
            command.tintedColor(),
            command.sprite()
    );
}

private static TextureTransform hytrack$layerTransform(
        RenderLayer layer
) {

    try {

        RenderSetup setup =
                ((RenderLayerAccessor) (Object) layer)
                        .hytrack$getRenderSetup();

        if (setup == null) {
            return null;
        }

        return ((RenderSetupAccessor) (Object) setup)
                .hytrack$getTextureTransform();

    } catch (Throwable ignored) {

        return null;
    }
}

private static Identifier hytrack$layerTexture(
        RenderLayer layer,
        Identifier fallback
) {

    if (layer == null) {
        return fallback;
    }

    try {

        RenderSetup setup =
                ((RenderLayerAccessor) (Object) layer)
                        .hytrack$getRenderSetup();

        if (setup == null) {
            return fallback;
        }

        Map textures =
                ((RenderSetupAccessor) (Object) setup)
                        .hytrack$getTextures();

        if (textures == null ||
                textures.isEmpty()) {
            return fallback;
        }

        Object specObj =
                textures.get("Sampler0");

        if (specObj == null) {

            specObj = textures
                    .values()
                    .iterator()
                    .next();
        }

        if (specObj == null) {
            return fallback;
        }

        TextureSpecAccessor spec =
                (TextureSpecAccessor) specObj;

        Identifier id =
                spec.hytrack$getLocation();

        if (id != null) {
            return id;
        }

    } catch (Throwable t) {

        DebugLog.log(
                "chams_err",
                "layerTexture failed -> " + t
        );
    }

    return fallback;
}

}
