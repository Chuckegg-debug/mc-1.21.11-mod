package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MurdererFinderConfigScreen extends Screen {

private final Screen parent;

    private ButtonWidget enabledButton;
    private ButtonWidget modeButton;
    private ButtonWidget keyButton;
    private ButtonWidget lobbyKeyButton;

    private TextFieldWidget xField;
    private TextFieldWidget yField;
    private TextFieldWidget lobbyCommandField;

private HyTrackConfigScreen.ConfigSlider scaleSlider;
private HyTrackConfigScreen.ConfigSlider opacitySlider;

    private boolean listeningForKey = false;
    private boolean listeningForLobbyKey = false;

public MurdererFinderConfigScreen(Screen parent) {
    super(
            Text.literal(
                    "Murder Utils Settings"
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

    // Enabled toggle
    enabledButton =
            ButtonWidget.builder(
                    enabledText(),
                    button -> {

                        HyTrackConfig.murdererFinderEnabled =
                                !HyTrackConfig.murdererFinderEnabled;

                        HyTrackConfig.save();

                        enabledButton.setMessage(
                                enabledText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            enabledButton
    );

    // Game mode toggle
    modeButton =
            ButtonWidget.builder(
                    modeText(),
                    button -> {

                        HyTrackConfig.infectionMode =
                                !HyTrackConfig.infectionMode;

                        HyTrackConfig.save();

                        modeButton.setMessage(
                                modeText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            modeButton
    );

    // Classic / double up settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal(
                            "Classic/Double Up Settings"
                    ),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new ClassicSettingsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    left,
                    100,
                    fieldWidth,
                    20
            ).build()
    );

    // Infection settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal(
                            "Infection Settings"
                    ),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new InfectionSettingsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    left,
                    130,
                    fieldWidth,
                    20
            ).build()
    );

    // Reload items
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Reload items list"),
                    button ->
                            MurdererFinder.loadMurderItemPaths()
            ).dimensions(
                    left,
                    160,
                    fieldWidth,
                    20
            ).build()
    );

    // Toggle key
    keyButton =
            ButtonWidget.builder(
                    keyText(),
                    button -> {

                        listeningForKey = true;

                        keyButton.setMessage(
                                Text.literal(
                                        "Press a key... (ESC to cancel)"
                                )
                        );
                    }
            ).dimensions(
                    left,
                    190,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            keyButton
    );

    // Lobby keybind
    lobbyKeyButton =
            ButtonWidget.builder(
                    lobbyKeyText(),
                    button -> {

                        listeningForLobbyKey = true;

                        lobbyKeyButton.setMessage(
                                Text.literal(
                                        "Press a key... (ESC to cancel)"
                                )
                        );
                    }
            ).dimensions(
                    left,
                    220,
                    fieldWidth,
                    20
            ).build();

    this.addDrawableChild(
            lobbyKeyButton
    );

    // Lobby command
    lobbyCommandField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    255,
                    fieldWidth,
                    20,
                    Text.literal("Lobby command")
            );

    lobbyCommandField.setText(
            HyTrackConfig.lobbyCommand
    );

    lobbyCommandField.setMaxLength(64);

    this.addDrawableChild(
            lobbyCommandField
    );

    // X position
    xField =
            new TextFieldWidget(
                    this.textRenderer,
                    left,
                    295,
                    fieldWidth,
                    20,
                    Text.literal("X position")
            );

    xField.setText(
            String.valueOf(
                    HyTrackConfig.mfX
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
                    340,
                    fieldWidth,
                    20,
                    Text.literal("Y position")
            );

    yField.setText(
            String.valueOf(
                    HyTrackConfig.mfY
            )
    );

    yField.setMaxLength(10);

    this.addDrawableChild(
            yField
    );

    // Scale
    scaleSlider =
            new HyTrackConfigScreen.ConfigSlider(
                    left,
                    380,
                    fieldWidth,
                    20,
                    (HyTrackConfig.mfScale - 0.5) / 2.0
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Scale: %.2fx",
                                            HyTrackConfig.mfScale
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.mfScale =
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
            new HyTrackConfigScreen.ConfigSlider(
                    left,
                    405,
                    fieldWidth,
                    20,
                    HyTrackConfig.mfOpacity
            ) {

                @Override
                protected void updateMessage() {

                    setMessage(
                            Text.literal(
                                    String.format(
                                            "Background opacity: %d%%",
                                            Math.round(
                                                    HyTrackConfig.mfOpacity
                                                            * 100
                                            )
                                    )
                            )
                    );
                }

                @Override
                protected void applyValue() {

                    HyTrackConfig.mfOpacity =
                            this.value;
                }
            };

    opacitySlider.refreshMessage();

    this.addDrawableChild(
            opacitySlider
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
                    435,
                    100,
                    20
            ).build()
    );
}

