package com.chuckegg.hytrackhud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.Component;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SheepWars {

private static final String KILLS_RESOURCE =
        "assets/hytrack_player_count/types_of_kill.json";

private static final int COLOR_HEADER =
        0xFFFFFFFF;

private static final int COLOR_ENCHANT =
        0xFF55FFFF;

private static final int COLOR_ONBOARD =
        0xFFFFFFFF;

private static final int COLOR_ONBOARD_NOW =
        0xFF55FF55;

private static final int COLOR_BUFF =
        0xFF55FF55;

private static final int COLOR_DEBUFF =
        0xFFFF5555;

private static final double HUD_OPACITY =
        0.25;

private static final int SCAN_RADIUS =
        48;

private static final long SCAN_INTERVAL_MS =
        1000L;

private static final int ONBOARD_SECONDS =
        60;

private static final Pattern TIME_PATTERN =
        Pattern.compile("(\\d+):(\\d{1,3})");

private static final Pattern DURATION_PATTERN =
        Pattern.compile("for (\\d+)s");

private static final Pattern ACTIVATOR_PATTERN =
        Pattern.compile("^(?:MAGIC WOOL!|POWER UP!) (\\S+) ");

private static final List<Pattern> KILL_PATTERNS =
        new ArrayList<>();

private static final List<BlockPos> WOOL_TARGETS =
        new ArrayList<>();

private static final List<Entity> ONBOARD_ENTITIES =
        new ArrayList<>();

private static final LinkedHashMap<String, LinkedHashSet<String>> BOW_ENCHANTS =
        new LinkedHashMap<>();

private static final LinkedHashMap<String, PowerupEntry> POWERUPS =
        new LinkedHashMap<>();

public static final Set<String> ONBOARD_FLAGGED =
        ConcurrentHashMap.newKeySet();

private static final class PowerupEntry {

    final String name;
    final long expireTick;
    final boolean buff;
    final boolean fromBow;

    PowerupEntry(
            String name,
            long expireTick,
            boolean buff,
            boolean fromBow
    ) {
        this.name = name;
        this.expireTick = expireTick;
        this.buff = buff;
        this.fromBow = fromBow;
    }
}

private static ClientWorld lastWorld = null;

private static boolean cachedActive = false;

private static long cachedActiveTime = 0;

private static boolean wasActive = false;

private static long lastWoolScan = 0;

private static long lastOnboardTick = 0;

private static int onboardSeconds = ONBOARD_SECONDS;

private static boolean nextOnboardVisible = false;

private static int nextOnboardSeconds = ONBOARD_SECONDS;

private static int lastTimerValue = -1;

private static boolean gameStarted = false;

private static int lastTimeLeft = -1;

private SheepWars() {
}

private static Path getKillsPath() {

    MinecraftClient client =
            MinecraftClient.getInstance();

    return client.runDirectory
            .toPath()
            .resolve("config")
            .resolve("types_of_kill.json");
}

public static void init() {

    Path path = getKillsPath();

    try {

        if (!Files.exists(path)) {

            String defaults =
                    readBundledDefault();

            if (defaults != null) {

                Files.createDirectories(
                        path.getParent()
                );

                Files.writeString(
                        path,
                        defaults,
                        StandardCharsets.UTF_8
                );
            }
        }

        loadPatterns();

    } catch (Exception ignored) {
    }
}

private static String readBundledDefault() {

    try (InputStream in =
                 SheepWars.class.getClassLoader()
                         .getResourceAsStream(
                                 KILLS_RESOURCE
                         )) {

        if (in == null) {
            return null;
        }

        return new String(
                in.readAllBytes(),
                StandardCharsets.UTF_8
        );

    } catch (Exception ignored) {

        return null;
    }
}

private static void loadPatterns() {

    try {

        KILL_PATTERNS.clear();

        String contents =
                Files.readString(
                        getKillsPath(),
                        StandardCharsets.UTF_8
                );

        JsonObject json =
                JsonParser.parseString(contents)
                        .getAsJsonObject();

        for (Map.Entry<String, JsonElement> entry :
                json.entrySet()) {

            if (!entry.getValue().isJsonArray()) {
                continue;
            }

            for (JsonElement element :
                    entry.getValue().getAsJsonArray()) {

                if (!element.isJsonPrimitive()) {
                    continue;
                }

                Pattern pattern =
                        compilePattern(
                                element.getAsString()
                        );

                if (pattern != null) {

                    KILL_PATTERNS.add(pattern);
                }
            }
        }

        DebugLog.log(
                "sheep_patterns",
                "patterns=" + KILL_PATTERNS.size()
        );

    } catch (Exception ignored) {
    }
}

private static Pattern compilePattern(
        String template
) {

    try {

        String text =
                template.trim();

        if (text.endsWith(".")) {

            text = text.substring(
                    0,
                    text.length() - 1
            );
        }

        StringBuilder regex =
                new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            if (text.startsWith("Player", i)) {

                regex.append(".+?");
                i += 5;

                continue;
            }

            if (text.startsWith("Killer", i)) {

                regex.append(".+?");
                i += 5;

                continue;
            }

            if ("\\^$.|?*+()[]{}".indexOf(c) >= 0) {

                regex.append('\\');
            }

            regex.append(c);
        }

        return Pattern.compile(
                regex.toString(),
                Pattern.DOTALL
        );

    } catch (Exception ignored) {

        return null;
    }
}

