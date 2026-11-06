package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.OutlinePipelineHelper;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ShaderLoader.class)
public class ShaderLoaderMixin {

@Inject(
        method = "loadPostEffect(Lnet/minecraft/util/Identifier;Ljava/util/Set;)Lnet/minecraft/client/gl/PostEffectProcessor;",
        at = @At("HEAD"),
        cancellable = true
)
private void hytrack$useCustomOutlineChain(
        Identifier id,
        Set<Identifier> stages,
        CallbackInfoReturnable<PostEffectProcessor> cir
) {

    if (!"minecraft".equals(id.getNamespace())) {
        return;
    }

    if (!"entity_outline".equals(id.getPath())) {
        return;
    }

    int thickness =
            Math.max(
                    1,
                    Math.min(6, HyTrackConfig.espThickness)
            );

    PostEffectProcessor processor =
            OutlinePipelineHelper.getOrBuild(
                    (ShaderLoader) (Object) this,
                    Identifier.of(
                            "hytrack_player_count",
                            "entity_outline_" + thickness
                    ),
                    stages
            );

    if (processor != null) {

        cir.setReturnValue(processor);
    }
}

}
