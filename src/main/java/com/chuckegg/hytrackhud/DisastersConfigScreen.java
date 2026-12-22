package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DisastersConfigScreen extends Screen {

private final Screen parent;

private ButtonWidget powerupBoxButton;
private ButtonWidget powerupTimerButton;
private ButtonWidget powerupTracerButton;
private ButtonWidget digSiteButton;
private ButtonWidget gateButton;
private HyTrackConfigScreen.ConfigSlider timerScaleSlider;

public DisastersConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "Disasters"
            )
    );

    this.parent = parent;
}

@Override
protected void init() {

    super.init();

    int centerX = this.width / 2;

    int fieldWidth = 300;

    int left = centerX - fieldWidth / 2;

    // Powerup Box toggle
    powerupBoxButton =
            ButtonWidget.builder(
                    powerupBoxText(),
                    button -> {
                        HyTrackConfig.disastersPowerupBoxEnabled =
                                !HyTrackConfig.disastersPowerupBoxEnabled;

                        HyTrackConfig.save();

                        powerupBoxButton.setMessage(
                                powerupBoxText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            powerupBoxButton
    );

    // Powerup Timer toggle
    powerupTimerButton =
            ButtonWidget.builder(
                    powerupTimerText(),
                    button -> {
                        HyTrackConfig.disastersPowerupTimerEnabled =
                                !HyTrackConfig.disastersPowerupTimerEnabled;

                        HyTrackConfig.save();

                        powerupTimerButton.setMessage(
                                powerupTimerText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            powerupTimerButton
    );

    // Powerup Tracer toggle
    powerupTracerButton =
            ButtonWidget.builder(
                    powerupTracerText(),
                    button -> {
                        HyTrackConfig.disastersPowerupTracerEnabled =
                                !HyTrackConfig.disastersPowerupTracerEnabled;
                        HyTrackConfig.save();
                        powerupTracerButton.setMessage(
                                powerupTracerText()
                        );
                    }
            ).dimensions(
                    left,
                    100,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            powerupTracerButton
    );

    // Dig Site toggle
    digSiteButton =
            ButtonWidget.builder(
                    digSiteText(),
                    button -> {
                        HyTrackConfig.disastersDigSiteEnabled =
                                !HyTrackConfig.disastersDigSiteEnabled;
                        HyTrackConfig.save();
                        digSiteButton.setMessage(
                                digSiteText()
                        );
                    }
            ).dimensions(
                    left,
                    130,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            digSiteButton
    );
    // Gate to Disasters toggle
    gateButton =
            ButtonWidget.builder(
                    gateText(),
                    button -> {
                        HyTrackConfig.disastersGateEnabled =
                                !HyTrackConfig.disastersGateEnabled;
                        HyTrackConfig.save();
                        gateButton.setMessage(
                                gateText()
                        );
                    }
            ).dimensions(
                    left,
                    160,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            gateButton
    );

    // Timer scale slider 0.25 - 5
    timerScaleSlider =
            new HyTrackConfigScreen.ConfigSlider(
                    left,
                    190,
                    fieldWidth,
                    20,
                    (HyTrackConfig.disastersTimerScale - 0.25) / 4.75
            ) {
                @Override
                protected void updateMessage() {
                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Timer scale: %.2fx",
                                            HyTrackConfig.disastersTimerScale
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {
                    HyTrackConfig.disastersTimerScale =
                            0.25 + this.value * 4.75;
                }
            };

    timerScaleSlider.refreshMessage();

    this.addDrawableChild(
            timerScaleSlider
    );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    centerX - 155,
                    255,
                    100,
                    20
            ).build()
    );

    // Done
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Done"),
                    button ->
                            saveAndClose()
            ).dimensions(
                    centerX + 55,
                    255,
                    100,
                    20
            ).build()
    );
}

private Text powerupBoxText() {
    return Text.literal(
            "Powerup Box: "
                    + (HyTrackConfig.disastersPowerupBoxEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text powerupTimerText() {
    return Text.literal(
            "Powerup Timer: "
                    + (HyTrackConfig.disastersPowerupTimerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text powerupTracerText() {
    return Text.literal(
            "Powerup Tracer: "
                    + (HyTrackConfig.disastersPowerupTracerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text gateText() {
    return Text.literal(
            "Gate to Disasters: "
                    + (HyTrackConfig.disastersGateEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text digSiteText() {
    return Text.literal(
            "Dig Sites: "
                    + (HyTrackConfig.disastersDigSiteEnabled
                    ? "ON"
                    : "OFF")
    );
}

private void resetFields() {
    HyTrackConfig.disastersPowerupBoxEnabled = true;
    HyTrackConfig.disastersPowerupTimerEnabled = true;
    HyTrackConfig.disastersPowerupTracerEnabled = false;
    HyTrackConfig.disastersDigSiteEnabled = true;
    HyTrackConfig.disastersGateEnabled = true;
    HyTrackConfig.disastersTimerScale = 1.0;
    HyTrackConfig.save();

    powerupBoxButton.setMessage(
            powerupBoxText()
    );

    powerupTimerButton.setMessage(
            powerupTimerText()
    );

    powerupTracerButton.setMessage(
            powerupTracerText()
    );

    gateButton.setMessage(
            gateText()
    );

    timerScaleSlider.setValuePublic(
            (HyTrackConfig.disastersTimerScale - 0.25) / 4.75
    );
}

private void saveAndClose() {
    HyTrackConfig.save();

    if (this.client != null) {
        this.client.setScreen(
                parent
        );
    }
}

@Override
public void close() {
    saveAndClose();
}

@Override
public void render(
        DrawContext context,
        int mouseX,
        int mouseY,
        float delta
) {

    int centerX = this.width / 2;

    context.drawCenteredTextWithShadow(
            this.textRenderer,
            this.title,
            centerX,
            15,
            0xFFFFFFFF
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
