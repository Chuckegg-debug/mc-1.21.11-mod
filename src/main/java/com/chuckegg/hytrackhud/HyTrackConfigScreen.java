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
private TextFieldWidget urlField;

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

    // X position (half width) + Y position (half width) same line
    int halfWidth = (fieldWidth - 10) / 2;
    xField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    145,
                    halfWidth,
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

    // Y position (half width)
    yField =
            new TextFieldWidget(
                    this.textRenderer,
                    left + halfWidth + 10,
                    145,
                    halfWidth,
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

    // Playercount URL
    urlField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    185,
                    fieldWidth,
                    20,
                    Text.literal("Playercount URL")
            );

    urlField.setText(
            HyTrackConfig.playerCountUrl == null ? "" : HyTrackConfig.playerCountUrl
    );

    urlField.setMaxLength(500);

    this.addDrawableChild(
            urlField
    );

    // Scale
    scaleSlider =
            new ConfigSlider(
                    left,
                    215,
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

    // Background opacity - keep at 245, buttons start at 275 for spacing
    opacitySlider =
            new ConfigSlider(
                    left,
                    245,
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
                    275,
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
                    275,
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
                    275,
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
                    305,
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
                    305,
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
                            this.client.setScreen(new DebugConfigScreen(this));
                        }
                    }
            ).dimensions(
                    centerX - 50,
                    305,
                    100,
                    20
            ).build()
    );

    // Overlay settings - between Reset and Done
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Overlay..."),
                    button -> {
                        if (this.client != null) {
                            this.client.setScreen(new OverlayConfigScreen(this));
                        }
                    }
            ).dimensions(
                    centerX - 50,
                    365,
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
                    centerX - 155,
                    335,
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
                    centerX - 50,
                    335,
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
                    centerX + 55,
                    335,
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
                    365,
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
                    365,
                    100,
                    20
            ).build()
    );

    // Clutch Assist settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Clutch Assist..."),
                    button -> {
                        if (this.client != null) {
                            this.client.setScreen(
                                    new ClutchAssistConfigScreen(this)
                            );
                        }
                    }
            ).dimensions(
                    centerX + 55,
                    395,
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

    urlField.setText(
            HyTrackConfig.playerCountUrl == null ? "" : HyTrackConfig.playerCountUrl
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

    HyTrackConfig.playerCountUrl = urlField.getText().trim();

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
                    "X position"
            ),
            centerX - 150,
            132,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Y position"
            ),
            centerX + 5,
            132,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Playercount URL"
            ),
            centerX - 150,
            170,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Use {count} and {delta} in the format"
            ),
            centerX - 150,
            395,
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
