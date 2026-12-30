package com.chuckegg.hytrackhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HyTrackConfig {

private static final Gson GSON =
        new GsonBuilder()
                .setPrettyPrinting()
                .create();

public static final String DEFAULT_FORMAT =
        "Players: {count} ({delta})";

public static final String DEFAULT_BACKGROUND_COLOR =
        "#000000";

public static String textFormat =
        DEFAULT_FORMAT;

public static String backgroundColor =
        DEFAULT_BACKGROUND_COLOR;

public static double x = 1.0;
public static double y = 1.0;
public static double scale = 1.0;

public static String playerCountUrl = "";

public static String overlayStatName = "general.level";
public static String overlayApiMode = "partial-player";
public static String overlaySuffixFormat = "";

public static final Map<String, String> overlayPerGamePrefix = new LinkedHashMap<>();
public static final Map<String, String> overlayPerGameSuffix = new LinkedHashMap<>();

public static final String[] PER_GAME_MODES = {
        "disasters", "arcade_lobby", "wool_games_lobby", "sheep_wars",
        "wool_wars", "capture_the_wool", "murder_mystery_lobby",
        "murder_mystery_classic", "murder_mystery_double_up",
        "murder_mystery_assassins", "murder_mystery_infection"
};

public static final String[] PER_GAME_LABELS = {
        "Disasters", "Arcade Lobby", "Wool Games Lobby", "Sheep Wars",
        "Wool Wars", "Capture the Wool", "Murder Mystery Lobby",
        "Murder Mystery Classic", "Murder Mystery Double Up",
        "Murder Mystery Assassins", "Murder Mystery Infection"
};
public static boolean overlayEnabled = true;
public static String currentGamemode = null;

public static double backgroundOpacity =
        0.25;

public static boolean renderEnabled =
        true;

public static boolean murdererFinderEnabled =
        true;

public static boolean itemEspEnabled =
        true;

public static boolean chatAlertsEnabled =
        true;

public static boolean murdererTracerEnabled =
        true;

public static boolean bowTracerEnabled =
        false;

public static boolean murdererCalloutTitle =
        false;

public static boolean bowCalloutTitle =
        false;

public static boolean infectionMode =
        false;

public static boolean alphaTracerEnabled =
        true;

public static boolean infectedTracerEnabled =
        true;

public static boolean alphaCalloutTitle =
        true;

public static boolean includeMobsEnabled =
        true;

public static boolean droppedBowBoxEnabled =
        true;

public static boolean disastersPowerupBoxEnabled =
        true;

public static boolean disastersDigSiteEnabled =
        true;

public static boolean disastersPowerupTimerEnabled =
        true;

public static boolean disastersPowerupTracerEnabled =
        false;

public static boolean disastersGateEnabled =
        true;

public static boolean staticFovEnabled =
        false;

public static int snapSecondKeyCode = -1;
public static int snapThirdKeyCode = -1;

public static boolean chamsEnabled =
        true;

public static boolean roleDetectionEnabled =
        true;

public static boolean nametagEnabled =
        true;

public static boolean useWorldSpaceRendering =
        false;

public static boolean nametagShadow =
        true;

public static boolean roleSpecificTracers =
        false;

public static boolean passiveMobEspEnabled =
        true;

public static boolean antiBlindEnabled =
        true;

public static boolean clutchAssistEnabled =
        false;

public static float clutchAssistSpeed =
        0.15f;

public static double clutchAssistMinFall =
        2.0;

public static double clutchAssistMaxReach =
        6.0;

public static double clutchAssistPlaceReach =
        3.0;

public static int clutchAssistScanDepth =
        5;

public static int clutchAssistPredictionTicks =
        4;

public static boolean clutchAssistTrackTarget =
        true;

public static boolean knifeTrackEnabled =
        true;

public static boolean knifeAlertEnabled =
        true;

public static boolean magicWoolTracer =
        true;

public static boolean magicWoolTimer =
        true;

public static boolean bowEnchantDetector =
        true;

public static boolean onboardTimer =
        true;

public static boolean onboardTracer =
        false;

public static boolean teamPowerups =
        true;

public static boolean currentTeamHud =
        true;

public static boolean oppositeTeamHud =
        true;

public static boolean onboardFlagger =
        true;

public static boolean prioritizeBlackHoles =
        false;

public static boolean noJumpDelay =
        false;

public static boolean blinkEnabled =
        false;

public static boolean blinkFlush =
        false;

public static int blinkKeybind =
        0;

public static int blinkMode =
        0;

public static boolean blinkHudEnabled =
        true;

public static int blinkToggleMode =
        0;

public static int timerKeybind =
        0;

public static float timerSpeedSetting =
        1.0f;

public static int timerToggleMode =
        0;

public static boolean fastPlaceEnabled =
        false;

public static int fastPlaceMinDelay =
        1;

public static int fastPlaceMaxDelay =
        4;

public static boolean fastPlaceBlocks =
        false;

public static boolean fastPlaceItems =
        false;

public static boolean discordRpcEnabled =
        true;
public static String lobbyCommand =
        "/l";

public static boolean autoLobbyMurdererSpawn =
        false;

public static double autoLobbyMurdererSpawnDist =
        2.0;

public static boolean autoLobbyMurdererClose =
        false;

public static double autoLobbyMurdererCloseDist =
        1.0;

public static boolean autoLobbyKnife =
        false;

public static double autoLobbyKnifeDist =
        1.0;

public static boolean autoLobbyFall =
        false;

public static double autoLobbyFallDist =
        10.0;

public static boolean autoLobbyArrow =
        false;

public static double autoLobbyArrowDist =
        1.0;

public static boolean titleBiggerExplosions =
        true;

public static boolean titlePunchBows =
        true;

public static boolean titleExplosiveArrows =
        false;

public static boolean sheepWarsEnabled =
        true;

public static double sheepHudX =
        1;

public static double sheepHudY =
        10;

public static double sheepHudScale =
        1.0;

public static double currentHudX =
        1;

public static double currentHudY =
        30;

public static double currentHudScale =
        1.0;

public static double oppositeHudX =
        70;

public static double oppositeHudY =
        30;

public static double oppositeHudScale =
        1.0;

public static boolean debugLogging =
        false;

public static final Map<String, Boolean> debugKeyToggles =
        new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > 100;
            }
        };

public static int espThickness =
        2;

public static final String DEFAULT_PLAYER_OUTLINE =
        "#37FF00";

public static final String DEFAULT_MURDERER_OUTLINE =
        "#FF1919";

public static final String DEFAULT_BOW_OUTLINE =
        "#1919FF";

public static final String DEFAULT_BOTH_OUTLINE =
        "#FFAA00";

public static final String DEFAULT_ITEM_FILL =
        "#F3FF197F";

public static final String DEFAULT_ITEM_OUTLINE =
        "#FF19FFFF";

public static final String DEFAULT_PASSIVE_MOB_OUTLINE =
        "#FFFFFF";

public static final String DEFAULT_BOW_BOX_OUTLINE =
        "#00FFFF";

