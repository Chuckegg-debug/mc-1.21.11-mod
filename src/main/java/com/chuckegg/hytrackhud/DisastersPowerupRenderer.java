package com.chuckegg.hytrackhud;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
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

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            TRACKED.clear();
            return;
        }

        boolean enabled = HyTrackConfig.renderEnabled &&
                        (HyTrackConfig.disastersPowerupBoxEnabled || HyTrackConfig.disastersPowerupTimerEnabled);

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

    public static void render(DrawContext context, float tickDelta) {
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
            Vec3d pos = entity.getLerpedPos(tickDelta);
            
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
