package com.chuckegg.hytrackhud;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /addprefix <ign> <text>
 * Manually sets a tablist prefix for a player, bypassing the fetch/cache chain entirely.
 * Useful for testing if prefix rendering works independent of API fetching.
 * Example: /addprefix Chuckjoy &0&n[3.1kα]
 */
public final class AddPrefixCommand {
    private AddPrefixCommand() {}

    /** Manually set prefixes, keyed by lowercase ign. */
    public static final Map<String, String> MANUAL_PREFIXES = new ConcurrentHashMap<>();

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("addprefix")
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .then(ClientCommandManager.argument("text", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                    .executes(ctx -> {
                                        MinecraftClient client = ctx.getSource().getClient();
                                        if (client == null || client.player == null) return 0;
                                        String ign = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign");
                                        String text = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "text");
                                        // Convert & to § for storage
                                        String stored = text.replace('&', '\u00A7');
                                        MANUAL_PREFIXES.put(ign.toLowerCase(), stored);
                                        client.player.sendMessage(
                                                Text.literal("§7[HyTrack] §aSet manual prefix for §f" + ign + "§7: §r" + stored), false);
                                        return 0;
                                    })
                            )
                    ));
        });
    }
}