public static final String DEFAULT_POWERUP_BOX_OUTLINE =
        "#FFA500";

public static String playerOutlineColor =
        DEFAULT_PLAYER_OUTLINE;

public static String murdererOutlineColor =
        DEFAULT_MURDERER_OUTLINE;

public static String bowOutlineColor =
        DEFAULT_BOW_OUTLINE;

public static String bothOutlineColor =
        DEFAULT_BOTH_OUTLINE;

public static String itemFillColor =
        DEFAULT_ITEM_FILL;

public static String itemOutlineColor =
        DEFAULT_ITEM_OUTLINE;

public static String passiveMobOutlineColor =
        DEFAULT_PASSIVE_MOB_OUTLINE;

public static String bowBoxOutlineColor =
        DEFAULT_BOW_BOX_OUTLINE;

public static String powerupBoxOutlineColor =
        DEFAULT_POWERUP_BOX_OUTLINE;

public static final String DEFAULT_POWERUP_TRACER_COLOR =
        "#FFA500";

public static String powerupTracerColor =
        DEFAULT_POWERUP_TRACER_COLOR;

public static double mfX = 1.0;
public static double mfY = 10.0;
public static double mfScale = 1.0;

public static double nametagScale = 1.0;

public static double disastersTimerScale = 1.0;

public static double mfOpacity =
        0.25;

private HyTrackConfig() {
}

private static Path getConfigPath() {

    MinecraftClient client =
            MinecraftClient.getInstance();

    return client.runDirectory
            .toPath()
            .resolve("config")
            .resolve("hytrack_player_count.json");
}

