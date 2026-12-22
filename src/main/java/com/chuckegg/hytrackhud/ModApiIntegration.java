package com.chuckegg.hytrackhud;

import com.chuckegg.hytrackhud.DebugLog;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.handler.ClientboundPacketHandler;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundHelloPacket;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPingPacket;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPlayerInfoPacket;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;

/**
 * Optional Hypixel Mod API integration. This class is loaded via reflection
 * from HyTrackPlayerCountHudClient so the mod works without hypixel-mod-api
 * installed. All direct references to Hypixel classes live here.
 */
public final class ModApiIntegration {

    private ModApiIntegration() {}

    public static boolean init() {
        try {
            HypixelModAPI api = HypixelModAPI.getInstance();
            if (api == null) {
                return false;
            }

            // Location packet (event)
            api.subscribeToEventPacket(ClientboundLocationPacket.class);
            api.createHandler(
                    ClientboundLocationPacket.class,
                    (ClientboundPacketHandler<ClientboundLocationPacket>) packet -> {
                        if (HyTrackConfig.debugLogging) {
                            DebugLog.log("modapi_location", packet.toString());
                        }
                        DiscordRpcManager.handleLocationPacket(packet);
                    }
            );

            // Hello packet
            api.createHandler(
                    ClientboundHelloPacket.class,
                    (ClientboundPacketHandler<ClientboundHelloPacket>) packet -> {
                        if (HyTrackConfig.debugLogging) {
                            DebugLog.log(
                                    "modapi_hello",
                                    "environment=" + packet.getEnvironment()
                            );
                        }
                    }
            );

            // Party info packet
            api.createHandler(
                    ClientboundPartyInfoPacket.class,
                    (ClientboundPacketHandler<ClientboundPartyInfoPacket>) packet -> {
                        DiscordRpcManager.handlePartyInfoPacket(packet);
                        if (HyTrackConfig.debugLogging) {
                            DebugLog.log("modapi_party", packet.toString());
                        }
                    }
            );

            // Player info packet
            api.createHandler(
                    ClientboundPlayerInfoPacket.class,
                    (ClientboundPacketHandler<ClientboundPlayerInfoPacket>) packet -> {
                        DiscordRpcManager.handlePlayerInfoPacket(packet);
                        if (HyTrackConfig.debugLogging) {
                            DebugLog.log(
                                    "modapi_playerinfo",
                                    "rank=" + packet.getPlayerRank()
                                            + " package=" + packet.getPackageRank()
                                            + " monthly=" + packet.getMonthlyPackageRank()
                                            + " prefix=" + packet.getPrefix()
                            );
                        }
                    }
            );

            // Ping packet
            api.createHandler(
                    ClientboundPingPacket.class,
                    (ClientboundPacketHandler<ClientboundPingPacket>) packet -> {
                        DiscordRpcManager.handlePingPacket(packet);
                        if (HyTrackConfig.debugLogging) {
                            DebugLog.log(
                                    "modapi_ping",
                                    "response=" + packet.getResponse()
                            );
                        }
                    }
            );

            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
