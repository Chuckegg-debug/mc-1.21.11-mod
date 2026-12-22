package com.chuckegg.hytrackhud;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class StatsCommands {
    private StatsCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("general")
                    .executes(ctx -> { run(ctx.getSource().getClient() == null ? MinecraftClient.getInstance() : ctx.getSource().getClient(), null, List.of("GENERAL")); return 0; })
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> { run(MinecraftClient.getInstance(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign"), List.of("GENERAL")); return 0; })));
            dispatcher.register(ClientCommandManager.literal("ww")
                    .executes(ctx -> { run(MinecraftClient.getInstance(), null, List.of("WW")); return 0; })
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> { run(MinecraftClient.getInstance(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign"), List.of("WW")); return 0; })));
            dispatcher.register(ClientCommandManager.literal("sheepwars")
                    .executes(ctx -> { run(MinecraftClient.getInstance(), null, List.of("SHEEPWARS")); return 0; })
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> { run(MinecraftClient.getInstance(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign"), List.of("SHEEPWARS")); return 0; })));
            dispatcher.register(ClientCommandManager.literal("ctw")
                    .executes(ctx -> { run(MinecraftClient.getInstance(), null, List.of("CTW")); return 0; })
                    .then(ClientCommandManager.argument("ign", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .executes(ctx -> { run(MinecraftClient.getInstance(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "ign"), List.of("CTW")); return 0; })));
        });
    }

    private static void run(MinecraftClient client, String argIgn, List<String> mode) {
        String ign = argIgn != null ? argIgn : (client.getSession() != null ? client.getSession().getUsername() : null);
        if (ign == null || ign.isBlank()) {
            client.execute(() -> client.player.sendMessage(Text.literal("[Stats] Could not resolve username"), false));
            return;
        }
        String finalIgn = ign;
        String kind = mode.get(0);
        Thread.ofVirtual().start(() -> {
            Map<String, Double> stats = fetchStats(finalIgn, kind);
            List<Text> lines = formatLines(finalIgn, kind, stats);
            client.execute(() -> {
                if (client.player != null) {
                    for (Text line : lines) {
                        client.player.sendMessage(line, false);
                    }
                }
            });
        });
    }

    static Map<String, Double> fetchStats(String ign, String kind) {
        List<String> needed = neededStats(kind);
        String joined = String.join(",", needed);
        Map<String, Double> out = new LinkedHashMap<>();
        try {
            HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(StatsClient.BASE_URL))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .header("X-Player-Ign", ign)
                    .header("X-Api-Mode", HyTrackConfig.overlayApiMode)
                    .header("X-Stat", joined)
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                DebugLog.log("player_count", "stats cmd " + ign + " " + kind + " code=" + res.statusCode());
                return out;
            }
            var json = JsonParser.parseString(res.body()).getAsJsonObject();
            var statsObj = json.getAsJsonObject("stats");
            if (statsObj == null) return out;
            for (String need : needed) {
                var val = statsObj.get(need);
                if (val == null) {
                    for (var e : statsObj.entrySet()) {
                        if (StatsClient.normalizeStat(e.getKey()).equals(StatsClient.normalizeStat(need))) { val = e.getValue(); break; }
                    }
                }
                if (val != null && !val.isJsonNull()) out.put(need, val.getAsDouble());
                else out.put(need, 0.0);
            }
        } catch (Exception e) {
            DebugLog.log("player_count", "stats cmd fetch failed " + ign + ": " + e.getMessage());
        }
        return out;
    }

    static List<String> neededStats(String kind) {
        return switch (kind) {
            case "GENERAL" -> List.of("general.level","general.playtime","general.total_wins","general.total_losses","general.total_wlr","general.total_games_played","general.total_kills","general.total_deaths","general.total_kdr","general.coins","general.ww_wins","sheepwars.wins","general.ctw_experienced_wins");
            case "WW" -> List.of("general.level","general.playtime","wool_wars.ww_wins","wool_wars.ww_losses","wool_wars.ww_wl_ratio","wool_wars.ww_games_played","wool_wars.ww_kills","wool_wars.ww_deaths","wool_wars.ww_kd_ratio","wool_wars.ww_assists","wool_wars.ww_wool_placed","wool_wars.ww_blocks_broken","wool_wars.ww_kills_per_game","general.coins");
            case "SHEEPWARS" -> List.of("general.level","general.playtime","sheepwars.wins","sheepwars.losses","sheepwars.wlr","sheepwars.games_played","sheepwars.kills","sheepwars.deaths","sheepwars.kdr","sheepwars.damage_dealt","sheepwars.sheep_thrown","sheepwars.magic_wool_hit","sheepwars.kills_void","sheepwars.deaths_void","sheepwars.kills_explosive","sheepwars.deaths_explosive","sheepwars.kills_bow","sheepwars.deaths_bow","sheepwars.kills_melee","sheepwars.deaths_melee");
            case "CTW" -> List.of("general.level","general.playtime","ctw.ctw_experienced_wins","ctw.ctw_experienced_losses","ctw.ctw_wl_ratio","ctw.ctw_experienced_draws","ctw.ctw_kills","ctw.ctw_deaths","ctw.ctw_kd_ratio","ctw.ctw_assists","ctw.ctw_wools_stolen","ctw.ctw_wools_captured","ctw.ctw_kills_on_woolholder","ctw.ctw_deaths_to_woolholder","ctw.ctw_kills_with_wool","ctw.ctw_deaths_with_wool","ctw.ctw_gold_earned","ctw.ctw_gold_spent");
            default -> List.of("general.level","general.playtime");
        };
    }

    static String fmtInt(double v) { return String.format(Locale.US, "%,d", (long) Math.floor(v)); }
    static String fmt2(double v) { return String.format(Locale.US, "%.2f", v); }
    static double abs(double v) { return Math.abs(v); }
    static String fmtPlaytime(double secs) {
        long s = (long) secs;
        long d = s / 86400, h = (s % 86400) / 3600, m = (s % 3600) / 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append("d");
        if (h > 0 || d > 0) sb.append(h).append("h");
        sb.append(m).append("m");
        if (sb.length() == 0) sb.append("0m");
        return sb.toString();
    }

    static String row(String[] labels, String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < labels.length; i++) {
            if (i > 0) sb.append(" | ");
            sb.append(labels[i]).append(" ").append(values[i]);
        }
        return sb.toString();
    }

    static List<Text> formatLines(String ign, String kind, Map<String, Double> s) {
        java.util.List<Text> lines = new java.util.ArrayList<>();
        double level = s.getOrDefault("general.level", 0.0);
        double playtime = s.getOrDefault("general.playtime", 0.0);
        // header with prestige colors preserved (MutableText from Prestige)
        Text header = Prestige.prefixText((int) Math.floor(level))
                .append(Text.literal(" " + ign + " | " + fmtPlaytime(playtime) + " Playtime"));
        lines.add(header);
        String body = formatBody(kind, s);
        for (String line : body.split("\n")) {
            if (!line.isEmpty()) lines.add(Text.literal(line));
        }
        return lines;
    }

    static String formatBody(String kind, Map<String, Double> s) {
        StringBuilder out = new StringBuilder();
        switch (kind) {
            case "GENERAL" -> {
                out.append(row(new String[]{"Wins","Losses","W/L","Games"}, new String[]{fmtInt(get(s,"general.total_wins")), fmtInt(get(s,"general.total_losses")), fmt2(get(s,"general.total_wlr")), fmtInt(get(s,"general.total_games_played"))})).append("\n");
                out.append(row(new String[]{"Kills","Deaths","K/D","Coins"}, new String[]{fmtInt(get(s,"general.total_kills")), fmtInt(get(s,"general.total_deaths")), fmt2(get(s,"general.total_kdr")), fmtInt(get(s,"general.coins"))})).append("\n");
                out.append(row(new String[]{"WW Wins","Sheep Wins","CTW Wins"}, new String[]{fmtInt(get(s,"general.ww_wins")), fmtInt(get(s,"sheepwars.wins")), fmtInt(get(s,"general.ctw_experienced_wins"))}));
            }
            case "WW" -> {
                double wwWins = get(s,"wool_wars.ww_wins"), wwLosses = get(s,"wool_wars.ww_losses"), wwGames = get(s,"wool_wars.ww_games_played"), wwWlr = get(s,"wool_wars.ww_wl_ratio");
                double wwKills = get(s,"wool_wars.ww_kills"), wwDeaths = get(s,"wool_wars.ww_deaths"), wwKdr = get(s,"wool_wars.ww_kd_ratio"), wwKpg = get(s,"wool_wars.ww_kills_per_game");
                if (wwLosses == 0 && wwGames > wwWins) wwLosses = wwGames - wwWins;
                if (wwWlr == 0 && wwLosses > 0) wwWlr = wwWins / wwLosses;
                else if (wwWlr == 0 && wwLosses == 0 && wwWins > 0) wwWlr = wwWins;
                if (wwKdr == 0 && wwDeaths > 0) wwKdr = wwKills / wwDeaths;
                if (wwKpg == 0 && wwGames > 0) wwKpg = wwKills / wwGames;
                out.append(row(new String[]{"Wins","Losses","W/L","Games"}, new String[]{fmtInt(wwWins), fmtInt(wwLosses), fmt2(wwWlr), fmtInt(wwGames)})).append("\n");
                out.append(row(new String[]{"Kills","Deaths","K/D","Assists"}, new String[]{fmtInt(wwKills), fmtInt(wwDeaths), fmt2(wwKdr), fmtInt(get(s,"wool_wars.ww_assists"))})).append("\n");
                out.append(row(new String[]{"Wool Placed","Blocks Broken","Kills/Game","Coins"}, new String[]{fmtInt(get(s,"wool_wars.ww_wool_placed")), fmtInt(get(s,"wool_wars.ww_blocks_broken")), fmt2(wwKpg), fmtInt(get(s,"general.coins"))}));
            }
            case "SHEEPWARS" -> {
                out.append(row(new String[]{"Wins","Losses","W/L","Games"}, new String[]{fmtInt(get(s,"sheepwars.wins")), fmtInt(get(s,"sheepwars.losses")), fmt2(get(s,"sheepwars.wlr")), fmtInt(get(s,"sheepwars.games_played"))})).append("\n");
                out.append(row(new String[]{"Kills","Deaths","K/D","Damage"}, new String[]{fmtInt(get(s,"sheepwars.kills")), fmtInt(get(s,"sheepwars.deaths")), fmt2(get(s,"sheepwars.kdr")), fmtInt(get(s,"sheepwars.damage_dealt"))})).append("\n");
                out.append(row(new String[]{"Sheep Thrown","Magic Wools"}, new String[]{fmtInt(get(s,"sheepwars.sheep_thrown")), fmtInt(get(s,"sheepwars.magic_wool_hit"))})).append("\n");
                out.append(row(new String[]{"Void Kills","Void Deaths","Explosive Kills","Explosive Deaths"}, new String[]{fmtInt(get(s,"sheepwars.kills_void")), fmtInt(get(s,"sheepwars.deaths_void")), fmtInt(get(s,"sheepwars.kills_explosive")), fmtInt(get(s,"sheepwars.deaths_explosive"))})).append("\n");
                out.append(row(new String[]{"Bow Kills","Bow Deaths","Melee Kills","Melee Deaths"}, new String[]{fmtInt(get(s,"sheepwars.kills_bow")), fmtInt(get(s,"sheepwars.deaths_bow")), fmtInt(get(s,"sheepwars.kills_melee")), fmtInt(get(s,"sheepwars.deaths_melee"))}));
            }
            case "CTW" -> {
                out.append(row(new String[]{"Wins","Losses","W/L","Draws"}, new String[]{fmtInt(get(s,"ctw.ctw_experienced_wins")), fmtInt(get(s,"ctw.ctw_experienced_losses")), fmt2(get(s,"ctw.ctw_wl_ratio")), fmtInt(get(s,"ctw.ctw_experienced_draws"))})).append("\n");
                out.append(row(new String[]{"Kills","Deaths","K/D","Assists"}, new String[]{fmtInt(get(s,"ctw.ctw_kills")), fmtInt(get(s,"ctw.ctw_deaths")), fmt2(get(s,"ctw.ctw_kd_ratio")), fmtInt(get(s,"ctw.ctw_assists"))})).append("\n");
                out.append(row(new String[]{"Wools Picked Up","Wools Captured"}, new String[]{fmtInt(get(s,"ctw.ctw_wools_stolen")), fmtInt(get(s,"ctw.ctw_wools_captured"))})).append("\n");
                out.append(row(new String[]{"Kills on WH","Deaths on WH","Kills as WH","Deaths as WH"}, new String[]{fmtInt(get(s,"ctw.ctw_kills_on_woolholder")), fmtInt(get(s,"ctw.ctw_deaths_to_woolholder")), fmtInt(get(s,"ctw.ctw_kills_with_wool")), fmtInt(get(s,"ctw.ctw_deaths_with_wool"))})).append("\n");
                out.append(row(new String[]{"Gold Earned","Gold Spent"}, new String[]{fmtInt(abs(get(s,"ctw.ctw_gold_earned"))), fmtInt(abs(get(s,"ctw.ctw_gold_spent")))}));
            }
        }
        return out.toString();
    }

    private static double get(Map<String, Double> m, String k) { return m.getOrDefault(k, 0.0); }
}