private static void resetState() {

    WOOL_TARGETS.clear();
    ONBOARD_ENTITIES.clear();
    BOW_ENCHANTS.clear();
    POWERUPS.clear();
    ONBOARD_FLAGGED.clear();

    lastTimerValue = -1;
    gameStarted = false;
    lastTimeLeft = -1;

    onboardSeconds = ONBOARD_SECONDS;

    nextOnboardVisible = false;
    nextOnboardSeconds = ONBOARD_SECONDS;

    lastOnboardTick =
            System.currentTimeMillis();

    lastWoolScan = 0;
}

private static boolean isActive(
        MinecraftClient client
) {

    if (client.world == null) {
        return false;
    }

    Scoreboard scoreboard =
            client.world.getScoreboard();

    ScoreboardObjective objective =
            scoreboard.getObjectiveForSlot(
                    ScoreboardDisplaySlot.SIDEBAR
            );

    if (objective == null) {
        return false;
    }

    if (containsSheepWars(
            objective.getDisplayName().getString()
    )) {
        return true;
    }

    for (ScoreboardEntry entry :
            scoreboard.getScoreboardEntries(
                    objective
            )) {

        if (containsSheepWars(
                hytrack$sidebarLine(
                        scoreboard,
                        entry
                )
        )) {
            return true;
        }
    }

    return false;
}

