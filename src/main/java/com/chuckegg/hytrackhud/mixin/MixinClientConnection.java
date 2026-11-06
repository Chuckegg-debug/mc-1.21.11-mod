package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.BlinkManager;
import com.chuckegg.hytrackhud.HyTrackConfig;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class MixinClientConnection {

    @Inject(
            method = "send",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hytrack$onSend(Packet<?> packet, CallbackInfo ci) {
        if (!HyTrackConfig.blinkEnabled) {
            return;
        }
        int mode = HyTrackConfig.blinkMode;
        if (mode != 0 && mode != 2) {
            return;
        }
        ClientConnection conn = (ClientConnection) (Object) this;
        if (!(conn.getPacketListener() instanceof ClientPlayPacketListener)) {
            return;
        }
        BlinkManager.setConnection(conn);
        BlinkManager.queue(
            packet,
            BlinkManager.TransferOrigin.OUTGOING
        );
        ci.cancel();
    }

    @Inject(
            method = "channelRead0",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hytrack$onReceive(
            io.netty.channel.ChannelHandlerContext ctx,
            Packet<?> packet,
            CallbackInfo ci
    ) {
        if (!HyTrackConfig.blinkEnabled) {
            return;
        }
        int mode = HyTrackConfig.blinkMode;
        if (mode != 1 && mode != 2) {
            return;
        }
        ClientConnection conn = (ClientConnection) (Object) this;
        if (!(conn.getPacketListener() instanceof ClientPlayPacketListener)) {
            return;
        }
        BlinkManager.setConnection(conn);
        BlinkManager.queue(
            packet,
            BlinkManager.TransferOrigin.INCOMING
        );
        ci.cancel();
    }
}