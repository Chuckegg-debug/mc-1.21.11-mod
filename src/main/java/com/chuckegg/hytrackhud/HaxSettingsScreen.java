package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HaxSettingsScreen extends Screen {

    private final Screen parent;

    private ButtonWidget noJumpDelayButton;
    private ButtonWidget blinkEnabledButton;
    private ButtonWidget blinkKeyButton;
    private ButtonWidget blinkModeButton;
    private ButtonWidget blinkHudButton;
    private ButtonWidget blinkToggleModeButton;
    private ButtonWidget blinkFlushButton;

    private ButtonWidget timerKeyButton;
    private SliderWidget timerSpeedSlider;
    private ButtonWidget timerToggleModeButton;

    private ButtonWidget fastPlaceEnabledButton;
    private SliderWidget fastPlaceMinSlider;
    private SliderWidget fastPlaceMaxSlider;
    private ButtonWidget fastPlaceBlocksButton;
    private ButtonWidget fastPlaceItemsButton;
    private boolean listeningForBlinkKey = false;
    private boolean listeningForTimerKey = false;

    public HaxSettingsScreen(Screen parent) {
        super(
                Text.literal(
                        "Hax Settings"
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

        int y = 40;

        // No Jump Delay toggle
        noJumpDelayButton =
                ButtonWidget.builder(
                        noJumpDelayText(),
                        button -> {
                            HyTrackConfig.noJumpDelay =
                                    !HyTrackConfig.noJumpDelay;
                            HyTrackConfig.save();
                            noJumpDelayButton.setMessage(
                                    noJumpDelayText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(noJumpDelayButton);
        y += 30;

        // Blink Enabled toggle
        blinkEnabledButton =
                ButtonWidget.builder(
                        blinkEnabledText(),
                        button -> {
                            HyTrackConfig.blinkEnabled =
                                    !HyTrackConfig.blinkEnabled;
                            HyTrackConfig.save();
                            blinkEnabledButton.setMessage(
                                    blinkEnabledText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkEnabledButton);
        y += 30;

        // Blink Keybind button
        blinkKeyButton =
                ButtonWidget.builder(
                        blinkKeyText(),
                        button -> {
                            listeningForBlinkKey = true;
                            blinkKeyButton.setMessage(
                                    Text.literal("Press a key... (ESC to cancel)")
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkKeyButton);
        y += 30;

        // Blink Mode toggle
        blinkModeButton =
                ButtonWidget.builder(
                        blinkModeText(),
                        button -> {
                            HyTrackConfig.blinkMode =
                                    (HyTrackConfig.blinkMode + 1) % 3;
                            HyTrackConfig.save();
                            blinkModeButton.setMessage(
                                    blinkModeText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkModeButton);
        y += 30;

        // Blink HUD toggle
        blinkHudButton =
                ButtonWidget.builder(
                        blinkHudText(),
                        button -> {
                            HyTrackConfig.blinkHudEnabled =
                                    !HyTrackConfig.blinkHudEnabled;
                            HyTrackConfig.save();
                            blinkHudButton.setMessage(
                                    blinkHudText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkHudButton);
        y += 30;

        // Blink Toggle Mode toggle
        blinkToggleModeButton =
                ButtonWidget.builder(
                        blinkToggleModeText(),
                        button -> {
                            HyTrackConfig.blinkToggleMode =
                                    (HyTrackConfig.blinkToggleMode + 1) % 3;
                            HyTrackConfig.save();
                            blinkToggleModeButton.setMessage(
                                    blinkToggleModeText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkToggleModeButton);
        y += 30;

        // Blink Flush toggle
        blinkFlushButton =
                ButtonWidget.builder(
                        blinkFlushText(),
                        button -> {
                            HyTrackConfig.blinkFlush =
                                    !HyTrackConfig.blinkFlush;
                            HyTrackConfig.save();
                            blinkFlushButton.setMessage(
                                    blinkFlushText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(blinkFlushButton);
        y += 40;

        // Timer section header
        // (rendered as title-ish via button? skip)

        // Timer Keybind button
        timerKeyButton =
                ButtonWidget.builder(
                        timerKeyText(),
                        button -> {
                            listeningForTimerKey = true;
                            timerKeyButton.setMessage(
                                    Text.literal("Press a key... (ESC to cancel)")
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(timerKeyButton);
        y += 30;

        // Timer Speed slider
        timerSpeedSlider = new TimerSpeedSlider(left, y, fieldWidth, 20);
        this.addDrawableChild(timerSpeedSlider);
        y += 30;

        // Timer Toggle Mode toggle
        timerToggleModeButton =
                ButtonWidget.builder(
                        timerToggleModeText(),
                        button -> {
                            HyTrackConfig.timerToggleMode =
                                    (HyTrackConfig.timerToggleMode + 1) % 3;
                            HyTrackConfig.save();
                            timerToggleModeButton.setMessage(
                                    timerToggleModeText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(timerToggleModeButton);
        y += 40;

        // FastPlace Enabled toggle
        fastPlaceEnabledButton =
                ButtonWidget.builder(
                        fastPlaceEnabledText(),
                        button -> {
                            HyTrackConfig.fastPlaceEnabled =
                                    !HyTrackConfig.fastPlaceEnabled;
                            HyTrackConfig.save();
                            fastPlaceEnabledButton.setMessage(
                                    fastPlaceEnabledText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(fastPlaceEnabledButton);
        y += 30;

        // FastPlace Min Delay slider
        fastPlaceMinSlider = new FastPlaceSlider(left, y, fieldWidth, 20, true);
        this.addDrawableChild(fastPlaceMinSlider);
        y += 30;

        // FastPlace Max Delay slider
        fastPlaceMaxSlider = new FastPlaceSlider(left, y, fieldWidth, 20, false);
        this.addDrawableChild(fastPlaceMaxSlider);
        y += 30;

        // FastPlace Blocks toggle
        fastPlaceBlocksButton =
                ButtonWidget.builder(
                        fastPlaceBlocksText(),
                        button -> {
                            HyTrackConfig.fastPlaceBlocks =
                                    !HyTrackConfig.fastPlaceBlocks;
                            HyTrackConfig.save();
                            fastPlaceBlocksButton.setMessage(
                                    fastPlaceBlocksText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(fastPlaceBlocksButton);
        y += 30;

        // FastPlace Items toggle
        fastPlaceItemsButton =
                ButtonWidget.builder(
                        fastPlaceItemsText(),
                        button -> {
                            HyTrackConfig.fastPlaceItems =
                                    !HyTrackConfig.fastPlaceItems;
                            HyTrackConfig.save();
                            fastPlaceItemsButton.setMessage(
                                    fastPlaceItemsText()
                            );
                        }
                ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(fastPlaceItemsButton);
        y += 40;

        // Done
        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Done"),
                        button -> goBack()
                ).dimensions(
                        centerX - 50,
                        y,
                        100,
                        20
                ).build()
        );
    }

    private Text noJumpDelayText() {
        return Text.literal(
                "No Jump Delay: "
                        + (HyTrackConfig.noJumpDelay ? "ON" : "OFF")
        );
    }

    private Text blinkEnabledText() {
        return Text.literal(
                "Blink: "
                        + (HyTrackConfig.blinkEnabled ? "ON" : "OFF")
        );
    }

    private Text blinkKeyText() {
        KeyBinding binding = HyTrackPlayerCountHudClient.blinkKey;
        if (binding == null) {
            return Text.literal("Blink Key: ??");
        }
        return Text.literal("Blink Key: ")
                .append(binding.getBoundKeyLocalizedText());
    }

    private Text blinkModeText() {
        String[] modes = { "Outgoing", "Incoming", "Both" };
        return Text.literal(
                "Blink Mode: "
                        + modes[HyTrackConfig.blinkMode]
        );
    }

    private Text blinkHudText() {
        return Text.literal(
                "Blink HUD: "
                        + (HyTrackConfig.blinkHudEnabled ? "ON" : "OFF")
        );
    }

    private Text blinkToggleModeText() {
        String[] modes = { "Hold", "Toggle", "Smart" };
        return Text.literal(
                "Blink Mode (Key): "
                        + modes[HyTrackConfig.blinkToggleMode]
        );
    }

    private Text blinkFlushText() {
        return Text.literal(
                "Blink Flush: "
                        + (HyTrackConfig.blinkFlush ? "ON" : "OFF")
        );
    }

    private Text timerKeyText() {
        KeyBinding binding = HyTrackPlayerCountHudClient.timerKey;
        if (binding == null) {
            return Text.literal("Timer Key: ??");
        }
        return Text.literal("Timer Key: ")
                .append(binding.getBoundKeyLocalizedText());
    }

    private Text timerToggleModeText() {
        String[] modes = { "Hold", "Toggle", "Smart" };
        return Text.literal(
                "Timer Mode (Key): "
                        + modes[HyTrackConfig.timerToggleMode]
        );
    }

    private Text fastPlaceEnabledText() {
        return Text.literal(
                "FastPlace: "
                        + (HyTrackConfig.fastPlaceEnabled ? "ON" : "OFF")
        );
    }

    private Text fastPlaceBlocksText() {
        return Text.literal(
                "FastPlace Blocks: "
                        + (HyTrackConfig.fastPlaceBlocks ? "ON" : "OFF")
        );
    }

    private Text fastPlaceItemsText() {
        return Text.literal(
                "FastPlace Items: "
                        + (HyTrackConfig.fastPlaceItems ? "ON" : "OFF")
        );
    }

    private void bindBlinkKey(InputUtil.Key key) {
        KeyBinding binding = HyTrackPlayerCountHudClient.blinkKey;
        if (binding != null) {
            binding.setBoundKey(key);
            if (this.client != null) {
                this.client.options.write();
            }
        }
        blinkKeyButton.setMessage(blinkKeyText());
    }

    private void bindTimerKey(InputUtil.Key key) {
        KeyBinding binding = HyTrackPlayerCountHudClient.timerKey;
        if (binding != null) {
            binding.setBoundKey(key);
            if (this.client != null) {
                this.client.options.write();
            }
        }
        timerKeyButton.setMessage(timerKeyText());
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (listeningForBlinkKey) {
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
                bindBlinkKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                listeningForBlinkKey = false;
                return true;
            }
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_ESCAPE) {
                listeningForBlinkKey = false;
                blinkKeyButton.setMessage(blinkKeyText());
                return true;
            }
            bindBlinkKey(
                    InputUtil.Type.KEYSYM
                            .createFromCode(keyInput.getKeycode())
            );
            listeningForBlinkKey = false;
            return true;
        }

        if (listeningForTimerKey) {
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
                bindTimerKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                listeningForTimerKey = false;
                return true;
            }
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_ESCAPE) {
                listeningForTimerKey = false;
                timerKeyButton.setMessage(timerKeyText());
                return true;
            }
            bindTimerKey(
                    InputUtil.Type.KEYSYM
                            .createFromCode(keyInput.getKeycode())
            );
            listeningForTimerKey = false;
            return true;
        }

        return super.keyPressed(keyInput);
    }

    @Override
    public boolean mouseClicked(Click click, boolean tried) {
        if (listeningForBlinkKey) {
            bindBlinkKey(
                    InputUtil.Type.MOUSE
                            .createFromCode(click.button())
            );
            listeningForBlinkKey = false;
            return true;
        }

        if (listeningForTimerKey) {
            bindTimerKey(
                    InputUtil.Type.MOUSE
                            .createFromCode(click.button())
            );
            listeningForTimerKey = false;
            return true;
        }

        return super.mouseClicked(click, tried);
    }

    private void goBack() {
        HyTrackConfig.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void close() {
        goBack();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                15,
                0xFFFFFFFF
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private class TimerSpeedSlider extends SliderWidget {
        public TimerSpeedSlider(int x, int y, int width, int height) {
            super(
                    x, y, width, height,
                    Text.literal("Timer Speed: 1.00"),
                    (HyTrackConfig.timerSpeedSetting - 0.01f) / (1.0f - 0.01f)
            );
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(
                    Text.literal(
                            "Timer Speed: "
                                    + String.format("%.2f", HyTrackConfig.timerSpeedSetting)
                    )
            );
        }

        @Override
        protected void applyValue() {
            HyTrackConfig.timerSpeedSetting =
                    (float) (0.01 + this.value * (1.0 - 0.01));
            HyTrackConfig.timerSpeedSetting =
                    Math.max(0.05f, Math.min(1.0f, HyTrackConfig.timerSpeedSetting));
            updateMessage();
            HyTrackConfig.save();
        }
    }

    private class FastPlaceSlider extends SliderWidget {
        private final boolean isMin;

        public FastPlaceSlider(int x, int y, int width, int height, boolean isMin) {
            super(
                    x, y, width, height,
                    Text.literal(isMin ? "FastPlace Min Delay: 1" : "FastPlace Max Delay: 4"),
                    ((isMin ? HyTrackConfig.fastPlaceMinDelay : HyTrackConfig.fastPlaceMaxDelay) - 1) / 3.0
            );
            this.isMin = isMin;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int val = isMin ? HyTrackConfig.fastPlaceMinDelay : HyTrackConfig.fastPlaceMaxDelay;
            this.setMessage(
                    Text.literal(
                            (isMin ? "FastPlace Min Delay: " : "FastPlace Max Delay: ")
                                    + val
                    )
            );
        }

        @Override
        protected void applyValue() {
            int val = (int) Math.round(1 + this.value * 3);
            val = Math.max(1, Math.min(4, val));
            if (isMin) {
                HyTrackConfig.fastPlaceMinDelay = val;
            } else {
                HyTrackConfig.fastPlaceMaxDelay = val;
            }
            updateMessage();
            HyTrackConfig.save();
        }
    }
}
