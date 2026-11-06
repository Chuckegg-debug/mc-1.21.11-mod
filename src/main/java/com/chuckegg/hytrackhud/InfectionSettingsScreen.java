package com.chuckegg.hytrackhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class InfectionSettingsScreen extends Screen {

private final Screen parent;

private ButtonWidget detectionButton;
private ButtonWidget alertsButton;

private ButtonWidget alphaTracerButton;
private ButtonWidget infectedTracerButton;

private ButtonWidget alphaCalloutTitleButton;
private ButtonWidget knifeTrackButton;

private ButtonWidget knifeAlertButton;

public InfectionSettingsScreen(Screen parent) {
    super(
            Text.literal(
                    "Infection Settings"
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

    // Alpha tracer toggle
    alphaTracerButton =
            ButtonWidget.builder(
                    alphaTracerText(),
                    button -> {

                        HyTrackConfig.alphaTracerEnabled =
                                !HyTrackConfig.alphaTracerEnabled;

                        HyTrackConfig.save();

                        alphaTracerButton.setMessage(
                                alphaTracerText()
                        );
                    }
            ).dimensions(
                    left,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            alphaTracerButton
    );

    // Infected tracer toggle
    infectedTracerButton =
            ButtonWidget.builder(
                    infectedTracerText(),
                    button -> {

                        HyTrackConfig.infectedTracerEnabled =
                                !HyTrackConfig.infectedTracerEnabled;

                        HyTrackConfig.save();

                        infectedTracerButton.setMessage(
                                infectedTracerText()
                        );
                    }
            ).dimensions(
                    left + 155,
                    70,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            infectedTracerButton
    );

    // Alpha callout title toggle
    alphaCalloutTitleButton =
            ButtonWidget.builder(
                    alphaCalloutTitleText(),
                    button -> {

                        HyTrackConfig.alphaCalloutTitle =
                                !HyTrackConfig.alphaCalloutTitle;

                        HyTrackConfig.save();

                        alphaCalloutTitleButton.setMessage(
                                alphaCalloutTitleText()
                        );
                    }
            ).dimensions(
                    left,
                    100,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            alphaCalloutTitleButton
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
                    100,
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
                    130,
                    145,
                    20
            ).build();

    this.addDrawableChild(
            knifeAlertButton
    );

    // Done
    this.addDrawableChild(
            ButtonWidget.builder(
                    Text.literal("Done"),
                    button ->
                            goBack()
            ).dimensions(
                    centerX - 50,
                    160,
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

private Text alphaTracerText() {

    return Text.literal(
            "Alpha Tracer: "
                    + (HyTrackConfig.alphaTracerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text infectedTracerText() {

    return Text.literal(
            "Infected Tracer: "
                    + (HyTrackConfig.infectedTracerEnabled
                    ? "ON"
                    : "OFF")
    );
}

private Text alphaCalloutTitleText() {

    return Text.literal(
            "Alpha Title: "
                    + (HyTrackConfig.alphaCalloutTitle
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
