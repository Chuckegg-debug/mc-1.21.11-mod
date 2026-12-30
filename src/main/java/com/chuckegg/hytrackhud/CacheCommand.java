package com.chuckegg.hytrackhud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Map;

public final class CacheCommand {
    private CacheCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("cache")
                    .executes(ctx -> {
                        MinecraftClient client = ctx.getSource().getClient();
                        if (client == null || client.player == null) return 0;
                        String ign = client.player.getName().getString();
                        String stats = StatsClient.dumpCache(ign);
                        client.player.sendMessage(Text.literal("§7[HyTrack] Cache for §e" + ign + "§7:"), false);
                        for (String line : stats.split("\n")) {
                            client.player.sendMessage(Text.literal("§7  " + line), false);
                        }
                        return 0;
                    })
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> {
                                MinecraftClient client2 = ctx.getSource().getClient();
                                String ign2 = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign");
                                String stats2 = StatsClient.dumpCache(ign2);
                                client2.player.sendMessage(Text.literal("§7[HyTrack] Cache for §e" + ign2 + "§7:"), false);
                                for (String line : stats2.split("\n")) {
                                    client2.player.sendMessage(Text.literal("§7  " + line), false);
                                }
                                return 0;
                            })
                    ));
        });
    }
}
