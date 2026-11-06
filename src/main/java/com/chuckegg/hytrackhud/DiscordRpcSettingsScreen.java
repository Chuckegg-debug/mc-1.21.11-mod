package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DiscordRpcSettingsScreen extends Screen {

    private final Screen parent;

    private ButtonWidget toggleButton;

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
        y += 40;

        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Done"),
                        button -> goBack()
                ).dimensions(centerX - 50, y, 100, 20).build()
        );
    }

    private Text toggleText() {
        return Text.literal(
                "Discord RPC: "
                        + (HyTrackConfig.discordRpcEnabled ? "ON" : "OFF")
        );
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