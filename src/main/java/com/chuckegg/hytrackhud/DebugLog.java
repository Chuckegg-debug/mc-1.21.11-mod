package com.chuckegg.hytrackhud;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DebugLog {

private static final Logger LOGGER =
        LogUtils.getLogger();

private static final Map<String, Long> LAST_LOGGED =
        new LinkedHashMap<String, Long>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                return size() > 200;
            }
        };

private DebugLog() {
}

public static void log(
        String key,
        String message
) {

    if (!HyTrackConfig.debugLogging) {
        return;
    }

    if (!HyTrackConfig.debugKeyEnabled(key)) {
        return;
    }

    long now =
            System.currentTimeMillis();

    Long last =
            LAST_LOGGED.get(key);

    if (last != null &&
            now - last < 2000L) {
        return;
    }

    LAST_LOGGED.put(key, now);

    LOGGER.info(
            "[HyTrack] [{}] {}",
            key,
            message
    );
}

}
