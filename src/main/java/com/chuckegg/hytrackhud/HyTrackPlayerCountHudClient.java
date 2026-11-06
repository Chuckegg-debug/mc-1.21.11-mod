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
    private static final AtomicInteger PLAYERS = new AtomicInteger(0);
    private static final AtomicInteger DELTA = new AtomicInteger(0);

    public static boolean visible = true;

    static KeyBinding toggleKey;
    static KeyBinding lobbyKey;
    static KeyBinding blinkKey;
    static KeyBinding timerKey;
    static KeyBinding murdererFinderKey;

    private static long blinkKeyDownTime = -1L;
    private static long blinkStartTime = -1L;

    private static long timerKeyDownTime = -1L;

    @Override
    public void onInitializeClient() {

        HyTrackConfig.load();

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

        SheepWars.init();

        DiscordRpcManager.init();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            DiscordRpcManager.onWorldChange();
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (toggleKey.wasPressed()) {
                visible = !visible;
            }

            if (client.player == null) {
                return;
            }

            long now = System.currentTimeMillis();

            // Murderer Finder keybind handling
            while (murdererFinderKey.wasPressed()) {
                HyTrackConfig.murdererFinderEnabled = !HyTrackConfig.murdererFinderEnabled;
                HyTrackConfig.save();
            }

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
        });

        HudRenderCallback.EVENT.register(
                (drawContext, tickDelta) -> {
                    render(drawContext);
                    TracerRenderer.render(drawContext, tickDelta);
                    BoxEspRenderer.render(drawContext, tickDelta);
                    DisastersPowerupRenderer.render(drawContext, tickDelta);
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

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!visible || client.player == null || client.options.hudHidden) {
            return;
        }

        int players = PLAYERS.get();
        int delta = DELTA.get();

        String text = formatText(players, delta);

        int paddingX = 5;
        int paddingY = 2;

        int textWidth = client.textRenderer.getWidth(text);
        int textHeight = client.textRenderer.fontHeight;

        int x = client.getWindow().getScaledWidth() - textWidth - paddingX;
        int y = paddingY;

        context.drawTextWithShadow(client.textRenderer, Text.literal(text), x, y, 0xFFFFFFFF);
    }

    private static String formatText(int count, int delta) {
        String countText = String.valueOf(count);
        String deltaText = (delta >= 0 ? "+" : "") + delta;

        return HyTrackConfig.textFormat
                .replace("{count}", countText)
                .replace("{delta}", deltaText);
    }

    private static void fetchPlayerCount() {
        // stub
    }
}
