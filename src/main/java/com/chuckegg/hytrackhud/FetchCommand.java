package com.chuckegg.hytrackhud;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * /fetch <ign> <stat1> <stat2> ...
 * Manually triggers an API fetch for the given stats of a player.
 * Useful for debugging cache misses and verifying API responses.
 */
public final class FetchCommand {
    private FetchCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("fetch")
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .then(ClientCommandManager.argument("stats", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                    .executes(ctx -> {
                                        MinecraftClient client = ctx.getSource().getClient();
                                        if (client == null || client.player == null) return 0;
                                        String ign = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign");
                                        String statsArg = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "stats");
                                        String[] statList = statsArg.trim().split("\\s+");
                                        String mode = HyTrackConfig.overlayApiMode;
                                        int fetched = 0;
                                        for (String stat : statList) {
                                            if (stat.isEmpty()) continue;
                                            // Check if already cached
                                            Integer cached = StatsClient.getCached(ign, stat);
                                            if (cached != null) {
                                                client.player.sendMessage(
                                                        Text.literal("§7[HyTrack] §e" + stat + "§7 for §e" + ign + "§7 already cached: §f" + cached), false);
                                                continue;
                                            }
                                            StatsClient.fetchAsync(ign, stat, "", mode);
                                            fetched++;
                                            client.player.sendMessage(
                                                    Text.literal("§7[HyTrack] Fetching §e" + stat + "§7 for §e" + ign + "§7..."), false);
                                        }
                                        if (fetched == 0) {
                                            client.player.sendMessage(
                                                    Text.literal("§7[HyTrack] All requested stats already cached for §e" + ign + "§7."), false);
                                        } else {
                                            client.player.sendMessage(
                                                    Text.literal("§7[HyTrack] Fetch started for §f" + fetched + "§7 stat(s). Type §e/cache " + ign + "§7 to check results."), false);
                                        }
                                        return 0;
                                    })
                            )
                    ));
        });
    }
}
