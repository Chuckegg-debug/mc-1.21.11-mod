package com.chuckegg.hytrackhud;

import com.chuckegg.hytrackhud.mixin.ShaderLoaderAccessor;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.gl.UniformValue;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class OutlinePipelineHelper {

private static final Identifier SWAP_ID =
        Identifier.of(
                "hytrack_player_count",
                "swap"
        );

private static final Identifier ENTITY_OUTLINE_ID =
        Identifier.of(
                "minecraft",
                "entity_outline"
        );

private static final Identifier SCREENQUAD_ID =
        Identifier.of(
                "minecraft",
                "core/screenquad"
        );

private static final Identifier THICK_SHADER_ID =
        Identifier.of(
                "hytrack_player_count",
                "post/entity_outline_thick"
        );

private static final Identifier BLIT_SHADER_ID =
        Identifier.of(
                "minecraft",
                "post/blit"
        );

private static final Map<String, PostEffectProcessor> PROCESSORS =
        new HashMap<>();

private OutlinePipelineHelper() {
}

public static PostEffectProcessor getOrBuild(
        ShaderLoader loader,
        Identifier baseId,
        Set<Identifier> stages
) {

    int thickness =
            Math.max(
                    1,
                    Math.min(6, HyTrackConfig.espThickness)
            );

    int fillRgba =
            HyTrackConfig.getItemFillRgba();

    int outlineRgba =
            HyTrackConfig.getItemOutlineRgba();

    String key =
            thickness
                    + "/" + fillRgba
                    + "/" + outlineRgba;

    PostEffectProcessor cached =
            PROCESSORS.get(key);

    if (cached != null) {
        return cached;
    }

    ShaderLoaderAccessor accessor =
            (ShaderLoaderAccessor) (Object) loader;

    TextureManager textureManager =
            accessor.getTextureManager();

    ProjectionMatrix2 projectionMatrix =
            accessor.getProjectionMatrix();

    if (textureManager == null
            || projectionMatrix == null) {

        return null;
    }

    Map<Identifier, PostEffectPipeline.Targets> targets =
            Map.of(
                    SWAP_ID,
                    new PostEffectPipeline.Targets(
                            Optional.empty(),
                            Optional.empty(),
                            false,
                            0
                    )
            );

    PostEffectPipeline.Pass thickPass =
            new PostEffectPipeline.Pass(
                    SCREENQUAD_ID,
                    THICK_SHADER_ID,
                    List.of(
                            new PostEffectPipeline.TargetSampler(
                                    "In",
                                    ENTITY_OUTLINE_ID,
                                    false,
                                    false
                            )
                    ),
                    SWAP_ID,
                    Map.of(
                            "OutlineConfig",
                            List.of(
                                    new UniformValue.FloatValue(
                                            thickness
                                    ),
                                    new UniformValue.Vec4fValue(
                                            toVector(fillRgba)
                                    ),
                                    new UniformValue.Vec4fValue(
                                            toVector(outlineRgba)
                                    )
                            )
                    )
            );

    PostEffectPipeline.Pass blitPass =
            new PostEffectPipeline.Pass(
                    SCREENQUAD_ID,
                    BLIT_SHADER_ID,
                    List.of(
                            new PostEffectPipeline.TargetSampler(
                                    "In",
                                    SWAP_ID,
                                    false,
                                    false
                            )
                    ),
                    ENTITY_OUTLINE_ID,
                    Map.of(
                            "BlitConfig",
                            List.of(
                                    new UniformValue.Vec4fValue(
                                            new Vector4f(
                                                    1.0F,
                                                    1.0F,
                                                    1.0F,
                                                    1.0F
                                            )
                                    )
                            )
                    )
            );

    PostEffectPipeline pipeline =
            new PostEffectPipeline(
                    targets,
                    List.of(
                            thickPass,
                            blitPass
                    )
            );

    try {

        PostEffectProcessor processor =
                PostEffectProcessor.parseEffect(
                        pipeline,
                        textureManager,
                        stages,
                        baseId,
                        projectionMatrix
                );

        PROCESSORS.put(key, processor);

        return processor;

    } catch (Exception ignored) {

        return null;
    }
}

private static Vector4f toVector(int rgba) {

    return new Vector4f(
            ((rgba >>> 24) & 0xFF) / 255.0F,
            ((rgba >>> 16) & 0xFF) / 255.0F,
            ((rgba >>> 8) & 0xFF) / 255.0F,
            (rgba & 0xFF) / 255.0F
    );
}

}