private static boolean containsSheepWars(
        String line
) {

    return line != null &&
            line.toUpperCase(Locale.ROOT)
                    .contains("SHEEP WARS");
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

public static void onChatMessage(
        Text message
) {

    if (message == null) {
        return;
    }

    if (!cachedActive || !gameStarted) {
        return;
    }

    String text =
            message.getString()
                    .replaceAll("\u00A7.", "")
                    .trim();

    if (text.endsWith(".")) {

        text = text.substring(
                0,
                text.length() - 1
        );
    }

    if (HyTrackConfig.onboardTimer) {

        for (Pattern pattern : KILL_PATTERNS) {

            if (pattern.matcher(text).matches()) {

                onboardSeconds = ONBOARD_SECONDS;

                nextOnboardVisible = false;
                nextOnboardSeconds = ONBOARD_SECONDS;

                lastOnboardTick =
                        System.currentTimeMillis();

                DebugLog.log(
                        "sheep_kill",
                        "kill match: " + text
                );

                return;
            }
        }
    }

    if (HyTrackConfig.teamPowerups) {

        detectPowerup(message, text);
    }

    MurdererFinder.onChatMessage(text);
}

public static void tick(
        MinecraftClient client
) {
    if (!HyTrackConfig.sheepWarsEnabled) {
        return;
    }

    long now =
            System.currentTimeMillis();

    if (now - cachedActiveTime > 500L) {

        cachedActiveTime = now;

        cachedActive =
                isActive(client);
    }

    if (client.world != lastWorld) {

        lastWorld = client.world;

        resetState();
    }

    if (cachedActive != wasActive) {

        wasActive = cachedActive;

        resetState();

        DebugLog.log(
                "sheep_active",
                "active=" + cachedActive
        );
    }

    if (!cachedActive) {
        return;
    }

    if (client.player == null ||
            client.world == null) {

        return;
    }

    int timeLeft =
            updateTimeLeft(client);

    boolean timerRunning =
            gameStarted;

    if (HyTrackConfig.magicWoolTimer &&
            timerRunning &&
            timeLeft >= 0) {

        updateWoolTitle(
                client,
                timeLeft
        );
    }

    if (HyTrackConfig.onboardTimer &&
            timerRunning) {

        while (now - lastOnboardTick >= 1000L) {

            lastOnboardTick += 1000L;

            if (onboardSeconds > 0) {

                onboardSeconds--;

                if (onboardSeconds == 0 &&
                        !nextOnboardVisible) {

                    nextOnboardVisible = true;
                    nextOnboardSeconds =
                            ONBOARD_SECONDS;
                }

            } else if (nextOnboardVisible) {

                if (nextOnboardSeconds > 0) {

                    nextOnboardSeconds--;

                } else {

                    nextOnboardSeconds =
                            ONBOARD_SECONDS;
                }
            }
        }
    }

    expirePowerups(client);

    if (HyTrackConfig.magicWoolTracer) {

        if (now - lastWoolScan >= SCAN_INTERVAL_MS) {

            lastWoolScan = now;

            scanWool(client);
        }

    } else if (!WOOL_TARGETS.isEmpty()) {

        WOOL_TARGETS.clear();
    }

    if (HyTrackConfig.bowEnchantDetector ||
            HyTrackConfig.teamPowerups) {

        scanBowEnchants(client);

        if (HyTrackConfig.teamPowerups) {

            applyBowPowerups(client);
        }

    } else if (!BOW_ENCHANTS.isEmpty()) {

        BOW_ENCHANTS.clear();
    }

    if (HyTrackConfig.teamPowerups) {

        scanRegenEffects(client);
    }

    if (HyTrackConfig.onboardFlagger &&
            gameStarted) {

        scanOnboardFlagger(client);

    } else if (!ONBOARD_FLAGGED.isEmpty()) {

        ONBOARD_FLAGGED.clear();
    }

    if (HyTrackConfig.onboardTracer) {

        scanOnboardEntities(client);

    } else if (!ONBOARD_ENTITIES.isEmpty()) {

        ONBOARD_ENTITIES.clear();
    }
}

private static int updateTimeLeft(
        MinecraftClient client
) {

    Scoreboard scoreboard =
            client.world.getScoreboard();

    ScoreboardObjective objective =
            scoreboard.getObjectiveForSlot(
                    ScoreboardDisplaySlot.SIDEBAR
            );

    if (objective == null) {

        markTimeLeftAbsent();

        return -1;
    }

    int seconds = -1;

    StringBuilder dump =
            new StringBuilder();

    for (ScoreboardEntry entry :
            scoreboard.getScoreboardEntries(
                    objective
            )) {

        String line =
                hytrack$sidebarLine(
                        scoreboard,
                        entry
                );

        dump.append(line)
                .append('=')
                .append(entry.value())
                .append(" | ");

        if (seconds >= 0) {
            continue;
        }

        String clean =
                line.replaceAll("\u00A7.", "");

        String lower =
                clean.toLowerCase(Locale.ROOT);

        if (!lower.contains("time")) {
            continue;
        }

        Matcher matcher =
                TIME_PATTERN.matcher(clean);

        if (matcher.find()) {

            try {

                int minutes =
                        Integer.parseInt(
                                matcher.group(1)
                        );

                int secs =
                        Integer.parseInt(
                                matcher.group(2)
                        );

                if (secs < 60) {

                    seconds =
                            minutes * 60 + secs;
                }

            } catch (NumberFormatException ignored) {
            }
        }
    }

    DebugLog.log(
            "sheep_sidebar",
            dump.toString()
    );

    if (seconds < 0) {

        markTimeLeftAbsent();

        return -1;
    }

    if (lastTimeLeft >= 0 &&
            seconds < lastTimeLeft &&
            seconds > 60) {

        if (!gameStarted) {

            DebugLog.log(
                    "sheep_started",
                    "game started"
            );

            onboardSeconds = ONBOARD_SECONDS;

            nextOnboardVisible = false;
            nextOnboardSeconds = ONBOARD_SECONDS;

            lastOnboardTick =
                    System.currentTimeMillis();
        }

        gameStarted = true;
    }

    lastTimeLeft = seconds;

    return seconds;
}

private static void markTimeLeftAbsent() {

    if (gameStarted) {

        DebugLog.log(
                "sheep_started",
                "timer gone, reset"
        );
    }

    gameStarted = false;
    lastTimeLeft = -1;
    lastTimerValue = -1;

    POWERUPS.clear();

    nextOnboardVisible = false;
    nextOnboardSeconds = ONBOARD_SECONDS;

    if (onboardSeconds != ONBOARD_SECONDS) {

        onboardSeconds = ONBOARD_SECONDS;

        lastOnboardTick =
                System.currentTimeMillis();
    }
}

private static void scanWool(
        MinecraftClient client
) {

    ClientWorld world =
            client.world;

    PlayerEntity player =
            client.player;

    int centerX =
            MathHelper.floor(player.getX());

    int centerZ =
            MathHelper.floor(player.getZ());

    int minY =
            world.getBottomY();

    int maxY =
            world.getTopYInclusive();

    int minSectionIndex =
            world.getSectionIndex(minY);

    int maxSectionIndex =
            world.getSectionIndex(maxY);

    int localX = 0;
    int localZ = 0;

    List<BlockPos> found =
            new ArrayList<>();

    for (int x = centerX - SCAN_RADIUS;
            x <= centerX + SCAN_RADIUS;
            x++) {

        localX = x & 15;

        for (int z = centerZ - SCAN_RADIUS;
                z <= centerZ + SCAN_RADIUS;
                z++) {

            if (!world.isChunkLoaded(
                    x >> 4,
                    z >> 4
            )) {
                continue;
            }

            WorldChunk chunk =
                    world.getChunk(
                            x >> 4,
                            z >> 4
                    );

            if (chunk == null) {
                continue;
            }

            localZ = z & 15;

            for (int si = minSectionIndex;
                    si <= maxSectionIndex;
                    si++) {

                ChunkSection section =
                        chunk.getSection(si);

                if (section == null ||
                        section.isEmpty()) {

                    continue;
                }

                int sectionY =
                        world.sectionIndexToCoord(si)
                                << 4;

                int yStart =
                        Math.max(
                                minY,
                                sectionY
                        );

                int yEnd =
                        Math.min(
                                maxY,
                                sectionY + 15
                        );

                for (int y = yStart;
                        y <= yEnd;
                        y++) {

                    BlockState state =
                            section.getBlockState(
                                    localX,
                                    y - sectionY,
                                    localZ
                            );

                    if (!state.isOf(Blocks.FIRE) &&
                            !state.isOf(Blocks.SOUL_FIRE)) {

                        continue;
                    }

                    if (y - 1 < minY) {
                        continue;
                    }

                    BlockState below =
                            chunk.getBlockState(
                                    new BlockPos(
                                            x,
                                            y - 1,
                                            z
                                    )
                            );

                    if (isWool(below)) {

                        found.add(
                                new BlockPos(
                                        x,
                                        y - 1,
                                        z
                                )
                        );
                    }
                }
            }
        }
    }

    WOOL_TARGETS.clear();
    WOOL_TARGETS.addAll(found);

    DebugLog.log(
            "sheep_wool",
            "targets=" + found.size()
    );
}

private static boolean isWool(
        BlockState state
) {

    Identifier id =
            Registries.BLOCK.getId(
                    state.getBlock()
            );

    if (id == null) {
        return false;
    }

    return id.getPath().endsWith("_wool");
}

private static void updateWoolTitle(
        MinecraftClient client,
        int seconds
) {

    if (seconds == lastTimerValue) {
        return;
    }

    lastTimerValue = seconds;

    if (seconds == 600) {
        return;
    }

    int mod =
            seconds % 30;

    if (mod == 3 || mod == 2 || mod == 1) {

        client.inGameHud.setTitle(
                Text.literal(
                        "Magic Wool in " + mod
                ).formatted(
                        Formatting.GOLD
                )
        );

        client.inGameHud.setSubtitle(
                Text.empty()
        );

        client.inGameHud.setTitleTicks(
                0,
                25,
                5
        );

        DebugLog.log(
                "sheep_title",
                "Magic Wool in " + mod
        );
    }
}

private static void scanBowEnchants(
        MinecraftClient client
) {

    BOW_ENCHANTS.clear();

    PlayerEntity self =
            client.player;

    Team selfTeam =
            self.getScoreboardTeam();

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == self) {
            continue;
        }

        Team team =
                player.getScoreboardTeam();

        if (selfTeam != null &&
                team != null &&
                selfTeam.getName()
                        .equals(team.getName())) {

            continue;
        }

        ItemStack main =
                player.getMainHandStack();

        ItemStack off =
                player.getOffHandStack();

        ItemStack bow = null;

        if (main.isOf(Items.BOW)) {

            bow = main;

        } else if (off.isOf(Items.BOW)) {

            bow = off;
        }

        if (bow == null) {
            continue;
        }

        GameProfile profile =
                player.getGameProfile();

        if (profile == null ||
                profile.name() == null) {

            continue;
        }

        String name =
                profile.name();

        ItemEnchantmentsComponent enchantments =
                bow.getEnchantments();

        if (enchantments.isEmpty()) {

            if (bow.hasGlint()) {

                LinkedHashSet<String> glintNames =
                        new LinkedHashSet<>();

                glintNames.add("Explosive Arrows");

                BOW_ENCHANTS.put(name, glintNames);

            } else {

                BOW_ENCHANTS.put(
                        name,
                        new LinkedHashSet<>()
                );
            }

            continue;
        }

        LinkedHashSet<String> names =
                new LinkedHashSet<>();

        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry :
                enchantments.getEnchantmentEntries()) {

            String enchantName =
                    Enchantment.getName(
                            entry.getKey(),
                            entry.getIntValue()
                    ).getString();

            if (enchantName.contains("Unbreaking")) {

                enchantName =
                        enchantName.replace(
                                "Unbreaking",
                                "Punch"
                        );
            }

            names.add(enchantName);
        }

        BOW_ENCHANTS.put(name, names);
    }

    DebugLog.log(
            "sheep_bow",
            BOW_ENCHANTS.toString()
    );
}