private Text enabledText() {

    return Text.literal(
            "Enabled: "
                    + (HyTrackConfig.murdererFinderEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text modeText() {

    return Text.literal(
            HyTrackConfig.infectionMode
                    ? "Mode: Infection"
                    : "Mode: Classic/Double Up"
    );
}

    private Text keyText() {

        KeyBinding binding =
                HyTrackPlayerCountHudClient.murdererFinderKey;

        if (binding == null) {

            return Text.literal("Toggle key: ??");
        }

        return Text.literal("Toggle key: ")
                .append(binding.getBoundKeyLocalizedText());
    }

    private Text lobbyKeyText() {

        KeyBinding binding =
                HyTrackPlayerCountHudClient.lobbyKey;

        if (binding == null) {

            return Text.literal("Lobby key: ??");
        }

        return Text.literal("Lobby key: ")
                .append(binding.getBoundKeyLocalizedText());
    }

    private void bindKey(InputUtil.Key key) {

        KeyBinding binding =
                HyTrackPlayerCountHudClient.murdererFinderKey;

        if (binding != null) {

            binding.setBoundKey(key);

            if (this.client != null) {

                this.client.options.write();
            }
        }

        listeningForKey = false;

        keyButton.setMessage(keyText());
    }

    private void bindLobbyKey(InputUtil.Key key) {

        KeyBinding binding =
                HyTrackPlayerCountHudClient.lobbyKey;

        if (binding != null) {

            binding.setBoundKey(key);

            if (this.client != null) {

                this.client.options.write();
            }
        }

        listeningForLobbyKey = false;

        lobbyKeyButton.setMessage(
                lobbyKeyText()
        );
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {

        if (listeningForLobbyKey) {

            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
                bindLobbyKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                return true;
            }

            if (keyInput.getKeycode() ==
                    GLFW.GLFW_KEY_ESCAPE) {

                listeningForLobbyKey = false;

                lobbyKeyButton.setMessage(
                        lobbyKeyText()
                );

                return true;
            }

            bindLobbyKey(
                    InputUtil.Type.KEYSYM
                            .createFromCode(
                                    keyInput.getKeycode()
                            )
            );

            return true;
        }

        if (listeningForKey) {

            if (keyInput.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
                bindKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_UNKNOWN));
                return true;
            }

            if (keyInput.getKeycode() ==
                    GLFW.GLFW_KEY_ESCAPE) {

                listeningForKey = false;

                keyButton.setMessage(keyText());

                return true;
            }

            bindKey(
                    InputUtil.Type.KEYSYM
                            .createFromCode(
                                    keyInput.getKeycode()
                            )
            );

            return true;
        }

        return super.keyPressed(keyInput);
    }

    @Override
    public boolean mouseClicked(
            Click click,
            boolean tried
    ) {

        if (listeningForLobbyKey) {

            bindLobbyKey(
                    InputUtil.Type.MOUSE
                            .createFromCode(
                                    click.button()
                            )
            );

            return true;
        }

        if (listeningForKey) {

            bindKey(
                    InputUtil.Type.MOUSE
                            .createFromCode(
                                    click.button()
                            )
            );

            return true;
        }

        return super.mouseClicked(click, tried);
    }

    private void resetFields() {

        HyTrackConfig.resetMurdererFinder();

        xField.setText(
                String.valueOf(
                        HyTrackConfig.mfX
                )
        );

        yField.setText(
                String.valueOf(
                        HyTrackConfig.mfY
                )
        );

        lobbyCommandField.setText(
                HyTrackConfig.lobbyCommand
        );

        scaleSlider.setValuePublic(
                (HyTrackConfig.mfScale - 0.5) / 2.0
        );

        opacitySlider.setValuePublic(
                HyTrackConfig.mfOpacity
        );

        enabledButton.setMessage(
                enabledText()
        );

        modeButton.setMessage(
                modeText()
        );

        lobbyKeyButton.setMessage(
                lobbyKeyText()
        );
    }

    private void saveAndClose() {

        try {

            HyTrackConfig.mfX =
                    Double.parseDouble(
                            xField.getText()
                    );

        } catch (NumberFormatException ignored) {
        }

        try {

            HyTrackConfig.mfY =
                    Double.parseDouble(
                            yField.getText()
                    );

        } catch (NumberFormatException ignored) {
        }

        HyTrackConfig.lobbyCommand =
                lobbyCommandField.getText().trim();

        if (HyTrackConfig.lobbyCommand.isBlank()) {

            HyTrackConfig.lobbyCommand = "/l";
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
                    "Lobby command"
            ),
            centerX - 150,
            242,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "X position (0–100%)"
            ),
            centerX - 150,
            282,
            0xFFAAAAAA
    );

    context.drawTextWithShadow(
            this.textRenderer,
            Text.literal(
                    "Y position (0–100%)"
            ),
            centerX - 150,
            327,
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

}
