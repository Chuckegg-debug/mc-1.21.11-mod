package com.chuckegg.hytrackhud;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class StatsClient {
    public static final String BASE_URL = "http://127.0.0.1:8000/api/stats";
    private static final Map<String, Integer> CACHE = new LinkedHashMap<String, Integer>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > 200;
        }
    };
    private static final Map<String, Double> SUFFIX_CACHE = new LinkedHashMap<String, Double>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Double> eldest) {
            return size() > 200;
        }
    };
    private static final Map<String, Long> LAST_FETCH = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 200;
        }
    };
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    private StatsClient() {}

    public static Integer getCached(String ign) {
        return CACHE.get(ign.toLowerCase());
    }

    public static Double getCachedSuffix(String ign, String stat) {
        return SUFFIX_CACHE.get(ign.toLowerCase() + "|" + normalizeStat(stat));
    }

    public static String normalizeStat(String raw) {
        if (raw == null) return "";
        return raw.replace(" ", "").trim().toLowerCase();
    }

    public record Placeholder(int start, int end, String stat, int decimals) {}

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
                // format like "2f"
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
            Double val = SUFFIX_CACHE.get(lowerIgn + "|" + ph.stat());
            if (val == null) return null;
            if (val < 0) {
                sb.append("?");
            } else {
                sb.append(String.format(java.util.Locale.US, "%." + ph.decimals() + "f", val));
            }
            idx = ph.end() + 1;
        }
        sb.append(fmt, idx, fmt.length());
        return sb.toString();
    }

    public static void fetchAllAsync(String ign, String mode) {
        if (!HyTrackConfig.overlayEnabled) return;
        String key = ign.toLowerCase();
        if (key.startsWith("npc-")) return;
        List<String> needed = new ArrayList<>();
        String prefixStat = normalizeStat(HyTrackConfig.overlayStatName);
        if (!prefixStat.isEmpty() && !CACHE.containsKey(key)) needed.add(prefixStat);
        String fmt = HyTrackConfig.overlaySuffixFormat;
        if (fmt != null && !fmt.isEmpty()) {
            for (String s : suffixStats(fmt)) {
                String ck = key + "|" + s;
                if (!SUFFIX_CACHE.containsKey(ck)) needed.add(s);
            }
        }
        if (needed.isEmpty()) return;
        String dedupKey = key;
        long now = System.currentTimeMillis();
        Long last = LAST_FETCH.get(dedupKey);
        if (last != null && now - last < 15000) return;
        LAST_FETCH.put(dedupKey, now);
        // Also mark per-stat last fetch to prevent immediate refetch
        for (String s : needed) LAST_FETCH.put(key + "|" + s, now);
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
                                if (need.equals(prefixStat)) {
                                    CACHE.put(key, (int) Math.floor(d));
                                } else {
                                    SUFFIX_CACHE.put(key + "|" + need, d);
                                }
                            } else {
                                if (need.equals(prefixStat)) CACHE.put(key, -1);
                                else SUFFIX_CACHE.put(key + "|" + need, -1.0);
                            }
                        }
                    } else {
                        for (String need : needed) {
                            if (need.equals(prefixStat)) CACHE.put(key, -1);
                            else SUFFIX_CACHE.put(key + "|" + need, -1.0);
                        }
                    }
                } else {
                    for (String need : needed) {
                        if (need.equals(prefixStat)) CACHE.put(key, -1);
                        else SUFFIX_CACHE.put(key + "|" + need, -1.0);
                    }
                }
            } catch (Exception e) {
                DebugLog.log("player_count", "fetch combined failed for " + ign + ": " + e.getMessage());
                for (String need : needed) {
                    if (need.equals(prefixStat)) CACHE.put(key, -1);
                    else SUFFIX_CACHE.put(key + "|" + need, -1.0);
                }
            }
        });
    }

    public static void fetchSuffixAsync(String ign, String stat, String mode) {
        fetchAllAsync(ign, mode);
    }

    public static void fetchAsync(String ign, String stat, String mode) {
        fetchAllAsync(ign, mode);
    }

    public static String decorateTab(String ign, net.minecraft.text.Text original) {
        Integer stat = getCached(ign);
        if (stat == null) {
            fetchAsync(ign, HyTrackConfig.overlayStatName, HyTrackConfig.overlayApiMode);
            return null;
        }
        // [130] [MVP++] Chuckjoy -> "[130] " + original
        return "[" + stat + "] " + original.getString();
    }
}
