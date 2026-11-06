package com.chuckegg.hytrackhud;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class BlinkManager {

    public enum TransferOrigin {
        OUTGOING,
        INCOMING
    }

    public static record PacketSnapshot(
        Packet<?> packet,
        TransferOrigin origin,
        long timestamp
    ) {}

    public static final ConcurrentLinkedQueue<PacketSnapshot> packetQueue =
        new ConcurrentLinkedQueue<>();

    private static ClientConnection connection = null;

    public static void setConnection(ClientConnection conn) {
        connection = conn;
    }

    public static void queue(Packet<?> packet, TransferOrigin origin) {
        packetQueue.add(
            new PacketSnapshot(
                packet,
                origin,
                System.currentTimeMillis()
            )
        );
    }

    public static void flush() {
        if (connection == null) {
            packetQueue.clear();
            return;
        }
        if (!(connection.getPacketListener()
                instanceof ClientPlayPacketListener)) {
            packetQueue.clear();
            return;
        }
        PacketSnapshot snapshot;
        while ((snapshot = packetQueue.poll()) != null) {
            try {
                if (snapshot.origin() == TransferOrigin.OUTGOING) {
                    connection.send(snapshot.packet());
                } else {
                    PacketListener listener =
                        connection.getPacketListener();
                    if (listener != null) {
                        @SuppressWarnings("unchecked")
                        Packet<PacketListener> p =
                            (Packet<PacketListener>)
                                (Object) snapshot.packet();
                        p.apply(listener);
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static void clear() {
        packetQueue.clear();
    }

    public static boolean isLagging() {
        return !packetQueue.isEmpty();
    }
}