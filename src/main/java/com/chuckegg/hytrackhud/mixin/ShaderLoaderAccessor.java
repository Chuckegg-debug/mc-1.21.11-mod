package com.chuckegg.hytrackhud.mixin;

import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ShaderLoader.class)
public interface ShaderLoaderAccessor {

@Accessor("textureManager")
TextureManager getTextureManager();

@Accessor("projectionMatrix")
ProjectionMatrix2 getProjectionMatrix();

}
