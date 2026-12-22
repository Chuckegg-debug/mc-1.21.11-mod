package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MurdererFinder {

private static final String ITEMS_RESOURCE =
        "assets/hytrack_player_count/murderer_items.txt";

private static final int COLOR_HEADER =
        0xFFFFFFFF;

private static final int COLOR_MURDERER =
        0xFFFF5555;

private static final int COLOR_BOW =
        0xFF5555FF;

private static final int COLOR_INFECTED =
        0xFFFFAA00;

public static final Set<String> MURDER_ITEM_PATHS =
        new HashSet<>();

public static final Set<String> MURDERERS =
        new LinkedHashSet<>();

public static final Set<String> BOW_HOLDERS =
        new LinkedHashSet<>();

// Tracks who was holding a bow in the previous tick (for new-detection sound)
private static final Set<String> lastBowHolding =
        new LinkedHashSet<>();

public static final Set<String> INFECTED =
        new LinkedHashSet<>();

public static int lastHudX = -1;
public static int lastHudBottom = -1;

private static net.minecraft.client.world.ClientWorld lastWorld = null;

// Captured held items from render pipeline (for replay detection)
public static final java.util.Map<java.util.UUID, ItemStack> capturedHeldItems =
        new java.util.concurrent.ConcurrentHashMap<>();

public static final int ROLE_UNKNOWN = 0;
public static final int ROLE_MURDERER = 1;
public static final int ROLE_CREW = 2;

private static final Pattern ALPHA_REVEALED_PATTERN =
        Pattern.compile(
                "(?i)The alpha, ([^,]+), has been revealed by .+"
        );

private static boolean lastInfectionMode = false;

private static int cachedRole = ROLE_UNKNOWN;

private static long cachedRoleTime = 0;

private MurdererFinder() {
}

private static Path getItemsPath() {

    MinecraftClient client =
            MinecraftClient.getInstance();

    return client.runDirectory
            .toPath()
            .resolve("config")
            .resolve("murderer_items.txt");
}

public static void loadMurderItemPaths() {
    MURDER_ITEM_PATHS.clear();

    // Clear all detection state (called on world switch)
    // Note: this is also called independently via clear()

    // 1. Try the external config file first (user-customizable)
    try {
        Path path = getItemsPath();
        if (Files.exists(path)) {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                MURDER_ITEM_PATHS.add(trimmed);
            }
        }
    } catch (Exception ignored) {}

    // 2. Fall back to the bundled default item list if config file is missing or empty
    if (MURDER_ITEM_PATHS.isEmpty()) {
        try (InputStream is = MurdererFinder.class.getClassLoader()
                .getResourceAsStream(ITEMS_RESOURCE);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {
            if (is != null) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    MURDER_ITEM_PATHS.add(trimmed);
                }
            }
        } catch (Exception ignored) {}
    }
}

public static void clear() {
    MURDERERS.clear();
    BOW_HOLDERS.clear();
    INFECTED.clear();
    capturedHeldItems.clear();
    lastBowHolding.clear();
}

private static String hytrack$sidebarLine(
        Scoreboard scoreboard,
        ScoreboardEntry entry
) {

    Team team =
            scoreboard.getScoreHolderTeam(
                    entry.owner()
            );

    return Team.decorateName(
            team,
            entry.name()
    ).getString();
}

private static int roleFromLine(String line) {

    String lower =
            line.toLowerCase(Locale.ROOT);

    int index = lower.indexOf("role");

    if (index < 0) {
        return ROLE_UNKNOWN;
    }

    String rest =
            lower.substring(index + 4);

    if (rest.contains("murderer")
            || rest.contains("murder")
            || rest.contains("alpha")) {

        return ROLE_MURDERER;
    }

    if (rest.contains("detective")
            || rest.contains("innocent")
            || rest.contains("survivor")) {

        return ROLE_CREW;
    }

    return ROLE_UNKNOWN;
}

public static int getSelfRole(
        MinecraftClient client
) {

    long now =
            System.currentTimeMillis();

    if (now - cachedRoleTime > 1000L) {

        cachedRoleTime = now;
        cachedRole = parseSelfRole(client);

        DebugLog.log(
                "self_role",
                "role=" + cachedRole
        );
    }

    return cachedRole;
}

