package com.chuckegg.hytrackhud.mixin;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderLayer.class)
public interface RenderLayerAccessor {

@Invoker("of")
static RenderLayer hytrack$create(
        String name,
        RenderSetup setup
) {

    throw new AssertionError();
}

@Accessor("renderSetup")
RenderSetup hytrack$getRenderSetup();

}