public static void load() {

    Path path = getConfigPath();

    if (!Files.exists(path)) {
        save();
        return;
    }

    try {

        String contents =
                Files.readString(
                        path,
                        StandardCharsets.UTF_8
                );

        JsonObject json =
                JsonParser.parseString(contents)
                        .getAsJsonObject();

        if (json.has("textFormat")) {
            textFormat =
                    json.get("textFormat")
                            .getAsString();
        }

        if (json.has("backgroundColor")) {
            backgroundColor =
                    json.get("backgroundColor")
                            .getAsString();
        }

        if (json.has("x")) {
            x =
                    json.get("x")
                            .getAsDouble();
        }

        if (json.has("y")) {
            y =
                    json.get("y")
                            .getAsDouble();
        }

        if (json.has("scale")) {
            scale =
                    json.get("scale")
                            .getAsDouble();
        }

        if (json.has("backgroundOpacity")) {
            backgroundOpacity =
                    json.get("backgroundOpacity")
                            .getAsDouble();
        }

        if (json.has("playerCountUrl")) {
            playerCountUrl =
                    json.get("playerCountUrl")
                            .getAsString();
        }

        if (json.has("overlayStatName")) {
            overlayStatName =
                    json.get("overlayStatName")
                            .getAsString();
        }

        if (json.has("overlayApiMode")) {
            overlayApiMode =
                    json.get("overlayApiMode")
                            .getAsString();
        }

        if (json.has("overlaySuffixFormat")) {
            overlaySuffixFormat =
                    json.get("overlaySuffixFormat")
                            .getAsString();
        }

        if (json.has("overlayPerGamePrefix")) {
            JsonObject obj = json.getAsJsonObject("overlayPerGamePrefix");
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                overlayPerGamePrefix.put(entry.getKey(), entry.getValue().getAsString());
            }
        }

        if (json.has("overlayPerGameSuffix")) {
            JsonObject obj = json.getAsJsonObject("overlayPerGameSuffix");
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                overlayPerGameSuffix.put(entry.getKey(), entry.getValue().getAsString());
            }
        }

        if (json.has("overlayEnabled")) {
            overlayEnabled =
                    json.get("overlayEnabled")
                            .getAsBoolean();
        }

        if (json.has("renderEnabled")) {
            renderEnabled =
                    json.get("renderEnabled")
                            .getAsBoolean();
        }

        if (json.has("murdererFinderEnabled")) {
            murdererFinderEnabled =
                    json.get("murdererFinderEnabled")
                            .getAsBoolean();
        }

        if (json.has("itemEspEnabled")) {
            itemEspEnabled =
                    json.get("itemEspEnabled")
                            .getAsBoolean();
        }

        if (json.has("chatAlertsEnabled")) {
            chatAlertsEnabled =
                    json.get("chatAlertsEnabled")
                            .getAsBoolean();
        }

        if (json.has("murdererTracerEnabled")) {
            murdererTracerEnabled =
                    json.get("murdererTracerEnabled")
                            .getAsBoolean();
        }

        if (json.has("bowTracerEnabled")) {
            bowTracerEnabled =
                    json.get("bowTracerEnabled")
                            .getAsBoolean();
        }

        if (json.has("murdererCalloutTitle")) {
            murdererCalloutTitle =
                    json.get("murdererCalloutTitle")
                            .getAsBoolean();
        }

        if (json.has("bowCalloutTitle")) {
            bowCalloutTitle =
                    json.get("bowCalloutTitle")
                            .getAsBoolean();
        }

        if (json.has("infectionMode")) {
            infectionMode =
                    json.get("infectionMode")
                            .getAsBoolean();
        }

        if (json.has("alphaTracerEnabled")) {
            alphaTracerEnabled =
                    json.get("alphaTracerEnabled")
                            .getAsBoolean();
        }

        if (json.has("infectedTracerEnabled")) {
            infectedTracerEnabled =
                    json.get("infectedTracerEnabled")
                            .getAsBoolean();
        }

        if (json.has("alphaCalloutTitle")) {
            alphaCalloutTitle =
                    json.get("alphaCalloutTitle")
                            .getAsBoolean();
        }

        if (json.has("includeMobsEnabled")) {
            includeMobsEnabled =
                    json.get("includeMobsEnabled")
                            .getAsBoolean();
        } else if (json.has("boxEspEnabled")) {
            includeMobsEnabled =
                    json.get("boxEspEnabled")
                            .getAsBoolean();
        }

        if (json.has("droppedBowBoxEnabled")) {
            droppedBowBoxEnabled =
                    json.get("droppedBowBoxEnabled")
                            .getAsBoolean();
        }

        if (json.has("disastersPowerupBoxEnabled")) {
            disastersPowerupBoxEnabled =
                    json.get("disastersPowerupBoxEnabled")
                            .getAsBoolean();
        }

        if (json.has("disastersDigSiteEnabled")) {
            disastersDigSiteEnabled =
                    json.get("disastersDigSiteEnabled")
                            .getAsBoolean();
        }

        if (json.has("disastersPowerupTimerEnabled")) {
            disastersPowerupTimerEnabled =
                    json.get("disastersPowerupTimerEnabled")
                            .getAsBoolean();
        }

        if (json.has("disastersPowerupTracerEnabled")) {
            disastersPowerupTracerEnabled =
                    json.get("disastersPowerupTracerEnabled")
                            .getAsBoolean();
        }

        if (json.has("disastersGateEnabled")) {
            disastersGateEnabled =
                    json.get("disastersGateEnabled")
                            .getAsBoolean();
        }

        if (json.has("staticFovEnabled")) {
            staticFovEnabled =
                    json.get("staticFovEnabled")
                            .getAsBoolean();
        }

        if (json.has("snapSecondKeyCode")) snapSecondKeyCode = json.get("snapSecondKeyCode").getAsInt();
        if (json.has("snapThirdKeyCode")) snapThirdKeyCode = json.get("snapThirdKeyCode").getAsInt();

        if (json.has("chamsEnabled")) {
            chamsEnabled =
                    json.get("chamsEnabled")
                            .getAsBoolean();
        }

        if (json.has("roleDetectionEnabled")) {
            roleDetectionEnabled =
                    json.get("roleDetectionEnabled")
                            .getAsBoolean();
        }

        if (json.has("nametagEnabled")) {
            nametagEnabled =
                    json.get("nametagEnabled")
                            .getAsBoolean();
        }

        if (json.has("useWorldSpaceRendering")) {
            useWorldSpaceRendering =
                    json.get("useWorldSpaceRendering")
                            .getAsBoolean();
        }

        if (json.has("nametagShadow")) {
            nametagShadow =
                    json.get("nametagShadow")
                            .getAsBoolean();
        }

        if (json.has("roleSpecificTracers")) {
            roleSpecificTracers =
                    json.get("roleSpecificTracers")
                            .getAsBoolean();
        }

        if (json.has("passiveMobEspEnabled")) {
            passiveMobEspEnabled =
                    json.get("passiveMobEspEnabled")
                            .getAsBoolean();
        }

        if (json.has("antiBlindEnabled")) {
            antiBlindEnabled =
                    json.get("antiBlindEnabled")
                            .getAsBoolean();
        }

        if (json.has("clutchAssistEnabled")) {
            clutchAssistEnabled =
                    json.get("clutchAssistEnabled")
                            .getAsBoolean();
        }

        if (json.has("clutchAssistSpeed")) {
            clutchAssistSpeed =
                    json.get("clutchAssistSpeed")
                            .getAsFloat();
        }

        if (json.has("clutchAssistMinFall")) {
            clutchAssistMinFall =
                    json.get("clutchAssistMinFall")
                            .getAsDouble();
        }

        if (json.has("clutchAssistMaxReach")) {
            clutchAssistMaxReach =
                    json.get("clutchAssistMaxReach")
                            .getAsDouble();
        }

        if (json.has("clutchAssistPlaceReach")) {
            clutchAssistPlaceReach =
                    json.get("clutchAssistPlaceReach")
                            .getAsDouble();
        }

        if (json.has("clutchAssistScanDepth")) {
            clutchAssistScanDepth =
                    json.get("clutchAssistScanDepth")
                            .getAsInt();
        }

        if (json.has("clutchAssistPredictionTicks")) {
            clutchAssistPredictionTicks =
                    json.get("clutchAssistPredictionTicks")
                            .getAsInt();
        }

        if (json.has("clutchAssistTrackTarget")) {
            clutchAssistTrackTarget =
                    json.get("clutchAssistTrackTarget")
                            .getAsBoolean();
        }

        if (json.has("knifeTrackEnabled")) {
            knifeTrackEnabled =
                    json.get("knifeTrackEnabled")
                            .getAsBoolean();
        }

        if (json.has("knifeAlertEnabled")) {
            knifeAlertEnabled =
                    json.get("knifeAlertEnabled")
                            .getAsBoolean();
        }

        if (json.has("magicWoolTracer")) {
            magicWoolTracer =
                    json.get("magicWoolTracer")
                            .getAsBoolean();
        }

        if (json.has("magicWoolTimer")) {
            magicWoolTimer =
                    json.get("magicWoolTimer")
                            .getAsBoolean();
        }

        if (json.has("bowEnchantDetector")) {
            bowEnchantDetector =
                    json.get("bowEnchantDetector")
                            .getAsBoolean();
        }

        if (json.has("onboardTimer")) {
            onboardTimer =
                    json.get("onboardTimer")
                            .getAsBoolean();
        }

        if (json.has("onboardTracer")) {
            onboardTracer =
                    json.get("onboardTracer")
                            .getAsBoolean();
        }

        if (json.has("teamPowerups")) {
            teamPowerups =
                    json.get("teamPowerups")
                            .getAsBoolean();
        }

        if (json.has("debugLogging")) {
            debugLogging =
                    json.get("debugLogging")
                            .getAsBoolean();
        }

        if (json.has("currentTeamHud")) {
            currentTeamHud =
                    json.get("currentTeamHud")
                            .getAsBoolean();
        }

        if (json.has("oppositeTeamHud")) {
            oppositeTeamHud =
                    json.get("oppositeTeamHud")
                            .getAsBoolean();
        }

        if (json.has("onboardFlagger")) {
            onboardFlagger =
                    json.get("onboardFlagger")
                            .getAsBoolean();
        }

        if (json.has("prioritizeBlackHoles")) {
            prioritizeBlackHoles =
                    json.get("prioritizeBlackHoles")
                            .getAsBoolean();
        }

        if (json.has("noJumpDelay")) {
            noJumpDelay =
                    json.get("noJumpDelay")
                            .getAsBoolean();
        }

        if (json.has("blinkEnabled")) {
            blinkEnabled =
                    json.get("blinkEnabled")
                            .getAsBoolean();
        }

        if (json.has("blinkKeybind")) {
            blinkKeybind =
                    json.get("blinkKeybind")
                            .getAsInt();
        }

        if (json.has("blinkMode")) {
            blinkMode =
                    json.get("blinkMode")
                            .getAsInt();
        }

        if (json.has("blinkHudEnabled")) {
            blinkHudEnabled =
                    json.get("blinkHudEnabled")
                            .getAsBoolean();
        }

        if (json.has("blinkToggleMode")) {
            blinkToggleMode =
                    json.get("blinkToggleMode")
                            .getAsInt();
        }

        if (json.has("timerKeybind")) {
            timerKeybind =
                    json.get("timerKeybind")
                            .getAsInt();
        }

        if (json.has("timerSpeedSetting")) {
            timerSpeedSetting =
                    json.get("timerSpeedSetting")
                            .getAsFloat();
        }

        if (json.has("timerToggleMode")) {
            timerToggleMode =
                    json.get("timerToggleMode")
                            .getAsInt();
        }

        if (json.has("fastPlaceEnabled")) {
            fastPlaceEnabled =
                    json.get("fastPlaceEnabled")
                            .getAsBoolean();
        }

        if (json.has("fastPlaceMinDelay")) {
            fastPlaceMinDelay =
                    json.get("fastPlaceMinDelay")
                            .getAsInt();
        }

        if (json.has("fastPlaceMaxDelay")) {
            fastPlaceMaxDelay =
                    json.get("fastPlaceMaxDelay")
                            .getAsInt();
        }

        if (json.has("fastPlaceBlocks")) {
            fastPlaceBlocks =
                    json.get("fastPlaceBlocks")
                            .getAsBoolean();
        }

        if (json.has("fastPlaceItems")) {
            fastPlaceItems =
                    json.get("fastPlaceItems")
                            .getAsBoolean();
        }

        if (json.has("discordRpcEnabled")) {
            discordRpcEnabled =
                    json.get("discordRpcEnabled")
                            .getAsBoolean();
        }

        if (json.has("lobbyCommand")) {
            lobbyCommand =
                    json.get("lobbyCommand")
                            .getAsString();
        }

        if (json.has("autoLobbyMurdererSpawn")) {
            autoLobbyMurdererSpawn =
                    json.get("autoLobbyMurdererSpawn")
                            .getAsBoolean();
        }

        if (json.has("autoLobbyMurdererSpawnDist")) {
            autoLobbyMurdererSpawnDist =
                    json.get("autoLobbyMurdererSpawnDist")
                            .getAsDouble();
        }

        if (json.has("autoLobbyMurdererClose")) {
            autoLobbyMurdererClose =
                    json.get("autoLobbyMurdererClose")
                            .getAsBoolean();
        }

        if (json.has("autoLobbyMurdererCloseDist")) {
            autoLobbyMurdererCloseDist =
                    json.get("autoLobbyMurdererCloseDist")
                            .getAsDouble();
        }

        if (json.has("autoLobbyKnife")) {
            autoLobbyKnife =
                    json.get("autoLobbyKnife")
                            .getAsBoolean();
        }

        if (json.has("autoLobbyKnifeDist")) {
            autoLobbyKnifeDist =
                    json.get("autoLobbyKnifeDist")
                            .getAsDouble();
        }

        if (json.has("autoLobbyFall")) {
            autoLobbyFall =
                    json.get("autoLobbyFall")
                            .getAsBoolean();
        }

        if (json.has("autoLobbyFallDist")) {
            autoLobbyFallDist =
                    json.get("autoLobbyFallDist")
                            .getAsDouble();
        }

        if (json.has("autoLobbyArrow")) {
            autoLobbyArrow =
                    json.get("autoLobbyArrow")
                            .getAsBoolean();
        }

        if (json.has("autoLobbyArrowDist")) {
            autoLobbyArrowDist =
                    json.get("autoLobbyArrowDist")
                            .getAsDouble();
        }

        if (json.has("titleBiggerExplosions")) {
            titleBiggerExplosions =
                    json.get("titleBiggerExplosions")
                            .getAsBoolean();
        }

        if (json.has("titlePunchBows")) {
            titlePunchBows =
                    json.get("titlePunchBows")
                            .getAsBoolean();
        }

        if (json.has("titleExplosiveArrows")) {
            titleExplosiveArrows =
                    json.get("titleExplosiveArrows")
                            .getAsBoolean();
        }

        if (json.has("sheepWarsEnabled")) {
            sheepWarsEnabled =
                    json.get("sheepWarsEnabled")
                            .getAsBoolean();
        }

        if (json.has("sheepHudX")) {
            sheepHudX =
                    json.get("sheepHudX")
                            .getAsDouble();
        }

        if (json.has("sheepHudY")) {
            sheepHudY =
                    json.get("sheepHudY")
                            .getAsDouble();
        }

        if (json.has("sheepHudScale")) {
            sheepHudScale =
                    json.get("sheepHudScale")
                            .getAsDouble();
        }

        if (json.has("currentHudX")) {
            currentHudX =
                    json.get("currentHudX")
                            .getAsDouble();
        }

        if (json.has("currentHudY")) {
            currentHudY =
                    json.get("currentHudY")
                            .getAsDouble();
        }

        if (json.has("currentHudScale")) {
            currentHudScale =
                    json.get("currentHudScale")
                            .getAsDouble();
        }

        if (json.has("oppositeHudX")) {
            oppositeHudX =
                    json.get("oppositeHudX")
                            .getAsDouble();
        }

        if (json.has("oppositeHudY")) {
            oppositeHudY =
                    json.get("oppositeHudY")
                            .getAsDouble();
        }

        if (json.has("oppositeHudScale")) {
            oppositeHudScale =
                    json.get("oppositeHudScale")
                            .getAsDouble();
        }

        if (json.has("debugKeys")) {

            debugKeyToggles.clear();

            JsonObject keys =
                    json.getAsJsonObject("debugKeys");

            for (Map.Entry<String, JsonElement> entry :
                    keys.entrySet()) {

                debugKeyToggles.put(
                        entry.getKey(),
                        entry.getValue().getAsBoolean()
                );
            }
        }

        if (json.has("espThickness")) {
            espThickness =
                    json.get("espThickness")
                            .getAsInt();
        }

        if (json.has("playerOutlineColor")) {
            playerOutlineColor =
                    json.get("playerOutlineColor")
                            .getAsString();
        }

        if (json.has("murdererOutlineColor")) {
            murdererOutlineColor =
                    json.get("murdererOutlineColor")
                            .getAsString();
        }

        if (json.has("bowOutlineColor")) {
            bowOutlineColor =
                    json.get("bowOutlineColor")
                            .getAsString();
        }

        if (json.has("bothOutlineColor")) {
            bothOutlineColor =
                    json.get("bothOutlineColor")
                            .getAsString();
        }

        if (json.has("itemFillColor")) {
            itemFillColor =
                    json.get("itemFillColor")
                            .getAsString();
        }

        if (json.has("itemOutlineColor")) {
            itemOutlineColor =
                    json.get("itemOutlineColor")
                            .getAsString();
        }

        if (json.has("passiveMobOutlineColor")) {
            passiveMobOutlineColor =
                    json.get("passiveMobOutlineColor")
                            .getAsString();
        }

        if (json.has("bowBoxOutlineColor")) {
            bowBoxOutlineColor =
                    json.get("bowBoxOutlineColor")
                            .getAsString();
        }

        if (json.has("powerupBoxOutlineColor")) {
            powerupBoxOutlineColor =
                    json.get("powerupBoxOutlineColor")
                            .getAsString();
        }

        if (json.has("powerupTracerColor")) {
            powerupTracerColor =
                    json.get("powerupTracerColor")
                            .getAsString();
        }

        if (json.has("mfX")) {
            mfX =
                    json.get("mfX")
                            .getAsDouble();
        }

        if (json.has("mfY")) {
            mfY =
                    json.get("mfY")
                            .getAsDouble();
        }

        if (json.has("mfScale")) {
            mfScale =
                    json.get("mfScale")
                            .getAsDouble();
        }

        if (json.has("mfOpacity")) {
            mfOpacity =
                    json.get("mfOpacity")
                            .getAsDouble();
        }

        if (json.has("nametagScale")) {
            nametagScale =
                    json.get("nametagScale")
                            .getAsDouble();
        }

        if (json.has("disastersTimerScale")) {
            disastersTimerScale =
                    json.get("disastersTimerScale")
                            .getAsDouble();
        }

        clamp();

    } catch (Exception ignored) {

        reset();
    }
}

