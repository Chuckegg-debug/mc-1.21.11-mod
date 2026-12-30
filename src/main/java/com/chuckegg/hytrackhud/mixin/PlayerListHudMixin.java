package com.chuckegg.hytrackhud.mixin;

import com.chuckegg.hytrackhud.DebugLog;
import com.chuckegg.hytrackhud.MurdererFinder;
import com.chuckegg.hytrackhud.StatsClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class PlayerListHudMixin {

		@Inject(
			method = "getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;",
			at = @At("RETURN"),
			cancellable = true
	)
	private void hytrack$decorateName(
			PlayerListEntry entry,
			CallbackInfoReturnable<Text> cir
	) {

		Text original = cir.getReturnValue();

		if (original == null) {
			return;
		}

		Text decorated =
				MurdererFinder.decorateTabName(
						entry.getProfile().name(),
						original
				);

		String ign = entry.getProfile() != null && entry.getProfile().name() != null ? entry.getProfile().name() : null;
		if (ign != null) {
			String currentMode = com.chuckegg.hytrackhud.HyTrackConfig.getCurrentGamemode();
			String statName = com.chuckegg.hytrackhud.HyTrackConfig.overlayStatName;
			String fmt = com.chuckegg.hytrackhud.HyTrackConfig.overlaySuffixFormat;
			if (currentMode != null) {
				var pgPrefixMap = com.chuckegg.hytrackhud.HyTrackConfig.overlayPerGamePrefix;
				var pgSuffixMap = com.chuckegg.hytrackhud.HyTrackConfig.overlayPerGameSuffix;
				if (pgPrefixMap.containsKey(currentMode)) {
					statName = pgPrefixMap.get(currentMode);
				}
				if (pgSuffixMap.containsKey(currentMode)) {
					fmt = pgSuffixMap.get(currentMode);
				}
			}
			String prefixStat = com.chuckegg.hytrackhud.StatsClient.normalizeStat(statName);
			com.chuckegg.hytrackhud.DebugLog.log(
					"overlay_debug_render",
					"render ign=" + ign + " gamemode=" + (currentMode == null ? "null" : currentMode) +
							" statName=" + statName + " prefixStat=" + prefixStat +
							" suffixFmt=" + fmt
			);

			if (prefixStat.isEmpty()) {
				if (fmt != null && !fmt.isEmpty()) {
					String suffix = StatsClient.buildSuffix(ign, fmt);
					if (suffix != null) {
						decorated = decorated.copy().append(Text.literal(" " + suffix));
					}
				}
			} else if ("murdermystery.prefix".equals(prefixStat)) {
				String manualPrefix = com.chuckegg.hytrackhud.AddPrefixCommand.MANUAL_PREFIXES.get(ign.toLowerCase());
				if (manualPrefix != null && !manualPrefix.isEmpty()) {
					com.chuckegg.hytrackhud.DebugLog.log(
							"overlay_debug_render",
							"render ign=" + ign + " statName=" + statName + " -> USING MANUAL PREFIX: " + manualPrefix
					);
					net.minecraft.text.MutableText prefix = net.minecraft.text.Text.literal(manualPrefix);
					decorated = prefix.append(decorated);
					if (fmt != null && !fmt.isEmpty()) {
						String suffix = StatsClient.buildSuffix(ign, fmt);
						if (suffix != null) {
							decorated = decorated.copy().append(Text.literal(" " + suffix));
						}
					}
				} else {
					java.util.List<com.chuckegg.hytrackhud.StatsClient.PrefixSegment> segments =
							com.chuckegg.hytrackhud.StatsClient.getCachedMurderPrefix(ign);
					if (segments == null) {
						com.chuckegg.hytrackhud.DebugLog.log(
								"overlay_debug_render",
								"render ign=" + ign + " statName=" + statName + " -> MURDER_PREFIX_CACHE MISS (waiting for prefetch)"
						);
					} else if (segments.isEmpty()) {
						com.chuckegg.hytrackhud.DebugLog.log(
								"overlay_debug_render",
								"render ign=" + ign + " statName=" + statName + " -> MURDER_PREFIX_CACHE EMPTY (no prefix cosmetics)"
						);
					} else {
						com.chuckegg.hytrackhud.DebugLog.log(
								"overlay_debug_render",
								"render ign=" + ign + " statName=" + statName + " -> MURDER_PREFIX_CACHE HIT, segments=" + segments.size()
						);
						StringBuilder sb = new StringBuilder();
						for (com.chuckegg.hytrackhud.StatsClient.PrefixSegment seg : segments) {
							String code = hexToColorCode(seg.colorHex());
							sb.append('&').append(code);
							if (seg.underline()) sb.append('&').append('n');
							sb.append(seg.text());
						}
						sb.append(' ');
						String prefixStr = sb.toString().replace('&', '\u00A7');
						net.minecraft.text.MutableText prefix = net.minecraft.text.Text.literal(prefixStr);
						decorated = prefix.append(decorated);
					}
					if (fmt != null && !fmt.isEmpty()) {
						String suffix = StatsClient.buildSuffix(ign, fmt);
						if (suffix != null) {
							decorated = decorated.copy().append(Text.literal(" " + suffix));
						}
					}
				}
			} else {
				Integer stat = StatsClient.getCached(ign, statName);
				if (stat == null) {
					com.chuckegg.hytrackhud.DebugLog.log(
							"overlay_debug_render",
							"render ign=" + ign + " statName=" + statName + " -> CACHE MISS (waiting for prefetch)"
					);
				} else if (stat >= 0) {
					com.chuckegg.hytrackhud.DebugLog.log(
							"overlay_debug_render",
							"render ign=" + ign + " statName=" + statName + " -> CACHE HIT=" + stat + " rendering prefix"
					);
					decorated = com.chuckegg.hytrackhud.Prestige.prefixText(stat).append(decorated);
				} else {
					com.chuckegg.hytrackhud.DebugLog.log(
							"overlay_debug_render",
							"render ign=" + ign + " statName=" + statName + " -> CACHE HIT=" + stat + " (negative, hiding prefix)"
					);
				}
				if (fmt != null && !fmt.isEmpty()) {
					String suffix = StatsClient.buildSuffix(ign, fmt);
					if (suffix != null) {
						decorated = decorated.copy().append(Text.literal(" " + suffix));
					}
				}
			}
		}

		if (decorated != original) {
			com.chuckegg.hytrackhud.DebugLog.log(
					"overlay_debug_render",
					"render ign=" + ign + " -> SETTING tablist name: " + decorated.getString()
			);
			cir.setReturnValue(decorated);
		} else {
			com.chuckegg.hytrackhud.DebugLog.log(
					"overlay_debug_render",
					"render ign=" + ign + " -> decorated == original, NOT changing tablist name"
			);
		}
	}


	/** Map a hex color (#RRGGBB) to the nearest Minecraft & color code. */
	private static String hexToColorCode(String hex) {
		if (hex == null) return "f";
		if (hex.startsWith("#")) hex = hex.substring(1);
		if (hex.length() < 6) return "f";
		hex = hex.toLowerCase();
		switch (hex) {
			case "000000": return "0";
			case "0000aa": return "1";
			case "00aa00": return "2";
			case "00aaaa": return "3";
			case "aa0000": return "4";
			case "aa00aa": return "5";
			case "ffaa00": return "6";
			case "aaaaaa": return "7";
			case "555555": return "8";
			case "5555ff": return "9";
			case "55ff55": return "a";
			case "55ffff": return "b";
			case "ff5555": return "c";
			case "ff55ff": return "d";
			case "ffff55": return "e";
			case "ffffff": return "f";
		}
		int r = Integer.parseInt(hex.substring(0, 2), 16);
		int g = Integer.parseInt(hex.substring(2, 4), 16);
		int b = Integer.parseInt(hex.substring(4, 6), 16);
		String bestCode = "f";
		int bestDist = Integer.MAX_VALUE;
		int[][] table = {
				{0, 0, 0, 0},
				{0, 0, 170, 1},
				{0, 170, 0, 2},
				{0, 170, 170, 3},
				{170, 0, 0, 4},
				{170, 0, 170, 5},
				{255, 170, 0, 6},
				{170, 170, 170, 7},
				{85, 85, 85, 8},
				{85, 85, 255, 9},
				{85, 255, 85, 10},
				{85, 255, 255, 11},
				{255, 85, 85, 12},
				{255, 85, 255, 13},
				{255, 255, 85, 14},
				{255, 255, 255, 15}
		};
		for (int[] row : table) {
			int dr = row[0] - r;
			int dg = row[1] - g;
			int db = row[2] - b;
			int dist = dr * dr + dg * dg + db * db;
			if (dist < bestDist) {
				bestDist = dist;
				int code = row[3];
				bestCode = code > 9 ? String.valueOf((char) ('a' + (code - 10))) : String.valueOf((char) ('0' + code));
			}
		}
		return bestCode;
	}
}
