package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.MurdererFinder;
import com.chuckegg.hytrackhud.StatsClient;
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

    String ign = entry.getProfile() != null && entry.getProfile().name() != null ? entry.getProfile().name() : null;
    if (ign != null) {
        Integer stat = StatsClient.getCached(ign);
        if (stat == null) {
            StatsClient.fetchAsync(ign, com.chuckegg.hytrackhud.HyTrackConfig.overlayStatName, com.chuckegg.hytrackhud.HyTrackConfig.overlayApiMode);
        } else if (stat >= 0) {
            decorated = com.chuckegg.hytrackhud.Prestige.prefixText(stat).append(decorated);
        }
        // Suffix stat (optional if format empty)
        String fmt = com.chuckegg.hytrackhud.HyTrackConfig.overlaySuffixFormat;
        if (fmt != null && !fmt.isEmpty()) {
            String suffix = StatsClient.buildSuffix(ign, fmt);
            if (suffix == null) {
                for (String s : StatsClient.suffixStats(fmt)) {
                    StatsClient.fetchSuffixAsync(ign, s, com.chuckegg.hytrackhud.HyTrackConfig.overlayApiMode);
                }
            } else {
                decorated = decorated.copy().append(Text.literal(" " + suffix));
            }
        }
        // stat == -1 means negative cache (404/NPC) - hide prefix, don't refetch
    }

    if (decorated != original) {

        cir.setReturnValue(decorated);
    }
}

}
