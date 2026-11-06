package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;

public class SheepHudPositionsScreen extends Screen {

private final Screen parent;

private TextFieldWidget sheepXField;
private TextFieldWidget sheepYField;

private TextFieldWidget currentXField;
private TextFieldWidget currentYField;

private TextFieldWidget oppositeXField;
private TextFieldWidget oppositeYField;

private HyTrackConfigScreen.ConfigSlider sheepScaleSlider;
private HyTrackConfigScreen.ConfigSlider currentScaleSlider;
private HyTrackConfigScreen.ConfigSlider oppositeScaleSlider;

public SheepHudPositionsScreen(Screen parent) {
    super(
            Text.literal(
                    "Sheep Wars HUD Positions"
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

    // Sheep Helper HUD
    sheepXField =
            makeField(
                    left,
                    62,
                    HyTrackConfig.sheepHudX,
                    "Sheep X"
            );

    sheepYField =
            makeField(
                    left + 70,
                    62,
                    HyTrackConfig.sheepHudY,
                    "Sheep Y"
            );

    sheepScaleSlider =
            makeScaleSlider(
                    left + 145,
                    62,
                    HyTrackConfig.sheepHudScale,
                    value ->
                            HyTrackConfig.sheepHudScale =
                                    value
            );

    // Current team HUD
    currentXField =
            makeField(
                    left,
                    119,
                    HyTrackConfig.currentHudX,
                    "Current X"
            );

    currentYField =
            makeField(
                    left + 70,
                    119,
                    HyTrackConfig.currentHudY,
                    "Current Y"
            );

    currentScaleSlider =
            makeScaleSlider(
                    left + 145,
                    119,
                    HyTrackConfig.currentHudScale,
                    value ->
                            HyTrackConfig.currentHudScale =
                                    value
            );

    // Opposite team HUD
    oppositeXField =
            makeField(
                    left,
                    176,
                    HyTrackConfig.oppositeHudX,
                    "Opposite X"
            );

    oppositeYField =
            makeField(
                    left + 70,
                    176,
                    HyTrackConfig.oppositeHudY,
                    "Opposite Y"
            );

    oppositeScaleSlider =
            makeScaleSlider(
                    left + 145,
                    176,
                    HyTrackConfig.oppositeHudScale,
                    value ->
                            HyTrackConfig.oppositeHudScale =
                                    value
            );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    left,
                    210,
                    145,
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
                    left + 155,
                    210,
                    145,
                    20
            ).build()
    );
}

private TextFieldWidget makeField(
        int x,
        int y,
        double value,
        String label
) {

    TextFieldWidget field =
            new TextFieldWidget(
                    this.textRenderer,
                    x,
                    y,
                    60,
                    20,
                    Text.literal(label)
            );

    field.setText(
            String.valueOf(value)
    );

    field.setMaxLength(10);

    this.addDrawableChild(
            field
    );

    return field;
}

private HyTrackConfigScreen.ConfigSlider makeScaleSlider(
        int x,
        int y,
        double scale,
        DoubleConsumer apply
) {

    HyTrackConfigScreen.ConfigSlider slider =
            new HyTrackConfigScreen.ConfigSlider(
                    x,
                    y,
                    155,
                    20,
                    (scale - 0.5) / 2.0
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Scale: %.2fx",
                                            0.5
                                                    + this.value
                                                    * 2.0
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    apply.accept(
                            0.5
                                    + this.value * 2.0
                    );
                }
            };

    slider.refreshMessage();

    this.addDrawableChild(
            slider
    );

    return slider;
}

private void resetFields() {

    HyTrackConfig.resetSheepHudPositions();

    HyTrackConfig.save();

    refreshFields();
}

private void refreshFields() {

    sheepXField.setText(
            String.valueOf(HyTrackConfig.sheepHudX)
    );

    sheepYField.setText(
            String.valueOf(HyTrackConfig.sheepHudY)
    );

    sheepScaleSlider.setValuePublic(
            (HyTrackConfig.sheepHudScale - 0.5) / 2.0
    );

    currentXField.setText(
            String.valueOf(HyTrackConfig.currentHudX)
    );

    currentYField.setText(
            String.valueOf(HyTrackConfig.currentHudY)
    );

    currentScaleSlider.setValuePublic(
            (HyTrackConfig.currentHudScale - 0.5) / 2.0
    );

    oppositeXField.setText(
            String.valueOf(HyTrackConfig.oppositeHudX)
    );

    oppositeYField.setText(
            String.valueOf(HyTrackConfig.oppositeHudY)
    );

    oppositeScaleSlider.setValuePublic(
            (HyTrackConfig.oppositeHudScale - 0.5) / 2.0
    );
}

private void saveAndClose() {

    try {

        HyTrackConfig.sheepHudX =
                Double.parseDouble(
                        sheepXField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.sheepHudY =
                Double.parseDouble(
                        sheepYField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.currentHudX =
                Double.parseDouble(
                        currentXField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.currentHudY =
                Double.parseDouble(
                        currentYField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.oppositeHudX =
                Double.parseDouble(
                        oppositeXField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.oppositeHudY =
                Double.parseDouble(
                        oppositeYField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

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
            Text.literal("Sheep Helper HUD"),
            left,
            38,
            0xFFFFFFFF
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal("Current Team HUD"),
            left,
            95,
            0xFFFFFFFF
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal("Opposite Team HUD"),
            left,
            152,
            0xFFFFFFFF
    );

    drawCaptions(context, left, 50);

    drawCaptions(context, left, 107);

    drawCaptions(context, left, 164);

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "X/Y are screen percent (0-100)"
            ),
            left,
            240,
            0xFFAAAAAA
    );

    super.render(
            context,
            mouseX,
            mouseY,
            delta
    );
}

private void drawCaptions(
        DrawContext context,
        int left,
        int y
) {

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal("X %"),
            left,
            y,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal("Y %"),
            left + 70,
            y,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal("Scale"),
            left + 145,
            y,
            0xFFAAAAAA
    );
}

@Override
public boolean shouldPause() {

    return false;
}

}
