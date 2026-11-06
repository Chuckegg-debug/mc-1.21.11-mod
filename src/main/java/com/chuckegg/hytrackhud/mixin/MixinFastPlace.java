package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.HyTrackConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(MinecraftClient.class)
public class MixinFastPlace {

    @Shadow
    private int itemUseCooldown;

    private static final Random FASTPLACE_RANDOM = new Random();

    @Inject(method = "doItemUse", at = @At("RETURN"))
    private void hytrack$fastPlace(CallbackInfo ci) {
        if (!HyTrackConfig.fastPlaceEnabled) {
            return;
        }
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null) {
            return;
        }
        ClientPlayerEntity player = client.player;
        ItemStack stack = player.getMainHandStack();
        if (stack == null || stack.isEmpty()) {
            stack = player.getOffHandStack();
        }
        if (stack == null || stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        boolean isBlock = item instanceof BlockItem;

        boolean applies = false;
        if (isBlock && HyTrackConfig.fastPlaceBlocks) {
            applies = true;
        } else if (!isBlock && HyTrackConfig.fastPlaceItems) {
            applies = true;
        }

        if (!applies) {
            return;
        }

        int min = Math.min(HyTrackConfig.fastPlaceMinDelay, HyTrackConfig.fastPlaceMaxDelay);
        int max = Math.max(HyTrackConfig.fastPlaceMinDelay, HyTrackConfig.fastPlaceMaxDelay);
        int delay = min + (max > min ? FASTPLACE_RANDOM.nextInt(max - min + 1) : 0);
        itemUseCooldown = delay;
    }
}