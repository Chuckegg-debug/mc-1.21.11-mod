package com.chuckegg.hytrackhud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class StatsClient {
    public static final String BASE_URL = "http://127.0.0.1:8000/api/stats";
    private static final int MAX_CACHE_ENTRIES = 2000;
    private static final long RETRY_COOLDOWN_MS = 15_000L;
    private static final Set<String> IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, Long> LAST_ATTEMPT = new ConcurrentHashMap<>();

    private static final Map<String, Integer> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Integer>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            });
    private static final Map<String, Double> SUFFIX_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Double>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Double> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            });
    /** Cached Murder Mystery prefix segments per ign, keyed by lowercase ign. */
    private static final Map<String, List<PrefixSegment>> MURDER_PREFIX_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, List<PrefixSegment>>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, List<PrefixSegment>> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            });
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    private StatsClient() {}

    public static Integer getCached(String ign, String statName) {
        return CACHE.get(ign.toLowerCase() + "|" + normalizeStat(statName));
    }

    public static Double getCachedSuffix(String ign, String stat) {
        return SUFFIX_CACHE.get(ign.toLowerCase() + "|" + normalizeStat(stat));
    }

    public static List<PrefixSegment> getCachedMurderPrefix(String ign) {
        return MURDER_PREFIX_CACHE.get(ign.toLowerCase());
    }

    public static String normalizeStat(String raw) {
        if (raw == null) return "";
        return raw.replace(" ", "").trim().toLowerCase();
    }

    public record Placeholder(int start, int end, String stat, int decimals) {}

    /** One segment of a Murder Mystery prefix from /api/stats "murder_prefix". */
    public record PrefixSegment(String text, String colorHex, boolean underline) {}


    public static List<Placeholder> parseSuffixFormat(String fmt) {
        List<Placeholder> out = new ArrayList<>();
        if (fmt == null || fmt.isEmpty()) return out;
        int i = 0;
        while (i < fmt.length()) {
            int open = fmt.indexOf('{', i);
            if (open < 0) break;
            int close = fmt.indexOf('}', open);
            if (close < 0) break;
            String inside = fmt.substring(open + 1, close).trim();
            String statPart = inside;
            int decimals = 0;
            int colon = inside.lastIndexOf(':');
            if (colon >= 0) {
                String fmtPart = inside.substring(colon + 1).trim().toLowerCase();
                int d = 0;
                StringBuilder num = new StringBuilder();
                for (int j = 0; j < fmtPart.length(); j++) {
                    char c = fmtPart.charAt(j);
                    if (c >= '0' && c <= '9') num.append(c);
                }
                if (num.length() > 0) {
                    try { decimals = Integer.parseInt(num.toString()); } catch (Exception ignored) {}
                }
                statPart = inside.substring(0, colon).trim();
            }
            String norm = normalizeStat(statPart);
            if (!norm.isEmpty()) out.add(new Placeholder(open, close, norm, decimals));
            i = close + 1;
        }
        return out;
    }

    public static java.util.Set<String> suffixStats(String fmt) {
        java.util.Set<String> set = new java.util.LinkedHashSet<>();
        for (Placeholder p : parseSuffixFormat(fmt)) set.add(p.stat());
        return set;
    }

    public static String buildSuffix(String ign, String fmt) {
        if (fmt == null || fmt.isEmpty()) return "";
        List<Placeholder> phs = parseSuffixFormat(fmt);
        if (phs.isEmpty()) return fmt;
        StringBuilder sb = new StringBuilder();
        int idx = 0;
        String lowerIgn = ign.toLowerCase();
        for (Placeholder ph : phs) {
            sb.append(fmt, idx, ph.start());
            String cacheKey = lowerIgn + "|" + ph.stat();
            Double val = SUFFIX_CACHE.get(cacheKey);
            // If not in suffix cache, check main cache (stat may have been fetched under different name)
            if (val == null) {
                Integer ival = CACHE.get(cacheKey);
                if (ival != null) val = ival.doubleValue();
            }
            if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_render")) {
                com.chuckegg.hytrackhud.DebugLog.log(
                        "overlay_debug_render",
                        "buildSuffix ign=" + ign + " stat=" + ph.stat() + " cacheKey=" + cacheKey + " cachedVal=" + val
                );
            }
            if (val == null) {
                com.chuckegg.hytrackhud.DebugLog.log(
                        "overlay_debug_render",
                        "buildSuffix ign=" + ign + " stat=" + ph.stat() + " CACHE MISS, returning null"
                );
                return null;
            }
            if (val < 0) {
                sb.append("?");
            } else {
                sb.append(String.format(java.util.Locale.US, "%." + ph.decimals() + "f", val));
            }
            idx = ph.end() + 1;
        }
        String result = sb.append(fmt, idx, fmt.length()).toString();
        if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_render")) {
            com.chuckegg.hytrackhud.DebugLog.log(
                    "overlay_debug_render",
                    "buildSuffix ign=" + ign + " fmt=" + fmt + " RESULT=\"" + result + "\""
            );
        }
        return result;
    }

    public static void fetchAllAsync(String ign, String statName, String suffixFormat, String mode) {
        if (!HyTrackConfig.overlayEnabled) return;
        String key = ign.toLowerCase();
        if (key.startsWith("npc-")) return;
        List<String> needed = new ArrayList<>();
        String prefixStat = normalizeStat(statName);
        boolean isMurderPrefix = "murdermystery.prefix".equals(prefixStat);
        if (isMurderPrefix) {
            // murdermystery.prefix is NOT a real stat key - do not add it to needed.
            // The API computes murder_prefix server-side and returns it under the
            // top-level "murder_prefix" key. We only need the murder stats so the
            // API can compute it.
            if (!MURDER_PREFIX_CACHE.containsKey(key)) {
                needed.add(normalizeStat("murdermystery.kills_MURDER_CLASSIC"));
                needed.add(normalizeStat("murdermystery.wins_MURDER_CLASSIC"));
                needed.add(normalizeStat("murdermystery.kills_MURDER_ASSASSINS"));
                needed.add(normalizeStat("murdermystery.kills_MURDER_INFECTION"));
                needed.add(normalizeStat("murdermystery.wins_MURDER_INFECTION"));
            }
        } else if (!prefixStat.isEmpty() && !CACHE.containsKey(key + "|" + prefixStat)) {
            needed.add(prefixStat);
        }
        String fmt = suffixFormat;
        if (fmt != null && !fmt.isEmpty()) {
            for (String s : suffixStats(fmt)) {
                String ck = key + "|" + s;
                if (!SUFFIX_CACHE.containsKey(ck) && !needed.contains(s)) needed.add(s);
            }
        }
        if (needed.isEmpty()) return;
        String requestKey = key + "|" + mode + "|" + prefixStat + "|" + (fmt == null ? "" : fmt);
        long now = System.currentTimeMillis();
        Long last = LAST_ATTEMPT.get(requestKey);
        if (last != null && now - last < RETRY_COOLDOWN_MS) return;
        if (!IN_FLIGHT.add(requestKey)) return;
        LAST_ATTEMPT.put(requestKey, now);
        DebugLog.log("player_count", "fetch combined start " + ign + " stats=" + String.join(",", needed));
        String joined = String.join(",", needed);
        Thread.ofVirtual().start(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .header("X-Player-Ign", ign)
                        .header("X-Api-Mode", mode)
                        .header("X-Stat", joined)
                        .build();
                HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
                DebugLog.log("player_count", "fetch combined " + ign + " code=" + res.statusCode());
                if (res.statusCode() == 200) {
                    var json = JsonParser.parseString(res.body()).getAsJsonObject();
                    JsonElement stats = json.get("stats");
                    if (stats != null && stats.isJsonObject()) {
                        var obj = stats.getAsJsonObject();
                        for (String need : needed) {
                            JsonElement val = obj.get(need);
                            if (val == null) {
                                for (var e : obj.entrySet()) {
                                    if (normalizeStat(e.getKey()).equals(need)) { val = e.getValue(); break; }
                                }
                            }
                            if (val != null && !val.isJsonNull()) {
                                double d = val.getAsDouble();
                                if (!isMurderPrefix && need.equals(prefixStat)) {
                                    CACHE.put(key + "|" + prefixStat, (int) Math.floor(d));
                                    if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                                        com.chuckegg.hytrackhud.DebugLog.log(
                                                "overlay_debug_fetch",
                                                "fetch ign=" + ign + " stat=" + need + " -> API returned " + d + " cached in CACHE"
                                        );
                                    }
                                }
                                SUFFIX_CACHE.put(key + "|" + need, d);
                                if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                                    com.chuckegg.hytrackhud.DebugLog.log(
                                            "overlay_debug_fetch",
                                            "fetch ign=" + ign + " stat=" + need + " -> API returned " + d + " cached in SUFFIX_CACHE"
                                    );
                                }
                            } else {
                                if (!isMurderPrefix && need.equals(prefixStat)) {
                                    CACHE.put(key + "|" + prefixStat, -1);
                                }
                                SUFFIX_CACHE.put(key + "|" + need, -1.0);
                                if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                                    com.chuckegg.hytrackhud.DebugLog.log(
                                            "overlay_debug_fetch",
                                            "fetch ign=" + ign + " stat=" + need + " -> API returned null/absent, cached as -1"
                                    );
                                }
                            }
                        }
                    } else {
                        for (String need : needed) {
                            if (!isMurderPrefix && need.equals(prefixStat)) CACHE.put(key + "|" + prefixStat, -1);
                            else SUFFIX_CACHE.put(key + "|" + need, -1.0);
                        }
                    }
                    // Parse Murder Mystery prefix from the /api/stats response.
                    if (isMurderPrefix) {
                        JsonElement prefixEl = json.get("murder_prefix");
                        if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                            com.chuckegg.hytrackhud.DebugLog.log(
                                    "overlay_debug_fetch",
                                    "fetch ign=" + ign + " stat=murdermystery.prefix -> API response has murder_prefix=" + (prefixEl != null ? prefixEl.toString() : "null")
                            );
                        }
                        if (prefixEl != null && prefixEl.isJsonArray() && !prefixEl.getAsJsonArray().isEmpty()) {
                            List<PrefixSegment> segments = new ArrayList<>();
                            for (JsonElement el : prefixEl.getAsJsonArray()) {
                                JsonObject seg = el.getAsJsonObject();
                                String text = seg.get("text").getAsString();
                                String hex = seg.has("color") && !seg.get("color").isJsonNull()
                                        ? seg.get("color").getAsString() : "#AAAAAA";
                                boolean underline = seg.has("underline") && seg.get("underline").getAsBoolean();
                                segments.add(new PrefixSegment(text, hex, underline));
                            }
                            MURDER_PREFIX_CACHE.put(key, segments);
                            if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                                com.chuckegg.hytrackhud.DebugLog.log(
                                        "overlay_debug_fetch",
                                        "fetch ign=" + ign + " stat=murdermystery.prefix -> parsed " + segments.size() + " prefix segments"
                                    );
                            }
                        } else {
                            MURDER_PREFIX_CACHE.put(key, List.of());
                            if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                                com.chuckegg.hytrackhud.DebugLog.log(
                                        "overlay_debug_fetch",
                                        "fetch ign=" + ign + " stat=murdermystery.prefix -> API returned empty/null murder_prefix"
                                    );
                            }
                        }
                    }
                } else {
                    // Non-200: cache -1 so we don't retry forever.
                    for (String need : needed) {
                        if (!isMurderPrefix && need.equals(prefixStat)) CACHE.put(key + "|" + prefixStat, -1);
                        SUFFIX_CACHE.put(key + "|" + need, -1.0);
                    }
                    if (isMurderPrefix) {
                        MURDER_PREFIX_CACHE.put(key, List.of());
                        if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                            com.chuckegg.hytrackhud.DebugLog.log(
                                    "overlay_debug_fetch",
                                    "fetch ign=" + ign + " stat=murdermystery.prefix -> non-200, cached empty MURDER_PREFIX_CACHE"
                            );
                        }
                    }
                    if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug")) {
                        com.chuckegg.hytrackhud.DebugLog.log(
                                "overlay_debug",
                                "fetch ign=" + ign + " stat=" + prefixStat + " -> API returned non-200 status, cached as -1, no retry"
                        );
                    }
                }
            } catch (Exception e) {
                DebugLog.log("player_count", "fetch combined failed for " + ign + ": " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
                // Exception: treat as permanent failure, cache -1 so we don't retry forever.
                for (String need : needed) {
                    if (!isMurderPrefix && need.equals(prefixStat)) CACHE.put(key + "|" + prefixStat, -1);
                    SUFFIX_CACHE.put(key + "|" + need, -1.0);
                }
                if (isMurderPrefix) {
                    MURDER_PREFIX_CACHE.put(key, List.of());
                    if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
                        com.chuckegg.hytrackhud.DebugLog.log(
                                "overlay_debug_fetch",
                                "fetch ign=" + ign + " stat=murdermystery.prefix -> EXCEPTION, cached empty MURDER_PREFIX_CACHE"
                        );
                    }
                }
                if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug")) {
                    com.chuckegg.hytrackhud.DebugLog.log(
                            "overlay_debug",
                            "fetch ign=" + ign + " stat=" + prefixStat + " -> EXCEPTION: " + e.getMessage() + ", cached as -1, no retry"
                    );
                }
            } finally {
                IN_FLIGHT.remove(requestKey);
            }
        });
    }

    public static void fetchSuffixAsync(String ign, String stat, String suffixFormat, String mode) {
        if (com.chuckegg.hytrackhud.HyTrackConfig.debugLogging && com.chuckegg.hytrackhud.HyTrackConfig.debugKeyEnabled("overlay_debug_fetch")) {
            com.chuckegg.hytrackhud.DebugLog.log(
                    "overlay_debug_fetch",
                    "fetchSuffix ign=" + ign + " stat=" + stat + " fmt=" + suffixFormat
            );
        }
        fetchAllAsync(ign, stat, suffixFormat, mode);
    }

    public static void fetchAsync(String ign, String stat, String suffixFormat, String mode) {
        fetchAllAsync(ign, stat, suffixFormat, mode);
    }

    public static String decorateTab(String ign, net.minecraft.text.Text original) {
        Integer stat = getCached(ign, HyTrackConfig.overlayStatName);
        if (stat == null) {
            fetchAsync(ign, HyTrackConfig.overlayStatName, HyTrackConfig.overlaySuffixFormat, HyTrackConfig.overlayApiMode);
            return null;
        }
        // [130] [MVP++] Chuckjoy -> "[130] " + original
        return "[" + stat + "] " + original.getString();
    }

    public static String dumpCache(String ign) {
        String key = ign.toLowerCase();
        StringBuilder sb = new StringBuilder();
        sb.append("CACHE:").append("\n");
        for (Map.Entry<String, Integer> entry : CACHE.entrySet()) {
            if (entry.getKey().startsWith(key + "|")) {
                sb.append("  CACHE ").append(entry.getKey()).append(" = ").append(entry.getValue()).append("\n");
            }
        }
        sb.append("SUFFIX_CACHE:").append("\n");
        for (Map.Entry<String, Double> entry : SUFFIX_CACHE.entrySet()) {
            if (entry.getKey().startsWith(key + "|")) {
                sb.append("  SUFFIX ").append(entry.getKey()).append(" = ").append(entry.getValue()).append("\n");
            }
        }
        sb.append("MURDER_PREFIX_CACHE:").append("\n");
        List<PrefixSegment> segments = MURDER_PREFIX_CACHE.get(key);
        if (segments == null || segments.isEmpty()) {
            sb.append("  (empty)").append("\n");
        } else {
            for (PrefixSegment seg : segments) {
                sb.append("  PREFIX text=").append(seg.text()).append(" color=").append(seg.colorHex()).append(" underline=").append(seg.underline()).append("\n");
            }
        }
        return sb.toString();
    }
}