private static void detectPowerup(
        Text message,
        String text
) {

    String lower =
            text.toLowerCase(Locale.ROOT);

    String name = null;

    boolean buff = true;

    String textTeam = null;

    if (lower.contains(
            "activated health regeneration")) {

        name = "REGEN";

    } else if (lower.contains(
            "activated punch bow")) {

        name = "PUNCH";

    } else if (lower.contains(
            "activated explosive arrows")) {

        name = "EXPLO";

    } else if (lower.contains(
            "activated bigger explosions")) {

        name = "BIGGER";

    } else if (lower.contains("increased") &&
            lower.contains("sheep speed")) {

        name = "FAST";

        textTeam = teamInText(lower);

    } else if (lower.contains("decreased") &&
            lower.contains("sheep speed")) {

        name = "SLOW";
        buff = false;

        textTeam = teamInText(lower);

    } else if (lower.contains("disabled") &&
            lower.contains("team's bows")) {

        name = "DISABLED";
        buff = false;

        textTeam = teamInText(lower);

    } else if (lower.contains("gave") &&
            lower.contains("blindness")) {

        name = "BLIND";
        buff = false;

        textTeam = teamInText(lower);

    } else if (lower.contains("gave") &&
            lower.contains("poison")) {

        name = "POISON";
        buff = false;

        textTeam = teamInText(lower);
    }

    if (name == null) {
        return;
    }

    Matcher duration =
            DURATION_PATTERN.matcher(text);

    if (!duration.find()) {
        return;
    }

    int seconds;

    try {

        seconds = Integer.parseInt(
                duration.group(1)
        );

    } catch (NumberFormatException ignored) {

        return;
    }

    if (seconds <= 0) {
        return;
    }

    String team = textTeam;

    if (team == null) {

        Matcher activator =
                ACTIVATOR_PATTERN.matcher(text);

        if (activator.find()) {

            String playerName =
                    activator.group(1);

            team = teamOfName(playerName);

            if (team == null) {

                team = labelFromColor(
                        nameColor(
                                message,
                                playerName,
                                null
                        )
                );
            }
        }
    }

    if (team == null) {
        return;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    addPowerup(
            client,
            team,
            name,
            seconds,
            buff,
            false
    );

    DebugLog.log(
            "sheep_powerup",
            team + " " + name + " " + seconds
                    + "s buff=" + buff
    );
}

private static String teamInText(
        String lower
) {

    if (lower.contains("blue team")) {
        return "BLUE";
    }

    if (lower.contains("red team")) {
        return "RED";
    }

    return null;
}

private static String teamLabel(
        Team team
) {

    if (team == null) {
        return null;
    }

    String name =
            team.getName()
                    .toLowerCase(Locale.ROOT);

    if (name.contains("blue")) {
        return "BLUE";
    }

    if (name.contains("red")) {
        return "RED";
    }

    Formatting color =
            team.getColor();

    if (color == Formatting.BLUE ||
            color == Formatting.AQUA ||
            color == Formatting.DARK_BLUE) {

        return "BLUE";
    }

    if (color == Formatting.RED ||
            color == Formatting.DARK_RED) {

        return "RED";
    }

    return null;
}

private static String teamOfName(
        String playerName
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.world == null) {
        return null;
    }

    for (PlayerEntity player :
            client.world.getPlayers()) {

        GameProfile profile =
                player.getGameProfile();

        if (profile == null ||
                profile.name() == null) {

            continue;
        }

        if (!profile.name()
                .equals(playerName)) {

            continue;
        }

        return teamLabel(
                player.getScoreboardTeam()
        );
    }

    return null;
}

