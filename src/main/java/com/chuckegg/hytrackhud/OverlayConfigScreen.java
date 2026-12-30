package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class OverlayConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget statField;
    private TextFieldWidget suffixField;
    private ButtonWidget modeButton;
    private ButtonWidget overlayEnabledButton;
    private static final String[] MODES = {"full","partial","none","full-player","full-guild","partial-player","partial-guild"};

    public OverlayConfigScreen(Screen parent) {
        super(Text.literal("Overlay"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int fieldWidth = 300;
        int left = centerX - fieldWidth / 2;

        // Overlay enabled toggle
        overlayEnabledButton = ButtonWidget.builder(
                overlayEnabledText(),
                button -> {
                    HyTrackConfig.overlayEnabled = !HyTrackConfig.overlayEnabled;
                    HyTrackConfig.save();
                    overlayEnabledButton.setMessage(overlayEnabledText());
                }
        ).dimensions(left, 40, fieldWidth, 20).build();
        this.addDrawableChild(overlayEnabledButton);

        statField = new TextFieldWidget(this.textRenderer, left, 75, fieldWidth, 20, Text.literal("Stat name"));
        statField.setText(HyTrackConfig.overlayStatName == null ? "general.level" : HyTrackConfig.overlayStatName);
        statField.setMaxLength(200);
        this.addDrawableChild(statField);

        modeButton = ButtonWidget.builder(modeText(), b -> {
            int idx = -1;
            for (int i = 0; i < MODES.length; i++) if (MODES[i].equals(HyTrackConfig.overlayApiMode)) idx = i;
            HyTrackConfig.overlayApiMode = MODES[(idx + 1) % MODES.length];
            HyTrackConfig.save();
            modeButton.setMessage(modeText());
        }).dimensions(left, 125, fieldWidth, 20).build();
        this.addDrawableChild(modeButton);

        suffixField = new TextFieldWidget(this.textRenderer, left, 175, fieldWidth, 20, Text.literal("Suffix stat"));
        suffixField.setText(HyTrackConfig.overlaySuffixFormat == null ? "" : HyTrackConfig.overlaySuffixFormat);
        suffixField.setMaxLength(200);
        this.addDrawableChild(suffixField);

        // Per-Game Stats submenu button
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Per-Game Stats"), b -> {
                    if (this.client != null) {
                        this.client.setScreen(new PerGameOverlayConfigScreen(this));
                    }
                }).dimensions(left, 225, fieldWidth, 20).build()
        );

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> resetFields()).dimensions(centerX - 155, 265, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> saveAndClose()).dimensions(centerX + 55, 265, 100, 20).build());
    }

    private Text overlayEnabledText() {
        return Text.literal("Overlay: " + (HyTrackConfig.overlayEnabled ? "ON" : "OFF"));
    }

    private Text modeText() {
        return Text.literal("API Mode: " + HyTrackConfig.overlayApiMode);
    }

    private void resetFields() {
        HyTrackConfig.overlayEnabled = true;
        HyTrackConfig.overlayStatName = "general.level";
        HyTrackConfig.overlayApiMode = "partial-player";
        HyTrackConfig.overlaySuffixFormat = "";
        HyTrackConfig.save();
        overlayEnabledButton.setMessage(overlayEnabledText());
        statField.setText(HyTrackConfig.overlayStatName);
        suffixField.setText(HyTrackConfig.overlaySuffixFormat);
        modeButton.setMessage(modeText());
    }

    private void saveAndClose() {
        HyTrackConfig.overlayStatName = statField.getText().trim();
        HyTrackConfig.overlaySuffixFormat = suffixField.getText();
        HyTrackConfig.save();
        if (this.client != null) this.client.setScreen(parent);
    }

    @Override public void close() { saveAndClose(); }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int centerX = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 15, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Overlay: " + (HyTrackConfig.overlayEnabled ? "ON" : "OFF")), centerX - 150, 27, 0xFFAAAAAA);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Stat name"), centerX - 150, 62, 0xFFAAAAAA);
        context.drawTextWithShadow(this.textRenderer, Text.literal("API Mode"), centerX - 150, 112, 0xFFAAAAAA);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Suffix stat"), centerX - 150, 162, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
