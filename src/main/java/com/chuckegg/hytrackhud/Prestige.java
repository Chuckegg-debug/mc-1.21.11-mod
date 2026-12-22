package com.chuckegg.hytrackhud;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.text.Text;

public final class Prestige {
    private Prestige() {}

    public record Segment(int color, String text) {}

    private static final Map<Character, Integer> CODE_TO_COLOR = Map.ofEntries(
            Map.entry('0', 0xFF000000), Map.entry('1', 0xFF0000AA), Map.entry('2', 0xFF00AA00),
            Map.entry('3', 0xFF00AAAA), Map.entry('4', 0xFFAA0000), Map.entry('5', 0xFFAA00AA),
            Map.entry('6', 0xFFFFAA00), Map.entry('7', 0xFFAAAAAA), Map.entry('8', 0xFF555555),
            Map.entry('9', 0xFF5555FF), Map.entry('a', 0xFF55FF55), Map.entry('b', 0xFF55FFFF),
            Map.entry('c', 0xFFFF5555), Map.entry('d', 0xFFFF55FF), Map.entry('e', 0xFFFFFF55),
            Map.entry('f', 0xFFFFFFFF), Map.entry('r', 0xFFFFFFFF)
    );

    private static final int MAX_PATTERN_TIER = 4000;
    private static final int MAX_LEVEL = 9999;

    private static final Map<Integer, String> PATTERNS = Map.ofEntries(
            Map.entry(0, "&7[0\u2764]"),
            Map.entry(100, "&f[100\u2719]"),
            Map.entry(200, "&c[200\u272B]"),
            Map.entry(300, "&6[300\u2708]"),
            Map.entry(400, "&e[400\u2720]"),
            Map.entry(500, "&a[500\u2659]"),
            Map.entry(600, "&3[600\u26A1]"),
            Map.entry(700, "&5[700\u2720]"),
            Map.entry(800, "&d[800\u270F]"),
            Map.entry(900, "&c[&69&e0&a0&b\u270F&d]"),
            Map.entry(1000, "&0[&f1000\u262F&0]"),
            Map.entry(1100, "&0[&81100\u2603\uFE0F&0]"),
            Map.entry(1200, "&0[&c1200\u2724&0]"),
            Map.entry(1300, "&0[&61300\u2724&0]"),
            Map.entry(1400, "&0[&e1400\u266B&0]"),
            Map.entry(1500, "&0[&a1500\u265A&0]"),
            Map.entry(1600, "&0[&31600\u2749&0]"),
            Map.entry(1700, "&0[&51700\u03A3&0]"),
            Map.entry(1800, "&0[&d1800\u2716&0]"),
            Map.entry(1900, "&c[&61&e9&a0&30&5\u2716&d]"),
            Map.entry(2000, "&0[2&80&700&f\u2741]"),
            Map.entry(2100, "&f[2&710&80&0\u271A]"),
            Map.entry(2200, "&f[2&e20&60&c\u272F]"),
            Map.entry(2300, "&c[2&630&e0&a\u2706]"),
            Map.entry(2400, "&b[2&340&50&d\u2765]"),
            Map.entry(2500, "&f[2&a500&2\u263E\u22C6\u207A]"),
            Map.entry(2600, "&f[2&b60&30&9\u269C&1]"),
            Map.entry(2700, "&f[2&d700&5\u2726]"),
            Map.entry(2800, "&c[2&480&50&d\u2709]"),
            Map.entry(2900, "&d[&52&39&a0&e0&6\u2709&c]"),
            Map.entry(3000, "&f[&03&80&00&80&0\u2763&f]"),
            Map.entry(3100, "&0[&f3&71&f0&70&f\u2763&0]"),
            Map.entry(3200, "&0[&c3&42&c0&40&c\u272E&0]"),
            Map.entry(3300, "&0[&63&c3&60&c0&6\u273F&0]"),
            Map.entry(3400, "&0[&e3&64&e0&60&e\u2732&0]"),
            Map.entry(3500, "&0[&a3&25&a0&20&a\u2742&0]"),
            Map.entry(3600, "&0[&33&16&30&10&3\u0192&0]"),
            Map.entry(3700, "&0[&d3&57&d0&50&d$&0]"),
            Map.entry(3800, "&0[&53&48&50&40&5\u22DA\u22DA&0]"),
            Map.entry(3900, "&4[&63&e9&20&10&5\u03A6&d]"),
            Map.entry(4000, "&0[4&80&70&80&0\u270C]")
    );

    private static final String[] ICONS = {
            "\u2764", "\u2719", "\u272B", "\u2708", "\u2720", "\u2659", "\u26A1", "\u2622", "\u270F", "\u262F",
            "\u2603\uFE0F", "\u06DE", "\u2724", "\u266B", "\u265A", "\u2749", "\u03A3", "\uFFE1", "\u2716", "\u2741",
            "\u271A", "\u272F", "\u2706", "\u2765", "\u263E\u22C6\u207A", "\u269C", "\u2726", "\u269D", "\u2709", "\u30C4",
            "\u2763", "\u272E", "\u273F", "\u2732", "\u2742", "\u0192", "$", "\u22DA\u22DA", "\u03A6", "\u270C"
    };