private static int parseSelfRole(
        MinecraftClient client
) {

    if (client.world == null) {
        return ROLE_UNKNOWN;
    }

    Scoreboard scoreboard =
            client.world.getScoreboard();

    ScoreboardObjective objective =
            scoreboard.getObjectiveForSlot(
                    ScoreboardDisplaySlot.SIDEBAR
            );

    if (objective == null) {
        return ROLE_UNKNOWN;
    }

    for (ScoreboardEntry entry :
            scoreboard.getScoreboardEntries(
                    objective
            )) {

        int role = roleFromLine(
                hytrack$sidebarLine(
                        scoreboard,
                        entry
                )
        );

        if (role != ROLE_UNKNOWN) {
            return role;
        }
    }

    return roleFromLine(
            objective.getDisplayName().getString()
    );
}

public static Text decorateTabName(
        String profileName,
        Text original
) {
    if (!HyTrackConfig.murdererFinderEnabled ||
            !HyTrackConfig.roleDetectionEnabled) {
        return original;
    }
    if (original == null) {
        return null;
    }

    // Infection mode uses different decoration
    if (HyTrackConfig.infectionMode) {
        return decorateInfectionName(profileName, original);
    }

    boolean isMurderer = MURDERERS.contains(profileName);
    boolean isBow = BOW_HOLDERS.contains(profileName);

    if (!isMurderer && !isBow) {
        return original;
    }

    // Check if already colored (contains suffix)
    String textStr = original.getString();
    if (textStr.contains(" [MURD+BOW]") ||
            textStr.contains(" [MURD]") ||
            textStr.contains(" [BOW]")) {
        return original;
    }

    // Determine color and suffix
    int color;
    String suffix;
    if (isMurderer && isBow) {
        color = 0xFFFFAA00; // orange
        suffix = " [MURD+BOW]";
    } else if (isMurderer) {
        color = 0xFFFF5555; // red
        suffix = " [MURD]";
    } else {
        color = 0xFF5555FF; // blue
        suffix = " [BOW]";
    }

    // Append suffix to original text with color
    MutableText result = original.copy();
    result.append(Text.literal(suffix).styled(s -> s.withColor(color)));

    // Also call SheepWars.decorateOnbSuffix
    return SheepWars.decorateOnbSuffix(profileName, result);
}

private static Text decorateInfectionName(
        String profileName,
        Text original
) {
    if (original == null) {
        return null;
    }

    boolean isMurderer = MURDERERS.contains(profileName);
    boolean isInfected = INFECTED.contains(profileName);

    if (!isMurderer && !isInfected) {
        return original;
    }

    int color;
    String suffix;
    if (isMurderer) {
        color = 0xFFFF5555; // red
        suffix = " [ALPHA]";
    } else {
        color = 0xFFFFAA00; // orange
        suffix = "";
    }

    // Check if already colored
    String textStr = original.getString();
    if (!suffix.isEmpty() && textStr.contains(suffix)) {
        return original;
    }

    MutableText result = original.copy();
    if (!suffix.isEmpty()) {
        result = result.append(Text.literal(suffix).styled(s -> s.withColor(color)));
    }

    return SheepWars.decorateOnbSuffix(profileName, result);
}

public static void onChatMessage(
        String text
) {

    if (!HyTrackConfig.infectionMode) {
        return;
    }

    Matcher matcher =
            ALPHA_REVEALED_PATTERN.matcher(text);

    if (!matcher.find()) {
        return;
    }

    String alphaName =
            matcher.group(1)
                    .trim();

    if (alphaName.isEmpty()) {
        return;
    }

    if (!MURDERERS.add(alphaName)) {
        return;
    }

    DebugLog.log(
            "alpha_revealed",
            "alpha revealed via chat: " + alphaName
    );

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.player == null ||
            client.world == null) {

        return;
    }

    PlayerEntity target = null;

    for (PlayerEntity plr :
            client.world.getPlayers()) {

        GameProfile profile =
                plr.getGameProfile();

        if (profile != null &&
                alphaName.equals(profile.name())) {

            target = plr;
            break;
        }
    }

    ItemStack stack =
            target != null
                    ? target.getMainHandStack()
                    : ItemStack.EMPTY;

    if (target != null) {

        sendFlagAlert(
                client,
                target,
                stack,
                true
        );
    }
}

