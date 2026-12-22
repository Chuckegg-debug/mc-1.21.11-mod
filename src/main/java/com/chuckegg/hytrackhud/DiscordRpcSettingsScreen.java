package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class DiscordRpcSettingsScreen extends Screen {

    private final Screen parent;
    private ButtonWidget toggleButton;
    private ButtonWidget fovButton;
    private ButtonWidget snapSecondButton;
    private ButtonWidget snapThirdButton;
    private boolean listeningSecond = false;
    private boolean listeningThird = false;

    public DiscordRpcSettingsScreen(Screen parent) {
        super(Text.literal("Discord RPC Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int fieldWidth = 300;
        int left = centerX - fieldWidth / 2;
        int y = 40;

        toggleButton = ButtonWidget.builder(
                toggleText(),
                button -> {
                    HyTrackConfig.discordRpcEnabled = !HyTrackConfig.discordRpcEnabled;
                    HyTrackConfig.save();
                    if (HyTrackConfig.discordRpcEnabled) {
                        DiscordRPC.connect();
                    } else {
                        DiscordRPC.disconnect();
                    }
                    toggleButton.setMessage(toggleText());
                }
        ).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(toggleButton);
        y += 30;

        snapSecondButton = ButtonWidget.builder(snapSecondText(), b -> {
            listeningSecond = true;
            listeningThird = false;
            snapSecondButton.setMessage(Text.literal("Press a key... (ESC to cancel)"));
        }).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(snapSecondButton);
        y += 25;

        snapThirdButton = ButtonWidget.builder(snapThirdText(), b -> {
            listeningThird = true;
            listeningSecond = false;
            snapThirdButton.setMessage(Text.literal("Press a key... (ESC to cancel)"));
        }).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(snapThirdButton);
        y += 30;

        fovButton = ButtonWidget.builder(fovText(), b -> {
            HyTrackConfig.staticFovEnabled = !HyTrackConfig.staticFovEnabled;
            HyTrackConfig.save();
            if (this.client != null) {
                double v = HyTrackConfig.staticFovEnabled ? 0.0 : 1.0;
                this.client.options.getFovEffectScale().setValue(v);
                this.client.options.write();
            }
            fovButton.setMessage(fovText());
        }).dimensions(left, y, fieldWidth, 20).build();
        this.addDrawableChild(fovButton);
        y += 40;

        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Done"),
                        button -> goBack()
                ).dimensions(centerX - 50, y, 100, 20).build()
        );
    }

    private Text toggleText() {
        return Text.literal("Discord RPC: " + (HyTrackConfig.discordRpcEnabled ? "ON" : "OFF"));
    }

    private Text fovText() {
        return Text.literal("Static FOV: " + (HyTrackConfig.staticFovEnabled ? "ON" : "OFF"));
    }

    private Text snapSecondText() {
        KeyBinding b = HyTrackPlayerCountHudClient.snapSecondKey;
        if (b == null) return Text.literal("Snap 2nd Person: ??");
        return Text.literal("Snap 2nd Person: ").append(b.getBoundKeyLocalizedText());
    }

    private Text snapThirdText() {
        KeyBinding b = HyTrackPlayerCountHudClient.snapThirdKey;
        if (b == null) return Text.literal("Snap 3rd Person: ??");
        return Text.literal("Snap 3rd Person: ").append(b.getBoundKeyLocalizedText());
    }

    private void bindSecond(InputUtil.Key key) {
        KeyBinding b = HyTrackPlayerCountHudClient.snapSecondKey;
        if (b != null) { b.setBoundKey(key); HyTrackConfig.snapSecondKeyCode = key.getCode(); HyTrackConfig.save(); if (this.client != null) this.client.options.write(); }
        listeningSecond = false;
        snapSecondButton.setMessage(snapSecondText());
    }

    private void bindThird(InputUtil.Key key) {
        KeyBinding b = HyTrackPlayerCountHudClient.snapThirdKey;
        if (b != null) { b.setBoundKey(key); HyTrackConfig.snapThirdKeyCode = key.getCode(); HyTrackConfig.save(); if (this.client != null) this.client.options.write(); }
        listeningThird = false;
        snapThirdButton.setMessage(snapThirdText());
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (listeningSecond) {
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) { HyTrackConfig.snapSecondKeyCode = -1; bindSecond(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN)); return true; }
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_ESCAPE) { listeningSecond = false; snapSecondButton.setMessage(snapSecondText()); return true; }
            bindSecond(InputUtil.Type.KEYSYM.createFromCode(keyInput.getKeycode()));
            return true;
        }
        if (listeningThird) {
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) { HyTrackConfig.snapThirdKeyCode = -1; bindThird(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN)); return true; }
            if (keyInput.getKeycode() == GLFW.GLFW_KEY_ESCAPE) { listeningThird = false; snapThirdButton.setMessage(snapThirdText()); return true; }
            bindThird(InputUtil.Type.KEYSYM.createFromCode(keyInput.getKeycode()));
            return true;
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public boolean mouseClicked(Click click, boolean tried) {
        if (listeningSecond) { bindSecond(InputUtil.Type.MOUSE.createFromCode(click.button())); return true; }
        if (listeningThird) { bindThird(InputUtil.Type.MOUSE.createFromCode(click.button())); return true; }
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
}
