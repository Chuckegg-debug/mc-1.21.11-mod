package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DebugConfigScreen extends Screen {

private static final String[] KEYS = {
        "chams_layer",
        "chams_tex",
        "chams_err",
        "knife_first_",
        "knife_path",
        "knife_alert",
        "outline_cmd",
        "outline_draw",
        "self_role",
        "ready",
        "boost",
        "sheep_patterns",
        "sheep_kill",
        "sheep_active",
        "sheep_sidebar",
        "sheep_started",
        "sheep_title",
        "sheep_wool",
        "sheep_bow",
        "sheep_powerup",
        "sheep_regen",
        "alpha_revealed",
        "onb_item",
        "state-item-",
        "state-passive",
        "state-mob",
        "state-player-",
        "turbo-discover",
        "turbo-wr",
        "turbo-erm",
        "turbo-err",
        "turbo-clear",
        "turbo-global",
        "auto_lobby",
        "auto_lobby_murderer",
        "auto_lobby_knife",
        "auto_lobby_fall",
        "auto_lobby_arrow",
        "nojumpdelay",
        "disasters_powerup",
        "discord_rpc",
        "player_count",
        "debug_mm_utils_tick",
        "debug_mm_utils_player",
        "debug_mm_utils_detect",
        "debug_mm_utils_render",
        "clutch_assist",
        "overlay_debug_gamemode",
        "overlay_debug_prefetch",
        "overlay_debug_render",
        "overlay_debug_fetch"
};

private static final int PER_PAGE = 12;

private static final int PAGE_COUNT = 5;

private final Screen parent;

private int page = 0;

private ButtonWidget masterButton;

private final ButtonWidget[] keyButtons =
        new ButtonWidget[PER_PAGE];

public DebugConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "Debug Logging"
            )
    );

    this.parent = parent;
}

@Override
protected void init() {

    super.init();

    int centerX =
            this.width / 2;

    int left =
            centerX - 150;

    // Master toggle
    masterButton =
            ButtonWidget.builder(
                    masterText(),
                    button -> {

                        HyTrackConfig.debugLogging =
                                !HyTrackConfig.debugLogging;

                        HyTrackConfig.save();

                        masterButton.setMessage(
                                masterText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    300,
                    20
            ).build();

    this.addDrawableChild(
            masterButton
    );

    // Key toggles
    for (int i = 0; i < PER_PAGE; i++) {

        int slot = i;

        ButtonWidget button =
                ButtonWidget.builder(
                        Text.literal(""),
                        b -> toggleKey(slot)
                ).dimensions(
                        left + (i % 2) * 155,
                        70 + (i / 2) * 30,
                        145,
                        20
                ).build();

        keyButtons[i] = button;

        this.addDrawableChild(
                button
        );
    }

    refreshKeyButtons();

    // Previous page
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Prev"),
                    button -> {

                        if (page > 0) {
                            page--;
                        }

                        refreshKeyButtons();
                    }
            ).dimensions(
                    left,
                    250,
                    70,
                    20
            ).build()
    );

    // Next page
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Next"),
                    button -> {

                        if (page < PAGE_COUNT - 1) {
                            page++;
                        }

                        refreshKeyButtons();
                    }
            ).dimensions(
                    left + 230,
                    250,
                    70,
                    20
            ).build()
    );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button -> {

                        HyTrackConfig
                                .debugKeyToggles
                                .clear();

                        HyTrackConfig.save();

                        refreshKeyButtons();
                    }
            ).dimensions(
                    left,
                    280,
                    145,
                    20
            ).build()
    );

    // Done
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Done"),
                    button ->
                            goBack()
            ).dimensions(
                    left + 155,
                    280,
                    145,
                    20
            ).build()
    );
}

private void toggleKey(int slot) {

    int index = page * PER_PAGE + slot;

    if (index >= KEYS.length) {
        return;
    }

    String key = KEYS[index];

    HyTrackConfig.debugKeyToggles.put(
            key,
            !HyTrackConfig.debugKeyEnabled(key)
    );

    HyTrackConfig.save();

    refreshKeyButtons();
}

private void refreshKeyButtons() {

    for (int i = 0; i < PER_PAGE; i++) {

        int index = page * PER_PAGE + i;

        ButtonWidget button =
                keyButtons[i];

        if (button == null) {
            continue;
        }

        if (index >= KEYS.length) {

            button.visible = false;

            continue;
        }

        button.visible = true;

        button.setMessage(
                keyText(index)
        );
    }
}

private Text masterText() {

    return Text.literal(
            "Debug Logging: "
                    + (HyTrackConfig.debugLogging
                    ? "ON"
                    : "OFF")
    );
}

private Text keyText(int index) {

    String key = KEYS[index];

    return Text.literal(
            key + ": "
                    + (HyTrackConfig.debugKeyEnabled(key)
                    ? "ON"
                    : "OFF")
    );
}

private void goBack() {

    HyTrackConfig.save();

    if (this.client != null) {

        this.client.setScreen(
                parent
        );
    }
}

@Override
public void close() {

    goBack();
}

@Override
public void render(
        DrawContext context,
        int mouseX,
        int mouseY,
        float delta
) {

    int centerX =
            this.width / 2;

    int left =
            centerX - 150;

    context.drawCenteredTextWithShadow(
            this.textRenderer,
            this.title,
            centerX,
            15,
            0xFFFFFFFF
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Controls [HyTrack] lines in latest.log"
            ),
            left,
            28,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Page " + (page + 1)
                            + " of " + PAGE_COUNT
            ),
            left + 85,
            256,
            0xFFAAAAAA
    );

    super.render(
            context,
            mouseX,
            mouseY,
            delta
    );
}

@Override
public boolean shouldPause() {

    return false;
}

}