public static void tick(
        MinecraftClient client
) {
    if (client.player == null ||
            client.world == null) {
        return;
    }

    // Clear on world switch
    if (client.world != lastWorld) {
        lastWorld = client.world;
        clear();
    }

    // Clear on infection mode change
    boolean infection = HyTrackConfig.infectionMode;
    if (infection != lastInfectionMode) {
        lastInfectionMode = infection;
        clear();
    }

    if (!HyTrackConfig.murdererFinderEnabled) {
        return;
    }

    // Track who was holding a bow last tick (for new-detection sound)
    java.util.Set<String> previousBowHolding = new java.util.HashSet<>(lastBowHolding);
    lastBowHolding.clear();

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        // Try main hand first
        ItemStack stack =
                player.getMainHandStack();

        // Check captured held items from render pipeline (replay detection)
        if (stack.isEmpty()) {
            java.util.UUID uuid = player.getUuid();
            ItemStack captured = capturedHeldItems.get(uuid);
            if (captured != null && !captured.isEmpty()) {
                stack = captured;
            }
        }

        if (stack.isEmpty()) {

            // No held item available (main hand empty, no captured render item)
            // Skip this player - entity iteration caused false positives
            continue;
        }

        GameProfile profile =
                player.getGameProfile();

        if (profile == null ||
                profile.name() == null) {
            continue;
        }

        String name = profile.name();

        Identifier id =
                Registries.ITEM.getId(
                        stack.getItem()
                );

        boolean knife =
                id != null &&
                        MURDER_ITEM_PATHS.contains(
                                id.getPath()
                        );

        if (infection) {

            if (knife) {

                Team team =
                        player.getScoreboardTeam();

                Formatting teamColor =
                        team != null
                                ? team.getColor()
                                : null;

                if (teamColor == Formatting.GREEN) {

                    // Murderer (red team)
                    if (MURDERERS.add(name)) {

                        BOW_HOLDERS.remove(name);

                        sendFlagAlert(
                                client,
                                player,
                                stack,
                                true
                        );
                    }
                }

                if (teamColor == Formatting.RED) {

                    // Infected (green team)
                    INFECTED.add(name);

                } else if (team == null && MURDERERS.isEmpty()) {

                    // No team color and no murderer detected yet - assume murderer
                    if (MURDERERS.add(name)) {
                        BOW_HOLDERS.remove(name);

                        sendFlagAlert(
                                client,
                                player,
                                stack,
                                true
                        );
                    }
                }
            }

        } else {

            // Non-infection mode: knife holder = murderer
            if (knife && MURDERERS.add(name)) {

                sendFlagAlert(
                        client,
                        player,
                        stack,
                        true
                );
            }
        }

        if (stack.isOf(Items.BOW)) {

            lastBowHolding.add(name);

            boolean isFirstTime = BOW_HOLDERS.add(name);
            boolean newlyHolding = !previousBowHolding.contains(name);

            if (newlyHolding) {
                // Play sound on every new detection of someone holding a bow
                try {
                    client.getSoundManager().play(
                            net.minecraft.client.sound.PositionedSoundInstance.ui(
                                    net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT,
                                    1.0f
                            )
                    );
                } catch (Exception ignored) {
                }

                if (isFirstTime) {
                    // First time ever - send chat + title
                    sendFlagAlert(
                            client,
                            player,
                            stack,
                            false
                    );
                }
            }
        }
    }
}

