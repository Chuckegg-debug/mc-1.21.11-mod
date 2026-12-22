package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class RenderConfigScreen extends Screen {

private final Screen parent;

private ButtonWidget renderButton;
private ButtonWidget chamsButton;

private ButtonWidget itemEspButton;
private ButtonWidget includeMobsButton;

private ButtonWidget passiveEspButton;

private ButtonWidget nametagButton;
private ButtonWidget nametagShadowButton;

private HyTrackConfigScreen.ConfigSlider nametagScaleSlider;
private HyTrackConfigScreen.ConfigSlider thicknessSlider;

private ButtonWidget antiBlindButton;
private ButtonWidget clutchAssistButton;
private ButtonWidget renderModeButton;

public RenderConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "Render Settings"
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

    // Render toggle
    renderButton =
            ButtonWidget.builder(
                    renderText(),
                    button -> {

                        HyTrackConfig.renderEnabled =
                                !HyTrackConfig.renderEnabled;

                        HyTrackConfig.save();

                        renderButton.setMessage(
                                renderText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            renderButton
    );

    // Chams toggle
    chamsButton =
            ButtonWidget.builder(
                    chamsText(),
                    button -> {

                        HyTrackConfig.chamsEnabled =
                                !HyTrackConfig.chamsEnabled;

                        HyTrackConfig.save();

                        chamsButton.setMessage(
                                chamsText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            chamsButton
    );

    // Item ESP toggle
    itemEspButton =
            ButtonWidget.builder(
                    itemEspText(),
                    button -> {

                        HyTrackConfig.itemEspEnabled =
                                !HyTrackConfig.itemEspEnabled;

                        HyTrackConfig.save();

                        itemEspButton.setMessage(
                                itemEspText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            itemEspButton
    );

    // Include Mobs toggle
    includeMobsButton =
            ButtonWidget.builder(
                    includeMobsText(),
                    button -> {

                        HyTrackConfig.includeMobsEnabled =
                                !HyTrackConfig.includeMobsEnabled;

                        HyTrackConfig.save();

                        includeMobsButton.setMessage(
                                includeMobsText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            includeMobsButton
    );

    // Passive mob ESP toggle
    passiveEspButton =
            ButtonWidget.builder(
                    passiveEspText(),
                    button -> {

                        HyTrackConfig.passiveMobEspEnabled =
                                !HyTrackConfig.passiveMobEspEnabled;

                        HyTrackConfig.save();

                        passiveEspButton.setMessage(
                                passiveEspText()
                        );
                    }
            ).dimensions(
                    left,
                    95,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            passiveEspButton
    );

    // Nametag toggle
    nametagButton =
            ButtonWidget.builder(
                    nametagText(),
                    button -> {

                        HyTrackConfig.nametagEnabled =
                                !HyTrackConfig.nametagEnabled;

                        HyTrackConfig.save();

                        nametagButton.setMessage(
                                nametagText()
                        );
                    }
            ).dimensions(
                    left,
                    120,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            nametagButton
    );

    // Nametag shadow toggle
    nametagShadowButton =
            ButtonWidget.builder(
                    nametagShadowText(),
                    button -> {

                        HyTrackConfig.nametagShadow =
                                !HyTrackConfig.nametagShadow;

                        HyTrackConfig.save();

                        nametagShadowButton.setMessage(
                                nametagShadowText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    120,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            nametagShadowButton
    );

    // Nametag scale
    nametagScaleSlider =
            new HyTrackConfigScreen.ConfigSlider(
                    left,
                    145,
                    fieldWidth,
                    20,
                    (HyTrackConfig.nametagScale - 0.05) / 1.95
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Nametag scale: %.2fx",
                                            HyTrackConfig.nametagScale
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.nametagScale =
                            0.05
                                    + this.value * 1.95;
                }
            };

    nametagScaleSlider.refreshMessage();

    this.addDrawableChild(
            nametagScaleSlider
    );

    // Outline thickness
    thicknessSlider =
            new HyTrackConfigScreen.ConfigSlider(
                    left,
                    170,
                    fieldWidth,
                    20,
                    (HyTrackConfig.espThickness - 1) / 5.0
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    "Outline thickness: "
                                            + HyTrackConfig.espThickness
                                            + "px"
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.espThickness =
                            1
                                    + (int) Math.round(
                                    this.value * 5.0
                            );
                }
            };

    thicknessSlider.refreshMessage();

    this.addDrawableChild(
            thicknessSlider
    );

    // Anti-Blind toggle
    antiBlindButton =
            ButtonWidget.builder(
                    antiBlindText(),
                    button -> {

                        HyTrackConfig.antiBlindEnabled =
                                !HyTrackConfig.antiBlindEnabled;

                        HyTrackConfig.save();

                        antiBlindButton.setMessage(
                                antiBlindText()
                        );
                    }
            ).dimensions(
                    left,
                    195,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            antiBlindButton
    );

    // Clutch Assist toggle
    clutchAssistButton =
            ButtonWidget.builder(
                    clutchAssistText(),
                    button -> {

                        HyTrackConfig.clutchAssistEnabled =
                                !HyTrackConfig.clutchAssistEnabled;

                        HyTrackConfig.save();

                        clutchAssistButton.setMessage(
                                clutchAssistText()
                        );
                    }
            ).dimensions(
                    left,
                    220,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            clutchAssistButton
    );

    // Render Mode toggle (HUD projection vs World-space)
    renderModeButton =
            ButtonWidget.builder(
                    renderModeText(),
                    button -> {
                        HyTrackConfig.useWorldSpaceRendering =
                                !HyTrackConfig.useWorldSpaceRendering;
                        HyTrackConfig.save();
                        renderModeButton.setMessage(
                                renderModeText()
                        );
                    }
            ).dimensions(
                    left,
                    245,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            renderModeButton
    );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    centerX - 155,
                    270,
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
                    270,
                    100,
                    20
            ).build()
    );
}

private Text renderText() {

    return Text.literal(
            "Render: "
                    + (HyTrackConfig.renderEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text chamsText() {

    return Text.literal(
            "Chams: "
                    + (HyTrackConfig.chamsEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text itemEspText() {

    return Text.literal(
            "Item ESP: "
                    + (HyTrackConfig.itemEspEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text includeMobsText() {

    return Text.literal(
            "Include Mobs: "
                    + (HyTrackConfig.includeMobsEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text passiveEspText() {

    return Text.literal(
            "Passive ESP: "
                    + (HyTrackConfig.passiveMobEspEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text nametagText() {

    return Text.literal(
            "Nametags: "
                    + (HyTrackConfig.nametagEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text nametagShadowText() {

    return Text.literal(
            "Nametag shadow: "
                    + (HyTrackConfig.nametagShadow
                    ? "ON"
                    : "OFF")
    );
}

private Text antiBlindText() {

    return Text.literal(
            "Anti-Blind: "
                    + (HyTrackConfig.antiBlindEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text clutchAssistText() {

    return Text.literal(
            "Clutch Assist: "
                    + (HyTrackConfig.clutchAssistEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text renderModeText() {

    return Text.literal(
            "Render Mode: "
                    + (HyTrackConfig.useWorldSpaceRendering
                    ? "WORLD (native)"
                    : "HUD (projected)")
    );
}

private void resetFields() {

    HyTrackConfig.resetRender();

    renderButton.setMessage(
            renderText()
    );

    chamsButton.setMessage(
            chamsText()
    );

    itemEspButton.setMessage(
            itemEspText()
    );

    includeMobsButton.setMessage(
            includeMobsText()
    );

    passiveEspButton.setMessage(
            passiveEspText()
    );

    nametagButton.setMessage(
            nametagText()
    );

    nametagShadowButton.setMessage(
            nametagShadowText()
    );

    nametagScaleSlider.setValuePublic(
            (HyTrackConfig.nametagScale - 0.05) / 1.95
    );

    thicknessSlider.setValuePublic(
            (HyTrackConfig.espThickness - 1) / 5.0
    );

    antiBlindButton.setMessage(
            antiBlindText()
    );

    clutchAssistButton.setMessage(
            clutchAssistText()
    );

    if (renderModeButton != null) {
        renderModeButton.setMessage(
                renderModeText()
        );
    }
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

    int centerX =
            this.width / 2;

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