public static void save() {

    clamp();

    try {

        Path path =
                getConfigPath();

        Files.createDirectories(
                path.getParent()
        );

        JsonObject json =
                new JsonObject();

        json.addProperty(
                "textFormat",
                textFormat
        );

        json.addProperty(
                "backgroundColor",
                backgroundColor
        );

        json.addProperty(
                "x",
                x
        );

        json.addProperty(
                "y",
                y
        );

        json.addProperty(
                "scale",
                scale
        );

        json.addProperty(
                "backgroundOpacity",
                backgroundOpacity
        );

        json.addProperty(
                "playerCountUrl",
                playerCountUrl
        );

        json.addProperty(
                "overlayStatName",
                overlayStatName
        );

        json.addProperty(
                "overlayApiMode",
                overlayApiMode
        );

        json.addProperty(
                "overlaySuffixFormat",
                overlaySuffixFormat
        );

        JsonObject prefixObj = new JsonObject();
        for (Map.Entry<String, String> entry : overlayPerGamePrefix.entrySet()) {
            prefixObj.addProperty(entry.getKey(), entry.getValue());
        }
        json.add("overlayPerGamePrefix", prefixObj);

        JsonObject suffixObj = new JsonObject();
        for (Map.Entry<String, String> entry : overlayPerGameSuffix.entrySet()) {
            suffixObj.addProperty(entry.getKey(), entry.getValue());
        }
        json.add("overlayPerGameSuffix", suffixObj);

        json.addProperty(
                "overlayEnabled",
                overlayEnabled
        );

        json.addProperty(
                "renderEnabled",
                renderEnabled
        );

        json.addProperty(
                "murdererFinderEnabled",
                murdererFinderEnabled
        );

        json.addProperty(
                "itemEspEnabled",
                itemEspEnabled
        );

        json.addProperty(
                "chatAlertsEnabled",
                chatAlertsEnabled
        );

        json.addProperty(
                "murdererTracerEnabled",
                murdererTracerEnabled
        );

        json.addProperty(
                "bowTracerEnabled",
                bowTracerEnabled
        );

        json.addProperty(
                "murdererCalloutTitle",
                murdererCalloutTitle
        );

        json.addProperty(
                "bowCalloutTitle",
                bowCalloutTitle
        );

        json.addProperty(
                "infectionMode",
                infectionMode
        );

        json.addProperty(
                "alphaTracerEnabled",
                alphaTracerEnabled
        );

        json.addProperty(
                "infectedTracerEnabled",
                infectedTracerEnabled
        );

        json.addProperty(
                "alphaCalloutTitle",
                alphaCalloutTitle
        );

        json.addProperty(
                "includeMobsEnabled",
                includeMobsEnabled
        );

        json.addProperty(
                "droppedBowBoxEnabled",
                droppedBowBoxEnabled
        );

        json.addProperty(
                "disastersPowerupBoxEnabled",
                disastersPowerupBoxEnabled
        );

        json.addProperty(
                "disastersDigSiteEnabled",
                disastersDigSiteEnabled
        );

        json.addProperty(
                "disastersPowerupTimerEnabled",
                disastersPowerupTimerEnabled
        );

        json.addProperty(
                "disastersPowerupTracerEnabled",
                disastersPowerupTracerEnabled
        );

        json.addProperty(
                "disastersGateEnabled",
                disastersGateEnabled
        );

        json.addProperty(
                "staticFovEnabled",
                staticFovEnabled
        );

        json.addProperty("snapSecondKeyCode", snapSecondKeyCode);
        json.addProperty("snapThirdKeyCode", snapThirdKeyCode);

        json.addProperty(
                "chamsEnabled",
                chamsEnabled
        );

        json.addProperty(
                "roleDetectionEnabled",
                roleDetectionEnabled
        );

        json.addProperty(
                "nametagEnabled",
                nametagEnabled
        );

        json.addProperty(
                "useWorldSpaceRendering",
                useWorldSpaceRendering
        );

        json.addProperty(
                "nametagShadow",
                nametagShadow
        );

        json.addProperty(
                "roleSpecificTracers",
                roleSpecificTracers
        );

        json.addProperty(
                "passiveMobEspEnabled",
                passiveMobEspEnabled
        );

        json.addProperty(
                "antiBlindEnabled",
                antiBlindEnabled
        );

        json.addProperty(
                "clutchAssistEnabled",
                clutchAssistEnabled
        );

        json.addProperty(
                "clutchAssistSpeed",
                clutchAssistSpeed
        );

        json.addProperty(
                "clutchAssistMinFall",
                clutchAssistMinFall
        );

        json.addProperty(
                "clutchAssistMaxReach",
                clutchAssistMaxReach
        );

        json.addProperty(
                "clutchAssistPlaceReach",
                clutchAssistPlaceReach
        );

        json.addProperty(
                "clutchAssistScanDepth",
                clutchAssistScanDepth
        );

        json.addProperty(
                "clutchAssistPredictionTicks",
                clutchAssistPredictionTicks
        );

        json.addProperty(
                "clutchAssistTrackTarget",
                clutchAssistTrackTarget
        );

        json.addProperty(
                "knifeTrackEnabled",
                knifeTrackEnabled
        );

        json.addProperty(
                "knifeAlertEnabled",
                knifeAlertEnabled
        );

        json.addProperty(
                "magicWoolTracer",
                magicWoolTracer
        );

        json.addProperty(
                "magicWoolTimer",
                magicWoolTimer
        );

        json.addProperty(
                "bowEnchantDetector",
                bowEnchantDetector
        );

        json.addProperty(
                "onboardTimer",
                onboardTimer
        );

        json.addProperty(
                "onboardTracer",
                onboardTracer
        );

        json.addProperty(
                "teamPowerups",
                teamPowerups
        );

        json.addProperty(
                "debugLogging",
                debugLogging
        );

        json.addProperty(
                "currentTeamHud",
                currentTeamHud
        );

        json.addProperty(
                "oppositeTeamHud",
                oppositeTeamHud
        );

        json.addProperty(
                "onboardFlagger",
                onboardFlagger
        );

        json.addProperty(
                "prioritizeBlackHoles",
                prioritizeBlackHoles
        );

        json.addProperty(
                "noJumpDelay",
                noJumpDelay
        );

        json.addProperty(
                "blinkEnabled",
                blinkEnabled
        );

        json.addProperty(
                "blinkKeybind",
                blinkKeybind
        );

        json.addProperty(
                "blinkMode",
                blinkMode
        );

        json.addProperty(
                "blinkHudEnabled",
                blinkHudEnabled
        );

        json.addProperty(
                "blinkToggleMode",
                blinkToggleMode
        );

        json.addProperty(
                "timerKeybind",
                timerKeybind
        );

        json.addProperty(
                "timerSpeedSetting",
                timerSpeedSetting
        );

        json.addProperty(
                "timerToggleMode",
                timerToggleMode
        );

        json.addProperty(
                "fastPlaceEnabled",
                fastPlaceEnabled
        );

        json.addProperty(
                "fastPlaceMinDelay",
                fastPlaceMinDelay
        );

        json.addProperty(
                "fastPlaceMaxDelay",
                fastPlaceMaxDelay
        );

        json.addProperty(
                "fastPlaceBlocks",
                fastPlaceBlocks
        );

        json.addProperty(
                "fastPlaceItems",
                fastPlaceItems
        );

        json.addProperty(
                "discordRpcEnabled",
                discordRpcEnabled
        );

        json.addProperty(
                "lobbyCommand",
                lobbyCommand
        );

        json.addProperty(
                "autoLobbyMurdererSpawn",
                autoLobbyMurdererSpawn
        );

        json.addProperty(
                "autoLobbyMurdererSpawnDist",
                autoLobbyMurdererSpawnDist
        );

        json.addProperty(
                "autoLobbyMurdererClose",
                autoLobbyMurdererClose
        );

        json.addProperty(
                "autoLobbyMurdererCloseDist",
                autoLobbyMurdererCloseDist
        );

        json.addProperty(
                "autoLobbyKnife",
                autoLobbyKnife
        );

        json.addProperty(
                "autoLobbyKnifeDist",
                autoLobbyKnifeDist
        );

        json.addProperty(
                "autoLobbyFall",
                autoLobbyFall
        );

        json.addProperty(
                "autoLobbyFallDist",
                autoLobbyFallDist
        );

        json.addProperty(
                "autoLobbyArrow",
                autoLobbyArrow
        );

        json.addProperty(
                "autoLobbyArrowDist",
                autoLobbyArrowDist
        );

        json.addProperty(
                "titleBiggerExplosions",
                titleBiggerExplosions
        );

        json.addProperty(
                "titlePunchBows",
                titlePunchBows
        );

        json.addProperty(
                "titleExplosiveArrows",
                titleExplosiveArrows
        );

        json.addProperty(
                "sheepWarsEnabled",
                sheepWarsEnabled
        );


        json.addProperty(
                "sheepHudX",
                sheepHudX
        );

        json.addProperty(
                "sheepHudY",
                sheepHudY
        );

        json.addProperty(
                "sheepHudScale",
                sheepHudScale
        );

        json.addProperty(
                "currentHudX",
                currentHudX
        );

        json.addProperty(
                "currentHudY",
                currentHudY
        );

        json.addProperty(
                "currentHudScale",
                currentHudScale
        );

        json.addProperty(
                "oppositeHudX",
                oppositeHudX
        );

        json.addProperty(
                "oppositeHudY",
                oppositeHudY
        );

        json.addProperty(
                "oppositeHudScale",
                oppositeHudScale
        );

        JsonObject debugKeys = new JsonObject();

        for (Map.Entry<String, Boolean> entry :
                debugKeyToggles.entrySet()) {

            debugKeys.addProperty(
                    entry.getKey(),
                    entry.getValue()
            );
        }

        json.add("debugKeys", debugKeys);

        json.addProperty(
                "espThickness",
                espThickness
        );

        json.addProperty(
                "playerOutlineColor",
                playerOutlineColor
        );

        json.addProperty(
                "murdererOutlineColor",
                murdererOutlineColor
        );

        json.addProperty(
                "bowOutlineColor",
                bowOutlineColor
        );

        json.addProperty(
                "bothOutlineColor",
                bothOutlineColor
        );

        json.addProperty(
                "itemFillColor",
                itemFillColor
        );

        json.addProperty(
                "itemOutlineColor",
                itemOutlineColor
        );

        json.addProperty(
                "passiveMobOutlineColor",
                passiveMobOutlineColor
        );

        json.addProperty(
                "bowBoxOutlineColor",
                bowBoxOutlineColor
        );

        json.addProperty(
                "powerupBoxOutlineColor",
                powerupBoxOutlineColor
        );

        json.addProperty(
                "powerupTracerColor",
                powerupTracerColor
        );

        json.addProperty(
                "mfX",
                mfX
        );

        json.addProperty(
                "mfY",
                mfY
        );

        json.addProperty(
                "mfScale",
                mfScale
        );

        json.addProperty(
                "mfOpacity",
                mfOpacity
        );

        json.addProperty(
                "nametagScale",
                nametagScale
        );

        json.addProperty(
                "disastersTimerScale",
                disastersTimerScale
        );

        Files.writeString(
                path,
                GSON.toJson(json),
                StandardCharsets.UTF_8
        );

    } catch (IOException ignored) {
    }
}

