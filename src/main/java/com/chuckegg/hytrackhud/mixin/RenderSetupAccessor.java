package com.chuckegg.hytrackhud.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Map;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderSetup.class)
public interface RenderSetupAccessor {

@Accessor("pipeline")
RenderPipeline hytrack$getPipeline();

@Accessor("textures")
Map hytrack$getTextures();

@Accessor("textureTransform")
TextureTransform hytrack$getTextureTransform();

@Accessor("layeringTransform")
LayeringTransform hytrack$getLayeringTransform();

@Accessor("outputTarget")
OutputTarget hytrack$getOutputTarget();

@Accessor("outlineMode")
RenderSetup.OutlineMode hytrack$getOutlineMode();

@Accessor("useLightmap")
boolean hytrack$isUseLightmap();

@Accessor("useOverlay")
boolean hytrack$isUseOverlay();

@Accessor("translucent")
boolean hytrack$isTranslucent();

@Accessor("expectedBufferSize")
int hytrack$getExpectedBufferSize();

}
