package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoLobbySettingsScreen extends Screen {

    private final Screen parent;

    private ButtonWidget spawnToggle;
    private ButtonWidget closeToggle;
    private ButtonWidget knifeToggle;
    private ButtonWidget fallToggle;
    private ButtonWidget arrowToggle;

    private HyTrackConfigScreen.ConfigSlider spawnSlider;
    private HyTrackConfigScreen.ConfigSlider closeSlider;
    private HyTrackConfigScreen.ConfigSlider knifeSlider;
    private HyTrackConfigScreen.ConfigSlider fallSlider;
    private HyTrackConfigScreen.ConfigSlider arrowSlider;

    public AutoLobbySettingsScreen(Screen parent) {
        super(
                Text.literal(
                        "Auto Lobby Settings"
                )
        );

        this.parent = parent;
    }

    @Override
    protected void init() {

        super.init();

        int centerX =
                this.width / 2;

        int left =
                centerX - 150;

        // Murderer spawned too close
        spawnToggle =
                ButtonWidget.builder(
                        spawnText(),
                        button -> {

                            HyTrackConfig.autoLobbyMurdererSpawn =
                                    !HyTrackConfig.autoLobbyMurdererSpawn;

                            HyTrackConfig.save();

                            spawnToggle.setMessage(
                                    spawnText()
                            );
                        }
                ).dimensions(
                        left,
                        40,
                        145,
                        20
                ).build();

        this.addDrawableChild(spawnToggle);

        spawnSlider =
                new HyTrackConfigScreen.ConfigSlider(
                        left + 155,
                        40,
                        145,
                        20,
                        (HyTrackConfig
                                .autoLobbyMurdererSpawnDist
                                - 0.1) / 4.9
                ) {

                    @Override
                    protected void updateMessage() {

                        setMessage(
                                Text.literal(
                                        String.format(
                                                "Dist: %.1f",
                                                HyTrackConfig
                                                        .autoLobbyMurdererSpawnDist
                                        )
                                )
                        );
                    }

                    @Override
                    protected void applyValue() {

                        HyTrackConfig.autoLobbyMurdererSpawnDist =
                                0.1
                                        + this.value * 4.9;
                    }
                };

        spawnSlider.refreshMessage();

        this.addDrawableChild(spawnSlider);

        // Murderer got too close
        closeToggle =
                ButtonWidget.builder(
                        closeText(),
                        button -> {

                            HyTrackConfig.autoLobbyMurdererClose =
                                    !HyTrackConfig.autoLobbyMurdererClose;

                            HyTrackConfig.save();

                            closeToggle.setMessage(
                                    closeText()
                            );
                        }
                ).dimensions(
                        left,
                        75,
                        145,
                        20
                ).build();

        this.addDrawableChild(closeToggle);

        closeSlider =
                new HyTrackConfigScreen.ConfigSlider(
                        left + 155,
                        75,
                        145,
                        20,
                        (HyTrackConfig
                                .autoLobbyMurdererCloseDist
                                - 0.1) / 4.9
                ) {

                    @Override
                    protected void updateMessage() {

                        setMessage(
                                Text.literal(
                                        String.format(
                                                "Dist: %.1f",
                                                HyTrackConfig
                                                        .autoLobbyMurdererCloseDist
                                        )
                                )
                        );
                    }

                    @Override
                    protected void applyValue() {

                        HyTrackConfig.autoLobbyMurdererCloseDist =
                                0.1
                                        + this.value * 4.9;
                    }
                };

        closeSlider.refreshMessage();

        this.addDrawableChild(closeSlider);

        // Knife got too close
        knifeToggle =
                ButtonWidget.builder(
                        knifeText(),
                        button -> {

                            HyTrackConfig.autoLobbyKnife =
                                    !HyTrackConfig.autoLobbyKnife;

                            HyTrackConfig.save();

                            knifeToggle.setMessage(
                                    knifeText()
                            );
                        }
                ).dimensions(
                        left,
                        110,
                        145,
                        20
                ).build();

        this.addDrawableChild(knifeToggle);

        knifeSlider =
                new HyTrackConfigScreen.ConfigSlider(
                        left + 155,
                        110,
                        145,
                        20,
                        (HyTrackConfig.autoLobbyKnifeDist
                                - 0.1) / 4.9
                ) {

                    @Override
                    protected void updateMessage() {

                        setMessage(
                                Text.literal(
                                        String.format(
                                                "Dist: %.1f",
                                                HyTrackConfig
                                                        .autoLobbyKnifeDist
                                        )
                                )
                        );
                    }

                    @Override
                    protected void applyValue() {

                        HyTrackConfig.autoLobbyKnifeDist =
                                0.1
                                        + this.value * 4.9;
                    }
                };

        knifeSlider.refreshMessage();

        this.addDrawableChild(knifeSlider);

        // Fell off map
        fallToggle =
                ButtonWidget.builder(
                        fallText(),
                        button -> {

                            HyTrackConfig.autoLobbyFall =
                                    !HyTrackConfig.autoLobbyFall;

                            HyTrackConfig.save();

                            fallToggle.setMessage(
                                    fallText()
                            );
                        }
                ).dimensions(
                        left,
                        145,
                        145,
                        20
                ).build();

        this.addDrawableChild(fallToggle);

        fallSlider =
                new HyTrackConfigScreen.ConfigSlider(
                        left + 155,
                        145,
                        145,
                        20,
                        (HyTrackConfig.autoLobbyFallDist
                                - 5.0) / 45.0
                ) {

                    @Override
                    protected void updateMessage() {

                        setMessage(
                                Text.literal(
                                        String.format(
                                                "Dist: %.1f",
                                                HyTrackConfig
                                                        .autoLobbyFallDist
                                        )
                                )
                        );
                    }

                    @Override
                    protected void applyValue() {

                        HyTrackConfig.autoLobbyFallDist =
                                5.0
                                        + this.value * 45.0;
                    }
                };

        fallSlider.refreshMessage();

        this.addDrawableChild(fallSlider);

        // Arrow got too close
        arrowToggle =
                ButtonWidget.builder(
                        arrowText(),
                        button -> {

                            HyTrackConfig.autoLobbyArrow =
                                    !HyTrackConfig.autoLobbyArrow;

                            HyTrackConfig.save();

                            arrowToggle.setMessage(
                                    arrowText()
                            );
                        }
                ).dimensions(
                        left,
                        180,
                        145,
                        20
                ).build();

        this.addDrawableChild(arrowToggle);

        arrowSlider =
                new HyTrackConfigScreen.ConfigSlider(
                        left + 155,
                        180,
                        145,
                        20,
                        (HyTrackConfig.autoLobbyArrowDist
                                - 0.1) / 4.9
                ) {

                    @Override
                    protected void updateMessage() {

                        setMessage(
                                Text.literal(
                                        String.format(
                                                "Dist: %.1f",
                                                HyTrackConfig
                                                        .autoLobbyArrowDist
                                        )
                                )
                        );
                    }

                    @Override
                    protected void applyValue() {

                        HyTrackConfig.autoLobbyArrowDist =
                                0.1
                                        + this.value * 4.9;
                    }
                };

        arrowSlider.refreshMessage();

        this.addDrawableChild(arrowSlider);

        // Done
        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Done"),
                        button -> goBack()
                ).dimensions(
                        centerX - 50,
                        215,
                        100,
                        20
                ).build()
        );
    }

    private Text spawnText() {

        return Text.literal(
                "Murd Spawn: "
                        + (HyTrackConfig.autoLobbyMurdererSpawn
                        ? "ON"
                        : "OFF")
        );
    }

    private Text closeText() {

        return Text.literal(
                "Murd Close: "
                        + (HyTrackConfig.autoLobbyMurdererClose
                        ? "ON"
                        : "OFF")
        );
    }

    private Text knifeText() {

        return Text.literal(
                "Knife Close: "
                        + (HyTrackConfig.autoLobbyKnife
                        ? "ON"
                        : "OFF")
        );
    }

    private Text fallText() {

        return Text.literal(
                "Fell Off Map: "
                        + (HyTrackConfig.autoLobbyFall
                        ? "ON"
                        : "OFF")
        );
    }

    private Text arrowText() {

        return Text.literal(
                "Arrow Close: "
                        + (HyTrackConfig.autoLobbyArrow
                        ? "ON"
                        : "OFF")
        );
    }

    private void goBack() {

        HyTrackConfig.save();

        if (this.client != null) {

            this.client.setScreen(
                    parent
            );
        }
    }

    @Override
    public void close() {

        goBack();
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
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