public static void reset() {

    textFormat =
            DEFAULT_FORMAT;

    backgroundColor =
            DEFAULT_BACKGROUND_COLOR;

    x = 1.0;
    y = 1.0;
    scale = 1.0;
    playerCountUrl = "";
    overlayStatName = "general.level";
    overlayApiMode = "partial-player";
    overlaySuffixFormat = "";
    overlayEnabled = true;

    overlayPerGamePrefix.clear();
    overlayPerGameSuffix.clear();
    // Do NOT pre-populate all modes with empty strings. Only add entries when
    // the user explicitly configures a per-game value. If a mode is not in the
    // map, the global overlayStatName/overlaySuffixFormat is used instead.

    backgroundOpacity =
            0.25;

    renderEnabled = true;

    murdererFinderEnabled = true;

    itemEspEnabled = true;

    chatAlertsEnabled = true;

    murdererTracerEnabled = true;

    bowTracerEnabled = false;

    murdererCalloutTitle = false;

    bowCalloutTitle = false;

    infectionMode = false;

    alphaTracerEnabled = true;

    infectedTracerEnabled = true;

    alphaCalloutTitle = true;

    includeMobsEnabled = true;

    droppedBowBoxEnabled = true;

    disastersPowerupBoxEnabled = true;

    disastersDigSiteEnabled = true;

    disastersPowerupTimerEnabled = true;

    disastersPowerupTracerEnabled = false;

    disastersGateEnabled = true;

    staticFovEnabled = false;

    chamsEnabled = true;

    roleDetectionEnabled = true;

    nametagEnabled = true;

    useWorldSpaceRendering = false;

    nametagShadow = true;

    roleSpecificTracers = false;

    passiveMobEspEnabled = true;

    antiBlindEnabled = true;

    knifeTrackEnabled = true;

    knifeAlertEnabled = true;

    magicWoolTracer = true;

    magicWoolTimer = true;

    bowEnchantDetector = true;

    onboardTimer = true;

    onboardTracer = false;

    espThickness = 2;

    playerOutlineColor = DEFAULT_PLAYER_OUTLINE;
    murdererOutlineColor = DEFAULT_MURDERER_OUTLINE;
    bowOutlineColor = DEFAULT_BOW_OUTLINE;
    bothOutlineColor = DEFAULT_BOTH_OUTLINE;
    itemFillColor = DEFAULT_ITEM_FILL;
    itemOutlineColor = DEFAULT_ITEM_OUTLINE;
    passiveMobOutlineColor = DEFAULT_PASSIVE_MOB_OUTLINE;
    bowBoxOutlineColor = DEFAULT_BOW_BOX_OUTLINE;
    powerupBoxOutlineColor = DEFAULT_POWERUP_BOX_OUTLINE;

    mfX = 1.0;
    mfY = 10.0;
    mfScale = 1.0;
    mfOpacity = 0.25;

    nametagScale = 1.0;

    disastersTimerScale = 1.0;

    save();
}

