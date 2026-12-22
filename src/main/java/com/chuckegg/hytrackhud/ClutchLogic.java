package com.chuckegg.hytrackhud;

import net.minecraft.client.MinecraftClient;

/**
 * Stable interface for the hot-reloadable clutch implementation. The main mod
 * only depends on this; ClutchLogicImpl lives in a separate jar that
 * /reloadmod can replace without restarting the game.
 */
public interface ClutchLogic {
    void tick(MinecraftClient client);
    void onFrame(float deltaTicks);
    void startTestAim(float yaw, float pitch, float durationTicks);
    void stopTest(boolean restoreView);
    boolean isActive();
    int getTicksActive();
    void reset();
}