private static Text describeEnchantments(ItemStack stack) {

    if (stack == null || stack.isEmpty()) {
        return null;
    }

    var enchantments = stack.getEnchantments();

    if (enchantments == null || enchantments.isEmpty()) {
        return null;
    }

    StringBuilder sb = new StringBuilder();
    boolean first = true;

    for (var entry : enchantments.getEnchantmentEntries()) {
        if (!first) {
            sb.append(", ");
        }
        first = false;

        var ench = entry.getKey();
        int level = entry.getIntValue();

        String name = net.minecraft.enchantment.Enchantment.getName(ench, level).getString();

        sb.append(name);
    }

    if (sb.length() == 0) {
        return null;
    }

    return Text.literal(sb.toString())
            .styled(s -> s.withColor(0xAAAAAA));
}

private static String toRoman(int num) {
    if (num <= 0) return "";
    String[] thousands = {"", "M", "MM", "MMM"};
    String[] hundreds = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
    String[] tens = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
    String[] ones = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
    return thousands[num / 1000] + hundreds[(num % 1000) / 100] + tens[(num % 100) / 10] + ones[num % 10];
}

private static void sendCalloutTitle(
        MinecraftClient client,
        PlayerEntity target,
        ItemStack stack,
        boolean murderer,
        int distance
) {
    // Show title on screen
    try {
        String name = target.getName().getString()
                .replaceAll("(?i)\\u00A7.", "").trim();
        if (murderer) {
            name = "\u00A7c" + name + "\u00A7r";
        } else {
            name = "\u00A7b" + name + "\u00A7r";
        }

        String roleLabel;
        if (HyTrackConfig.infectionMode && murderer) {
            roleLabel = " is the Alpha";
        } else if (murderer) {
            roleLabel = " is a Murderer";
        } else {
            roleLabel = " has a Bow";
        }

        Text titleText = Text.literal(name + roleLabel);

        String itemName = stack.isEmpty() ? "" : stack.getName().getString();
        String subtitleStr = distance + " blocks away";
        if (!itemName.isEmpty()) {
            subtitleStr += " (" + itemName + ")";
        }

        Text enchants = describeEnchantments(stack);
        if (enchants != null) {
            subtitleStr += " (" + enchants.getString() + ")";
        }

        Text subtitleText = Text.literal(subtitleStr)
                .styled(s -> s.withColor(0xAAAAAA));

        client.inGameHud.setTitle(titleText);
        client.inGameHud.setSubtitle(subtitleText);
    } catch (Exception ignored) {
    }
}

public static void render(
        net.minecraft.client.gui.DrawContext context
) {

    lastHudX = -1;
    lastHudBottom = -1;

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.murdererFinderEnabled ||
            !HyTrackConfig.roleDetectionEnabled) {
        return;
    }

    if (client.player == null ||
            client.world == null ||
            client.options.hudHidden) {
        return;
    }

    java.util.List<String> names =
            new java.util.ArrayList<>();
    java.util.List<Integer> colors =
            new java.util.ArrayList<>();

    names.add("Murder Utils");
    colors.add(0xFFFFFFFF);

    for (String name : MURDERERS) {
        names.add(name);
        colors.add(0xFFFF5555);
    }

    for (String name : INFECTED) {
        names.add(name);
        colors.add(0xFFFFAA00);
    }

    for (String name : BOW_HOLDERS) {
        names.add(name);
        colors.add(0xFF5555FF);
    }

    float scale =
            (float) HyTrackConfig.mfScale;

    // Find max text width
    int maxWidth = 0;
    for (String name : names) {
        int w = (int) (client.textRenderer.getWidth(name) * scale);
        if (w > maxWidth) {
            maxWidth = w;
        }
    }

    int entryHeight = (int) (9 * scale);
    int totalHeight = names.size() * entryHeight
            + (names.size() > 1 ? (names.size() - 1) * 2 : 0);

    int screenWidth = context.getScaledWindowWidth();
    int screenHeight = context.getScaledWindowHeight();

    int hudWidth = maxWidth + (int) (4 * scale);
    int hudHeight = totalHeight + (int) (4 * scale);

    int maxX = Math.max(0, screenWidth - hudWidth);
    int maxY = Math.max(0, screenHeight - hudHeight);

    int x = (int) ((HyTrackConfig.mfX / 100.0) * maxX);
    int y = (int) ((HyTrackConfig.mfY / 100.0) * maxY);

    x = Math.min(x, Math.max(0, screenWidth - hudWidth));
    y = Math.min(y, Math.max(0, screenHeight - hudHeight));

    lastHudX = x;
    lastHudBottom = y + hudHeight;

    // Draw background
    try {
        int bgColor = Integer.parseInt(
                HyTrackConfig.backgroundColor.replace("#", ""),
                16
        );
        int alpha = (int) (HyTrackConfig.mfOpacity * 255);
        int argb = (alpha << 24) | bgColor;

        context.fill(
                x, y,
                x + hudWidth, y + hudHeight,
                argb
        );
    } catch (Exception ignored) {
        context.fill(
                x, y,
                x + hudWidth, y + hudHeight,
                0xAA000000
        );
    }

    // Draw text entries
    context.getMatrices().pushMatrix();
    context.getMatrices().translate(x + 2 * scale, y + 2 * scale);
    context.getMatrices().scale(scale, scale);

    int yOffset = 0;
    for (int i = 0; i < names.size(); i++) {
        String name = names.get(i);
        int color = colors.get(i);

        context.drawTextWithShadow(
                client.textRenderer,
                Text.literal(name),
                0,
                yOffset,
                color
        );

        yOffset += 9 + 2;
    }

    context.getMatrices().popMatrix();
}

