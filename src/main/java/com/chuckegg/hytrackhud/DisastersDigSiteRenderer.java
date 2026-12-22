package com.chuckegg.hytrackhud;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public final class DisastersDigSiteRenderer {

    private static final Map<BlockPos, Long> SITES = new ConcurrentHashMap<>();
    private static final Map<BlockPos, long[]> RECENT = new ConcurrentHashMap<>();
    private static net.minecraft.client.world.ClientWorld lastWorld = null;
    private static final long TTL_MS = 120_000L;
    private static final long WINDOW_MS = 1_500L;
    private static final int THRESHOLD = 3;

    private DisastersDigSiteRenderer() {}

    public static void markDigSite(int x, int y, int z) {
        if (!HyTrackConfig.disastersDigSiteEnabled) return;
        BlockPos pos = new BlockPos(x, y, z);
        long now = System.currentTimeMillis();
        long[] state = RECENT.get(pos);
        if (state == null || now - state[1] > WINDOW_MS) {
            state = new long[] { 1, now };
        } else {
            state[0]++;
            state[1] = now;
        }
        RECENT.put(pos, state);
        if (state[0] >= THRESHOLD) {
            SITES.put(pos, now);
            RECENT.remove(pos);
        }
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null) {
            SITES.clear();
            RECENT.clear();
            lastWorld = null;
            return;
        }
        if (client.world != lastWorld) {
            lastWorld = client.world;
            SITES.clear();
            RECENT.clear();
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<BlockPos, Long>> it = SITES.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() > TTL_MS) {
                it.remove();
            }
        }
        Iterator<Map.Entry<BlockPos, long[]>> rit = RECENT.entrySet().iterator();
        while (rit.hasNext()) {
            if (now - rit.next().getValue()[1] > WINDOW_MS * 2) {
                rit.remove();
            }
        }
    }

    private static boolean isDisastersGame(MinecraftClient client) {
        if (!HyTrackConfig.disastersGateEnabled) return true;
        String game = DiscordRpcManager.currentGame;
        String mode = DiscordRpcManager.currentMode;
        if (game != null && game.toLowerCase().contains("disaster")) return true;
        if (mode != null && mode.equalsIgnoreCase("DISASTERS")) return true;
        try {
            if (client.world != null) {
                var sb = client.world.getScoreboard();
                if (sb != null) {
                    var obj = sb.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR);
                    if (obj != null) {
                        String title = obj.getDisplayName().getString().toLowerCase();
                        if (title.contains("disaster")) return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    private static boolean holdingDiamondShovel(MinecraftClient client) {
        if (client.player == null) return false;
        return client.player.getMainHandStack().isOf(Items.DIAMOND_SHOVEL);
    }

    public static void renderWorld(WorldRenderContext context) {
        if (!HyTrackConfig.useWorldSpaceRendering) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!HyTrackConfig.renderEnabled || !HyTrackConfig.disastersDigSiteEnabled || client.player == null || client.world == null) return;
        if (!isDisastersGame(client)) return;
        if (!holdingDiamondShovel(client)) return;

        Vec3d cameraPos = context.worldState().cameraRenderState.pos;
        var orientation = context.worldState().cameraRenderState.orientation;
        var matrices = context.matrices();
        float r = 0f, g = 1f, b = 0f;
        long now = System.currentTimeMillis();
        for (Map.Entry<BlockPos, Long> e : SITES.entrySet()) {
            if (now - e.getValue() > TTL_MS) continue;
            BlockPos pos = e.getKey();
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            Box rel = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            matrices.push();
            context.commandQueue().submitCustom(matrices, BoxEspRenderer.getLinesNoDepth(), (entry, vc) -> {
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.minY, rel.maxZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.maxZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.minY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.minZ, rel.maxX, rel.maxY, rel.maxZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.maxY, rel.maxZ, rel.minX, rel.maxY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.minY, rel.minZ, rel.minX, rel.maxY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.minZ, rel.maxX, rel.maxY, rel.minZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.maxX, rel.minY, rel.maxZ, rel.maxX, rel.maxY, rel.maxZ, r, g, b);
                BoxEspRenderer.drawLineWorld(entry, vc, rel.minX, rel.minY, rel.maxZ, rel.minX, rel.maxY, rel.maxZ, r, g, b);
            });
            matrices.pop();
        }
    }

    public static void render(DrawContext context, float tickDelta) {
        if (HyTrackConfig.useWorldSpaceRendering) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!HyTrackConfig.renderEnabled || !HyTrackConfig.disastersDigSiteEnabled || client.player == null || client.world == null) return;
        if (!isDisastersGame(client)) return;
        if (!holdingDiamondShovel(client)) return;

        Camera camera = client.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();
        Quaternionf worldToCamera = new Quaternionf(camera.getRotation()).conjugate();
        float tanHalfFov = ProjectionCapture.tanHalfFov();
        if (tanHalfFov <= 0.0001F) return;
        float focalLength = 1.0F / tanHalfFov;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        if (width <= 0 || height <= 0) return;
        float aspect = ProjectionCapture.aspect(width, height);

        long now = System.currentTimeMillis();
        for (Map.Entry<BlockPos, Long> e : SITES.entrySet()) {
            if (now - e.getValue() > TTL_MS) continue;
            BlockPos pos = e.getKey();
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
            BoxEspRenderer.drawBoxEdges(context, box, null, cameraPos, worldToCamera, tickDelta, 0xFF00FF00, focalLength, aspect, width, height);
        }
    }
}