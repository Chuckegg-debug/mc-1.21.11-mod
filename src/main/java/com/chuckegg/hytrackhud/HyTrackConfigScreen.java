package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class HyTrackConfigScreen extends Screen {

private final Screen parent;

private TextFieldWidget formatField;
private TextFieldWidget colorField;
private TextFieldWidget xField;
private TextFieldWidget yField;

private ConfigSlider scaleSlider;
private ConfigSlider opacitySlider;

public HyTrackConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "HyTrack Player Count HUD"
            )
    );

    this.parent = parent;
}

@Override
protected void init() {

    super.init();

    int centerX =
            this.width / 2;

    int fieldWidth = 300;

    int left =
            centerX - fieldWidth / 2;

    // Text format
    formatField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    45,
                    fieldWidth,
                    20,
                    Text.literal("Text format")
            );

    formatField.setText(
            HyTrackConfig.textFormat
    );

    formatField.setMaxLength(200);

    this.addDrawableChild(
            formatField
    );

    // Background color
    colorField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    95,
                    fieldWidth,
                    20,
                    Text.literal("Background color")
            );

    colorField.setText(
            HyTrackConfig.backgroundColor
    );

    colorField.setMaxLength(7);

    this.addDrawableChild(
            colorField
    );

    // X position
    xField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    145,
                    fieldWidth,
                    20,
                    Text.literal("X position")
            );

    xField.setText(
            String.valueOf(
                    HyTrackConfig.x
            )
    );

    xField.setMaxLength(10);

    this.addDrawableChild(
            xField
    );

    // Y position
    yField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    195,
                    fieldWidth,
                    20,
                    Text.literal("Y position")
            );

    yField.setText(
            String.valueOf(
                    HyTrackConfig.y
            )
    );

    yField.setMaxLength(10);

    this.addDrawableChild(
            yField
    );

    // Scale
    scaleSlider =
            new ConfigSlider(
                    left,
                    245,
                    fieldWidth,
                    20,
                    (HyTrackConfig.scale - 0.5) / 2.0
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Scale: %.2fx",
                                            HyTrackConfig.scale
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.scale =
                            0.5
                                    + this.value * 2.0;
                }
            };

    scaleSlider.refreshMessage();

    this.addDrawableChild(
            scaleSlider
    );

    // Background opacity
    opacitySlider =
            new ConfigSlider(
                    left,
                    295,
                    fieldWidth,
                    20,
                    HyTrackConfig.backgroundOpacity
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Background opacity: %d%%",
                                            Math.round(
                                                    HyTrackConfig.backgroundOpacity
                                                            * 100
                                            )
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.backgroundOpacity =
                            this.value;
                }
            };

    opacitySlider.refreshMessage();

    this.addDrawableChild(
            opacitySlider
    );

    // Render settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Render..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new RenderConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX - 155,
                    345,
                    100,
                    20
            ).build()
    );

    // Disasters settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Disasters..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new DisastersConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX - 50,
                    345,
                    100,
                    20
            ).build()
    );

    // Murder Utils settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Murder Utils..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new MurdererFinderConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX + 55,
                    345,
                    100,
                    20
            ).build()
    );

    // Colors
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Colors..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new ColorConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX - 155,
                    375,
                    100,
                    20
            ).build()
    );

    // Sheep Wars settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Sheep Wars..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new SheepWarsConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX + 55,
                    375,
                    100,
                    20
            ).build()
    );

    // Debug logging
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Debug..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new DebugConfigScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX - 155,
                    465,
                    100,
                    20
            ).build()
    );

    // Hax settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Hax..."),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new HaxSettingsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX + 55,
                    405,
                    100,
                    20
            ).build()
    );

    // SheepWars toggle
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("SheepWars: " + (HyTrackConfig.sheepWarsEnabled ? "ON" : "OFF")),
                    button -> {
                        HyTrackConfig.sheepWarsEnabled = !HyTrackConfig.sheepWarsEnabled;
                        HyTrackConfig.save();
                        button.setMessage(
                                Text.literal("SheepWars: " + (HyTrackConfig.sheepWarsEnabled ? "ON" : "OFF"))
                        );
                    }
            ).dimensions(
                    centerX + 55,
                    430,
                    100,
                    20
            ).build()
    );

    // Discord RPC settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Discord RPC..."),
                    button -> {
                        if (this.client != null) {
                            this.client.setScreen(
                                    new DiscordRpcSettingsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    centerX - 155,
                    405,
                    100,
                    20
            ).build()
    );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    centerX - 155,
                    435,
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
                    460,
                    100,
                    20
            ).build()
    );
}

private void resetFields() {

    HyTrackConfig.reset();

    formatField.setText(
            HyTrackConfig.textFormat
    );

    colorField.setText(
            HyTrackConfig.backgroundColor
    );

    xField.setText(
            String.valueOf(
                    HyTrackConfig.x
            )
    );

    yField.setText(
            String.valueOf(
                    HyTrackConfig.y
            )
    );

    scaleSlider.setValuePublic(
            (HyTrackConfig.scale - 0.5) / 2.0
    );

    opacitySlider.setValuePublic(
            HyTrackConfig.backgroundOpacity
    );
}

private void saveAndClose() {

    HyTrackConfig.textFormat =
            formatField.getText();

    String enteredColor =
            colorField.getText()
                    .trim();

    if (enteredColor.matches(
            "#[0-9a-fA-F]{6}"
    )) {

        HyTrackConfig.backgroundColor =
                enteredColor;

    } else {

        colorField.setText(
                HyTrackConfig.backgroundColor
        );
    }

    try {

        HyTrackConfig.x =
                Double.parseDouble(
                        xField.getText()
                );

    } catch (NumberFormatException ignored) {
    }

    try {

        HyTrackConfig.y =
                Double.parseDouble(
                        yField.getText()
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
                    "Text format"
            ),
            centerX - 150,
            32,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Background color (#RRGGBB)"
            ),
            centerX - 150,
            82,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "X position (0–100%)"
            ),
            centerX - 150,
            132,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Y position (0–100%)"
            ),
            centerX - 150,
            182,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Use {count} and {delta} in the format"
            ),
            centerX - 150,
            490,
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

abstract static class ConfigSlider
        extends SliderWidget {
    protected ConfigSlider(
            int x,
            int y,
            int width,
            int height,
            double value
    ) {

        super(
                x,
                y,
                width,
                height,
                Text.empty(),
                value
        );
    }

    public void setValuePublic(
            double value
    ) {

        setValue(value);
        updateMessage();
    }

    public void refreshMessage() {

        updateMessage();
    }
}

}