private static void sendFlagAlert(
        MinecraftClient client,
        PlayerEntity target,
        ItemStack stack,
        boolean murderer
) {

    if (client.player == null) {
        return;
    }

    boolean chatAlerts = HyTrackConfig.chatAlertsEnabled;
    boolean calloutTitle = murderer
            ? HyTrackConfig.murdererCalloutTitle
            : HyTrackConfig.bowCalloutTitle;

    // In infection mode, alpha uses alphaCalloutTitle
    boolean infection = HyTrackConfig.infectionMode;
    boolean isAlpha = infection && murderer;

    if (isAlpha) {
        calloutTitle = HyTrackConfig.alphaCalloutTitle;
    }

    if (!chatAlerts && !calloutTitle) {
        return;
    }

    // Calculate distance from player to target
    int distance = (int) Math.round(
            client.player.distanceTo(target)
    );

    // Clean name (strip formatting codes)
    String cleanName = target.getName().getString()
            .replaceAll("(?i)\\u00A7.", "").trim();

    // Build the role label
    String roleLabel;
    if (isAlpha) {
        roleLabel = " is the Alpha";
    } else if (murderer) {
        roleLabel = " is a Murderer";
    } else {
        roleLabel = " has a Bow";
    }

    // Color the name
    if (murderer) {
        cleanName = "\u00A7c" + cleanName + "\u00A7r";
    } else {
        cleanName = "\u00A7b" + cleanName + "\u00A7r";
    }

    String itemName = stack.isEmpty()
            ? ""
            : stack.getName().getString();

    // Build chat message text
    if (chatAlerts) {
        MutableText text = Text.literal(cleanName)
                .append(Text.literal(roleLabel).styled(s -> s.withColor(0xFFFFFF)))
                .append(Text.literal(" " + distance + " blocks away").styled(s -> s.withColor(0xAAAAAA)));

        // Append item name
        if (!itemName.isEmpty()) {
            text = text.append(Text.literal(" (" + itemName + ")").styled(s -> s.withColor(0xAAAAAA)));
        }

        // Append enchantments if present
        Text enchants = describeEnchantments(stack);
        if (enchants != null) {
            text = text.append(Text.literal(" (").styled(s -> s.withColor(0xAAAAAA)))
                    .append(enchants)
                    .append(Text.literal(")").styled(s -> s.withColor(0xAAAAAA)));
        }

        client.player.sendMessage(text, false);
    }

    // Callout title
    if (calloutTitle) {
        sendCalloutTitle(client, target, stack, murderer, distance);
    }

    // Play alert sound (murderer only; bow sound played in tick on new detection)
    if (murderer) {
        try {
            client.getSoundManager().play(
                    net.minecraft.client.sound.PositionedSoundInstance.ui(
                            net.minecraft.sound.SoundEvents.ENTITY_VILLAGER_HURT,
                            1.0f
                    )
            );
        } catch (Exception ignored) {
        }
    }
}
}
