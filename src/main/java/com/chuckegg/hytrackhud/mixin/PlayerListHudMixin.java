package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.MurdererFinder;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class PlayerListHudMixin {

@Inject(
        method = "getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;",
        at = @At("RETURN"),
        cancellable = true
)
private void hytrack$decorateName(
        PlayerListEntry entry,
        CallbackInfoReturnable<Text> cir
) {

    Text original = cir.getReturnValue();

    if (original == null) {
        return;
    }

    Text decorated =
            MurdererFinder.decorateTabName(
                    entry.getProfile().name(),
                    original
            );

    if (decorated != original) {

        cir.setReturnValue(decorated);
    }
}

}
