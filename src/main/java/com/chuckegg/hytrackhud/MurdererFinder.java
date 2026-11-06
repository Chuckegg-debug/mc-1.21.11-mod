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
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import java.io.InputStream;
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

public static final Set<String> INFECTED =
        new LinkedHashSet<>();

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
    } catch (Exception ignored) {
    }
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
    if (MURDERERS.contains(profileName)) {
        return Text.literal("\u00A7c" + profileName + "\u00A7r");
    }
    if (BOW_HOLDERS.contains(profileName)) {
        return Text.literal("\u00A7b" + profileName + "\u00A7r");
    }
    if (INFECTED.contains(profileName)) {
        return Text.literal("\u00A7e" + profileName + "\u00A7r");
    }
    return original;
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
    if (!HyTrackConfig.murdererFinderEnabled) {
        return;
    }

    if (client.player == null ||
            client.world == null) {

        return;
    }

    boolean infection = HyTrackConfig.infectionMode;

    BOW_HOLDERS.clear();

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        ItemStack stack =
                player.getMainHandStack();

        if (stack.isEmpty()) {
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

                if (teamColor == Formatting.RED) {

                    // Infected (green team)
                    INFECTED.add(name);

                } else if (team == null && MURDERERS.isEmpty()) {

                    // No team color and no murderer detected yet - assume murderer
                    MURDERERS.add(name);
                    BOW_HOLDERS.remove(name);

                    sendFlagAlert(
                            client,
                            player,
                            stack,
                            true
                    );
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

            if (BOW_HOLDERS.add(name)) {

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
private static void sendFlagAlert(
        MinecraftClient client,
        PlayerEntity target,
        ItemStack stack,
        boolean murderer
) {

    String name = target.getName().getString();

    if (murderer) {
        name = "\u00A7c" + name + "\u00A7r";
    } else {
        name = "\u00A7b" + name + "\u00A7r";
    }

    String itemName = stack.getName().getString();

    Text fullText = Text.literal("[HyTrack] " + name + " (" + itemName + ")");

    client.player.sendMessage(
            fullText,
            false
        );
}
}
