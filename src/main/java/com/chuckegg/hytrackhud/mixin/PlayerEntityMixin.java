package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import com.chuckegg.hytrackhud.MurdererFinder;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

@Inject(
        method = "getName()Lnet/minecraft/text/Text;",
        at = @At("RETURN"),
        cancellable = true
)
private void hytrack$decorateName(
        CallbackInfoReturnable<Text> cir
) {
 
    PlayerEntity self = (PlayerEntity) (Object) this;

    GameProfile profile = self.getGameProfile();

    String name = profile != null && profile.name() != null
            ? profile.name()
            : self.getName().getString().replaceAll("(?i)\\u00A7.", "").trim();

    if (name.isEmpty()) {
        return;
    }

    Text original = cir.getReturnValue();

    if (original == null) {
        return;
    }

    Text decorated =
            MurdererFinder.decorateTabName(
                    name,
                    original
            );

    if (decorated != original) {

        cir.setReturnValue(decorated);
    }
}

@Inject(
        method = "getDisplayName()Lnet/minecraft/text/Text;",
        at = @At("RETURN"),
        cancellable = true
)
private void hytrack$decorateDisplayName(
        CallbackInfoReturnable<Text> cir
) {
 
    PlayerEntity self = (PlayerEntity) (Object) this;

    GameProfile profile = self.getGameProfile();

    String name = profile != null && profile.name() != null
            ? profile.name()
            : self.getName().getString().replaceAll("(?i)\\u00A7.", "").trim();

    if (name.isEmpty()) {
        return;
    }

    Text original = cir.getReturnValue();

    if (original == null) {
        return;
    }

    Text decorated =
            MurdererFinder.decorateTabName(
                    name,
                    original
            );

    if (decorated != original) {

        cir.setReturnValue(decorated);
    }
}

@Inject(
        method = "hasBlindnessEffect",
        at = @At("HEAD"),
        cancellable = true
)
private void hytrack$antiBlind(
        CallbackInfoReturnable<Boolean> cir
) {

    if (!HyTrackConfig.antiBlindEnabled) {
        return;
    }

    PlayerEntity self = (PlayerEntity) (Object) this;

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.player != null
            && self == client.player) {

        cir.setReturnValue(false);
    }
}

}
