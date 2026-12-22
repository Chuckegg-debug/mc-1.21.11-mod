package com.chuckegg.hytrackhud;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** /reloadmod - reloads config from disk and swaps in a freshly built clutch-impl.jar. */
public final class ReloadCommand {
    private ReloadCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("reloadmod")
                    .executes(ctx -> {
                        MinecraftClient client = ctx.getSource().getClient();
                        MinecraftClient c = client != null ? client : MinecraftClient.getInstance();
                        c.execute(() -> {
                            HyTrackConfig.load();
                            String result = ClutchAssist.reload();
                            if (c.player != null) {
                                c.player.sendMessage(Text.literal("§7[HyTrack] reloadmod: §f" + result), false);
                            }
                        });
                        return 0;
                    }));
        });
    }
}
