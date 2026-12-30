package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class PerGameOverlayConfigScreen extends Screen {

    private final Screen parent;

    private static final String[] GAME_MODE_IDS = HyTrackConfig.PER_GAME_MODES;
    private static final String[] GAME_MODE_LABELS = HyTrackConfig.PER_GAME_LABELS;

    private final ButtonWidget[] modeButtons = new ButtonWidget[GAME_MODE_IDS.length];
    private TextFieldWidget prefixField;
    private TextFieldWidget suffixField;

    private int selectedIndex = 0;
    private String selectedMode = GAME_MODE_IDS[0];

    private int fieldWidth = 300;
    private int left;

    public PerGameOverlayConfigScreen(Screen parent) {
        super(Text.literal("Per-Game Stats"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        this.fieldWidth = 300;
        this.left = centerX - this.fieldWidth / 2;

        // Gamemode selection buttons on the left
        for (int i = 0; i < GAME_MODE_IDS.length; i++) {
            final int idx = i;
            modeButtons[i] = ButtonWidget.builder(
                    Text.literal(GAME_MODE_LABELS[i]),
                    button -> {
                        selectedIndex = idx;
                        selectedMode = GAME_MODE_IDS[idx];
                        updateButtonStates();
                        loadFields();
                    }
            ).dimensions(left, 40 + i * 26, 150, 20).build();
            this.addDrawableChild(modeButtons[i]);
        }
        updateButtonStates();

        // Prefix field on the right
        prefixField = new TextFieldWidget(
                this.textRenderer,
                left + 170,
                40,
                130,
                20,
                Text.literal("Prefix")
        );
        prefixField.setMaxLength(100);
        this.addDrawableChild(prefixField);

        // Suffix field on the right
        suffixField = new TextFieldWidget(
                this.textRenderer,
                left + 170,
                70,
                130,
                20,
                Text.literal("Suffix")
        );
        suffixField.setMaxLength(100);
        this.addDrawableChild(suffixField);

        loadFields();

        // Reset button (bottom left)
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Reset"), b -> resetSelected())
                        .dimensions(centerX - 155, 245, 100, 20)
                        .build()
        );

        // Done button (bottom right)
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Done"), b -> saveAndClose())
                        .dimensions(centerX + 55, 245, 100, 20)
                        .build()
        );
    }

    private void updateButtonStates() {
        for (int i = 0; i < GAME_MODE_IDS.length; i++) {
            String label = (i == selectedIndex ? "> " : "") + GAME_MODE_LABELS[i];
            modeButtons[i].setMessage(Text.literal(label));
        }
    }

    private void loadFields() {
        String prefix = HyTrackConfig.overlayPerGamePrefix.getOrDefault(selectedMode, "");
        String suffix = HyTrackConfig.overlayPerGameSuffix.getOrDefault(selectedMode, "");
        prefixField.setText(prefix);
        suffixField.setText(suffix);
    }

    private void resetSelected() {
        HyTrackConfig.overlayPerGamePrefix.put(selectedMode, "");
        HyTrackConfig.overlayPerGameSuffix.put(selectedMode, "");
        HyTrackConfig.save();
        loadFields();
    }

    private void saveAndClose() {
        HyTrackConfig.overlayPerGamePrefix.put(selectedMode, prefixField.getText().trim());
        HyTrackConfig.overlayPerGameSuffix.put(selectedMode, suffixField.getText().trim());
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
                Text.literal("Gamemode: " + GAME_MODE_LABELS[selectedIndex]),
                centerX - 150,
                27,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Prefix:"),
                left + 170,
                27,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Suffix:"),
                left + 170,
                57,
                0xFFAAAAAA
        );
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Set the overlay prefix/suffix shown when playing each gamemode."),
                centerX - 150,
                185,
                0xFFAAAAAA
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
