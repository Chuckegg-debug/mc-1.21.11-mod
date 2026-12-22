package com.chuckegg.hytrackhud;

import com.chuckegg.hytrackhud.mixin.RenderLayerAccessor;
import com.chuckegg.hytrackhud.mixin.RenderSetupAccessor;
import com.chuckegg.hytrackhud.mixin.TextureSpecAccessor;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class Chams {

private static final Map<RenderLayer, RenderLayer> layers =
        new ConcurrentHashMap<>();

private static final Map<RenderLayer, RenderLayer> layersDepth =
        new ConcurrentHashMap<>();

private static final Map<RenderPipeline, RenderPipeline> pipelines =
        new ConcurrentHashMap<>();

private static final Map<RenderPipeline, RenderPipeline> pipelinesDepth =
        new ConcurrentHashMap<>();

private static int pipelineCount = 0;

private static final List<Captured> queue =
        new ArrayList<>();

private static Framebuffer depthBackup;

public static void clearCaches() {

    layers.clear();
    layersDepth.clear();
    pipelines.clear();
    pipelinesDepth.clear();
}

public record Captured(
        MatrixStack.Entry matricesEntry,
        Model<?> model,
        Object state,
        RenderLayer layer,
        Identifier fallbackSkin,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        Sprite sprite
) {}

public static void beginFrame() {

    queue.clear();
}

public static void capture(
        MatrixStack.Entry matricesEntry,
        Model<?> model,
        Object state,
        RenderLayer layer,
        Identifier fallbackSkin,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        Sprite sprite
) {

    if (layer == null) {
        return;
    }

    queue.add(
            new Captured(
                    matricesEntry.copy(),
                    model,
                    state,
                    layer,
                    fallbackSkin,
                    lightCoords,
                    overlayCoords,
                    tintedColor,
                    sprite
            )
    );
}

public static void renderDeferred(
        VertexConsumerProvider consumers
) {

    if (queue.isEmpty()) {
        return;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.world == null) {
        queue.clear();
        return;
    }

    Framebuffer main =
            client.getFramebuffer();

    boolean cleared = false;

    try {

        if (depthBackup == null
                || depthBackup.textureWidth
                        != main.textureWidth
                || depthBackup.textureHeight
                        != main.textureHeight) {

            if (depthBackup != null) {
                depthBackup.delete();
            }

            depthBackup =
                    new SimpleFramebuffer(
                            "hytrack_chams_depth",
                            main.textureWidth,
                            main.textureHeight,
                            true
                    );
        }

        depthBackup.copyDepthFrom(main);

        RenderSystem
                .getDevice()
                .createCommandEncoder()
                .clearDepthTexture(
                        main.getDepthAttachment(),
                        1.0
                );

        cleared = true;

    } catch (Throwable t) {

        DebugLog.log(
                "chams_err",
                "depth clear failed -> " + t
        );
    }

    for (Captured captured : queue) {

        try {

            RenderLayer chamsLayer =
                    layerFor(
                            captured.layer(),
                            captured.fallbackSkin(),
                            true
                    );

            if (chamsLayer == null) {

                DebugLog.log(
                        "chams_err",
                        "null chams layer for "
                                + captured.layer()
                );

                continue;
            }

            VertexConsumer buf =
                    consumers.getBuffer(chamsLayer);

            MatrixStack matrices =
                    new MatrixStack();

            matrices.peek().copy(
                    captured.matricesEntry()
            );

            hytrack$renderModel(
                    captured,
                    matrices,
                    buf
            );

        } catch (Throwable t) {

            DebugLog.log(
                    "chams_err",
                    "render failed for "
                            + captured.layer()
                            + " -> "
                            + t
            );
        }
    }

    queue.clear();

    if (consumers
            instanceof VertexConsumerProvider.Immediate immediate) {

        try {

            immediate.draw();

        } catch (Throwable t) {

            DebugLog.log(
                    "chams_err",
                    "immediate.draw failed -> " + t
            );
        }
    }

    if (cleared) {

        try {

            main.copyDepthFrom(depthBackup);

        } catch (Throwable t) {

            DebugLog.log(
                    "chams_err",
                    "depth restore failed -> " + t
            );
        }
    }
}

@SuppressWarnings({"unchecked", "rawtypes"})
private static void hytrack$renderModel(
        Captured captured,
        MatrixStack matrices,
        VertexConsumer buf
) {

    Model model = captured.model();

    if (captured.sprite() != null) {

        buf = captured.sprite()
                .getTextureSpecificVertexConsumer(buf);
    }

    model.setAngles(
            captured.state()
    );

    model.render(
            matrices,
            buf,
            captured.lightCoords(),
            captured.overlayCoords(),
            captured.tintedColor()
    );
}

@SuppressWarnings({"unchecked", "rawtypes"})
public static RenderLayer layerFor(
        RenderLayer source,
        Identifier fallbackSkin,
        boolean depthTested
) {

    RenderSetup setup =
            ((RenderLayerAccessor) (Object) source)
                    .hytrack$getRenderSetup();

    if (setup == null) {
        return null;
    }

    Map<RenderLayer, RenderLayer> cache =
            depthTested
                    ? layersDepth
                    : layers;

    return cache.computeIfAbsent(
            source,
            key -> {

                try {

                    RenderSetup src =
                            ((RenderLayerAccessor) (Object) key)
                                    .hytrack$getRenderSetup();

                    RenderSetupAccessor srcAccess =
                            (RenderSetupAccessor) (Object) src;

                    RenderPipeline pipeline =
                            hytrack$pipelineFor(
                                    srcAccess.hytrack$getPipeline(),
                                    depthTested
                            );

                    RenderSetup.Builder builder =
                            RenderSetup.builder(pipeline);

                    Map textures =
                            srcAccess.hytrack$getTextures();

                    boolean any = false;

                    if (textures != null) {

                        for (Object keyObj : textures.keySet()) {

                            String name =
                                    (String) keyObj;

                            Object specObj =
                                    textures.get(name);

                            if (specObj == null) {
                                continue;
                            }

                            try {

                                TextureSpecAccessor spec =
                                        (TextureSpecAccessor)
                                                specObj;

                                Identifier id =
                                        spec.hytrack$getLocation();

                                if (id == null) {
                                    continue;
                                }

                                Supplier supplier =
                                        spec.hytrack$getSampler();

                                if (supplier != null) {

                                    builder.texture(
                                            name,
                                            id,
                                            supplier
                                    );

                                } else {

                                    builder.texture(
                                            name,
                                            id
                                    );
                                }

                                any = true;

                            } catch (Throwable t) {

                                DebugLog.log(
                                        "chams_err",
                                        "texture copy "
                                                + name
                                                + " failed -> "
                                                + t
                                );
                            }
                        }
                    }

                    if (!any) {

                        DebugLog.log(
                                "chams_err",
                                "no textures copied for "
                                        + key
                                        + " fallback="
                                        + fallbackSkin
                        );

                        builder.texture(
                                "Sampler0",
                                fallbackSkin
                        );
                    }

                    TextureTransformHolder.hytrack$apply(
                            srcAccess,
                            builder
                    );

                    RenderLayer created =
                            RenderLayerAccessor.hytrack$create(
                                    "hytrack_chams_"
                                            + Integer.toHexString(
                                            System.identityHashCode(key)
                                    ),
                                    builder.build()
                            );

                    DebugLog.log(
                            "chams_layer",
                            created.toString()
                    );

                    return created;

                } catch (Throwable t) {

                    DebugLog.log(
                            "chams_err",
                            "layerFor failed for "
                                    + key
                                    + " -> "
                                    + t
                    );

                    return null;
                }
            }
    );
}

private static RenderPipeline hytrack$pipelineFor(
        RenderPipeline source,
        boolean depthTested
) {

    if (source == null) {
        return null;
    }

    Map<RenderPipeline, RenderPipeline> cache =
            depthTested
                    ? pipelinesDepth
                    : pipelines;

    return cache.computeIfAbsent(
            source,
            src -> {

                RenderPipeline.Snippet snippet =
                        new RenderPipeline.Snippet(
                                Optional.of(
                                        src.getVertexShader()
                                ),
                                Optional.of(
                                        src.getFragmentShader()
                                ),
                                Optional.ofNullable(
                                        src.getShaderDefines()
                                ),
                                Optional.of(
                                        src.getSamplers()
                                ),
                                Optional.of(
                                        src.getUniforms()
                                ),
                                src.getBlendFunction(),
                                Optional.of(
                                        depthTested
                                                ? DepthTestFunction.LEQUAL_DEPTH_TEST
                                                : DepthTestFunction.NO_DEPTH_TEST
                                ),
                                Optional.of(
                                        src.getPolygonMode()
                                ),
                                Optional.of(
                                        src.isCull()
                                ),
                                Optional.of(
                                        src.isWriteColor()
                                ),
                                Optional.of(
                                        src.isWriteAlpha()
                                ),
                                Optional.of(
                                        true
                                ),
                                Optional.ofNullable(
                                        src.getColorLogic()
                                ),
                                Optional.of(
                                        src.getVertexFormat()
                                ),
                                Optional.of(
                                        src.getVertexFormatMode()
                                )
                        );

                pipelineCount++;

                return RenderPipeline
                        .builder(snippet)
                        .withLocation(
                                Identifier.of(
                                        "hytrack",
                                        "pipeline/chams_"
                                                + pipelineCount
                                )
                        )
                        .build();
            }
    );
}

private static final class TextureTransformHolder {

private static void hytrack$apply(
        RenderSetupAccessor src,
        RenderSetup.Builder builder
) {

    LayeringTransform layering =
            src.hytrack$getLayeringTransform();

    if (layering != null) {

        builder.layeringTransform(layering);
    }

    net.minecraft.client.render.TextureTransform
            textureTransform =
            src.hytrack$getTextureTransform();

    if (textureTransform != null) {

        builder.textureTransform(textureTransform);
    }

    OutputTarget outputTarget =
            src.hytrack$getOutputTarget();

    if (outputTarget != null) {

        builder.outputTarget(outputTarget);
    }

    RenderSetup.OutlineMode outlineMode =
            src.hytrack$getOutlineMode();

    if (outlineMode != null) {

        builder.outlineMode(outlineMode);
    }

    if (src.hytrack$isUseLightmap()) {

        builder.useLightmap();
    }

    if (src.hytrack$isUseOverlay()) {

        builder.useOverlay();
    }

    if (src.hytrack$isTranslucent()) {

        builder.translucent();
    }

    builder.expectedBufferSize(
            src.hytrack$getExpectedBufferSize()
    );
}

}

}
