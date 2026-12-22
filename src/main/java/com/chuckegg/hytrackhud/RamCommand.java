package com.chuckegg.hytrackhud;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;
import java.lang.management.ThreadMXBean;
import java.util.List;
import java.util.Locale;

public final class RamCommand {
    private RamCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    ClientCommandManager.literal("ram")
                            .executes(ctx -> {
                                MinecraftClient client =
                                        ctx.getSource().getClient() != null
                                                ? ctx.getSource().getClient()
                                                : MinecraftClient.getInstance();
                                List<Text> lines = buildLines();
                                client.execute(() -> {
                                    if (client.player != null) {
                                        for (Text line : lines) {
                                            client.player.sendMessage(line, false);
                                        }
                                    }
                                });
                                return 0;
                            })
            );
        });
    }

    private static List<Text> buildLines() {
        java.util.List<Text> lines = new java.util.ArrayList<>();

        Runtime runtime = Runtime.getRuntime();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

        MemoryUsage heap = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeap = memoryBean.getNonHeapMemoryUsage();

        long heapUsed = heap.getUsed();
        long heapMax = heap.getMax();
        long heapCommitted = heap.getCommitted();
        long nonHeapUsed = nonHeap.getUsed();
        long nonHeapMax = nonHeap.getMax();
        long nonHeapCommitted = nonHeap.getCommitted();

        double heapPercent = heapMax > 0 ? (heapUsed * 100.0 / heapMax) : 0;
        double nonHeapPercent = nonHeapMax > 0 ? (nonHeapUsed * 100.0 / nonHeapMax) : 0;

        lines.add(Text.literal("§7=== Hytrack RAM Usage ==="));
        lines.add(Text.literal("§fHeap:       §e" + fmtBytes(heapUsed) + " §7/ §e" + fmtBytes(heapMax)
                + " §7(§e" + String.format(Locale.US, "%.1f", heapPercent) + "%§7 used, committed §e" + fmtBytes(heapCommitted) + "§7)"));
        lines.add(Text.literal("§fMetaspace:  §e" + fmtBytes(nonHeapUsed) + " §7/ §e" + fmtBytes(nonHeapMax)
                + " §7(§e" + String.format(Locale.US, "%.1f", nonHeapPercent) + "%§7 used, committed §e" + fmtBytes(nonHeapCommitted) + "§7)"));

        long totalUsed = heapUsed + nonHeapUsed;
        long totalMax = heapMax > 0 && nonHeapMax > 0 ? heapMax + nonHeapMax : heapMax;
        lines.add(Text.literal("§fTotal:      §e" + fmtBytes(totalUsed) + " §7/ §e" + fmtBytes(totalMax)
                + " §7(§e" + String.format(Locale.US, "%.1f", totalMax > 0 ? totalUsed * 100.0 / totalMax : 0) + "%§7)"));

        long maxMemory = runtime.maxMemory();
        long freeMemory = runtime.freeMemory();
        long totalMemory = runtime.totalMemory();
        lines.add(Text.literal("§fRuntime:    §e" + fmtBytes(totalMemory - freeMemory) + " §7used of §e" + fmtBytes(maxMemory)
                + " §7max (§e" + String.format(Locale.US, "%.1f", maxMemory > 0 ? (totalMemory - freeMemory) * 100.0 / maxMemory : 0) + "%§7)"));

        // GC info
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        long totalGcTime = 0;
        long totalGcCount = 0;
        for (GarbageCollectorMXBean gc : gcBeans) {
            totalGcTime += gc.getCollectionTime();
            totalGcCount += gc.getCollectionCount();
        }
        lines.add(Text.literal("§fGC:         §e" + totalGcCount + " §7collections, §e" + fmtMs(totalGcTime) + " §7total time"));

        // Threads
        int threadCount = threadBean.getThreadCount();
        int peakThreadCount = threadBean.getPeakThreadCount();
        long totalStarted = threadBean.getTotalStartedThreadCount();
        lines.add(Text.literal("§fThreads:    §e" + threadCount + " §7live (§e" + peakThreadCount + " §7peak, §e" + totalStarted + " §7started)"));

        // JVM uptime
        long uptime = runtimeBean.getUptime();
        lines.add(Text.literal("§fUptime:     §e" + fmtUptime(uptime)));

        lines.add(Text.literal("§7========================"));
        lines.add(Text.literal("§7Note: all mods share one JVM heap; per-mod breakdown is not available."));

        return lines;
    }

    private static String fmtBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double value = bytes / Math.pow(1024, exp);
        return String.format(Locale.US, "%.2f %s", value, units[exp]);
    }

    private static String fmtMs(long ms) {
        long s = ms / 1000;
        long m = s / 60;
        long h = m / 60;
        if (h > 0) return String.format(Locale.US, "%dh %dm %ds", h, m % 60, s % 60);
        if (m > 0) return String.format(Locale.US, "%dm %ds", m, s % 60);
        return String.format(Locale.US, "%ds", s);
    }

    private static String fmtUptime(long ms) {
        long s = ms / 1000;
        long m = s / 60;
        long h = m / 60;
        long d = h / 24;
        if (d > 0) return String.format(Locale.US, "%dd %dh %dm", d, h % 24, m % 60);
        if (h > 0) return String.format(Locale.US, "%dh %dm %ds", h, m % 60, s % 60);
        if (m > 0) return String.format(Locale.US, "%dm %ds", m, s % 60);
        return String.format(Locale.US, "%ds", s);
    }
}
