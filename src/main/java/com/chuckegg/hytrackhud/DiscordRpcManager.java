package com.chuckegg.hytrackhud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DiscordRpcManager {

    private static boolean initialized = false;
    private static int partySize = -1;
    private static boolean solo = true;
    private static long lastUpdate = 0;
    public static String detectedMap = "";
    public static String currentGame = "";
    public static String currentMap = "";
    public static String currentMode = "";
    public static String currentServer = "";
    public static boolean isLobby = false;
    private static boolean forceUpdate = false;

    private static final Pattern PARTY_MEMBERS = Pattern.compile("Party Members \\((\\d+)\\)");

    public static void init() {
        if (HyTrackConfig.discordRpcEnabled) {
            DiscordRPC.connect();
        }
        initialized = true;
    }

    public static void tick(MinecraftClient client) {
        if (!HyTrackConfig.discordRpcEnabled) {
            if (DiscordRPC.isConnected()) DiscordRPC.disconnect();
            return;
        }
        if (!DiscordRPC.isConnected()) {
            DiscordRPC.connect();
        }
        if (!DiscordRPC.isConnected()) return;

        long now = System.currentTimeMillis();
        if (!forceUpdate && now - lastUpdate < 2000) return;
        forceUpdate = false;
        lastUpdate = now;

        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            DiscordRPC.updatePresence("Playing Minecraft 1.21", "hi stalkers why we looking here", "hypixel_logo", "Hypixel");
            return;
        }

        String server = "Hypixel";
        try {
            if (client.getCurrentServerEntry() != null) {
                server = client.getCurrentServerEntry().address;
            }
        } catch (Exception ignored) {}

        String game = currentGame.isEmpty() ? extractGame(client) : currentGame;
        String map = currentMap;
        if (map.isEmpty()) map = extractMap(client);
        if (map.equals("Unknown") && !detectedMap.isEmpty()) map = detectedMap;
        if (game.isEmpty()) game = "Hypixel";

        float health = player.getHealth();

        ItemStack held = player.getMainHandStack();
        String heldName = held.isEmpty() ? "None" : held.getItem().getName().getString();
        int heldCount = held.isEmpty() ? 0 : held.getCount();

        String partyStr = solo ? "Solo" : (partySize + " Party");

        String gameStat;
        if (game.toLowerCase().contains("sheep")) {
            gameStat = "Health: " + (int) health;
        } else if (game.toLowerCase().contains("murder")) {
            String role = extractRole(client);
            gameStat = "Role: " + role;
        } else if (game.toLowerCase().contains("disaster")) {
            gameStat = "Health: " + (int) health;
        } else {
            gameStat = "Health: " + (int) health;
        }

        String details;
        if (isLobby || map.isEmpty() || map.equals("Unknown")) {
            details = "Playing " + game + " - " + partyStr;
        } else {
            details = "Playing " + game + " on " + map + " - " + partyStr;
        }
        String heldStr;
        if (heldCount <= 1) {
            heldStr = "Held Item: " + heldName;
        } else {
            heldStr = "Held Item: " + heldName + " (" + heldCount + "x)";
        }
        System.out.println("[DiscordRPC] tick game=" + game + " map=" + map + " gameStat=" + gameStat);
        String state = gameStat + " - " + heldStr;
        DiscordRPC.updatePresence(details, state, "hypixel_logo", "Hypixel");
    }

    private static String extractGame(MinecraftClient client) {
        try {
            Scoreboard sb = client.world.getScoreboard();
            if (sb != null) {
                ScoreboardObjective obj = sb.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
                if (obj != null) {
                    String title = obj.getDisplayName().getString().replaceAll("(?i)\\u00A7.", "");
                    if (title.length() > 0) {
                        return title.substring(0, 1).toUpperCase() + title.substring(1).toLowerCase();
                    }
                    return "Limbo";
                }
            }
        } catch (Exception e) {
        }
        return "Unknown";
    }

    private static String extractMap(MinecraftClient client) {
        String foundMap = "Unknown";
        try {
            Scoreboard sb = client.world.getScoreboard();
            if (sb != null) {
                ScoreboardObjective obj = sb.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
                if (obj != null) {
                    var scores = sb.getScoreboardEntries(obj);
                    System.out.println("[DiscordRPC] role scoreboard title: " + obj.getDisplayName().getString());
                    for (var score : scores) {
                        net.minecraft.scoreboard.Team team = sb.getScoreHolderTeam(score.owner());
                        String name = net.minecraft.scoreboard.Team.decorateName(team, score.name()).getString().replaceAll("(?i)\\\\u00A7.", "").trim();
                        System.out.println("[DiscordRPC] role line: " + name);
                        if (name.startsWith("Map: ")) {
                            foundMap = name.substring(5).trim();
                        } else if (name.contains(" \u23E3 ")) {
                            foundMap = name.replace(" \u23E3 ", "").trim();
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
        if (foundMap.equals("Your Island")) foundMap = "Private Island";
        return foundMap;
    }

    private static String extractRole(MinecraftClient client) {
        // Check player team name first (Hypixel uses teams for roles)
        try {
            if (client.player != null) {
                net.minecraft.scoreboard.Team team = client.world.getScoreboard().getScoreHolderTeam(client.player.getName().getString());
                if (team != null) {
                    String teamName = team.getName().toLowerCase();
                    String prefix = team.getPrefix().getString().toLowerCase();
                    String suffix = team.getSuffix().getString().toLowerCase();
                    String combined = teamName + " " + prefix + " " + suffix;
                    System.out.println("[DiscordRPC] role team: " + teamName + " prefix=" + prefix + " suffix=" + suffix);
                    if (combined.contains("murderer")) return "Murderer";
                    if (combined.contains("detective")) return "Detective";
                    if (combined.contains("innocent")) return "Innocent";
                    if (combined.contains("survivor")) return "Survivor";
                    if (combined.contains("infected")) return "Infected";
                    if (combined.contains("alpha")) return "Alpha";
                }
            }
        } catch (Exception e) {
        }
        // Fallback: search scoreboard lines
        try {
            Scoreboard sb = client.world.getScoreboard();
            if (sb != null) {
                ScoreboardObjective obj = sb.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
                if (obj != null) {
                    var scores = sb.getScoreboardEntries(obj);
                    for (var score : scores) {
                        String name = net.minecraft.scoreboard.Team.decorateName(sb.getScoreHolderTeam(score.owner()), score.name()).getString().replaceAll("(?i)\\\\u00A7.", "").trim();
                        if (name.toLowerCase().contains("role")) {
                            if (name.toLowerCase().contains("murderer")) return "Murderer";
                            if (name.toLowerCase().contains("detective")) return "Detective";
                            if (name.toLowerCase().contains("innocent")) return "Innocent";
                            if (name.toLowerCase().contains("survivor")) return "Survivor";
                            if (name.toLowerCase().contains("infected")) return "Infected";
                            if (name.toLowerCase().contains("alpha")) return "Alpha";
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
        return "Unknown";
    }

    public static void onChatMessage(String message) {
        Matcher m = PARTY_MEMBERS.matcher(message);
        if (m.find()) {
            partySize = Integer.parseInt(m.group(1));
            solo = false;
            return;
        }
        if (message.contains("You are not currently in a party.")) {
            solo = true;
            partySize = 0;
            return;
        }
        if (message.contains("You have joined") && message.contains("party!")) {
            solo = false;
            partySize = 2;
            return;
        }
        if (message.contains("You left the party.")) {
            solo = true;
            partySize = 1;
            return;
        }
        if (message.endsWith("joined the party.")) {
            if (!solo) {
                partySize = Math.max(2, partySize + 1);
            }
            return;
        }
        if (message.endsWith("has left the party.")) {
            if (!solo) {
                partySize = Math.max(1, partySize - 1);
                if (partySize <= 1) {
                    solo = true;
                    partySize = 0;
                }
            }
            return;
        }
        if (message.contains("You'll be partying with:")) {
            int commas = 0;
            for (int i = 0; i < message.length(); i++) {
                if (message.charAt(i) == ',') commas++;
            }
            partySize = commas + 3;
            solo = false;
            return;
        }
        // locraw JSON detection
        if (message.contains("\"gametype\"")) {
            try {
                com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(message).getAsJsonObject();
                currentServer = json.has("server") ? json.get("server").getAsString() : currentServer;
                String gt = json.has("gametype") ? json.get("gametype").getAsString() : "";
                currentMode = json.has("mode") ? json.get("mode").getAsString() : currentMode;
                currentMap = json.has("map") ? json.get("map").getAsString() : currentMap;
                isLobby = json.has("lobbyname");
                if (gt.equals("WOOL_GAMES")) {
                    if (currentMode.startsWith("wool_wars")) currentGame = "Wool Wars";
                    else if (currentMode.startsWith("sheep_wars")) currentGame = "Sheep Wars";
                    else currentGame = "Wool Games";
                } else if (gt.equals("MURDER_MYSTERY")) {
                    currentGame = "Murder Mystery";
                } else if (gt.equals("ARCADE")) {
                    if (currentMode.equals("DISASTERS")) currentGame = "Disasters";
                    else currentGame = "Arcade";
                } else if (!gt.isEmpty()) {
                    currentGame = gt.replace("_", " ");
                }
                if (isLobby) {
                    currentGame = currentGame + " Lobby";
                    currentMap = "";
                }
                forceUpdate = true;
            } catch (Exception ignored) {
            }
            return;
        }
        if (message.contains("You are currently playing on ")) {
            int idx = message.indexOf("You are currently playing on ") + "You are currently playing on ".length();
            String mapName = message.substring(idx).trim();
            if (mapName.endsWith(".")) mapName = mapName.substring(0, mapName.length() - 1);
            if (!mapName.isEmpty()) {
                detectedMap = mapName;
            }
        }
    }

    public static void onWorldChange() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.networkHandler != null) {
            try {
                client.player.networkHandler.sendChatMessage("/locraw");
            } catch (Exception ignored) {
            }
            try {
                client.player.networkHandler.sendChatMessage("/pl");
            } catch (Exception ignored) {
            }
        }
    }
}
