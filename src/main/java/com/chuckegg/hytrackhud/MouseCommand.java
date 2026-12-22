package com.chuckegg.hytrackhud;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * /mouse <yaw> <pitch> [durationTicks]
 * /mouse reset  - ease back to the view before the test
 * /mouse stop   - stop touching the camera immediately
 *
 * Uses ClutchAssist's exact camera easing so we can tell whether jitter comes
 * from the camera code or from the clutch target/prediction logic.
 */
public final class MouseCommand {
    private MouseCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("mouse")
                    .executes(ctx -> {
                        MinecraftClient client = ctx.getSource().getClient();
                        send(client, "§7Usage: §f/mouse <yaw> <pitch> [durationTicks]");
                        send(client, "§7        §f/mouse reset §7(ease back) | §f/mouse stop");
                        send(client, "§7Decimals allowed, e.g. /mouse 90.5 -45.25 10");
                        return 0;
                    })
                    .then(ClientCommandManager.literal("reset")
                            .executes(ctx -> {
                                clientExecute(ctx.getSource().getClient(), () -> {
                                    ClutchAssist.stopTest(true);
                                    send(ctx.getSource().getClient(), "§7[mouse] easing back to previous view");
                                });
                                return 0;
                            }))
                    .then(ClientCommandManager.literal("stop")
                            .executes(ctx -> {
                                clientExecute(ctx.getSource().getClient(), () -> {
                                    ClutchAssist.stopTest(false);
                                    send(ctx.getSource().getClient(), "§7[mouse] stopped");
                                });
                                return 0;
                            }))
                    .then(ClientCommandManager.argument("yaw", FloatArgumentType.floatArg())
                            .then(ClientCommandManager.argument("pitch", FloatArgumentType.floatArg(-90.0f, 90.0f))
                                    .executes(ctx -> {
                                        float yaw = FloatArgumentType.getFloat(ctx, "yaw");
                                        float pitch = FloatArgumentType.getFloat(ctx, "pitch");
                                        clientExecute(ctx.getSource().getClient(), () -> {
                                            ClutchAssist.startTestAim(yaw, pitch, Float.NaN);
                                            send(ctx.getSource().getClient(),
                                                    "§7[mouse] easing to yaw §e" + yaw + " §7pitch §e" + pitch);
                                        });
                                        return 0;
                                    })
                                    .then(ClientCommandManager.argument("ticks", FloatArgumentType.floatArg(1.0f, 120.0f))
                                            .executes(ctx -> {
                                                float yaw = FloatArgumentType.getFloat(ctx, "yaw");
                                                float pitch = FloatArgumentType.getFloat(ctx, "pitch");
                                                float ticks = FloatArgumentType.getFloat(ctx, "ticks");
                                                clientExecute(ctx.getSource().getClient(), () -> {
                                                    ClutchAssist.startTestAim(yaw, pitch, ticks);
                                                    send(ctx.getSource().getClient(),
                                                            "§7[mouse] easing to yaw §e" + yaw + " §7pitch §e" + pitch
                                                                    + " §7over §e" + ticks + " §7ticks");
                                                });
                                                return 0;
                                            })))));
        });
    }

    private static void clientExecute(MinecraftClient client, Runnable action) {
        MinecraftClient c = client != null ? client : MinecraftClient.getInstance();
        c.execute(action);
    }

    private static void send(MinecraftClient client, String message) {
        MinecraftClient c = client != null ? client : MinecraftClient.getInstance();
        if (c.player != null) {
            c.player.sendMessage(Text.literal(message), false);
        }
    }
}