private static TextColor nameColor(
        Text text,
        String playerName,
        TextColor inherited
) {

    TextColor color =
            text.getStyle().getColor();

    if (color == null) {
        color = inherited;
    }

    if (text.getString()
            .trim()
            .equals(playerName)) {

        return color;
    }

    for (Text sibling :
            text.getSiblings()) {

        TextColor found =
                nameColor(
                        sibling,
                        playerName,
                        color
                );

        if (found != null) {
            return found;
        }
    }

    return null;
}

private static String labelFromColor(
        TextColor color
) {

    if (color == null ||
            color.getName() == null) {

        return null;
    }

    Formatting formatted =
            Formatting.byName(
                    color.getName()
                            .toLowerCase(Locale.ROOT)
            );

    if (formatted == Formatting.BLUE ||
            formatted == Formatting.AQUA ||
            formatted == Formatting.DARK_BLUE) {

        return "BLUE";
    }

    if (formatted == Formatting.RED ||
            formatted == Formatting.DARK_RED) {

        return "RED";
    }

    return null;
}

private static void addPowerup(
        MinecraftClient client,
        String team,
        String name,
        int seconds,
        boolean buff,
        boolean fromBow
) {

    if (client.world == null) {
        return;
    }

    long now =
            client.world
                    .getLevelProperties()
                    .getTime();

    String key = team + "|" + name;

    PowerupEntry existing =
            POWERUPS.get(key);

    if (existing != null && fromBow) {
        return;
    }

    POWERUPS.put(
            key,
            new PowerupEntry(
                    name,
                    now + seconds * 20L,
                    buff,
                    fromBow
            )
    );

    firePowerupTitle(client, team, name);
}

private static void firePowerupTitle(
        MinecraftClient client,
        String team,
        String name
) {

    String display;

    boolean enabled;

    if ("BIGGER".equals(name)) {

        display = "Bigger Explosions";
        enabled = HyTrackConfig.titleBiggerExplosions;

    } else if ("PUNCH".equals(name)) {

        display = "Punch Bows";
        enabled = HyTrackConfig.titlePunchBows;

    } else if ("EXPLO".equals(name)) {

        display = "Explosive Arrows";
        enabled = HyTrackConfig.titleExplosiveArrows;

    } else {
        return;
    }

    if (!enabled) {
        return;
    }

    if (client.inGameHud == null) {
        return;
    }

    if (!gameStarted) {
        return;
    }

    String selfLabel = null;

    if (client.player != null) {

        selfLabel = teamLabel(
                client.player.getScoreboardTeam()
        );
    }

    if (selfLabel == null ||
            selfLabel.equals(team)) {

        return;
    }

    client.inGameHud.setTitle(
            Text.literal(team)
                    .withColor(teamRgb(team))
                    .append(Text.literal(" has "))
                    .append(
                            Text.literal(display)
                                    .formatted(
                                            Formatting.GREEN
                                    )
                    )
    );

    client.inGameHud.setSubtitle(
            Text.empty()
    );

    client.inGameHud.setTitleTicks(
            0,
            40,
            10
    );

    DebugLog.log(
            "sheep_title",
            "powerup title: " + team + " has "
                    + display
    );
}

private static int teamRgb(
        String label
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.world != null) {

        for (Team team :
                client.world.getScoreboard()
                        .getTeams()) {

            if (!label.equals(teamLabel(team))) {
                continue;
            }

            Integer rgb =
                    team.getColor()
                            .getColorValue();

            if (rgb != null) {
                return rgb;
            }
        }
    }

    return "RED".equals(label)
            ? 0xFF5555
            : 0x5555FF;
}

private static void removeBowPowerup(
        String team,
        String name
) {

    String key = team + "|" + name;

    PowerupEntry entry =
            POWERUPS.get(key);

    if (entry != null && entry.fromBow) {

        POWERUPS.remove(key);
    }
}

private static void expirePowerups(
        MinecraftClient client
) {

    if (POWERUPS.isEmpty() ||
            client.world == null) {

        return;
    }

    long now =
            client.world
                    .getLevelProperties()
                    .getTime();

    POWERUPS.values()
            .removeIf(
                    entry ->
                            now >= entry.expireTick
            );
}

