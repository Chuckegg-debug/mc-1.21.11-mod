package com.chuckegg.hytrackhud;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class TurboBypass {

private static boolean hytrack$discovered = false;
private static Method hytrack$setTurbo = null;
private static boolean hytrack$setTurboStatic = false;
private static Method hytrack$isTurbo = null;
private static boolean hytrack$isTurboStatic = false;
private static Method hytrack$stopTurbo = null;
private static boolean hytrack$available = false;

private static final String[] FALLBACK_CLASSES = {
        "com.moonsworth.lunar.ICRRICRRRCICORORIRRCHIORCICOHO."
                + "OOIRHHHHCOOOHOHRHRHHCCIIIOOIRO."
                + "CRHOIHOORHICOCOCCCCRRIRICCIRCR."
                + "CRHOIHOORHICOCOCCCCRRIRICCIRCR",
        "com.moonsworth.lunar.client.OCOHHCCOROOHIHHRRIIHRHCIRIHIRI."
                + "OIHCRCHCIHORRCCIHOCIOHHHHCCRCH."
                + "CRHOIHOORHICOCOCCCCRRIRICCIRCR."
                + "ROROOCIIRHIOOCHORIOHIHHHOCHRIO."
                + "HRIIRRIOOCRCCIOHOOOOCCHCCICCHR."
                + "CRHOIHOORHICOCOCCCCRRIRICCIRCR"
};

private TurboBypass() {
}

public static void tick() {

    if (!HyTrackConfig.renderEnabled) {
        return;
    }

    MinecraftClient client =
            MinecraftClient.getInstance();

    if (client.world == null) {
        return;
    }

    if (!hytrack$discovered) {
        hytrack$discovered = true;
        discover();
    }

    if (!hytrack$available) {
        return;
    }

    boolean passiveEsp =
            HyTrackConfig.passiveMobEspEnabled;

    for (Entity entity :
            client.world.getEntities()) {

        if (entity instanceof PlayerEntity player) {

            if (!player.isAlive()
                    || player.isSpectator()) {
                continue;
            }

            clearTurbo(
                    player,
                    hytrack$entityLabel(player)
            );

            continue;
        }

        if (entity instanceof ItemEntity) {

            clearTurbo(
                    entity,
                    "item:"
                            + entity.getName()
                            .getString()
            );

            continue;
        }

        if (passiveEsp
                && entity instanceof PassiveEntity) {

            clearTurbo(
                    entity,
                    "passive:"
                            + entity.getName()
                            .getString()
            );
        }
    }
}

public static void clearTurbo(
        Entity entity,
        String name
) {

    if (!hytrack$discovered) {
        hytrack$discovered = true;
        discover();
    }

    if (!hytrack$available) {
        return;
    }

    boolean wasTurbo = hytrack$readIsTurbo(entity);

    if (!wasTurbo) {
        return;
    }

    try {

        if (hytrack$setTurboStatic) {
            hytrack$setTurbo.invoke(
                    null,
                    entity,
                    false
            );
        } else {
            hytrack$setTurbo.invoke(
                    entity,
                    false
            );
        }

    } catch (Throwable t) {

        DebugLog.log(
                "turbo-err",
                "setTurbo failed for "
                        + name
                        + ": "
                        + t
        );

        return;
    }

    if (hytrack$stopTurbo != null) {

        try {

            hytrack$stopTurbo.invoke(entity);

        } catch (Throwable t) {

            DebugLog.log(
                    "turbo-err",
                    "stopTurbo failed for "
                            + name
                            + ": "
                            + t
            );
        }
    }

    boolean nowTurbo = hytrack$readIsTurbo(entity);

    DebugLog.log(
            "turbo-clear",
            "cleared turbo for "
                    + name
                    + ": isTurbo was="
                    + wasTurbo
                    + " now="
                    + nowTurbo
                    + " via="
                    + hytrack$setTurbo
                            .getDeclaringClass()
                            .getName()
                    + "#"
                    + hytrack$setTurbo.getName()
                    + "(" + parameterTypes(
                            hytrack$setTurbo
                    ) + ")"
                    + (hytrack$setTurboStatic
                            ? " static"
                            : " instance")
                    + (hytrack$stopTurbo != null
                            ? " +stopTurbo"
                            : "")
    );
}

private static String hytrack$entityLabel(
        Entity entity
) {

    if (entity instanceof PlayerEntity player) {

        String name =
                hytrack$profileName(player);

        if (name != null) {
            return name;
        }
    }

    return entity.getName().getString();
}

private static String hytrack$profileName(
        PlayerEntity player
) {

    GameProfile profile =
            player.getGameProfile();

    if (profile == null || profile.name() == null) {
        return null;
    }

    return profile.name();
}

private static boolean hytrack$readIsTurbo(
        Entity entity
) {

    if (hytrack$isTurbo == null) {
        return false;
    }

    try {

        if (hytrack$isTurboStatic) {

            if (hytrack$isTurbo.getParameterCount()
                    == 0) {
                return (boolean)
                        hytrack$isTurbo.invoke(null);
            }

            return (boolean) hytrack$isTurbo.invoke(
                    null,
                    entity
            );
        }

        return (boolean) hytrack$isTurbo.invoke(
                entity
        );

    } catch (Throwable t) {
        return false;
    }
}

private static void discover() {

    List<String> found = new ArrayList<>();

    collectMethods(
            Entity.class,
            found
    );

    boolean entityHasTurbo = false;

    for (String entry : found) {
        if (entry.toLowerCase().contains("turbo")) {
            entityHasTurbo = true;
            break;
        }
    }

    if (!entityHasTurbo) {

        for (String className : FALLBACK_CLASSES) {

            try {
                Class<?> clazz =
                        Class.forName(className);

                List<String> bridgeFound =
                        new ArrayList<>();

                collectMethods(
                        clazz,
                        bridgeFound
                );

                for (String entry : bridgeFound) {
                    found.add(
                            "via " + className
                                    + " : " + entry
                    );
                }

            } catch (Throwable ignored) {
            }
        }
    }

    resolveSetTurbo(Entity.class);
    resolveIsTurbo(Entity.class);
    resolveStopTurbo(Entity.class);

    if (hytrack$setTurbo == null) {

        for (String className : FALLBACK_CLASSES) {

            try {
                Class<?> clazz =
                        Class.forName(className);

                if (resolveSetTurbo(clazz)) {
                    break;
                }

            } catch (Throwable ignored) {
            }
        }
    }

    if (hytrack$isTurbo == null) {

        for (String className : FALLBACK_CLASSES) {

            try {
                Class<?> clazz =
                        Class.forName(className);

                if (resolveIsTurbo(clazz)) {
                    break;
                }

            } catch (Throwable ignored) {
            }
        }
    }

    if (hytrack$stopTurbo == null) {

        for (String className : FALLBACK_CLASSES) {

            try {
                Class<?> clazz =
                        Class.forName(className);

                if (resolveStopTurbo(clazz)) {
                    break;
                }

            } catch (Throwable ignored) {
            }
        }
    }

    hytrack$available = hytrack$setTurbo != null;

    found.add(
            "resolve isTurbo="
                    + (hytrack$isTurbo != null
                            ? hytrack$isTurbo
                                    .getDeclaringClass()
                                    .getName()
                                    + "#"
                                    + hytrack$isTurbo
                                            .getName()
                                    + "("
                                    + parameterTypes(
                                            hytrack$isTurbo
                                    )
                                    + ")"
                                    + (hytrack$isTurboStatic
                                            ? " static"
                                            : " instance")
                            : "NOT FOUND")
    );

    found.add(
            "resolve stopTurbo="
                    + (hytrack$stopTurbo != null
                            ? hytrack$stopTurbo
                                    .getDeclaringClass()
                                    .getName()
                                    + "#"
                                    + hytrack$stopTurbo
                                            .getName()
                                    + "("
                                    + parameterTypes(
                                            hytrack$stopTurbo
                                    )
                                    + ") instance"
                            : "NOT FOUND")
    );

    found.add(
            "resolve isTurbo="
                    + (hytrack$isTurbo != null
                            ? hytrack$isTurbo
                                    .getDeclaringClass()
                                    .getName()
                                    + "#"
                                    + hytrack$isTurbo
                                            .getName()
                                    + "("
                                    + parameterTypes(
                                            hytrack$isTurbo
                                    )
                                    + ")"
                            : "NOT FOUND")
    );

    found.add(
            "available=" + hytrack$available
    );

    logDump(
            "turbo-discover",
            found
    );

    logClassSurface(
            "turbo-wr",
            WorldRenderer.class
    );

    logClassSurface(
            "turbo-erm",
            EntityRenderManager.class
    );
}

private static boolean resolveSetTurbo(
        Class<?> clazz
) {

    for (Method method : allMethods(clazz)) {

        String lower =
                method.getName().toLowerCase();

        if (!lower.contains("setturbo")) {
            continue;
        }

        boolean isStatic =
                Modifier.isStatic(
                        method.getModifiers()
                );

        boolean entityBoolean =
                method.getParameterCount() == 2
                        && method.getParameterTypes()[1]
                                == boolean.class
                        && method.getParameterTypes()[0]
                                .isAssignableFrom(
                                        Entity.class
                                );

        if (entityBoolean && isStatic) {

            method.setAccessible(true);

            hytrack$setTurbo = method;
            hytrack$setTurboStatic = true;

            return true;
        }

        boolean instanceBoolean =
                !isStatic
                        && method.getParameterCount()
                                == 1
                        && method.getParameterTypes()[0]
                                == boolean.class;

        if (instanceBoolean) {

            method.setAccessible(true);

            hytrack$setTurbo = method;
            hytrack$setTurboStatic = false;

            return true;
        }

        if (isStatic
                && method.getParameterCount() == 1
                && method.getParameterTypes()[0]
                        == boolean.class) {

            DebugLog.log(
                    "turbo-global",
                    "found GLOBAL static setTurbo(boolean) "
                            + "on "
                            + method.getDeclaringClass()
                                    .getName()
                            + " - not invoking "
                            + "(would disable turbo "
                            + "globally)"
            );
        }
    }

    return false;
}

private static boolean resolveIsTurbo(
        Class<?> clazz
) {

    for (Method method : allMethods(clazz)) {

        String lower =
                method.getName().toLowerCase();

        if (!lower.contains("isturbo")) {
            continue;
        }

        boolean isStatic =
                Modifier.isStatic(
                        method.getModifiers()
                );

        if (isStatic
                && method.getParameterCount() == 1
                && method.getParameterTypes()[0]
                        .isAssignableFrom(
                                Entity.class
                        )
                && method.getReturnType()
                        == boolean.class) {

            method.setAccessible(true);

            hytrack$isTurbo = method;
            hytrack$isTurboStatic = true;

            return true;
        }

        if (!isStatic
                && method.getParameterCount() == 0
                && method.getReturnType()
                        == boolean.class) {

            method.setAccessible(true);

            hytrack$isTurbo = method;
            hytrack$isTurboStatic = false;

            return true;
        }
    }

    return false;
}

private static boolean resolveStopTurbo(
        Class<?> clazz
) {

    for (Method method : allMethods(clazz)) {

        String lower =
                method.getName().toLowerCase();

        if (!lower.contains("stopturbo")) {
            continue;
        }

        boolean isStatic =
                Modifier.isStatic(
                        method.getModifiers()
                );

        if (!isStatic
                && method.getParameterCount() == 0) {

            method.setAccessible(true);

            hytrack$stopTurbo = method;

            return true;
        }
    }

    return false;
}

private static void collectMethods(
        Class<?> clazz,
        List<String> out
) {

    for (Method method : allMethods(clazz)) {

        String lower =
                method.getName().toLowerCase();

        if (lower.contains("turbo")
                || method.getName()
                        .startsWith("lunar$")) {

            out.add(
                    method.getName()
                            + "("
                            + parameterTypes(method)
                            + ")"
                            + (Modifier.isStatic(
                                    method.getModifiers()
                            ) ? " static" : "")
            );
        }
    }
}

private static void logClassSurface(
        String key,
        Class<?> clazz
) {

    List<String> surface = new ArrayList<>();

    for (Method method :
            clazz.getDeclaredMethods()) {

        String lower =
                method.getName().toLowerCase();

        if (lower.contains("turbo")
                || method.getName()
                        .startsWith("lunar$")) {

            surface.add(
                    method.getName()
                            + "("
                            + parameterTypes(method)
                            + ")"
            );
        }
    }

    if (surface.isEmpty()) {
        surface.add("(none)");
    }

    logDump(key, surface);
}

private static List<Method> allMethods(
        Class<?> clazz
) {

    List<Method> methods = new ArrayList<>();

    Class<?> current = clazz;

    while (current != null) {

        for (Method method :
                current.getDeclaredMethods()) {
            methods.add(method);
        }

        for (Class<?> iface :
                current.getInterfaces()) {
            addInterfaceMethods(
                    iface,
                    methods
            );
        }

        current = current.getSuperclass();
    }

    for (Method method : clazz.getMethods()) {
        if (!methods.contains(method)) {
            methods.add(method);
        }
    }

    return methods;
}

private static void addInterfaceMethods(
        Class<?> iface,
        List<Method> methods
) {

    for (Method method :
            iface.getDeclaredMethods()) {
        methods.add(method);
    }

    for (Class<?> parent :
            iface.getInterfaces()) {
        addInterfaceMethods(
                parent,
                methods
        );
    }
}

private static String parameterTypes(
        Method method
) {

    StringBuilder builder =
            new StringBuilder();

    Class<?>[] params =
            method.getParameterTypes();

    for (int i = 0; i < params.length; i++) {

        if (i > 0) {
            builder.append(',');
        }

        builder.append(
                params[i].getSimpleName()
        );
    }

    return builder.toString();
}

private static void logDump(
        String key,
        List<String> lines
) {

    StringBuilder builder =
            new StringBuilder();

    for (String line : lines) {

        if (builder.length() > 0) {
            builder.append(" | ");
        }

        builder.append(line);
    }

    DebugLog.log(
            key,
            key + ": " + builder
    );
}

}
