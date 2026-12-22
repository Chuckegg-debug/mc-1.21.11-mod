package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ClutchAssistConfigScreen extends Screen {

    private final Screen parent;

    private ButtonWidget enabledButton;
    private TextFieldWidget speedField;
    private TextFieldWidget minFallField;
    private TextFieldWidget maxReachField;
    private TextFieldWidget placeReachField;
    private TextFieldWidget scanDepthField;
    private TextFieldWidget predictionField;
    private ButtonWidget trackButton;

    public ClutchAssistConfigScreen(Screen parent) {
        super(Text.literal("Clutch Assist"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int fieldWidth = 300;
        int left = centerX - fieldWidth / 2;

        // Enabled toggle
        enabledButton = ButtonWidget.builder(
                enabledText(),
                button -> {
                    HyTrackConfig.clutchAssistEnabled = !HyTrackConfig.clutchAssistEnabled;
                    HyTrackConfig.save();
                    enabledButton.setMessage(enabledText());
                }
        ).dimensions(left, 40, fieldWidth, 20).build();
        this.addDrawableChild(enabledButton);

        // Speed slider text field
        speedField = new TextFieldWidget(
                this.textRenderer,
                left,
                80,
                fieldWidth,
                20,
                Text.literal("Speed (0.01-1.0)")
        );
        speedField.setText(String.format("%.2f", HyTrackConfig.clutchAssistSpeed));
        speedField.setMaxLength(10);
        this.addDrawableChild(speedField);

        // Min fall distance field
        minFallField = new TextFieldWidget(
                this.textRenderer,
                left,
                110,
                fieldWidth,
                20,
                Text.literal("Min Fall Distance (blocks)")
        );
        minFallField.setText(String.format("%.1f", HyTrackConfig.clutchAssistMinFall));
        minFallField.setMaxLength(10);
        this.addDrawableChild(minFallField);

        // Max reach field
        maxReachField = new TextFieldWidget(
                this.textRenderer,
                left,
                140,
                fieldWidth,
                20,
                Text.literal("Max Reach (blocks)")
        );
        maxReachField.setText(String.format("%.1f", HyTrackConfig.clutchAssistMaxReach));
        maxReachField.setMaxLength(10);
        this.addDrawableChild(maxReachField);

        // Actual block interaction reach (where a held right-click places)
        placeReachField = new TextFieldWidget(
                this.textRenderer,
                left,
                170,
                fieldWidth,
                20,
                Text.literal("Place Reach (blocks)")
        );
        placeReachField.setText(String.format("%.1f", HyTrackConfig.clutchAssistPlaceReach));
        placeReachField.setMaxLength(10);
        this.addDrawableChild(placeReachField);

        // Vertical scan depth (blocks below the player)
        scanDepthField = new TextFieldWidget(
                this.textRenderer,
                left,
                200,
                fieldWidth,
                20,
                Text.literal("Scan Depth (blocks below)")
        );
        scanDepthField.setText(String.valueOf(HyTrackConfig.clutchAssistScanDepth));
        scanDepthField.setMaxLength(4);
        this.addDrawableChild(scanDepthField);

        // Velocity prediction (ticks ahead)
        predictionField = new TextFieldWidget(
                this.textRenderer,
                left,
                230,
                fieldWidth,
                20,
                Text.literal("Prediction (ticks ahead, 0 = off)")
        );
        predictionField.setText(String.valueOf(HyTrackConfig.clutchAssistPredictionTicks));
        predictionField.setMaxLength(4);
        this.addDrawableChild(predictionField);

        // Smooth tracking vs one-shot predicted aim
        trackButton = ButtonWidget.builder(
                trackText(),
                button -> {
                    HyTrackConfig.clutchAssistTrackTarget = !HyTrackConfig.clutchAssistTrackTarget;
                    HyTrackConfig.save();
                    trackButton.setMessage(trackText());
                }
        ).dimensions(left, 260, fieldWidth, 20).build();
        this.addDrawableChild(trackButton);

        // Reset
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Reset"), b -> resetFields())
                        .dimensions(centerX - 155, 310, 100, 20)
                        .build()
        );

        // Done
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Done"), b -> saveAndClose())
                        .dimensions(centerX + 55, 310, 100, 20)
                        .build()
        );
    }

    private Text enabledText() {
        return Text.literal("Clutch Assist: " + (HyTrackConfig.clutchAssistEnabled ? "ON" : "OFF"));
    }

    private Text trackText() {
        return Text.literal("Track Target: " + (HyTrackConfig.clutchAssistTrackTarget ? "ON" : "OFF"));
    }

    private void resetFields() {
        HyTrackConfig.clutchAssistEnabled = false;
        HyTrackConfig.clutchAssistSpeed = 0.15f;
        HyTrackConfig.clutchAssistMinFall = 2.0;
        HyTrackConfig.clutchAssistMaxReach = 6.0;
        HyTrackConfig.clutchAssistPlaceReach = 3.0;
        HyTrackConfig.clutchAssistScanDepth = 5;
        HyTrackConfig.clutchAssistPredictionTicks = 4;
        HyTrackConfig.clutchAssistTrackTarget = true;
        HyTrackConfig.save();

        enabledButton.setMessage(enabledText());
        speedField.setText(String.format("%.2f", HyTrackConfig.clutchAssistSpeed));
        minFallField.setText(String.format("%.1f", HyTrackConfig.clutchAssistMinFall));
        maxReachField.setText(String.format("%.1f", HyTrackConfig.clutchAssistMaxReach));
        placeReachField.setText(String.format("%.1f", HyTrackConfig.clutchAssistPlaceReach));
        scanDepthField.setText(String.valueOf(HyTrackConfig.clutchAssistScanDepth));
        predictionField.setText(String.valueOf(HyTrackConfig.clutchAssistPredictionTicks));
        trackButton.setMessage(trackText());
    }

    private void saveAndClose() {
        String speedText = speedField.getText().trim();
        String minFallText = minFallField.getText().trim();
        String maxReachText = maxReachField.getText().trim();
        String placeReachText = placeReachField.getText().trim();
        String scanDepthText = scanDepthField.getText().trim();
        String predictionText = predictionField.getText().trim();

        try {
            float s = Float.parseFloat(speedText);
            if (s >= 0.01f && s <= 1.0f) {
                HyTrackConfig.clutchAssistSpeed = s;
            }
        } catch (NumberFormatException ignored) {}

        try {
            double mf = Double.parseDouble(minFallText);
            if (mf >= 0.0) {
                HyTrackConfig.clutchAssistMinFall = mf;
            }
        } catch (NumberFormatException ignored) {}

        try {
            double mr = Double.parseDouble(maxReachText);
            if (mr >= 1.0) {
                HyTrackConfig.clutchAssistMaxReach = mr;
            }
        } catch (NumberFormatException ignored) {}

        try {
            double pr = Double.parseDouble(placeReachText);
            if (pr >= 1.0 && pr <= 10.0) {
                HyTrackConfig.clutchAssistPlaceReach = pr;
            }
        } catch (NumberFormatException ignored) {}

        try {
            int depth = Integer.parseInt(scanDepthText);
            HyTrackConfig.clutchAssistScanDepth = Math.max(1, Math.min(16, depth));
        } catch (NumberFormatException ignored) {}

        try {
            int ticks = Integer.parseInt(predictionText);
            HyTrackConfig.clutchAssistPredictionTicks = Math.max(0, Math.min(20, ticks));
        } catch (NumberFormatException ignored) {}

        HyTrackConfig.save();

        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void close() {
        saveAndClose();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int centerX = this.width / 2;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 15, 0xFFFFFFFF);
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Enabled: " + (HyTrackConfig.clutchAssistEnabled ? "ON" : "OFF")),
                centerX - 150,
                27,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Speed: smoother when lower (0.01-1.0)"),
                centerX - 150,
                67,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Min Fall: only activate above this distance"),
                centerX - 150,
                97,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Max Reach: max block search distance"),
                centerX - 150,
                127,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Place Reach: actual block interaction reach (held right-click)"),
                centerX - 150,
                157,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Scan Depth: blocks scanned below you (3 x N x 3 area)"),
                centerX - 150,
                187,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Prediction: aim at where momentum will put you (0 = off)"),
                centerX - 150,
                217,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Track Target: smooth aim on locked face (OFF = one-shot)"),
                centerX - 150,
                247,
                0xFFAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
