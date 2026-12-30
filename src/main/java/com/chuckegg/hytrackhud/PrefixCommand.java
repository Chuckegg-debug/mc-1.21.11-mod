package com.chuckegg.hytrackhud;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * /prefix <ign>
 * Fetches and displays the Murder Mystery prefix for a player in chat,
 * with all colors (&0-&f, &a-&f) and modifiers (&n underline, &l bold, etc.)
 * rendered as § codes.
 */
public final class PrefixCommand {
    private PrefixCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("prefix")
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> {
                                MinecraftClient client = ctx.getSource().getClient();
                                if (client == null || client.player == null) return 0;
                                String ign = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign");

                                java.util.List<StatsClient.PrefixSegment> segments =
                                        StatsClient.getCachedMurderPrefix(ign);

                                if (segments == null) {
                                    // Not cached yet - trigger a fetch
                                    client.player.sendMessage(
                                            Text.literal("§7[HyTrack] §eFetching murder prefix for §f" + ign + "§7..."), false);
                                    StatsClient.fetchAsync(ign, "murdermystery.prefix", "", HyTrackConfig.overlayApiMode);
                                    client.player.sendMessage(
                                            Text.literal("§7[HyTrack] §7Type §e/prefix " + ign + "§7 again in a moment to see the result."), false);
                                    return 0;
                                }

                                if (segments.isEmpty()) {
                                    client.player.sendMessage(
                                            Text.literal("§7[HyTrack] §e" + ign + "§7 has no murder mystery prefix cosmetics."), false);
                                    return 0;
                                }

                                // Build the prefix string with & codes, convert & -> §
                                StringBuilder sb = new StringBuilder();
                                for (StatsClient.PrefixSegment seg : segments) {
                                    String code = hexToColorCode(seg.colorHex());
                                    sb.append('&').append(code);
                                    if (seg.underline()) sb.append('&').append('n');
                                    sb.append(seg.text());
                                }
                                String prefixStr = sb.toString().replace('&', '\u00A7');

                                client.player.sendMessage(
                                        Text.literal("§7[HyTrack] Murder prefix for §f" + ign + "§7: §r" + prefixStr), false);
                return 0;
                            })
                    ));
        });
    }

    /** Map a hex color (#RRGGBB) to the nearest Minecraft & color code. */
    private static String hexToColorCode(String hex) {
        if (hex == null) return "f";
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() < 6) return "f";
        hex = hex.toLowerCase();
        switch (hex) {
            case "000000": return "0";
            case "0000aa": return "1";
            case "00aa00": return "2";
            case "00aaaa": return "3";
            case "aa0000": return "4";
            case "aa00aa": return "5";
            case "ffaa00": return "6";
            case "aaaaaa": return "7";
            case "555555": return "8";
            case "5555ff": return "9";
            case "55ff55": return "a";
            case "55ffff": return "b";
            case "ff5555": return "c";
            case "ff55ff": return "d";
            case "ffff55": return "e";
            case "ffffff": return "f";
        }
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        String bestCode = "f";
        int bestDist = Integer.MAX_VALUE;
        int[][] table = {
                {0, 0, 0, 0},
                {0, 0, 170, 1},
                {0, 170, 0, 2},
                {0, 170, 170, 3},
                {170, 0, 0, 4},
                {170, 0, 170, 5},
                {255, 170, 0, 6},
                {170, 170, 170, 7},
                {85, 85, 85, 8},
                {85, 85, 255, 9},
                {85, 255, 85, 10},
                {85, 255, 255, 11},
                {255, 85, 85, 12},
                {255, 85, 255, 13},
                {255, 255, 85, 14},
                {255, 255, 255, 15}
        };
        for (int[] row : table) {
            int dr = row[0] - r;
            int dg = row[1] - g;
            int db = row[2] - b;
            int dist = dr * dr + dg * dg + db * db;
            if (dist < bestDist) {
                bestDist = dist;
                int code = row[3];
                bestCode = code > 9 ? String.valueOf((char) ('a' + (code - 10))) : String.valueOf((char) ('0' + code));
            }
        }
        return bestCode;
    }
}
