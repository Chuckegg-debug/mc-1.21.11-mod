package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Hypixel Capture the Wool sends TeamS2CPacket with REMOVE_PLAYERS for players
 * not currently on the team. Minecraft's Scoreboard.removeScoreHolderFromTeam
 * throws IllegalStateException ("Player is either on another team or not on any
 * team. Cannot remove from team ...") which disconnects the client.
 *
 * We redirect the removeScoreHolderFromTeam call inside onTeam so the exception
 * is caught and the client is not kicked.
 */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class MixinClientPlayNetworkHandlerTeam {

    /**
     * Redirects Scoreboard.removeScoreHolderFromTeam calls inside onTeam so that
     * IllegalStateException (player not on the target team) is swallowed instead
     * of disconnecting the client.
     */
    @SuppressWarnings("unused")
    @Redirect(
            method = "onTeam(Lnet/minecraft/network/packet/s2c/play/TeamS2CPacket;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/scoreboard/Scoreboard;removeScoreHolderFromTeam(Ljava/lang/String;Lnet/minecraft/scoreboard/Team;)V",
                    ordinal = 0
            )
    )
    private void hytrack$suppressTeamRemoval(Scoreboard scoreboard, String name, Team team) {
        try {
            scoreboard.removeScoreHolderFromTeam(name, team);
        } catch (IllegalStateException e) {
            DebugLog.log("team_crash", "Suppressed team removal crash: " + e.getMessage());
        }
    }
}
