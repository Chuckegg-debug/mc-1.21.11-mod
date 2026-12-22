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
    public static int powerupCount = 0;
    public static String detectedMap = "";
    public static String currentGame = "";
    public static String currentMap = "";
    public static String currentMode = "";
    public static String currentServer = "";
    public static boolean isLobby = false;
    public static boolean modApiAvailable = false;
    public static boolean modApiInParty = false;
    public static int modApiPartySize = 1;
    public static java.util.UUID modApiPartyLeader = null;
    public static String modApiPlayerRank = "";
    public static String modApiPlayerPrefix = "";
    public static long modApiLastPingMs = -1;
    private static boolean forceUpdate = false;
    public static int lobbyPlayerCount = -1;
    public static int lobbyMaxPlayers = -1;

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
            currentGame = "Minecraft";
            String screenName = getScreenName(client);
            DiscordRPC.updatePresence("Playing Minecraft 1.21", screenName, "hypixel_logo", "Hypixel", "Minecraft", 1, 6);
            return;
        }

        String server = "Hypixel";
        try {
            if (client.getCurrentServerEntry() != null) {
                server = client.getCurrentServerEntry().address;
            }
        } catch (Exception ignored) {}
        // Direct server-address detection: connecting to bedwarspractice.club
        if (server.contains("bedwarspractice")) {
            currentGame = "Bedwars Practice";
            currentMode = "";
            currentMap = "";
            isLobby = false;
            forceUpdate = true;
        }

        String game = currentGame.isEmpty() ? extractGame(client) : currentGame;
        String map = currentMap;
        if (map.isEmpty()) map = extractMap(client);
        if (map.equals("Unknown") && !detectedMap.isEmpty()) map = detectedMap;
        if (game.isEmpty()) game = "Minecraft";

        float health = player.getHealth();

        ItemStack held = player.getMainHandStack();
        String heldName = held.isEmpty() ? "None" : held.getName().getString();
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

        String heldStr;
        if (heldCount <= 1) {
            heldStr = "Held Item: " + heldName;
        } else {
            heldStr = "Held Item: " + heldName + " (" + heldCount + "x)";
        }
        // name (Line 1) = game, details (Line 2) = stats + held item, state (Line 3) = Solo/Party + party field
        String name = game;
        // Temporarily drop health from details if held item name is too long to fit on one line
        String detailsPrefix = gameStat + " - ";
        String detailsWithHealth = detailsPrefix + heldStr;
        String details = detailsWithHealth;
        if (details.length() > 110) {
            // Health line too long combined with powerup/timer text; drop health, keep just held item
            details = heldStr;
            if (details.length() > 110) {
                // Even held item alone is too long; truncate it
                details = details.substring(0, 107) + "...";
            }
        }
        String state;
        int partyCur;
        int partyMax;
        if (modApiAvailable && modApiInParty) {
            partyCur = Math.max(1, modApiPartySize);
            partyMax = Math.max(partyCur, partyCur);
            state = "Party";
        } else {
            partyCur = solo ? 1 : Math.max(1, partySize);
            if (partyCur <= 0) partyCur = 1;
            partyMax = Math.max(6, partyCur);
            if (solo) {
                state = "Solo";
                if (lobbyPlayerCount >= 0 && lobbyMaxPlayers > 0) {
                    partyCur = Math.max(1, lobbyPlayerCount);
                    partyMax = Math.max(lobbyMaxPlayers, partyCur);
                }
            } else {
                state = "Party";
            }
        }
        DebugLog.log("discord_rpc", "tick game=" + game + " map=" + map + " gameStat=" + gameStat);
        DiscordRPC.updatePresence(details, state, "hypixel_logo", "Hypixel", name, partyCur, partyMax);
    }

    private static String getScreenName(MinecraftClient client) {
        var screen = client.currentScreen;
        if (screen == null) return "In Game";
        String simple = screen.getClass().getSimpleName();
        // Lunar intermediary names (class_xxx) + Lunar obfuscated Main Menu (ORHI...)
        if (simple.equals("class_500")) return "Multiplayer";
        if (simple.equals("class_526")) return "Singleplayer";
        if (simple.equals("class_412")) return "Connecting";
        if (simple.equals("class_419")) return "Disconnected";
        if (simple.equals("class_429")) return "Options";
        if (simple.equals("class_440")) return "Skin Customization";
        if (simple.equals("class_6777")) return "Online Settings";
        if (simple.equals("class_443")) return "Music and Sound";
        if (simple.equals("class_458")) return "Controls";
        if (simple.equals("class_4288")) return "Mouse Settings";
        if (simple.equals("class_6599")) return "Keybinds";
        if (simple.equals("class_404")) return "Chat Settings";
        if (simple.equals("class_5375")) return "Resource Packs";
        if (simple.equals("class_4189")) return "Accessibility";
        if (simple.equals("class_7944")) return "Telemetry Data";
        if (simple.equals("class_8219")) return "Credits";
        if (simple.equals("class_445")) return "Credits Screen";
        if (simple.equals("class_407")) return "Open Link";
        if (simple.startsWith("ORHI")) return "Main Menu";
        // Yarn names (vanilla Fabric)
        if (simple.equals("TitleScreen")) return "Main Menu";
        if (simple.equals("SelectWorldScreen") || simple.equals("CreateWorldScreen")) return "Singleplayer";
        if (simple.equals("MultiplayerScreen")) return "Multiplayer";
        if (simple.equals("OptionsScreen")) return "Options";
        if (simple.equals("VideoSettingsScreen")) return "Video Settings";
        if (simple.equals("ControlsOptionsScreen")) return "Controls";
        if (simple.equals("ChatSettingsScreen")) return "Chat Settings";
        if (simple.equals("GameMenuScreen")) return "Pause Menu";
        if (simple.equals("DisconnectedScreen")) return "Disconnected";
        if (simple.equals("ProgressWorldScreen") || simple.equals("CreatingWorldScreen")) return "Creating World";
        if (simple.equals("ConnectingScreen")) return "Connecting";
        if (simple.equals("JoinWorldScreen")) return "Joining World";
        // Title-based fallback for screens not matched by class name (intermediary/obfuscated mappings, e.g. Lunar Client)
        try {
            String title = screen.getTitle().getString();
            String tl = title.toLowerCase();
            if (tl.contains("connecting")) return "Connecting";
            if (tl.equals("minecraft") || tl.contains("main menu")) return "Main Menu";
        } catch (Exception ignored) {}
        // In the main menu (no player/world), any screen not matched above is the Main Menu
        // rather than leaking an obfuscated class name like "class_412" or "OHCOHHHHOIHICC".
        if (client.player == null && client.world == null) {
            return "Main Menu";
        }
        // Generic fallback: strip "Screen" suffix
        if (simple.endsWith("Screen")) return simple.substring(0, simple.length() - 6);
        return simple;
    }

    private static String extractGame(MinecraftClient client) {
        try {
            Scoreboard sb = client.world.getScoreboard();
            if (sb != null) {
                ScoreboardObjective obj = sb.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
                if (obj != null) {
                    // Scoreboard entry scan: Hypixel Bedwars Practice shows "bedwarspractice.club" on the scoreboard
                    try {
                        var scores = sb.getScoreboardEntries(obj);
                        for (var score : scores) {
                            net.minecraft.scoreboard.Team team = sb.getScoreHolderTeam(score.owner());
                            String name = net.minecraft.scoreboard.Team.decorateName(team, score.name()).getString().replaceAll("(?i)\\\\u00A7.", "").trim();
                            String owner = score.owner() != null ? score.owner().toString() : "";
                            String nl = name.toLowerCase();
                            String ol = owner.toLowerCase();
                            if (nl.contains("bedwarspractice.club") || nl.contains("bedwars practice")
                                    || ol.contains("bedwarspractice.club") || ol.contains("bedwars practice")) {
                                return "Bedwars Practice";
                            }
                        }
                    } catch (Exception ignored) {}
                    String title = obj.getDisplayName().getString().replaceAll("(?i)\\u00A7.", "");
                    if (title.length() > 0) {
                        String tl = title.toLowerCase();
                        if (tl.contains("bedwarspractice")) {
                            return "Bedwars Practice";
                        }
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
                    DebugLog.log("discord_rpc", "role scoreboard title: " + obj.getDisplayName().getString());
                    for (var score : scores) {
                        net.minecraft.scoreboard.Team team = sb.getScoreHolderTeam(score.owner());
                        String name = net.minecraft.scoreboard.Team.decorateName(team, score.name()).getString().replaceAll("(?i)\\\\u00A7.", "").trim();
                        DebugLog.log("discord_rpc", "role line: " + name);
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
                    DebugLog.log("discord_rpc", "role team: " + teamName + " prefix=" + prefix + " suffix=" + suffix);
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
            forceUpdate = true;
            return;
        }
        // Lobby player count: "<player> has joined (x/y)"
        java.util.regex.Matcher joinM = java.util.regex.Pattern.compile("has joined \\((\\d+)/(\\d+)\\)").matcher(message);
        if (joinM.find()) {
            try {
                lobbyPlayerCount = Integer.parseInt(joinM.group(1));
                lobbyMaxPlayers = Integer.parseInt(joinM.group(2));
                forceUpdate = true;
            } catch (Exception ignored) {}
            // Don't return - allow other checks, but this is the signal for solo lobby counts
        }
        // Powerup collect tracking (system chat containing "Collect Power-Up")
        if (message.contains("Collect Power-Up")) {
            powerupCount++;
            DebugLog.log("discord_rpc", "powerup collected, total=" + powerupCount);
            forceUpdate = true;
            return;
        }
        // locraw JSON detection (also handles limbo with only server field)
        if (message.contains("\"gametype\"") || message.contains("\"server\"")) {
            try {
                com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(message).getAsJsonObject();
                currentServer = json.has("server") ? json.get("server").getAsString() : (json.has("server_name") ? json.get("server_name").getAsString() : currentServer);
                String gt = json.has("gametype") ? json.get("gametype").getAsString() : "";
                currentMode = json.has("mode") ? json.get("mode").getAsString() : currentMode;
                currentMap = json.has("map") ? json.get("map").getAsString() : currentMap;
                isLobby = json.has("lobbyname");
                if (isLobby) {
                    currentMode = "";
                }
                if (currentServer.equalsIgnoreCase("limbo")) {
                    currentGame = "Limbo";
                    currentMode = "";
                    currentMap = "";
                    isLobby = false;
                } else if (currentServer.contains("bwp") || currentServer.contains("bedwarspractice")) {
                    currentGame = "Bedwars Practice";
                    currentMode = "";
                    currentMap = "";
                    isLobby = false;
                } else if (gt.equals("WOOL_GAMES")) {
                    if (currentMode.equals("wool_wars_two_four")) currentGame = "Wool Wars";
                    else if (currentMode.equals("sheep_wars_two_six")) currentGame = "Sheep Wars";
                    else if (currentMode.equals("capture_the_wool_two_twenty")) currentGame = "Capture the Wool";
                    else currentGame = "Wool Games";
                } else if (gt.equals("MURDER_MYSTERY")) {
                    if (currentMode.equals("MURDER_CLASSIC")) currentGame = "MM Classic";
                    else if (currentMode.equals("MURDER_DOUBLE_UP")) currentGame = "MM Double Up";
                    else if (currentMode.equals("MURDER_INFECTION")) currentGame = "MM Infection";
                    else if (currentMode.equals("MURDER_ASSASSINS")) currentGame = "MM Assassins";
                    else currentGame = "Murder Mystery";
                } else if (gt.equals("ARCADE")) {
                    if (currentMode.equals("DISASTERS")) currentGame = "Disasters";
                    else if (currentMode.equals("PARTY")) currentGame = "Party Games";
                    else if (currentMode.equals("DEFENDER")) currentGame = "Creeper Defense";
                    else if (currentMode.equals("ONEINTHEQUIVER")) currentGame = "Bounty Hunters";
                    else if (currentMode.equals("SOCCER")) currentGame = "Football";
                    else if (currentMode.equals("ENDER")) currentGame = "Ender Spleef";
                    else if (currentMode.equals("STARWARS")) currentGame = "Galaxy Wars";
                    else if (currentMode.equals("DRAGONWARS2")) currentGame = "Dragon Wars";
                    else if (currentMode.equals("DAYONE")) currentGame = "Blocking Dead";
                    else if (currentMode.equals("GRINCH_SIMULATOR_V2")) currentGame = "Grinch Simulator";
                    else if (currentMode.equals("DRAW_THEIR_THING")) currentGame = "Pixel Painters";
                    else if (currentMode.equals("THROW_OUT")) currentGame = "Throw Out";
                    else if (currentMode.equals("DROPPER")) currentGame = "Dropper";
                    else if (currentMode.equals("ZOMBIES_DEAD_END")) currentGame = "Zombies Dead End";
                    else if (currentMode.equals("ZOMBIES_BAD_BLOOD")) currentGame = "Zombies Bad Blood";
                    else if (currentMode.equals("ZOMBIES_ALIEN_ARCADIUM")) currentGame = "Zombies AA";
                    else if (currentMode.equals("ZOMBIES_PRISON")) currentGame = "Zombies Prison";
                    else if (currentMode.equals("PIXEL_PARTY")) currentGame = "Pixel Party";
                    else if (currentMode.equals("FARM_HUNT")) currentGame = "Farm Hunt";
                    else if (currentMode.equals("HIDE_AND_SEEK_PROP_HUNT")) currentGame = "Prop Hunt";
                    else if (currentMode.equals("HIDE_AND_SEEK_PARTY_POOPER")) currentGame = "Party Pooper";
                    else if (currentMode.equals("HOLE_IN_THE_WALL")) currentGame = "Hole in the Wall";
                    else if (currentMode.equals("SIMON_SAYS")) currentGame = "Hypixel Says";
                    else if (currentMode.equals("MINI_WALLS")) currentGame = "Mini Walls";
                    else currentGame = "Arcade";
                } else if (gt.equals("QUAKECRAFT")) {
                    if (currentMode.equals("teams")) currentGame = "Quake Teams";
                    else if (currentMode.equals("solo")) currentGame = "Quake Solo";
                } else if (!gt.isEmpty()) {
                    // Capitalize first letter of each word, lowercase the rest
                    StringBuilder sb = new StringBuilder();
                    for (String part : gt.split("_")) {
                        if (part.isEmpty()) continue;
                        if (sb.length() > 0) sb.append(" ");
                        sb.append(part.substring(0, 1).toUpperCase());
                        if (part.length() > 1) {
                            sb.append(part.substring(1).toLowerCase());
                        }
                    }
                    currentGame = sb.toString();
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

    public static void handleLocationPacket(
            net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket packet
    ) {
        if (packet == null) {
            return;
        }
        if (HyTrackConfig.debugLogging) {
            DebugLog.log(
                    "modapi_location",
                    "server=" + packet.getServerName()
                            + " type=" + packet.getServerType()
                            + " mode=" + packet.getMode()
                            + " map=" + packet.getMap()
                            + " lobby=" + packet.getLobbyName()
            );
        }
        try {
            String server = packet.getServerName();
            if (server == null || server.isBlank()) {
                server = currentServer;
            }
            String gt = packet.getServerType()
                    .map(t -> t.getName())
                    .orElse("");
            if (gt == null || gt.isBlank()) {
                gt = packet.getServerType()
                        .map(t -> t.name())
                        .orElse("");
            }
            String mode = packet.getMode().orElse(currentMode);
            String map = packet.getMap().orElse(currentMap);
            boolean lobby = packet.getLobbyName().isPresent();

            currentServer = server;
            currentMode = mode;
            currentMap = map;
            isLobby = lobby;
            if (isLobby) {
                currentMode = "";
            }

            if (currentServer.equalsIgnoreCase("limbo")) {
                currentGame = "Limbo";
                currentMode = "";
                currentMap = "";
                isLobby = false;
            } else if (currentServer.contains("bwp") || currentServer.contains("bedwarspractice")) {
                currentGame = "Bedwars Practice";
                currentMode = "";
                currentMap = "";
                isLobby = false;
            } else if (gt.equals("WOOL_GAMES")) {
                if (currentMode.equals("wool_wars_two_four")) currentGame = "Wool Wars";
                else if (currentMode.equals("sheep_wars_two_six")) currentGame = "Sheep Wars";
                else if (currentMode.equals("capture_the_wool_two_twenty")) currentGame = "Capture the Wool";
                else currentGame = "Wool Games";
            } else if (gt.equals("MURDER_MYSTERY")) {
                if (currentMode.equals("MURDER_CLASSIC")) currentGame = "MM Classic";
                else if (currentMode.equals("MURDER_DOUBLE_UP")) currentGame = "MM Double Up";
                else if (currentMode.equals("MURDER_INFECTION")) currentGame = "MM Infection";
                else if (currentMode.equals("MURDER_ASSASSINS")) currentGame = "MM Assassins";
                else currentGame = "Murder Mystery";
            } else if (gt.equals("ARCADE")) {
                if (currentMode.equals("DISASTERS")) currentGame = "Disasters";
                else if (currentMode.equals("PARTY")) currentGame = "Party Games";
                else if (currentMode.equals("DEFENDER")) currentGame = "Creeper Defense";
                else if (currentMode.equals("ONEINTHEQUIVER")) currentGame = "Bounty Hunters";
                else if (currentMode.equals("SOCCER")) currentGame = "Football";
                else if (currentMode.equals("ENDER")) currentGame = "Ender Spleef";
                else if (currentMode.equals("STARWARS")) currentGame = "Galaxy Wars";
                else if (currentMode.equals("DRAGONWARS2")) currentGame = "Dragon Wars";
                else if (currentMode.equals("DAYONE")) currentGame = "Blocking Dead";
                else if (currentMode.equals("GRINCH_SIMULATOR_V2")) currentGame = "Grinch Simulator";
                else if (currentMode.equals("DRAW_THEIR_THING")) currentGame = "Pixel Painters";
                else if (currentMode.equals("THROW_OUT")) currentGame = "Throw Out";
                else if (currentMode.equals("DROPPER")) currentGame = "Dropper";
                else if (currentMode.equals("ZOMBIES_DEAD_END")) currentGame = "Zombies Dead End";
                else if (currentMode.equals("ZOMBIES_BAD_BLOOD")) currentGame = "Zombies Bad Blood";
                else if (currentMode.equals("ZOMBIES_ALIEN_ARCADIUM")) currentGame = "Zombies AA";
                else if (currentMode.equals("ZOMBIES_PRISON")) currentGame = "Zombies Prison";
                else if (currentMode.equals("PIXEL_PARTY")) currentGame = "Pixel Party";
                else if (currentMode.equals("FARM_HUNT")) currentGame = "Farm Hunt";
                else if (currentMode.equals("HIDE_AND_SEEK_PROP_HUNT")) currentGame = "Prop Hunt";
                else if (currentMode.equals("HIDE_AND_SEEK_PARTY_POOPER")) currentGame = "Party Pooper";
                else if (currentMode.equals("HOLE_IN_THE_WALL")) currentGame = "Hole in the Wall";
                else if (currentMode.equals("SIMON_SAYS")) currentGame = "Hypixel Says";
                else if (currentMode.equals("MINI_WALLS")) currentGame = "Mini Walls";
                else currentGame = "Arcade";
            } else if (gt.equals("QUAKECRAFT")) {
                if (currentMode.equals("teams")) currentGame = "Quake Teams";
                else if (currentMode.equals("solo")) currentGame = "Quake Solo";
            } else if (!gt.isEmpty()) {
                StringBuilder sb2 = new StringBuilder();
                for (String part : gt.split("_")) {
                    if (part.isEmpty()) continue;
                    if (sb2.length() > 0) sb2.append(" ");
                    sb2.append(part.substring(0, 1).toUpperCase());
                    if (part.length() > 1) {
                        sb2.append(part.substring(1).toLowerCase());
                    }
                }
                currentGame = sb2.toString();
            }
            if (isLobby) {
                currentGame = currentGame + " Lobby";
                currentMap = "";
            }
            forceUpdate = true;
        } catch (Exception ignored) {
        }
    }

    public static void handlePartyInfoPacket(
            net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket packet
    ) {
        if (packet == null) return;
        try {
            modApiInParty = packet.isInParty();
            modApiPartySize = packet.isInParty() ? Math.max(1, packet.getMembers().size()) : 1;
            modApiPartyLeader = packet.getLeader().orElse(null);
            // Reset legacy partySize when party disbands so stale chat-based count doesn't persist
            if (!modApiInParty) {
                partySize = 0;
                solo = true;
            }
        } catch (Exception ignored) {
        }
        forceUpdate = true;
    }

    public static void handlePlayerInfoPacket(
            net.hypixel.modapi.packet.impl.clientbound.ClientboundPlayerInfoPacket packet
    ) {
        if (packet == null) return;
        try {
            modApiPlayerRank = String.valueOf(packet.getPlayerRank());
            modApiPlayerPrefix = packet.getPrefix().orElse("");
        } catch (Exception ignored) {
        }
    }

    public static void handlePingPacket(
            net.hypixel.modapi.packet.impl.clientbound.ClientboundPingPacket packet
    ) {
        if (packet == null) return;
        modApiLastPingMs = System.currentTimeMillis();
    }

    public static void onWorldChange() {
        powerupCount = 0;
        lobbyPlayerCount = -1;
        lobbyMaxPlayers = -1;
        // Reset party state on world change so stale party info doesn't persist
        modApiInParty = false;
        modApiPartySize = 1;
        modApiPartyLeader = null;
        partySize = 0;
        solo = true;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!modApiAvailable && client.player != null && client.player.networkHandler != null) {
            try {
                client.player.networkHandler.sendChatMessage("/ ");
            } catch (Exception ignored) {
            }
            try {
                client.player.networkHandler.sendChatMessage("/pl");
            } catch (Exception ignored) {
            }
        }

        // Request mod API packets so we can observe responses (debug)
        // Only send on Hypixel servers — singleplayer/vanilla servers can't decode them
        if (modApiAvailable && client.player != null && client.player.networkHandler != null) {
            try {
                var serverEntry = client.getCurrentServerEntry();
                if (serverEntry != null
                        && serverEntry.address != null
                        && serverEntry.address.toLowerCase().contains("hypixel")) {
                    net.hypixel.modapi.HypixelModAPI api =
                            net.hypixel.modapi.HypixelModAPI.getInstance();
                    if (api != null) {
                        api.sendPacket(new net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket());
                        api.sendPacket(new net.hypixel.modapi.packet.impl.serverbound.ServerboundPlayerInfoPacket());
                        api.sendPacket(new net.hypixel.modapi.packet.impl.serverbound.ServerboundPingPacket());
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