public static void resetColors() {

    playerOutlineColor = DEFAULT_PLAYER_OUTLINE;
    murdererOutlineColor = DEFAULT_MURDERER_OUTLINE;
    bowOutlineColor = DEFAULT_BOW_OUTLINE;
    bothOutlineColor = DEFAULT_BOTH_OUTLINE;
    itemFillColor = DEFAULT_ITEM_FILL;
    itemOutlineColor = DEFAULT_ITEM_OUTLINE;
    passiveMobOutlineColor = DEFAULT_PASSIVE_MOB_OUTLINE;
    bowBoxOutlineColor = DEFAULT_BOW_BOX_OUTLINE;
    powerupBoxOutlineColor = DEFAULT_POWERUP_BOX_OUTLINE;

    save();
}

public static void resetMurdererFinder() {

    murdererFinderEnabled = true;

    chatAlertsEnabled = true;

    murdererTracerEnabled = true;

    bowTracerEnabled = false;

    murdererCalloutTitle = false;

    bowCalloutTitle = false;

    infectionMode = false;

    alphaTracerEnabled = true;

    infectedTracerEnabled = true;

    alphaCalloutTitle = true;

    roleDetectionEnabled = true;

    roleSpecificTracers = false;

    knifeTrackEnabled = true;

    knifeAlertEnabled = true;

    mfX = 1.0;
    mfY = 10.0;
    mfScale = 1.0;
    mfOpacity = 0.25;

    lobbyCommand = "/l";

    autoLobbyMurdererSpawn = false;
    autoLobbyMurdererSpawnDist = 2.0;

    autoLobbyMurdererClose = false;
    autoLobbyMurdererCloseDist = 1.0;

    autoLobbyKnife = false;
    autoLobbyKnifeDist = 1.0;

    autoLobbyFall = false;
    autoLobbyFallDist = 10.0;

    autoLobbyArrow = false;
    autoLobbyArrowDist = 1.0;

    save();
}