private static void applyBowPowerups(
        MinecraftClient client
) {

    if (client.world == null ||
            BOW_ENCHANTS.isEmpty()) {

        return;
    }

    Set<String> punchTeams =
            new LinkedHashSet<>();

    Set<String> plainPunchTeams =
            new LinkedHashSet<>();

    Set<String> exploTeams =
            new LinkedHashSet<>();

    Set<String> plainExploTeams =
            new LinkedHashSet<>();

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        GameProfile profile =
                player.getGameProfile();

        if (profile == null ||
                profile.name() == null) {

            continue;
        }

        LinkedHashSet<String> enchants =
                BOW_ENCHANTS.get(
                        profile.name()
                );

        if (enchants == null) {
            continue;
        }

        String team = teamLabel(
                player.getScoreboardTeam()
        );

        if (team == null) {
            continue;
        }

        boolean punch = false;

        boolean explo = false;

        for (String enchant : enchants) {

            if (enchant.contains("Punch")) {

                punch = true;

            } else if (enchant.contains(
                    "Explosive")) {

                explo = true;
            }
        }

        if (punch) {
            punchTeams.add(team);
        } else {
            plainPunchTeams.add(team);
        }

        if (explo) {
            exploTeams.add(team);
        } else {
            plainExploTeams.add(team);
        }
    }

    for (String team : punchTeams) {

        addPowerup(
                client,
                team,
                "PUNCH",
                20,
                true,
                true
        );
    }

    for (String team : plainPunchTeams) {

        if (!punchTeams.contains(team)) {

            removeBowPowerup(team, "PUNCH");
        }
    }

    for (String team : exploTeams) {

        addPowerup(
                client,
                team,
                "EXPLO",
                15,
                true,
                true
        );
    }

    for (String team : plainExploTeams) {

        if (!exploTeams.contains(team)) {

            removeBowPowerup(team, "EXPLO");
        }
    }
}

private static void scanRegenEffects(
        MinecraftClient client
) {

    if (client.player == null ||
            client.world == null) {
        return;
    }

    String selfLabel =
            teamLabel(
                    client.player.getScoreboardTeam()
            );

    if (selfLabel == null) {
        return;
    }

    long now =
            client.world
                    .getLevelProperties()
                    .getTime();

    for (PlayerEntity player :
            client.world.getPlayers()) {

        if (player == client.player) {
            continue;
        }

        String label =
                teamLabel(
                        player.getScoreboardTeam()
                );

        if (label == null ||
                label.equals(selfLabel)) {
            continue;
        }

        StatusEffectInstance regen =
                player.getStatusEffect(
                        StatusEffects.REGENERATION
                );

        if (regen == null ||
                regen.getAmplifier() < 3) {
            continue;
        }

        int seconds = (
                regen.getDuration() + 19
        ) / 20;

        GameProfile profile =
                player.getGameProfile();

        DebugLog.log(
                "sheep_regen",
                "REGEN IV team=" + label
                        + " name="
                        + (profile != null
                        ? profile.name()
                        : "?")
                        + " " + seconds + "s"
        );

        POWERUPS.put(
                label + "|Regen IV",
                new PowerupEntry(
                        "Regen IV",
                        now + seconds * 20L,
                        true,
                        false
                )
        );
    }
}

private static void scanOnboardFlagger(
        MinecraftClient client
) {

    PlayerEntity self =
            client.player;

    String selfLabel =
            teamLabel(
                    self.getScoreboardTeam()
            );

    Set<String> holding =
            new LinkedHashSet<>();

    if (selfLabel != null) {

        for (PlayerEntity player :
                client.world.getPlayers()) {

            if (player == self) {
                continue;
            }

            String label =
                    teamLabel(
                            player.getScoreboardTeam()
                    );

            if (label == null ||
                    label.equals(selfLabel)) {

                continue;
            }

            GameProfile profile =
                    player.getGameProfile();

            if (profile == null ||
                    profile.name() == null) {

                continue;
            }

            ItemStack main =
                    player.getMainHandStack();

            ItemStack off =
                    player.getOffHandStack();

            ItemStack head = null;

            if (main.isOf(Items.PLAYER_HEAD)) {

                head = main;

            } else if (off.isOf(
                    Items.PLAYER_HEAD)) {

                head = off;
            }

            if (head == null) {
                continue;
            }

            DebugLog.log(
                    "onb_item_" + profile.name(),
                    dumpHeldItem(
                            profile.name(),
                            head
                    )
            );

            if (isOnboardingSheep(head)) {

                holding.add(profile.name());
            }
        }
    }

    ONBOARD_FLAGGED.addAll(holding);
}

private static boolean isOnboardingSheep(
        ItemStack stack
) {

    String name =
            stack.getName().getString().trim();

    if (name.equalsIgnoreCase(
            "Onboarding Sheep")) {

        return true;
    }

    NbtComponent customData =
            stack.get(
                    DataComponentTypes.CUSTOM_DATA
            );

    if (customData == null) {
        return false;
    }

    String layout =
            customData.copyNbt()
                    .getString("layout_override")
                    .orElse(null);

    return "WHITE_SHEEP".equals(layout);
}

