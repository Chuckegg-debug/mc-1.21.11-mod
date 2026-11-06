package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ColorConfigScreen extends Screen {

private final Screen parent;

private TextFieldWidget playerField;
private TextFieldWidget murdererField;
private TextFieldWidget bowField;
private TextFieldWidget bothField;
private TextFieldWidget itemFillField;
private TextFieldWidget itemOutlineField;
private TextFieldWidget passiveMobField;
private TextFieldWidget bowBoxField;
private TextFieldWidget powerupBoxField;

public ColorConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "ESP Colors"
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

    playerField =
            colorField(
                    left,
                    45,
                    HyTrackConfig.playerOutlineColor
            );

    murdererField =
            colorField(
                    left,
                    95,
                    HyTrackConfig.murdererOutlineColor
            );

    bowField =
            colorField(
                    left,
                    145,
                    HyTrackConfig.bowOutlineColor
            );

    bothField =
            colorField(
                    left,
                    195,
                    HyTrackConfig.bothOutlineColor
            );

    itemFillField =
            colorField(
                    left,
                    245,
                    HyTrackConfig.itemFillColor
            );

    itemOutlineField =
            colorField(
                    left,
                    295,
                    HyTrackConfig.itemOutlineColor
            );

    passiveMobField =
            colorField(
                    left,
                    345,
                    HyTrackConfig.passiveMobOutlineColor
            );

    bowBoxField =
            colorField(
                    left,
                    395,
                    HyTrackConfig.bowBoxOutlineColor
            );

    powerupBoxField =
            colorField(
                    left,
                    445,
                    HyTrackConfig.powerupBoxOutlineColor
            );

    // Reset
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reset"),
                    button ->
                            resetFields()
            ).dimensions(
                    centerX - 155,
                    430,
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
                    430,
                    100,
                    20
            ).build()
    );
}

private TextFieldWidget colorField(
        int left,
        int y,
        String initial
) {

    TextFieldWidget field =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    y,
                    300,
                    20,
                    Text.literal("Color")
            );

    field.setText(initial);

    field.setMaxLength(9);

    this.addDrawableChild(field);

    return field;
}

private void resetFields() {

    HyTrackConfig.resetColors();

    playerField.setText(
            HyTrackConfig.playerOutlineColor
    );

    murdererField.setText(
            HyTrackConfig.murdererOutlineColor
    );

    bowField.setText(
            HyTrackConfig.bowOutlineColor
    );

    bothField.setText(
            HyTrackConfig.bothOutlineColor
    );

    itemFillField.setText(
            HyTrackConfig.itemFillColor
    );

    itemOutlineField.setText(
            HyTrackConfig.itemOutlineColor
    );

    passiveMobField.setText(
            HyTrackConfig.passiveMobOutlineColor
    );

    bowBoxField.setText(
            HyTrackConfig.bowBoxOutlineColor
    );

    powerupBoxField.setText(
            HyTrackConfig.powerupBoxOutlineColor
    );
}

private void saveAndClose() {

    HyTrackConfig.playerOutlineColor =
            applyRgb(
                    playerField,
                    HyTrackConfig.DEFAULT_PLAYER_OUTLINE
            );

    HyTrackConfig.murdererOutlineColor =
            applyRgb(
                    murdererField,
                    HyTrackConfig.DEFAULT_MURDERER_OUTLINE
            );

    HyTrackConfig.bowOutlineColor =
            applyRgb(
                    bowField,
                    HyTrackConfig.DEFAULT_BOW_OUTLINE
            );

    HyTrackConfig.bothOutlineColor =
            applyRgb(
                    bothField,
                    HyTrackConfig.DEFAULT_BOTH_OUTLINE
            );

    HyTrackConfig.itemFillColor =
            applyRgba(
                    itemFillField,
                    HyTrackConfig.DEFAULT_ITEM_FILL
            );

    HyTrackConfig.itemOutlineColor =
            applyRgba(
                    itemOutlineField,
                    HyTrackConfig.DEFAULT_ITEM_OUTLINE
            );

    HyTrackConfig.passiveMobOutlineColor =
            applyRgb(
                    passiveMobField,
                    HyTrackConfig.DEFAULT_PASSIVE_MOB_OUTLINE
            );

    HyTrackConfig.bowBoxOutlineColor =
            applyRgb(
                    bowBoxField,
                    HyTrackConfig.DEFAULT_BOW_BOX_OUTLINE
            );

    HyTrackConfig.powerupBoxOutlineColor =
            applyRgb(
                    powerupBoxField,
                    HyTrackConfig.DEFAULT_POWERUP_BOX_OUTLINE
            );

    HyTrackConfig.save();

    if (this.client != null) {

        this.client.setScreen(
                parent
        );
    }
}

private String applyRgb(
        TextFieldWidget field,
        String fallback
) {

    String entered =
            field.getText()
                    .trim();

    if (entered.matches(
            "#[0-9a-fA-F]{6}"
    )) {

        return entered;
    }

    field.setText(fallback);

    return fallback;
}

private String applyRgba(
        TextFieldWidget field,
        String fallback
) {

    String entered =
            field.getText()
                    .trim();

    if (entered.matches(
            "#[0-9a-fA-F]{8}"
    )) {

        return entered;
    }

    field.setText(fallback);

    return fallback;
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
                    "Player outline (#RRGGBB)"
            ),
            centerX - 150,
            32,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Murderer outline (#RRGGBB)"
            ),
            centerX - 150,
            82,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Bow outline (#RRGGBB)"
            ),
            centerX - 150,
            132,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Murderer + bow outline (#RRGGBB)"
            ),
            centerX - 150,
            182,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Item ESP fill (#RRGGBBAA)"
            ),
            centerX - 150,
            232,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Item ESP outline (#RRGGBBAA)"
            ),
            centerX - 150,
            282,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Passive mob outline (#RRGGBB)"
            ),
            centerX - 150,
            332,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Bow box outline (#RRGGBB)"
            ),
            centerX - 150,
            382,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Powerup box outline (#RRGGBB)"
            ),
            centerX - 150,
            432,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Item fill default R243 G255 B25 A127, outline R255 G25 B255 A255"
            ),
            centerX - 150,
            520,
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
public void close() {

    saveAndClose();
}

@Override
public boolean shouldPause() {

    return false;
}

}
