package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SheepWarsConfigScreen extends Screen {

private final Screen parent;

private ButtonWidget woolTracerButton;
private ButtonWidget woolTimerButton;

private ButtonWidget bowDetectorButton;
private ButtonWidget onboardTimerButton;

private ButtonWidget onboardTracerButton;
private ButtonWidget teamPowerupsButton;

private ButtonWidget currentTeamHudButton;
private ButtonWidget oppositeTeamHudButton;

private ButtonWidget onboardFlaggerButton;

private ButtonWidget titleBiggerButton;
private ButtonWidget titlePunchButton;
private ButtonWidget titleExplosiveButton;

private ButtonWidget prioritizeBlackHolesButton;

public SheepWarsConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "Sheep Wars Settings"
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

    // Magic wool tracer toggle
    woolTracerButton =
            ButtonWidget.builder(
                    woolTracerText(),
                    button -> {

                        HyTrackConfig.magicWoolTracer =
                                !HyTrackConfig.magicWoolTracer;

                        HyTrackConfig.save();

                        woolTracerButton.setMessage(
                                woolTracerText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            woolTracerButton
    );

    // Magic wool timer toggle
    woolTimerButton =
            ButtonWidget.builder(
                    woolTimerText(),
                    button -> {

                        HyTrackConfig.magicWoolTimer =
                                !HyTrackConfig.magicWoolTimer;

                        HyTrackConfig.save();

                        woolTimerButton.setMessage(
                                woolTimerText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            woolTimerButton
    );

    // Bow enchant detector toggle
    bowDetectorButton =
            ButtonWidget.builder(
                    bowDetectorText(),
                    button -> {

                        HyTrackConfig.bowEnchantDetector =
                                !HyTrackConfig.bowEnchantDetector;

                        HyTrackConfig.save();

                        bowDetectorButton.setMessage(
                                bowDetectorText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            bowDetectorButton
    );

    // Onboard timer toggle
    onboardTimerButton =
            ButtonWidget.builder(
                    onboardTimerText(),
                    button -> {

                        HyTrackConfig.onboardTimer =
                                !HyTrackConfig.onboardTimer;

                        HyTrackConfig.save();

                        onboardTimerButton.setMessage(
                                onboardTimerText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            onboardTimerButton
    );

    // Onboard tracer toggle
    onboardTracerButton =
            ButtonWidget.builder(
                    onboardTracerText(),
                    button -> {

                        HyTrackConfig.onboardTracer =
                                !HyTrackConfig.onboardTracer;

                        HyTrackConfig.save();

                        onboardTracerButton.setMessage(
                                onboardTracerText()
                        );
                    }
            ).dimensions(
                    left,
                    100,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            onboardTracerButton
    );

    // Team powerups toggle
    teamPowerupsButton =
            ButtonWidget.builder(
                    teamPowerupsText(),
                    button -> {

                        HyTrackConfig.teamPowerups =
                                !HyTrackConfig.teamPowerups;

                        HyTrackConfig.save();

                        teamPowerupsButton.setMessage(
                                teamPowerupsText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    100,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            teamPowerupsButton
    );

    // Current team HUD toggle
    currentTeamHudButton =
            ButtonWidget.builder(
                    currentTeamHudText(),
                    button -> {

                        HyTrackConfig.currentTeamHud =
                                !HyTrackConfig.currentTeamHud;

                        HyTrackConfig.save();

                        currentTeamHudButton.setMessage(
                                currentTeamHudText()
                        );
                    }
            ).dimensions(
                    left,
                    130,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            currentTeamHudButton
    );

    // Opposite team HUD toggle
    oppositeTeamHudButton =
            ButtonWidget.builder(
                    oppositeTeamHudText(),
                    button -> {

                        HyTrackConfig.oppositeTeamHud =
                                !HyTrackConfig.oppositeTeamHud;

                        HyTrackConfig.save();

                        oppositeTeamHudButton.setMessage(
                                oppositeTeamHudText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    130,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            oppositeTeamHudButton
    );

    // Onboard flagger toggle
    onboardFlaggerButton =
            ButtonWidget.builder(
                    onboardFlaggerText(),
                    button -> {

                        HyTrackConfig.onboardFlagger =
                                !HyTrackConfig.onboardFlagger;

                        HyTrackConfig.save();

                        onboardFlaggerButton.setMessage(
                                onboardFlaggerText()
                        );
                    }
            ).dimensions(
                    left,
                    160,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            onboardFlaggerButton
    );

    // Prioritize Black Holes toggle
    prioritizeBlackHolesButton =
            ButtonWidget.builder(
                    prioritizeBlackHolesText(),
                    button -> {

                        HyTrackConfig.prioritizeBlackHoles =
                                !HyTrackConfig.prioritizeBlackHoles;

                        HyTrackConfig.save();

                        prioritizeBlackHolesButton.setMessage(
                                prioritizeBlackHolesText()
                        );
                    }
            ).dimensions(
                    left,
                    196,
                    300,
                    20
            ).build();

    this.addDrawableChild(
            prioritizeBlackHolesButton
    );

    // HUD positions subscreen
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("HUD Positions..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new SheepHudPositionsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    left + 155,
                    160,
                    145,
                    20
            ).build()
    );

    // Title alert: Bigger Explosions
    titleBiggerButton =
            ButtonWidget.builder(
                    titleBiggerText(),
                    button -> {

                        HyTrackConfig.titleBiggerExplosions =
                                !HyTrackConfig.titleBiggerExplosions;

                        HyTrackConfig.save();

                        titleBiggerButton.setMessage(
                                titleBiggerText()
                        );
                    }
            ).dimensions(
                    left,
                    226,
                    95,
                    20
            ).build();

    this.addDrawableChild(
            titleBiggerButton
    );

    // Title alert: Punch Bows
    titlePunchButton =
            ButtonWidget.builder(
                    titlePunchText(),
                    button -> {

                        HyTrackConfig.titlePunchBows =
                                !HyTrackConfig.titlePunchBows;

                        HyTrackConfig.save();

                        titlePunchButton.setMessage(
                                titlePunchText()
                        );
                    }
            ).dimensions(
                    left + 103,
                    226,
                    95,
                    20
            ).build();

    this.addDrawableChild(
            titlePunchButton
    );

    // Title alert: Explosive Arrows
    titleExplosiveButton =
            ButtonWidget.builder(
                    titleExplosiveText(),
                    button -> {

                        HyTrackConfig.titleExplosiveArrows =
                                !HyTrackConfig.titleExplosiveArrows;

                        HyTrackConfig.save();

                        titleExplosiveButton.setMessage(
                                titleExplosiveText()
                        );
                    }
            ).dimensions(
                    left + 206,
                    226,
                    95,
                    20
            ).build();

    this.addDrawableChild(
            titleExplosiveButton
    );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetToggles()
            ).dimensions(
                    left,
                    256,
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
                    256,
                    145,
                    20
            ).build()
    );
}

private Text woolTracerText() {

    return Text.literal(
            "Wool Tracer: "
                    + (HyTrackConfig.magicWoolTracer
                    ? "ON"
                    : "OFF")
    );
}

private Text woolTimerText() {

    return Text.literal(
            "Wool Timer: "
                    + (HyTrackConfig.magicWoolTimer
                    ? "ON"
                    : "OFF")
    );
}

private Text bowDetectorText() {

    return Text.literal(
            "Bow Enchants: "
                    + (HyTrackConfig.bowEnchantDetector
                    ? "ON"
                    : "OFF")
    );
}

private Text onboardTimerText() {

    return Text.literal(
            "Onboard Timer: "
                    + (HyTrackConfig.onboardTimer
                    ? "ON"
                    : "OFF")
    );
}

private Text onboardTracerText() {

    return Text.literal(
            "Onboard Tracer: "
                    + (HyTrackConfig.onboardTracer
                    ? "ON"
                    : "OFF")
    );
}

private Text teamPowerupsText() {

    return Text.literal(
            "Team Powerups: "
                    + (HyTrackConfig.teamPowerups
                    ? "ON"
                    : "OFF")
    );
}

private Text currentTeamHudText() {

    return Text.literal(
            "Current Team HUD: "
                    + (HyTrackConfig.currentTeamHud
                    ? "ON"
                    : "OFF")
    );
}

private Text oppositeTeamHudText() {

    return Text.literal(
            "Opposite Team HUD: "
                    + (HyTrackConfig.oppositeTeamHud
                    ? "ON"
                    : "OFF")
    );
}

private Text onboardFlaggerText() {

    return Text.literal(
            "Onboard Flagger: "
                    + (HyTrackConfig.onboardFlagger
                    ? "ON"
                    : "OFF")
    );
}

private Text prioritizeBlackHolesText() {

    return Text.literal(
            "Prioritize Black Holes: "
                    + (HyTrackConfig.prioritizeBlackHoles
                    ? "ON"
                    : "OFF")
    );
}

private Text titleBiggerText() {

    return Text.literal(
            "Bigger: "
                    + (HyTrackConfig.titleBiggerExplosions
                    ? "ON"
                    : "OFF")
    );
}

private Text titlePunchText() {

    return Text.literal(
            "Punch: "
                    + (HyTrackConfig.titlePunchBows
                    ? "ON"
                    : "OFF")
    );
}

private Text titleExplosiveText() {

    return Text.literal(
            "Explosive: "
                    + (HyTrackConfig.titleExplosiveArrows
                    ? "ON"
                    : "OFF")
    );
}

private void resetToggles() {

    HyTrackConfig.resetSheepWars();

    woolTracerButton.setMessage(
            woolTracerText()
    );

    woolTimerButton.setMessage(
            woolTimerText()
    );

    bowDetectorButton.setMessage(
            bowDetectorText()
    );

    onboardTimerButton.setMessage(
            onboardTimerText()
    );

    onboardTracerButton.setMessage(
            onboardTracerText()
    );

    teamPowerupsButton.setMessage(
            teamPowerupsText()
    );

    currentTeamHudButton.setMessage(
            currentTeamHudText()
    );

    oppositeTeamHudButton.setMessage(
            oppositeTeamHudText()
    );

    onboardFlaggerButton.setMessage(
            onboardFlaggerText()
    );

    prioritizeBlackHolesButton.setMessage(
            prioritizeBlackHolesText()
    );

    titleBiggerButton.setMessage(
            titleBiggerText()
    );

    titlePunchButton.setMessage(
            titlePunchText()
    );

    titleExplosiveButton.setMessage(
            titleExplosiveText()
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

    int left =
            this.width / 2 - 150;

    context.drawCenteredTextWithShadow(
            this.textRenderer,
            this.title,
            this.width / 2,
            15,
            0xFFFFFFFF
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Title alerts (enemy team only):"
            ),
            left,
            186,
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
