package com.chuckegg.hytrackhud;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public final class DiscordRPC {

    // Replace with your Discord application client ID (Developer Portal -> your app -> General Information -> Application ID)
    public static final String CLIENT_ID = "1565516504739479652";

    private static RandomAccessFile pipe;
    private static volatile boolean connected = false;
    private static Thread reader;
    private static long startTimestampMs = 0;

    public static synchronized void connect() {
        if (connected) return;
        if (startTimestampMs == 0) startTimestampMs = System.currentTimeMillis();
        for (int i = 0; i < 10 && !connected; i++) {
            try {
                File f = new File("\\\\.\\pipe\\discord-ipc-" + i);
                if (!f.exists()) continue;
                pipe = new RandomAccessFile(f, "rw");
                // handshake
                String json = "{\"v\":1,\"client_id\":\"" + CLIENT_ID + "\"}";
                writeFrame(0, json);
                // read response (ignore)
                readFrame();
                connected = true;
            } catch (Exception e) {
                try { if (pipe != null) pipe.close(); } catch (Exception ignored) {}
                pipe = null;
            }
        }
    }

    public static synchronized void disconnect() {
        connected = false;
        try { if (pipe != null) pipe.close(); } catch (Exception ignored) {}
        pipe = null;
    }

    public static boolean isConnected() {
        return connected;
    }

    public static void updatePresence(String details, String state, String largeImageKey, String largeImageText) {
        updatePresence(details, state, largeImageKey, largeImageText, "Hypixel", 1, 6);
    }

    public static void updatePresence(String details, String state, String largeImageKey, String largeImageText, int partyCurrent, int partyMax) {
        updatePresence(details, state, largeImageKey, largeImageText, "Hypixel", partyCurrent, partyMax);
    }

    public static void updatePresence(String details, String state, String largeImageKey, String largeImageText, String name, int partyCurrent, int partyMax) {
        if (!connected || pipe == null) return;
        try {
            if (startTimestampMs == 0) startTimestampMs = System.currentTimeMillis();
            long startSec = startTimestampMs / 1000;
            StringBuilder sb = new StringBuilder();
            sb.append("{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":").append(ProcessHandle.current().pid())
              .append(",\"activity\":{");
            if (name != null) sb.append("\"name\":\"").append(escape(name)).append("\",");
            if (details != null) sb.append("\"details\":\"").append(escape(details)).append("\",");
            if (state != null) sb.append("\"state\":\"").append(escape(state)).append("\",");
            sb.append("\"timestamps\":{\"start\":").append(startSec).append("},");
            sb.append("\"party\":{\"id\":\"hytrack\",\"size\":[").append(partyCurrent).append(",").append(partyMax).append("]},");
            sb.append("\"type\":0");
            if (largeImageKey != null) {
                sb.append(",\"assets\":{\"large_image\":\"").append(escape(largeImageKey)).append("\"");
                if (largeImageText != null) sb.append(",\"large_text\":\"").append(escape(largeImageText)).append("\"");
                sb.append("}");
            }
            sb.append("}},\"nonce\":\"").append(System.currentTimeMillis()).append("\"}");
            writeFrame(1, sb.toString());
        } catch (Exception e) {
            connected = false;
        }
    }

    private static void writeFrame(int opcode, String json) throws IOException {
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(8 + payload.length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(opcode);
        buf.putInt(payload.length);
        buf.put(payload);
        pipe.write(buf.array());
        pipe.getFD(); // ensure
    }

    private static void readFrame() throws IOException {
        byte[] header = new byte[8];
        pipe.readFully(header);
        ByteBuffer buf = ByteBuffer.wrap(header);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        int opcode = buf.getInt();
        int length = buf.getInt();
        byte[] payload = new byte[length];
        pipe.readFully(payload);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
