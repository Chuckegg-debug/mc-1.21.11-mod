package com.chuckegg.hytrackhud;

import net.minecraft.client.MinecraftClient;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Stable facade for the clutch logic. The real implementation is loaded from
 * hot/clutch-impl.jar so /reloadmod can swap code changes without a 90s reboot.
 */
public final class ClutchAssist {

    private ClutchAssist() {}

    private static final String IMPL_CLASS = "com.chuckegg.hytrackhud.ClutchLogicImpl";
    private static final Path FALLBACK_DIR = Paths.get(
            "C:/Users/Timothy/.lunarclient/profiles/1.21/hytrack-hot"
    );

    private static ClutchLogic impl = null;
    private static URLClassLoader loader = null;
    private static Path loadedJar = null;
    private static boolean triedInitialLoad = false;

    public static synchronized String reload() {
        triedInitialLoad = true;
        try {
            Path jar = findHotJar();
            if (jar == null) {
                return "no clutch-impl jar found (run gradlew buildHot)";
            }
            if (jar.equals(loadedJar)) {
                return "already up to date (" + jar.getFileName() + ")";
            }
            URLClassLoader newLoader = new URLClassLoader(
                    new URL[]{jar.toUri().toURL()},
                    ClutchAssist.class.getClassLoader()
            );
            try {
                Class<?> clazz = Class.forName(IMPL_CLASS, true, newLoader);
                ClutchLogic newImpl = (ClutchLogic) clazz.getDeclaredConstructor().newInstance();
                newImpl.reset();
                URLClassLoader oldLoader = loader;
                impl = newImpl;
                loader = newLoader;
                loadedJar = jar;
                if (oldLoader != null) {
                    oldLoader.close();
                }
                return "loaded " + jar;
            } catch (Throwable t) {
                newLoader.close();
                throw t;
            }
        } catch (Throwable t) {
            DebugLog.log("clutch_assist", "hot reload failed: " + t);
            return "failed: " + t;
        }
    }

    private static Path findHotJar() {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.runDirectory != null) {
                Path p = newestJar(client.runDirectory.toPath().resolve("hytrack-hot"));
                if (p != null) {
                    return p;
                }
            }
        } catch (Throwable ignored) {}
        return newestJar(FALLBACK_DIR);
    }

    private static Path newestJar(Path dir) {
        if (!Files.isDirectory(dir)) {
            return null;
        }
        try (var stream = Files.list(dir)) {
            return stream
                    .filter(p -> p.getFileName().toString().startsWith("clutch-impl-")
                            && p.getFileName().toString().endsWith(".jar"))
                    .filter(Files::isRegularFile)
                    .max(java.util.Comparator.comparingLong(p -> {
                        try {
                            return Files.getLastModifiedTime(p).toMillis();
                        } catch (Exception e) {
                            return 0L;
                        }
                    }))
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private static ClutchLogic impl() {
        if (impl == null && !triedInitialLoad) {
            reload();
        }
        return impl;
    }

    public static void tick(MinecraftClient client) {
        ClutchLogic logic = impl();
        if (logic != null) {
            logic.tick(client);
        }
    }

    public static void onFrame(float deltaTicks) {
        ClutchLogic logic = impl();
        if (logic != null) {
            logic.onFrame(deltaTicks);
        }
    }

    public static void startTestAim(float yaw, float pitch, float durationTicks) {
        ClutchLogic logic = impl();
        if (logic != null) {
            logic.startTestAim(yaw, pitch, durationTicks);
        }
    }

    public static void stopTest(boolean restoreView) {
        ClutchLogic logic = impl();
        if (logic != null) {
            logic.stopTest(restoreView);
        }
    }

    public static boolean isActive() {
        ClutchLogic logic = impl();
        return logic != null && logic.isActive();
    }

    public static int getTicksActive() {
        ClutchLogic logic = impl();
        return logic != null ? logic.getTicksActive() : 0;
    }
}