public static void resetSheepWars() {

    magicWoolTracer = true;

    magicWoolTimer = true;

    bowEnchantDetector = true;

    onboardTimer = true;

    onboardTracer = false;

    teamPowerups = true;

    currentTeamHud = true;

    oppositeTeamHud = true;

    onboardFlagger = true;

    prioritizeBlackHoles = false;

    noJumpDelay = false;

    blinkEnabled = false;

    blinkKeybind = 0;

    blinkMode = 0;

    blinkHudEnabled = true;

    blinkToggleMode = 0;

    timerKeybind = 0;

    timerSpeedSetting = 1.0f;

    timerToggleMode = 0;

    fastPlaceEnabled = false;

    fastPlaceMinDelay = 1;

    fastPlaceMaxDelay = 4;

    fastPlaceBlocks = false;

    fastPlaceItems = false;

    discordRpcEnabled = true;

    titleBiggerExplosions = true;
    sheepWarsEnabled = true;

    titlePunchBows = true;

    titleExplosiveArrows = false;

    resetSheepHudPositions();

    save();
}

public static void resetSheepHudPositions() {

    sheepHudX = 1;

    sheepHudY = 10;

    sheepHudScale = 1.0;

    currentHudX = 1;

    currentHudY = 30;

    currentHudScale = 1.0;

    oppositeHudX = 70;

    oppositeHudY = 30;

    oppositeHudScale = 1.0;
}

public static boolean debugKeyEnabled(
        String key
) {

    for (Map.Entry<String, Boolean> entry :
            debugKeyToggles.entrySet()) {

        String toggleKey = entry.getKey();

        if (key.equals(toggleKey) ||
                key.startsWith(toggleKey)) {

            if (!entry.getValue()) {
                return false;
            }
        }
    }

    return true;
}

public static void resetRender() {

    renderEnabled = true;

    itemEspEnabled = true;

    includeMobsEnabled = true;

    droppedBowBoxEnabled = true;

    disastersPowerupBoxEnabled = true;

    disastersDigSiteEnabled = true;

    disastersPowerupTimerEnabled = true;

    disastersPowerupTracerEnabled = false;

    disastersGateEnabled = true;

    staticFovEnabled = false;

    chamsEnabled = true;

    passiveMobEspEnabled = true;

    nametagEnabled = true;

    useWorldSpaceRendering = false;

    nametagShadow = true;

    nametagScale = 1.0;

    disastersTimerScale = 1.0;

    espThickness = 2;

    antiBlindEnabled = true;

    clutchAssistEnabled = false;

    clutchAssistSpeed = 0.15f;

    clutchAssistMinFall = 2.0;

    clutchAssistMaxReach = 6.0;

    clutchAssistPlaceReach = 3.0;

    clutchAssistScanDepth = 5;

    clutchAssistPredictionTicks = 4;

    clutchAssistTrackTarget = true;

    save();
}

public static int getBackgroundRgb() {

    try {

        String hex =
                backgroundColor
                        .trim()
                        .replace("#", "");

        if (hex.length() != 6) {
            return 0x000000;
        }

        return Integer.parseInt(
                hex,
                16
        );

    } catch (Exception ignored) {

        return 0x000000;
    }
}

