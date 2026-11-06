package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClassicSettingsScreen extends Screen {

private final Screen parent;

private ButtonWidget detectionButton;
private ButtonWidget alertsButton;

private ButtonWidget roleTracersButton;
private ButtonWidget murdererTracerButton;

private ButtonWidget bowTracerButton;
private ButtonWidget murdererCalloutTitleButton;

private ButtonWidget bowCalloutTitleButton;
private ButtonWidget knifeTrackButton;

private ButtonWidget knifeAlertButton;
private ButtonWidget bowBoxButton;

public ClassicSettingsScreen(Screen parent) {
    super(
            Text.literal(
                    "Classic / Double Up Settings"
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

    // Role detection toggle
    detectionButton =
            ButtonWidget.builder(
                    detectionText(),
                    button -> {

                        HyTrackConfig.roleDetectionEnabled =
                                !HyTrackConfig.roleDetectionEnabled;

                        HyTrackConfig.save();

                        detectionButton.setMessage(
                                detectionText()
                        );
                    }
            ).dimensions(
                    left,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            detectionButton
    );

    // Chat alerts toggle
    alertsButton =
            ButtonWidget.builder(
                    alertsText(),
                    button -> {

                        HyTrackConfig.chatAlertsEnabled =
                                !HyTrackConfig.chatAlertsEnabled;

                        HyTrackConfig.save();

                        alertsButton.setMessage(
                                alertsText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    40,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            alertsButton
    );

    // Role-specific tracers toggle
    roleTracersButton =
            ButtonWidget.builder(
                    roleTracersText(),
                    button -> {

                        HyTrackConfig.roleSpecificTracers =
                                !HyTrackConfig.roleSpecificTracers;

                        HyTrackConfig.save();

                        roleTracersButton.setMessage(
                                roleTracersText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            roleTracersButton
    );

    // Murderer tracer toggle
    murdererTracerButton =
            ButtonWidget.builder(
                    murdererTracerText(),
                    button -> {

                        HyTrackConfig.murdererTracerEnabled =
                                !HyTrackConfig.murdererTracerEnabled;

                        HyTrackConfig.save();

                        murdererTracerButton.setMessage(
                                murdererTracerText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            murdererTracerButton
    );

    // Bow tracer toggle
    bowTracerButton =
            ButtonWidget.builder(
                    bowTracerText(),
                    button -> {

                        HyTrackConfig.bowTracerEnabled =
                                !HyTrackConfig.bowTracerEnabled;

                        HyTrackConfig.save();

                        bowTracerButton.setMessage(
                                bowTracerText()
                        );
                    }
            ).dimensions(
                    left,
                    100,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            bowTracerButton
    );

    // Murderer callout title toggle
    murdererCalloutTitleButton =
            ButtonWidget.builder(
                    murdererCalloutTitleText(),
                    button -> {

                        HyTrackConfig.murdererCalloutTitle =
                                !HyTrackConfig.murdererCalloutTitle;

                        HyTrackConfig.save();

                        murdererCalloutTitleButton.setMessage(
                                murdererCalloutTitleText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    100,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            murdererCalloutTitleButton
    );

    // Bow callout title toggle
    bowCalloutTitleButton =
            ButtonWidget.builder(
                    bowCalloutTitleText(),
                    button -> {

                        HyTrackConfig.bowCalloutTitle =
                                !HyTrackConfig.bowCalloutTitle;

                        HyTrackConfig.save();

                        bowCalloutTitleButton.setMessage(
                                bowCalloutTitleText()
                        );
                    }
            ).dimensions(
                    left,
                    130,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            bowCalloutTitleButton
    );

    // Knife track toggle
    knifeTrackButton =
            ButtonWidget.builder(
                    knifeTrackText(),
                    button -> {

                        HyTrackConfig.knifeTrackEnabled =
                                !HyTrackConfig.knifeTrackEnabled;

                        HyTrackConfig.save();

                        knifeTrackButton.setMessage(
                                knifeTrackText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    130,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            knifeTrackButton
    );

    // Knife alert toggle
    knifeAlertButton =
            ButtonWidget.builder(
                    knifeAlertText(),
                    button -> {

                        HyTrackConfig.knifeAlertEnabled =
                                !HyTrackConfig.knifeAlertEnabled;

                        HyTrackConfig.save();

                        knifeAlertButton.setMessage(
                                knifeAlertText()
                        );
                    }
            ).dimensions(
                    left,
                    160,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            knifeAlertButton
    );

    // Dropped bow box toggle
    bowBoxButton =
            ButtonWidget.builder(
                    bowBoxText(),
                    button -> {

                        HyTrackConfig.droppedBowBoxEnabled =
                                !HyTrackConfig.droppedBowBoxEnabled;

                        HyTrackConfig.save();

                        bowBoxButton.setMessage(
                                bowBoxText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    160,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            bowBoxButton
    );

    // Auto Lobby settings
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal(
                            "Auto Lobby Settings"
                    ),
                    button -> {

                        if (this.client != null) {

                            this.client.setScreen(
                                    new AutoLobbySettingsScreen(
                                            this
                                    )
                            );
                        }
                    }
            ).dimensions(
                    left,
                    190,
                    145,
                    20
            ).build()
    );

    // Done
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Done"),
                    button ->
                            goBack()
            ).dimensions(
                    centerX - 50,
                    190,
                    100,
                    20
            ).build()
    );
}

private Text detectionText() {

    return Text.literal(
            "Detect: "
                    + (HyTrackConfig.roleDetectionEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text alertsText() {

    return Text.literal(
            "Alerts: "
                    + (HyTrackConfig.chatAlertsEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text roleTracersText() {

    return Text.literal(
            "Role Tracers: "
                    + (HyTrackConfig.roleSpecificTracers
                    ? "ON"
                    : "OFF")
    );
}

private Text murdererTracerText() {

    return Text.literal(
            "Murderer Tracer: "
                    + (HyTrackConfig.murdererTracerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text bowTracerText() {

    return Text.literal(
            "Bow Tracer: "
                    + (HyTrackConfig.bowTracerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text murdererCalloutTitleText() {

    return Text.literal(
            "Murd Title: "
                    + (HyTrackConfig.murdererCalloutTitle
                    ? "ON"
                    : "OFF")
    );
}

private Text bowCalloutTitleText() {

    return Text.literal(
            "Bow Title: "
                    + (HyTrackConfig.bowCalloutTitle
                    ? "ON"
                    : "OFF")
    );
}

private Text knifeTrackText() {

    return Text.literal(
            "Knife Track: "
                    + (HyTrackConfig.knifeTrackEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text knifeAlertText() {

    return Text.literal(
            "Knife Alert: "
                    + (HyTrackConfig.knifeAlertEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text bowBoxText() {

    return Text.literal(
            "Bow Box: "
                    + (HyTrackConfig.droppedBowBoxEnabled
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