public static boolean isBlackHoleSheep(
        ItemStack stack
) {

    String name =
            stack.getName().getString().trim();

    if (name.equalsIgnoreCase(
            "Black Hole Sheep")) {

        return true;
    }

    NbtComponent customData =
            stack.get(
                    DataComponentTypes.CUSTOM_DATA
            );

    if (customData == null) {
        return false;
    }

    String layout =
            customData.copyNbt()
                    .getString("layout_override")
                    .orElse(null);

    return "BLACK_SHEEP".equals(layout);
}

private static String dumpHeldItem(
        String playerName,
        ItemStack stack
) {

    StringBuilder builder =
            new StringBuilder();

    builder.append("head held by ")
            .append(playerName)
            .append(" item=")
            .append(Registries.ITEM.getId(
                    stack.getItem()
            ))
            .append(" count=")
            .append(stack.getCount())
            .append(" name=\"")
            .append(stack.getName().getString())
            .append("\"")
            .append(" enchants=")
            .append(stack.getEnchantments())
            .append(" components={");

    boolean first = true;

    for (Component<?> component :
            stack.getComponents()) {

        if (!first) {
            builder.append(", ");
        }

        first = false;

        builder.append(
                Registries.DATA_COMPONENT_TYPE.getId(
                        component.type()
                )
        );

        builder.append("=");
        builder.append(component.value());
    }

    builder.append("}");

    return builder.toString();
}

public static Text decorateOnbSuffix(
        String profileName,
        Text original
) {

    if (original == null) {
        return null;
    }

    if (profileName == null) {
        return original;
    }

    if (!HyTrackConfig.onboardFlagger) {
        return original;
    }

    if (!ONBOARD_FLAGGED.contains(profileName)) {
        return original;
    }

    if (original.getString()
            .contains(" [ONB]")) {

        return original;
    }

    MutableText copy =
            original.copy();

    copy.append(
            Text.literal(" [ONB]")
                    .setStyle(
                            Style.EMPTY
                                    .withColor(
                                            0xFFFFFF
                                    )
                    )
    );

    return copy;
}

private static void scanOnboardEntities(
        MinecraftClient client
) {

    ONBOARD_ENTITIES.clear();

    Box box =
            client.player.getBoundingBox()
                    .expand(64.0);

    for (Entity entity :
            client.world.getEntitiesByClass(
                    Entity.class,
                    box,
                    candidate ->
                            candidate instanceof ArmorStandEntity
                                    || candidate instanceof SheepEntity
            )) {

        if (entity instanceof ArmorStandEntity stand) {

            ItemStack head =
                    stand.getEquippedStack(
                            EquipmentSlot.HEAD
                    );

            if (isOnboardingSheep(head)) {

                ONBOARD_ENTITIES.add(entity);
            }
        }
    }
}

public static void render(
        DrawContext context,
        float tickDelta
) {

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (!HyTrackConfig.sheepWarsEnabled) {
        return;
    }

    if (!cachedActive) {
        return;
    }

    if (client.player == null ||
            client.world == null ||
            client.options.hudHidden) {

        return;
    }

    if (HyTrackConfig.magicWoolTracer) {

        for (BlockPos pos : WOOL_TARGETS) {

            renderWoolTracer(
                    context,
                    client,
                    pos
            );
        }
    }

    if (HyTrackConfig.onboardTracer) {

    // Removed manual tickDelta calculation as it is now passed as an argument



        for (Entity entity : ONBOARD_ENTITIES) {

            if (!entity.isAlive()) {
                continue;
            }

            Vec3d position =
                    entity.getLerpedPos(tickDelta)
                            .add(
                                    0.0,
                                    entity.getHeight()
                                            * 0.5,
                                    0.0
                            );

            TracerRenderer.renderTargetLine(
                    context,
                    client,
                    position,
                    0xFFFFFFFF
            );
        }
    }

    renderHud(context, client);

    renderTeamPowerups(context, client, true);

    renderTeamPowerups(context, client, false);
}

private static void renderWoolTracer(
        DrawContext context,
        MinecraftClient client,
        BlockPos pos
) {

    BlockState state =
            client.world.getBlockState(pos);

    if (!isWool(state)) {
        return;
    }

    int rgb =
            state.getMapColor(
                    client.world,
                    pos
            ).color;

    int color =
            0xFF000000 | (rgb & 0xFFFFFF);

    TracerRenderer.renderTargetLine(
            context,
            client,
            new Vec3d(
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5
            ),
            color
    );
}

private static void renderHud(
        DrawContext context,
        MinecraftClient client
) {

    boolean detector =
            HyTrackConfig.bowEnchantDetector;

    boolean timer =
            HyTrackConfig.onboardTimer;

    if (!detector && !timer) {
        return;
    }

    List<String> lines =
            new ArrayList<>();

    List<Integer> colors =
            new ArrayList<>();

    if (detector) {

        Set<String> union =
                new LinkedHashSet<>();

        for (LinkedHashSet<String> enchants :
                BOW_ENCHANTS.values()) {

            union.addAll(enchants);
        }

        for (String enchant : union) {

            lines.add(enchant);
            colors.add(COLOR_ENCHANT);
        }
    }

    if (timer) {

        if (onboardSeconds <= 0) {

            lines.add("Onboard: NOW");
            colors.add(COLOR_ONBOARD_NOW);

            if (nextOnboardVisible) {

                lines.add(
                        "Next: " + nextOnboardSeconds
                );

                colors.add(COLOR_ONBOARD);
            }

        } else {

            lines.add(
                    "Onboard: " + onboardSeconds
            );
            colors.add(COLOR_ONBOARD);
        }
    }

    if (lines.isEmpty()) {
        return;
    }

    lines.add(0, "Sheep Helper");
    colors.add(0, COLOR_HEADER);

    List<Text> textLines =
            new ArrayList<>();

    for (int i = 0; i < lines.size(); i++) {

        textLines.add(
                Text.literal(lines.get(i))
                        .withColor(
                                colors.get(i)
                                        & 0xFFFFFF
                        )
        );
    }

    drawHudBox(
            context,
            client,
            textLines,
            HyTrackConfig.sheepHudX,
            HyTrackConfig.sheepHudY,
            HyTrackConfig.sheepHudScale
    );
}

