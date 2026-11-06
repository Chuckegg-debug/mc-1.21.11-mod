package com.chuckegg.hytrackhud.mixin;

import java.util.function.Supplier;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        targets = "net.minecraft.client.render.RenderSetup$TextureSpec"
)
public interface TextureSpecAccessor {

@Accessor("location")
Identifier hytrack$getLocation();

@Accessor("sampler")
Supplier<GpuSampler> hytrack$getSampler();

}
