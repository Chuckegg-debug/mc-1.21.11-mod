package com.chuckegg.hytrackhud;

import com.chuckegg.hytrackhud.BlinkManager;
import com.chuckegg.hytrackhud.TimerManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class HyTrackPlayerCountHudClient implements ClientModInitializer {

    private static final AtomicLong LAST_REQUEST = new AtomicLong(0);
    private static final java.util.concurrent.atomic.AtomicLong LAST_PREFETCH = new java.util.concurrent.atomic.AtomicLong(0L);
    private static final AtomicInteger PLAYERS = new AtomicInteger(0);
    private static final AtomicInteger DELTA = new AtomicInteger(0);

    public static boolean visible = true;

    static KeyBinding toggleKey;
    static KeyBinding lobbyKey;
    static KeyBinding blinkKey;
    static KeyBinding timerKey;
    static KeyBinding murdererFinderKey;
    static KeyBinding snapSecondKey;
    static KeyBinding snapThirdKey;
    private static int savedPerspective = -1;

    private static long blinkKeyDownTime = -1L;
    private static long blinkStartTime = -1L;

    private static long timerKeyDownTime = -1L;

    @Override
    public void onInitializeClient() {

        HyTrackConfig.load();

        // Hypixel Mod API integration (optional - only if the mod is installed)
        // Loaded via reflection so the mod works without hypixel-mod-api installed
        try {
            Class<?> integration =
                    Class.forName(
                            "com.chuckegg.hytrackhud.ModApiIntegration"
                    );
            Boolean ok =
                    (Boolean) integration.getMethod("init").invoke(null);
            if (ok != null && ok) {
                DiscordRpcManager.modApiAvailable = true;
                if (HyTrackConfig.debugLogging) {
                    DebugLog.log(
                            "modapi",
                            "Hypixel Mod API registered successfully (all packets)"
                    );
                }
            }
        } catch (Throwable ignored) {
            DiscordRpcManager.modApiAvailable = false;
        }

        toggleKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.toggle",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        lobbyKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.lobby",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        blinkKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.blink",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        timerKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.timer",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        murdererFinderKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.murderer_toggle",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_F9,
                                KeyBinding.Category.MISC
                        )
                );

        snapSecondKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.snap_second",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        snapThirdKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.hytrack_player_count.snap_third",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_UNKNOWN,
                                KeyBinding.Category.MISC
                        )
                );

        SheepWars.init();

        // Load saved config (including per-game overlay prefix/suffix)
        HyTrackConfig.load();

        // Load murderer item paths so knife/murderer detection works without
        // requiring the user to manually click "Reload items list" in the config screen.
        MurdererFinder.loadMurderItemPaths();

        DiscordRpcManager.init();
        StatsCommands.register();
        RamCommand.register();
        MouseCommand.register();
        ReloadCommand.register();
        CacheCommand.register();
        FetchCommand.register();
        PrefixCommand.register();
        AddPrefixCommand.register();
        // Apply stored snap key codes (from config) to KeyBindings so polling works without restart
        try {
            if (HyTrackConfig.snapSecondKeyCode >= 0 && snapSecondKey != null) snapSecondKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(HyTrackConfig.snapSecondKeyCode));
            if (HyTrackConfig.snapThirdKeyCode >= 0 && snapThirdKey != null) snapThirdKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(HyTrackConfig.snapThirdKeyCode));
        } catch (Exception ignored) {}

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            DiscordRpcManager.onWorldChange();
            MurdererFinder.clear();
        });

        ClientReceiveMessageEvents.CHAT.register(
                (message, signature, sender, params, timestamp) ->
                        SheepWars.onChatMessage(message)
        );

        ClientReceiveMessageEvents.GAME.register(
                (message, overlay) -> {
                    SheepWars.onChatMessage(message);
                    DiscordRpcManager.onChatMessage(message.getString());
                }
        );

        WorldRenderEvents.END_MAIN.register(
                context -> Chams.renderDeferred(
                        context.consumers()
                )
        );

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!HyTrackConfig.useWorldSpaceRendering) return;
            NametagRenderer.renderWorld(context);
            BoxEspRenderer.renderWorld(context);
            TracerRenderer.renderWorld(context);
            DisastersPowerupRenderer.renderWorld(context);
            DisastersDigSiteRenderer.renderWorld(context);
            KnifeTracker.renderWorld(context);
            SheepWars.renderWorld(context);
            AutoLobby.renderWorld(context);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.options != null) {
                double want = HyTrackConfig.staticFovEnabled ? 0.0 : 1.0;
                double cur = client.options.getFovEffectScale().getValue();
                if (Math.abs(cur - want) > 0.001) client.options.getFovEffectScale().setValue(want);
            }

            while (toggleKey.wasPressed()) {
                visible = !visible;
            }

            if (client.player == null) {
                DiscordRpcManager.tick(client);
                return;
            }

            long now = System.currentTimeMillis();

            // Murderer Finder keybind handling
            while (murdererFinderKey.wasPressed()) {
                HyTrackConfig.murdererFinderEnabled = !HyTrackConfig.murdererFinderEnabled;
                HyTrackConfig.save();
            }

            // AutoLobby keybind handling
            while (lobbyKey.wasPressed()) {
                AutoLobby.lobby(client);
            }

            // Snaplook: hold for second/third person, release restores
            try {
                boolean secondHeld = snapSecondKey != null && (snapSecondKey.isPressed() || isBoundHeld(client, snapSecondKey));
                boolean thirdHeld = snapThirdKey != null && (snapThirdKey.isPressed() || isBoundHeld(client, snapThirdKey));
                int target = -1;
                if (secondHeld) target = 1;
                else if (thirdHeld) target = 2;
                if (target != -1) {
                    if (savedPerspective == -1) savedPerspective = client.options.getPerspective().ordinal();
                    if (client.options.getPerspective().ordinal() != target) {
                        client.options.setPerspective(net.minecraft.client.option.Perspective.values()[target]);
                    }
                } else if (savedPerspective != -1) {
                    if (client.options.getPerspective().ordinal() != savedPerspective) {
                        client.options.setPerspective(net.minecraft.client.option.Perspective.values()[savedPerspective]);
                    }
                    savedPerspective = -1;
                }
            } catch (Exception ignored) {}

            // Blink keybind handling
            if (blinkKey.isPressed() && blinkKeyDownTime == -1L) {
                blinkKeyDownTime = now;

                if (HyTrackConfig.blinkToggleMode == 1) {
                    boolean wasEnabled = HyTrackConfig.blinkEnabled;
                    HyTrackConfig.blinkEnabled = !HyTrackConfig.blinkEnabled;
                    if (wasEnabled && !HyTrackConfig.blinkEnabled) {
                        if (HyTrackConfig.blinkFlush) {
                            BlinkManager.flush();
                        } else {
                            BlinkManager.clear();
                        }
                    }
                    if (HyTrackConfig.blinkEnabled) {
                        blinkStartTime = System.currentTimeMillis();
                    }
                    HyTrackConfig.save();
                } else if (HyTrackConfig.blinkToggleMode == 2) {
                    if (HyTrackConfig.blinkEnabled) {
                        HyTrackConfig.blinkEnabled = false;
                        if (HyTrackConfig.blinkFlush) {
                            BlinkManager.flush();
                        } else {
                            BlinkManager.clear();
                        }
                        HyTrackConfig.save();
                    } else {
                        HyTrackConfig.blinkEnabled = true;
                        HyTrackConfig.save();
                        blinkStartTime = System.currentTimeMillis();
                    }
                } else {
                    if (!HyTrackConfig.blinkEnabled) {
                        HyTrackConfig.blinkEnabled = true;
                        HyTrackConfig.save();
                        blinkStartTime = System.currentTimeMillis();
                    }
                }
            }

            if (!blinkKey.isPressed() && blinkKeyDownTime != -1L) {
                long pressDuration = now - blinkKeyDownTime;

                if (HyTrackConfig.blinkToggleMode == 0) {
                    if (HyTrackConfig.blinkEnabled) {
                        HyTrackConfig.blinkEnabled = false;
                        if (HyTrackConfig.blinkFlush) {
                            BlinkManager.flush();
                        } else {
                            BlinkManager.clear();
                        }
                        HyTrackConfig.save();
                    }
                } else if (HyTrackConfig.blinkToggleMode == 2) {
                    if (pressDuration >= 500L) {
                        if (HyTrackConfig.blinkEnabled) {
                            HyTrackConfig.blinkEnabled = false;
                            if (HyTrackConfig.blinkFlush) {
                                BlinkManager.flush();
                            } else {
                                BlinkManager.clear();
                            }
                            HyTrackConfig.save();
                        }
                    }
                }

                blinkKeyDownTime = -1L;
            }

            // Timer keybind handling
            if (timerKey.isPressed() && timerKeyDownTime == -1L) {
                timerKeyDownTime = now;

                if (HyTrackConfig.timerToggleMode == 1) {
                    if (TimerManager.timerSpeed != 1.0f) {
                        TimerManager.reset();
                    } else {
                        TimerManager.setSpeed(HyTrackConfig.timerSpeedSetting);
                    }
                } else if (HyTrackConfig.timerToggleMode == 2) {
                    if (TimerManager.timerSpeed != 1.0f) {
                        TimerManager.reset();
                    } else {
                        TimerManager.setSpeed(HyTrackConfig.timerSpeedSetting);
                    }
                } else {
                    TimerManager.setSpeed(HyTrackConfig.timerSpeedSetting);
                }
            }

            if (!timerKey.isPressed() && timerKeyDownTime != -1L) {
                long pressDuration = now - timerKeyDownTime;

                if (HyTrackConfig.timerToggleMode == 0) {
                    TimerManager.reset();
                } else if (HyTrackConfig.timerToggleMode == 2) {
                    if (pressDuration >= 500L) {
                        TimerManager.reset();
                    }
                }

                timerKeyDownTime = -1L;
            }

            if (client.player == null || client.world == null) {
                TimerManager.reset();
            }

            if (now - LAST_REQUEST.get() >= 5000) {
                LAST_REQUEST.set(now);
                fetchPlayerCount();
            }

            MurdererFinder.tick(client);
            KnifeTracker.tick(client);
            AutoLobby.tick(client);
            SheepWars.tick(client);
            DiscordRpcManager.tick(client);
            DisastersPowerupRenderer.tick(client);
            DisastersDigSiteRenderer.tick(client);
            ClutchAssist.tick(client);
            // Prefetch tablist stats in background so prefixes appear instantly when Tab held
            try {
                if (client.getNetworkHandler() != null && now - LAST_PREFETCH.get() >= 1000L) {
                    LAST_PREFETCH.set(now);
                    for (var entry : client.getNetworkHandler().getPlayerList()) {
                        if (entry == null || entry.getProfile() == null) continue;
                        String ign = entry.getProfile().name();
                        if (ign == null) continue;

                        String currentMode = HyTrackConfig.getCurrentGamemode();
                        String statName = HyTrackConfig.overlayStatName;
                        String fmt = HyTrackConfig.overlaySuffixFormat;
                        boolean usedPerGamePrefix = false;
                        boolean usedPerGameSuffix = false;
                        if (currentMode != null) {
                            // Only override with per-game values if the mode is configured in the maps.
                            // If the per-game value is empty, that means "don't show this field" - do NOT fall back to global.
                            if (HyTrackConfig.overlayPerGamePrefix.containsKey(currentMode)) {
                                statName = HyTrackConfig.overlayPerGamePrefix.get(currentMode);
                                usedPerGamePrefix = true;
                            }
                            if (HyTrackConfig.overlayPerGameSuffix.containsKey(currentMode)) {
                                fmt = HyTrackConfig.overlayPerGameSuffix.get(currentMode);
                                usedPerGameSuffix = true;
                            }
                        }
                        if (HyTrackConfig.debugLogging && HyTrackConfig.debugKeyEnabled("overlay_debug")) {
                            DebugLog.log(
                                    "overlay_debug_prefetch",
                                    "prefetch ign=" + ign +
                                            " gamemode=" + (currentMode == null ? "null" : currentMode) +
                                            " statName=" + statName + (usedPerGamePrefix ? " (PER-GAME)" : " (GLOBAL)") +
                                            " suffixFormat=" + (fmt == null ? "null" : fmt) + (usedPerGameSuffix ? " (PER-GAME)" : " (GLOBAL)") +
                                            " cached=" + StatsClient.getCached(ign, statName)
                            );
                        }

                        // Skip prefix fetch if statName is empty (per-game explicitly blank)
                        boolean needFetch = false;
                        // Skip prefix check if statName is empty (per-game explicitly blank)
                        if (!statName.isEmpty()) {
                            if ("murdermystery.prefix".equals(com.chuckegg.hytrackhud.StatsClient.normalizeStat(statName))) {
                                var mpCache = com.chuckegg.hytrackhud.StatsClient.getCachedMurderPrefix(ign);
                                needFetch = mpCache == null;
                                if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_prefetch")) {
                                    com.chuckegg.hytrackhud.DebugLog.log(
                                            "overlay_debug_prefetch",
                                            "prefetch ign=" + ign + " statName=" + statName + " murderPrefixCache=" + (mpCache == null ? "NULL" : (mpCache.isEmpty() ? "EMPTY" : "HIT(" + mpCache.size() + ")"))
                                    );
                                }
                            } else {
                                needFetch = StatsClient.getCached(ign, statName) == null;
                            }
                        }
                        if (!needFetch && fmt != null && !fmt.isEmpty()) {
                            for (String s : StatsClient.suffixStats(fmt)) {
                                if (StatsClient.getCachedSuffix(ign, s) == null) {
                                    needFetch = true;
                                    break;
                                }
                            }
                        }
                        if (needFetch) {
                            DebugLog.log(
                                    "overlay_debug_prefetch",
                                    "prefetch ign=" + ign + " statName=" + statName + " -> CACHE MISS, fetching"
                            );
                            StatsClient.fetchAsync(ign, statName, fmt, HyTrackConfig.overlayApiMode);
                        }
                    }
                }
            } catch (Exception ignored) {}
        });

        HudRenderCallback.EVENT.register(
                (drawContext, tickCounter) -> {
                    float tickDelta = tickCounter.getTickProgress(false);
                    render(drawContext, tickDelta);
                    MurdererFinder.render(drawContext);
                    if (HyTrackConfig.useWorldSpaceRendering) {
                        return;
                    }
                    TracerRenderer.render(drawContext, tickDelta);
                    BoxEspRenderer.render(drawContext, tickDelta);
                    DisastersPowerupRenderer.render(drawContext, tickDelta);
                    DisastersDigSiteRenderer.render(drawContext, tickDelta);
                    KnifeTracker.render(drawContext, tickDelta);
                    NametagRenderer.render(drawContext, tickDelta);
                    SheepWars.render(drawContext, tickDelta);
                    AutoLobby.render(drawContext, tickDelta);
                    if (HyTrackConfig.blinkEnabled && HyTrackConfig.blinkHudEnabled) {
                        long elapsed = System.currentTimeMillis() - blinkStartTime;
                        String text = "Blink: " + (elapsed / 1000.0) + "s";
                        int x = (MinecraftClient.getInstance().getWindow().getScaledWidth() - MinecraftClient.getInstance().textRenderer.getWidth(text)) / 2;
                        int y = 10;
                        drawContext.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, Text.literal(text), x, y, 0xFFFFFFFF);
                    }
                }
        );
    }

    public static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!visible || client.player == null || client.options.hudHidden) {
            return;
        }

        if (!HyTrackConfig.sheepWarsEnabled) {
            return;
        }

        int players = PLAYERS.get();
        int delta = DELTA.get();

        String text = formatText(players, delta);

        float scaleF = (float) HyTrackConfig.scale;
        int paddingX = 5;
        int paddingY = 2;
        int textWidthPx = client.textRenderer.getWidth(text);
        int textHeightPx = client.textRenderer.fontHeight;
        int boxWidth = (int)((textWidthPx + paddingX * 2) * scaleF);
        int boxHeight = (int)((textHeightPx + paddingY * 2) * scaleF);
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        int maxX = Math.max(0, screenWidth - boxWidth);
        int maxY = Math.max(0, screenHeight - boxHeight);
        int x = (int)((HyTrackConfig.x / 100.0) * maxX);
        int y = (int)((HyTrackConfig.y / 100.0) * maxY);
        x = Math.min(x, Math.max(0, screenWidth - boxWidth));
        y = Math.min(y, Math.max(0, screenHeight - boxHeight));
        // Background box - outside at this point so we can use fill with opacity
        try {
            int bgColor = Integer.parseInt(HyTrackConfig.backgroundColor.replace("#", ""), 16);
            int alpha = (int)(HyTrackConfig.backgroundOpacity * 255);
            int argb = (alpha << 24) | bgColor;
            context.fill(x, y, x + boxWidth, y + boxHeight, argb);
        } catch (Exception ignored) {
            context.fill(x, y, x + boxWidth, y + boxHeight, 0xAA000000);
        }
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x + paddingX * scaleF, y + paddingY * scaleF);
        context.getMatrices().scale(scaleF, scaleF);
        context.drawTextWithShadow(client.textRenderer, Text.literal(text), 0, 0, 0xFFFFFFFF);
        context.getMatrices().popMatrix();
    }

    private static String formatText(int count, int delta) {
        String countText = String.valueOf(count);
        String deltaText = (delta >= 0 ? "+" : "") + delta;

        return HyTrackConfig.textFormat
                .replace("{count}", countText)
                .replace("{delta}", deltaText);
    }

    private static final String DEFAULT_PLAYER_COUNT_URL = "";

    private static String resolvePlayerCountUrl() {
        String url = HyTrackConfig.playerCountUrl;
        if (url == null || url.isBlank()) url = DEFAULT_PLAYER_COUNT_URL;
        return (url == null || url.isBlank()) ? null : url.trim();
    }

    private static int parsePlayerCount(String body) {
        if (body == null) return -1;
        String s = body.trim();
        // Try plain number first
        try { return (int) Float.parseFloat(s); } catch (NumberFormatException ignored) {}
        // Try JSON with common keys
        try {
            var json = com.google.gson.JsonParser.parseString(s);
            if (json.isJsonObject()) {
                var obj = json.getAsJsonObject();
                String[] keys = {"count", "players", "playerCount", "player_count", "online", "value"};
                for (String k : keys) if (obj.has(k)) return obj.get(k).getAsInt();
                // Fallback: first numeric value in object
                for (var e : obj.entrySet()) {
                    try { return e.getValue().getAsInt(); } catch (Exception ignored) {}
                }
            } else if (json.isJsonPrimitive()) {
                return json.getAsInt();
            }
        } catch (Exception ignored) {}
        // Fallback: first number in string
        var m = java.util.regex.Pattern.compile("-?\\d+").matcher(s);
        if (m.find()) return Integer.parseInt(m.group());
        return -1;
    }

    private static boolean isBoundHeld(MinecraftClient client, KeyBinding binding) {
        try {
            if (binding == null || client.getWindow() == null) return false;
            // Poll directly from stored codes so rebinding in settings takes effect without restart
            int code = (binding == snapSecondKey) ? HyTrackConfig.snapSecondKeyCode : HyTrackConfig.snapThirdKeyCode;
            if (code < 0) return false;
            return InputUtil.isKeyPressed(client.getWindow(), code);
        } catch (Exception ignored) {}
        return false;
    }

    private static void fetchPlayerCount() {
        String fetchUrl = resolvePlayerCountUrl();
        if (fetchUrl == null) return;
        Thread.ofVirtual().start(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder().uri(URI.create(fetchUrl)).timeout(Duration.ofSeconds(5)).GET().build();
                HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() == 200) {
                    int count = parsePlayerCount(res.body());
                    if (count >= 0) {
                        int old = PLAYERS.getAndSet(count);
                        DELTA.set(count - old);
                    }
                }
            } catch (Exception e) {
                DebugLog.log("player_count", "fetch failed for " + fetchUrl + ": " + e.getMessage());
            }
        });
    }
}