    private static final Pattern CODE_RE = Pattern.compile("&[0-9a-fA-F]");

    public static int tierForLevel(int level) {
        if (level < 0) throw new IllegalArgumentException("level must be >= 0");
        if (level > MAX_LEVEL) throw new IllegalArgumentException("level must be <= " + MAX_LEVEL);
        return Math.min(level / 100 * 100, MAX_PATTERN_TIER);
    }

    public static String substitute(String pattern, int tier, int level) {
        String levelStr = String.valueOf(level);
        String[] parts = pattern.split("(?<=&[0-9a-fA-F])|(?=&[0-9a-fA-F])", -1);
        // Fallback simple: split keeping codes
        List<String> split = new ArrayList<>();
        int i = 0;
        StringBuilder cur = new StringBuilder();
        while (i < pattern.length()) {
            if (pattern.charAt(i) == '&' && i + 1 < pattern.length() && Character.digit(pattern.charAt(i+1), 16) != -1 || (i+1 < pattern.length() && "rR".indexOf(pattern.charAt(i+1))>=0)) {
                if (cur.length() > 0) { split.add(cur.toString()); cur = new StringBuilder(); }
                split.add(pattern.substring(i, i+2));
                i += 2;
            } else { cur.append(pattern.charAt(i)); i++; }
        }
        if (cur.length() > 0) split.add(cur.toString());
        List<int[]> digitPos = new ArrayList<>();
        StringBuilder foundSb = new StringBuilder();
        for (int pi = 0; pi < split.size(); pi++) {
            String part = split.get(pi);
            if (CODE_RE.matcher(part).matches()) continue;
            for (int ci = 0; ci < part.length(); ci++) {
                char ch = part.charAt(ci);
                if (ch >= '0' && ch <= '9') { digitPos.add(new int[]{pi, ci}); foundSb.append(ch); }
            }
        }
        String found = foundSb.toString();
        if (found.equals(String.valueOf(tier)) && found.length() == levelStr.length()) {
            for (int idx = 0; idx < digitPos.size(); idx++) {
                int[] p = digitPos.get(idx);
                String part = split.get(p[0]);
                char ch = levelStr.charAt(idx);
                split.set(p[0], part.substring(0, p[1]) + ch + part.substring(p[1]+1));
            }
            return String.join("", split);
        }
        // Fallback tier 0 single run
        List<Integer> runParts = new ArrayList<>();
        for (int pi = 0; pi < split.size(); pi++) {
            if (CODE_RE.matcher(split.get(pi)).matches()) continue;
            if (split.get(pi).matches(".*[0-9].*")) runParts.add(pi);
        }
        if (runParts.size() == 1) {
            int pi = runParts.get(0);
            split.set(pi, split.get(pi).replaceFirst("[0-9]+", levelStr));
            return String.join("", split);
        }
        throw new IllegalArgumentException("cannot fit level " + level + " into pattern " + pattern);
    }

    public static List<Segment> parseSegments(String formatted) {
        List<Segment> segs = new ArrayList<>();
        int cur = CODE_TO_COLOR.getOrDefault('f', 0xFFFFFFFF);
        StringBuilder buf = new StringBuilder();
        for (int idx = 0; idx < formatted.length();) {
            char ch = formatted.charAt(idx);
            if (ch == '&' && idx + 1 < formatted.length()) {
                char code = Character.toLowerCase(formatted.charAt(idx+1));
                if (CODE_TO_COLOR.containsKey(code)) {
                    if (buf.length() > 0) { segs.add(new Segment(cur, buf.toString())); buf = new StringBuilder(); }
                    cur = CODE_TO_COLOR.get(code);
                    idx += 2;
                    continue;
                }
            }
            buf.append(ch);
            idx++;
        }
        if (buf.length() > 0) segs.add(new Segment(cur, buf.toString()));
        return segs;
    }

    public static String patternIcon(String pattern) {
        String text = CODE_RE.matcher(pattern).replaceAll("");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (!(ch >= '0' && ch <= '9') && ch != '[' && ch != ']') sb.append(ch);
        }
        return sb.toString();
    }

    public static String iconForLevel(int level) {
        if (level >= 700 && level <= 899) return "\u2622";
        int idx = level / 100;
        if (level >= 900) idx -= 1;
        if (idx >= 0 && idx < ICONS.length) return ICONS[idx];
        return null;
    }

    public static List<Segment> prefixSegments(int level) {
        int tier = tierForLevel(level);
        String pattern = PATTERNS.get(tier);
        if (pattern == null) return List.of(new Segment(0xFFFFFFFF, "[" + level + "]"));
        String formatted = substitute(pattern, tier, level);
        String patIcon = patternIcon(pattern);
        String icon = iconForLevel(level);
        if (icon == null) icon = patIcon;
        else if (!patIcon.isEmpty() && !patIcon.equals(icon)) {
            formatted = formatted.replace(patIcon, icon);
        }
        return parseSegments(formatted);
    }

    public static net.minecraft.text.MutableText prefixText(int level) {
        net.minecraft.text.MutableText out = Text.empty();
        for (Segment seg : prefixSegments(level)) {
            out.append(Text.literal(seg.text()).withColor(seg.color()));
        }
        out.append(Text.literal(" "));
        return out;
    }
}