private static void renderTeamPowerups(
        DrawContext context,
        MinecraftClient client,
        boolean current
) {

    if (!HyTrackConfig.teamPowerups) {
        return;
    }

    boolean enabled = current
            ? HyTrackConfig.currentTeamHud
            : HyTrackConfig.oppositeTeamHud;

    if (!enabled) {
        return;
    }

    if (POWERUPS.isEmpty()) {
        return;
    }

    if (client.player == null) {
        return;
    }

    String selfLabel =
            teamLabel(
                    client.player.getScoreboardTeam()
            );

    if (selfLabel == null) {
        return;
    }

    String team = current
            ? selfLabel
            : otherTeam(selfLabel);

    long now =
            client.world
                    .getLevelProperties()
                    .getTime();

    List<Text> lines =
            new ArrayList<>();

    for (Map.Entry<String, PowerupEntry> e :
            POWERUPS.entrySet()) {

        PowerupEntry entry = e.getValue();

        String key = e.getKey();

        int bar = key.indexOf('|');

        String keyTeam =
                bar >= 0
                        ? key.substring(0, bar)
                        : key;

        if (!team.equals(keyTeam)) {
            continue;
        }

        long remaining =
                entry.expireTick - now;

        if (remaining <= 0) {
            continue;
        }

        int seconds = (int) (
                (remaining + 19L) / 20L
        );

        lines.add(
                Text.literal(
                        entry.name + " " + seconds + "s"
                ).withColor(
                        entry.buff
                                ? COLOR_BUFF
                                        & 0xFFFFFF
                                : COLOR_DEBUFF
                                        & 0xFFFFFF
                )
        );
    }

    if (lines.isEmpty()) {
        return;
    }

    MutableText header =
            Text.literal(team)
                    .withColor(teamRgb(team));

    if (current) {

        header.append(
                Text.literal(" (CURRENT)")
                        .formatted(Formatting.WHITE)
        );
    }

    lines.add(0, header);

    drawHudBox(
            context,
            client,
            lines,
            current
                    ? HyTrackConfig.currentHudX
                    : HyTrackConfig.oppositeHudX,
            current
                    ? HyTrackConfig.currentHudY
                    : HyTrackConfig.oppositeHudY,
            current
                    ? HyTrackConfig.currentHudScale
                    : HyTrackConfig.oppositeHudScale
    );
}

private static String otherTeam(
        String label
) {

    return "BLUE".equals(label)
            ? "RED"
            : "BLUE";
}

private static void drawHudBox(
        DrawContext context,
        MinecraftClient client,
        List<Text> lines,
        double xPercent,
        double yPercent,
        double scale
) {

    if (lines.isEmpty()) {
        return;
    }

    int paddingX = 5;
    int paddingY = 2;
    int lineGap = 1;

    int textHeight =
            client.textRenderer.fontHeight;

    int textWidth = 0;

    for (Text line : lines) {

        textWidth = Math.max(
                textWidth,
                client.textRenderer.getWidth(line)
        );
    }

    int width =
            (int) (
                    (textWidth + paddingX * 2)
                            * scale
            );

    int contentHeight =
            lines.size() * textHeight
                    + (lines.size() - 1) * lineGap;

    int height =
            (int) (
                    (contentHeight + paddingY * 2)
                            * scale
            );

    int screenWidth =
            context.getScaledWindowWidth();

    int screenHeight =
            context.getScaledWindowHeight();

    int maxX =
            Math.max(
                    0,
                    screenWidth - width
            );

    int maxY =
            Math.max(
                    0,
                    screenHeight - height
            );

    int x = (int) (
            (xPercent / 100.0) * maxX
    );

    int y = (int) (
            (yPercent / 100.0) * maxY
    );

    x = Math.min(
            x,
            Math.max(0, screenWidth - width)
    );

    y = Math.min(
            y,
            Math.max(0, screenHeight - height)
    );

    int opacity =
            (int) (
                    HUD_OPACITY * 255.0
            );

    int rgb =
            HyTrackConfig.getBackgroundRgb();

    int backgroundColor =
            (opacity << 24) | rgb;

    context.fill(
            x,
            y,
            x + width,
            y + height,
            backgroundColor
    );

    context.getMatrices().pushMatrix();

    context.getMatrices().translate(
            (float) x,
            (float) y
    );

    context.getMatrices().scale(
            (float) scale,
            (float) scale
    );

    int lineY = paddingY;

    for (Text line : lines) {

        context.drawTextWithShadow(
                client.textRenderer,
                line,
                paddingX,
                lineY,
                0xFFFFFFFF
        );

        lineY += textHeight + lineGap;
    }

    context.getMatrices().popMatrix();
}

public static void renderWorld(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
    return;
}

}
