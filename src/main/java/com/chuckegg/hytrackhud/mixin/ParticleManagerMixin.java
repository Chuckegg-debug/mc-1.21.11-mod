package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DisastersDigSiteRenderer;
import com.chuckegg.hytrackhud.HyTrackConfig;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD")
    )
    private void hytrack$captureDigSiteParticle(
            ParticleEffect parameters,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            CallbackInfoReturnable<net.minecraft.client.particle.Particle> cir
    ) {

        if (!HyTrackConfig.disastersDigSiteEnabled) {
            return;
        }

        if (parameters != ParticleTypes.HAPPY_VILLAGER &&
                parameters != ParticleTypes.COMPOSTER) {
            return;
        }

        // The block right under the particles is the dig site
        int bx = (int) Math.floor(x);
        int by = (int) Math.floor(y) - 1;
        int bz = (int) Math.floor(z);

        DisastersDigSiteRenderer.markDigSite(bx, by, bz);
    }
}