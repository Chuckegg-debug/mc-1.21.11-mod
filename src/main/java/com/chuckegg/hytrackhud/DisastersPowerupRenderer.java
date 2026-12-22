package com.chuckegg.hytrackhud;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class DisastersPowerupRenderer {

    private static final Map<UUID, Record> TRACKED = new LinkedHashMap<>();

    private static final class Record {
        Entity entity;
        String itemName;
        long startTime;
    }

    private DisastersPowerupRenderer() {}

    private static boolean isCleanArmorStand(ArmorStandEntity stand) {
        if (!stand.getOffHandStack().isEmpty()) return false;
        if (!stand.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) return false;
        if (!stand.getEquippedStack(EquipmentSlot.CHEST).isEmpty()) return false;
        if (!stand.getEquippedStack(EquipmentSlot.LEGS).isEmpty()) return false;
        if (!stand.getEquippedStack(EquipmentSlot.FEET).isEmpty()) return false;
        return !stand.getMainHandStack().isEmpty();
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

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            TRACKED.clear();
            return;
        }

        boolean enabled = HyTrackConfig.renderEnabled &&
                        (HyTrackConfig.disastersPowerupBoxEnabled || HyTrackConfig.disastersPowerupTimerEnabled || HyTrackConfig.disastersPowerupTracerEnabled) && isDisastersGame(client);

        if (!enabled) {
            TRACKED.clear();
            return;
        }

        Set<UUID> seen = new HashSet<>();
        long now = System.currentTimeMillis();

        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof ArmorStandEntity stand) || !isCleanArmorStand(stand)) continue;

            UUID uuid = stand.getUuid();
            seen.add(uuid);

            if (!TRACKED.containsKey(uuid)) {
                Record record = new Record();
                record.entity = stand;
                record.itemName = stand.getMainHandStack().getName().getString();
                record.startTime = now;
                TRACKED.put(uuid, record);
                DebugLog.log("disasters_powerup", "spawned: " + record.itemName);
            }
        }

        Iterator<Map.Entry<UUID, Record>> it = TRACKED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Record> entry = it.next();
            if (seen.contains(entry.getKey())) continue;

            Record record = entry.getValue();
            boolean collected = false;
            for (Entity e : client.world.getPlayers()) {
                if (e.squaredDistanceTo(record.entity) <= 4.0) {
                    collected = true;
                    break;
                }
            }

            if (!collected) {
                double seconds = (now - record.startTime) / 1000.0;
                DebugLog.log("disasters_powerup", "Powerup \"" + record.itemName + "\" despawned after " + String.format("%.1f", seconds) + "s");
            } else {
                DebugLog.log("disasters_powerup", "collected: " + record.itemName);
            }
            it.remove();
        }
    }

    public static void renderWorld(WorldRenderContext context) {
        if (!HyTrackConfig.useWorldSpaceRendering) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!HyTrackConfig.renderEnabled || client.player == null || client.world == null) return;

        Vec3d cameraPos = context.worldState().cameraRenderState.pos;
        var orientation = context.worldState().cameraRenderState.orientation;
        var matrices = context.matrices();
        for (Record record : TRACKED.values()) {
            Entity entity = record.entity;
            // Box (was missing in world mode)
            if (HyTrackConfig.disastersPowerupBoxEnabled) {
                Box box = new Box(entity.getX() - 1.6, entity.getY(), entity.getZ() - 0.6, entity.getX() - 0.4, entity.getY() + 2.5, entity.getZ() + 0.6);
                Box rel = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                int color = HyTrackConfig.getPowerupBoxOutline();
                float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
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
            if (HyTrackConfig.disastersPowerupTracerEnabled) {
                float tickDelta = client.getRenderTickCounter().getTickProgress(false);
                Vec3d eyeRaw = client.player.getLerpedPos(tickDelta).add(0, client.player.getEyeHeight(client.player.getPose()), 0).subtract(cameraPos);
                Vec3d forward = client.player.getRotationVec(tickDelta);
                final Vec3d eye = eyeRaw.add(forward.multiply(0.6));
                Vec3d target = new Vec3d(entity.getX() - 1.0, entity.getY() + 1.25, entity.getZ()).subtract(cameraPos);
                int tracerColor = HyTrackConfig.getPowerupTracerColor();
                float tr = ((tracerColor >> 16) & 255) / 255f, tg = ((tracerColor >> 8) & 255) / 255f, tb = (tracerColor & 255) / 255f;
                matrices.push();
                context.commandQueue().submitCustom(matrices, BoxEspRenderer.getLinesNoDepth(), (entry, vc) -> {
                    vc.vertex(entry, (float)eye.x, (float)eye.y, (float)eye.z).color(tr, tg, tb, 1.0f).light(15728880).normal(entry, (float)(eye.x-target.x), (float)(eye.y-target.y), (float)(eye.z-target.z)).lineWidth(2.0f);
                    vc.vertex(entry, (float)target.x, (float)target.y, (float)target.z).color(tr, tg, tb, 1.0f).light(15728880).normal(entry, (float)(eye.x-target.x), (float)(eye.y-target.y), (float)(eye.z-target.z)).lineWidth(2.0f);
                });
                matrices.pop();
            }
            if (!HyTrackConfig.disastersPowerupTimerEnabled) continue;
            String timer = String.format("%.1fs", (System.currentTimeMillis() - record.startTime) / 1000.0);
            int w = client.textRenderer.getWidth(timer);
            Vec3d labelPosWorld = new Vec3d(entity.getX() - 1.0, entity.getY() + entity.getHeight() + 2.0, entity.getZ());
            float dist = (float) labelPosWorld.distanceTo(cameraPos);
            float ws = 0.025f * (float) HyTrackConfig.disastersTimerScale * (dist / 10f + 0.5f);
            matrices.push();
            matrices.translate(labelPosWorld.x - cameraPos.x, labelPosWorld.y - cameraPos.y, labelPosWorld.z - cameraPos.z);
            matrices.multiply(orientation);
            matrices.scale(ws, -ws, ws);
            context.commandQueue().submitText(matrices, -w / 2.0f, -client.textRenderer.fontHeight, Text.of(timer).asOrderedText(), true, TextLayerType.SEE_THROUGH, LightmapTextureManager.MAX_LIGHT_COORDINATE, 0xFFFFFFFF, 0, 0);
            matrices.pop();
        }
    }

    public static void render(
        DrawContext context,
        float tickDelta
) {
    MinecraftClient client = MinecraftClient.getInstance();
    if (!HyTrackConfig.renderEnabled || client.player == null || client.world == null) return;

    Camera camera = client.gameRenderer.getCamera();
    Vec3d cameraPos = camera.getCameraPos();
    Quaternionf worldToCamera = new Quaternionf(camera.getRotation()).conjugate();
    float tanHalfFov = ProjectionCapture.tanHalfFov();
    if (tanHalfFov <= 0.0001F) return;

    int width = context.getScaledWindowWidth();
    int height = context.getScaledWindowHeight();
    float aspect = ProjectionCapture.aspect(width, height);

    for (Record record : TRACKED.values()) {
        Entity entity = record.entity;
        if (HyTrackConfig.disastersPowerupTracerEnabled) {
            Vec3d target = entity.getLerpedPos(tickDelta).add(-1.0, 1.25, 0);
            Vec3d eyeRaw = client.player.getLerpedPos(tickDelta).add(0, client.player.getEyeHeight(client.player.getPose()), 0);
            Vec3d eye = eyeRaw.add(client.player.getRotationVec(tickDelta).multiply(0.6));
            Vector3f from = BoxEspRenderer.toCamera(eye.x, eye.y, eye.z, cameraPos, worldToCamera);
            Vector3f to = BoxEspRenderer.toCamera(target.x, target.y, target.z, cameraPos, worldToCamera);
            float[] a = BoxEspRenderer.project(from, 1.0F / tanHalfFov, aspect, width, height);
            float[] b = BoxEspRenderer.project(to, 1.0F / tanHalfFov, aspect, width, height);
            if (a != null && b != null) {
                int col = 0xFF000000 | HyTrackConfig.getPowerupTracerColor();
                TracerRenderer.drawLine(context, a[0], a[1], b[0], b[1], col);
            }
        }
        
        // Box
        if (HyTrackConfig.disastersPowerupBoxEnabled) {
            Box box = new Box(entity.getX() - 1.6, entity.getY(), entity.getZ() - 0.6, entity.getX() - 0.4, entity.getY() + 2.5, entity.getZ() + 0.6);
            BoxEspRenderer.drawBoxEdges(context, box, entity, cameraPos, worldToCamera, tickDelta, 0xFF000000 | HyTrackConfig.getPowerupBoxOutline(), 1.0F / tanHalfFov, aspect, width, height);
        }

        // Timer
        if (HyTrackConfig.disastersPowerupTimerEnabled) {
            String timer = String.format("%.1fs", (System.currentTimeMillis() - record.startTime) / 1000.0);
            Vector3f camPos = BoxEspRenderer.toCamera(entity.getX() - 1.0, entity.getY() + entity.getHeight() + 2.0, entity.getZ(), cameraPos, worldToCamera);
            
            float[] screen = BoxEspRenderer.project(camPos, 1.0F / tanHalfFov, aspect, width, height);
            if (screen != null) {
                context.getMatrices().pushMatrix();
                context.drawText(client.textRenderer, timer, (int)(screen[0] - client.textRenderer.getWidth(timer) / 2), (int)screen[1], 0xFFFFFFFF, true);
                context.getMatrices().popMatrix();
            }
        }
    }
}
}