private static void clamp() {

    if (textFormat == null ||
            textFormat.isBlank()) {

        textFormat =
                DEFAULT_FORMAT;
    }

    if (backgroundColor == null ||
            !backgroundColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        backgroundColor =
                DEFAULT_BACKGROUND_COLOR;
    }

    x =
            Math.max(
                    0.0,
                    Math.min(100.0, x)
            );

    y =
            Math.max(
                    0.0,
                    Math.min(100.0, y)
            );

    scale =
            Math.max(
                    0.5,
                    Math.min(2.5, scale)
            );

    backgroundOpacity =
            Math.max(
                    0.0,
                    Math.min(1.0, backgroundOpacity)
            );

    mfX =
            Math.max(
                    0.0,
                    Math.min(100.0, mfX)
            );

    mfY =
            Math.max(
                    0.0,
                    Math.min(100.0, mfY)
            );

    mfScale =
            Math.max(
                    0.5,
                    Math.min(2.5, mfScale)
            );

    mfOpacity =
            Math.max(
                    0.0,
                    Math.min(1.0, mfOpacity)
            );

    espThickness =
            Math.max(
                    1,
                    Math.min(6, espThickness)
            );

    if (playerOutlineColor == null ||
            !playerOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        playerOutlineColor =
                DEFAULT_PLAYER_OUTLINE;
    }

    if (murdererOutlineColor == null ||
            !murdererOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        murdererOutlineColor =
                DEFAULT_MURDERER_OUTLINE;
    }

    if (bowOutlineColor == null ||
            !bowOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        bowOutlineColor =
                DEFAULT_BOW_OUTLINE;
    }

    if (bothOutlineColor == null ||
            !bothOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        bothOutlineColor =
                DEFAULT_BOTH_OUTLINE;
    }

    if (itemFillColor == null ||
            !itemFillColor.matches(
                    "#[0-9a-fA-F]{8}"
            )) {

        itemFillColor =
                DEFAULT_ITEM_FILL;
    }

    if (itemOutlineColor == null ||
            !itemOutlineColor.matches(
                    "#[0-9a-fA-F]{8}"
            )) {

        itemOutlineColor =
                DEFAULT_ITEM_OUTLINE;
    }

    if (passiveMobOutlineColor == null ||
            !passiveMobOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        passiveMobOutlineColor =
                DEFAULT_PASSIVE_MOB_OUTLINE;
    }

    if (bowBoxOutlineColor == null ||
            !bowBoxOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        bowBoxOutlineColor =
                DEFAULT_BOW_BOX_OUTLINE;
    }

    if (powerupBoxOutlineColor == null ||
            !powerupBoxOutlineColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        powerupBoxOutlineColor =
                DEFAULT_POWERUP_BOX_OUTLINE;
    }

    if (powerupTracerColor == null ||
            !powerupTracerColor.matches(
                    "#[0-9a-fA-F]{6}"
            )) {

        powerupTracerColor =
                DEFAULT_POWERUP_TRACER_COLOR;
    }

    nametagScale =
            Math.max(
                    0.05,
                    Math.min(2.0, nametagScale)
            );

    disastersTimerScale =
            Math.max(
                    0.25,
                    Math.min(5.0, disastersTimerScale)
            );

    if (lobbyCommand == null ||
            lobbyCommand.isBlank()) {

        lobbyCommand = "/l";
    }

    blinkKeybind =
            Math.max(
                    0,
                    Math.min(255, blinkKeybind)
            );

    blinkMode =
            Math.max(
                    0,
                    Math.min(2, blinkMode)
            );

    blinkToggleMode =
            Math.max(
                    0,
                    Math.min(2, blinkToggleMode)
            );

    timerToggleMode =
            Math.max(
                    0,
                    Math.min(2, timerToggleMode)
            );

    timerSpeedSetting =
            Math.max(
                    0.01f,
                    Math.min(1.0f, timerSpeedSetting)
            );

    fastPlaceMinDelay =
            Math.max(
                    1,
                    Math.min(4, fastPlaceMinDelay)
            );

    fastPlaceMaxDelay =
            Math.max(
                    1,
                    Math.min(4, fastPlaceMaxDelay)
            );

    autoLobbyMurdererSpawnDist =
            clampDist(
                    autoLobbyMurdererSpawnDist,
                    0.1,
                    5.0
            );

    autoLobbyMurdererCloseDist =
            clampDist(
                    autoLobbyMurdererCloseDist,
                    0.1,
                    5.0
            );

    autoLobbyKnifeDist =
            clampDist(
                    autoLobbyKnifeDist,
                    0.1,
                    5.0
            );

    autoLobbyArrowDist =
            clampDist(
                    autoLobbyArrowDist,
                    0.1,
                    5.0
            );

    autoLobbyFallDist =
            clampDist(
                    autoLobbyFallDist,
                    5.0,
                    50.0
            );
}

private static double clampDist(
        double value,
        double min,
        double max
) {

    if (Double.isNaN(value) ||
            Double.isInfinite(value)) {

        return min;
    }

    return Math.max(min, Math.min(max, value));
}

public static int parseRgb(
        String value,
        int fallback
) {

    try {

        String hex =
                value.trim()
                        .replace("#", "");

        if (hex.length() < 6) {
            return fallback;
        }

        return Integer.parseInt(
                hex.substring(0, 6),
                16
        );

    } catch (Exception ignored) {

        return fallback;
    }
}

public static int parseRgba(
        String value,
        int fallback
) {

    try {

        String hex =
                value.trim()
                        .replace("#", "");

        if (hex.length() != 8) {
            return fallback;
        }

        return (int) Long.parseLong(
                hex,
                16
        );

    } catch (Exception ignored) {

        return fallback;
    }
}

public static int getOutlineRegular() {

    return parseRgb(
            playerOutlineColor,
            0x37FF00
    );
}

public static int getOutlineMurderer() {

    return parseRgb(
            murdererOutlineColor,
            0xFF1919
    );
}

public static int getOutlineBow() {

    return parseRgb(
            bowOutlineColor,
            0x1919FF
    );
}

public static int getOutlineBoth() {

    return parseRgb(
            bothOutlineColor,
            0xFFAA00
    );
}

public static int getOutlinePassiveMob() {

    return parseRgb(
            passiveMobOutlineColor,
            0xFFFFFF
    );
}

public static int getBowBoxOutline() {

    return parseRgb(
            bowBoxOutlineColor,
            0x00FFFF
    );
}

public static int getPowerupBoxOutline() {

    return parseRgb(
            powerupBoxOutlineColor,
            0xFFA500
    );
}

public static int getPowerupTracerColor() {

    return parseRgb(
            powerupTracerColor,
            0xFFA500
    );
}

public static int getItemOutlineRgb() {

    return parseRgba(
            itemOutlineColor,
            0xFF19FFFF
    ) >>> 8;
}

public static int getItemFillRgba() {

    return parseRgba(
            itemFillColor,
            0xF3FF197F
    );
}

public static int getItemOutlineRgba() {

    return parseRgba(
            itemOutlineColor,
            0xFF19FFFF
    );

}

/**
 * Detects the current Hypixel gamemode from DiscordRpcManager.currentGame.
 * Returns one of the PER_GAME_MODES IDs, or null if no match.
 */
public static String getCurrentGamemode() {
    String game = DiscordRpcManager.currentGame;
    if (game == null || game.isEmpty()) {
        if (HyTrackConfig.debugLogging && HyTrackConfig.debugKeyEnabled("overlay_debug")) {
            DebugLog.log(
                    "overlay_debug",
                    "getCurrentGamemode: currentGame=null or empty"
            );
        }
        return null;
    }
    String gl = game.toLowerCase();
    String detected = null;
    if (gl.contains("disasters")) detected = "disasters";
    else if (gl.contains("arcade")) detected = "arcade_lobby";
    else if (gl.contains("wool games")) detected = "wool_games_lobby";
    else if (gl.contains("sheep wars")) detected = "sheep_wars";
    else if (gl.contains("wool wars")) detected = "wool_wars";
    else if (gl.contains("capture the wool")) detected = "capture_the_wool";
    else if (gl.contains("murder mystery") || gl.contains("mm double") || gl.contains("mm classic") || gl.contains("mm assassin") || gl.contains("mm infection")) {
        if (gl.contains("classic")) detected = "murder_mystery_classic";
        else if (gl.contains("double")) detected = "murder_mystery_double_up";
        else if (gl.contains("assassin")) detected = "murder_mystery_assassins";
        else if (gl.contains("infection")) detected = "murder_mystery_infection";
        else detected = "murder_mystery_lobby";
    }
    if (HyTrackConfig.debugLogging && HyTrackConfig.debugKeyEnabled("overlay_debug")) {
        DebugLog.log(
                "overlay_debug",
                "getCurrentGamemode: currentGame=" + game + " detected=" + detected
        );
    }
    return detected;
}

}
