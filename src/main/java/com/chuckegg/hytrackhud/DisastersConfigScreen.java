package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DisastersConfigScreen extends Screen {

private final Screen parent;

private ButtonWidget powerupBoxButton;
private ButtonWidget powerupTimerButton;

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

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    centerX - 155,
                    225,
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
                    225,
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

private void resetFields() {
    HyTrackConfig.disastersPowerupBoxEnabled = true;
    HyTrackConfig.disastersPowerupTimerEnabled = true;
    HyTrackConfig.save();

    powerupBoxButton.setMessage(
            powerupBoxText()
    );

    powerupTimerButton.setMessage(
            powerupTimerText()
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
