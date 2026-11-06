# HyTrack Player Count HUD

A tiny client-side Fabric mod for Minecraft 1.21.11 / Lunar Client.

It polls the existing HyTrack Worker every 5 seconds:
https://hytrack-status.chuckegg.workers.dev/

Expected JSON contains a `players` number, e.g. `{"players":18,"updated_at":1790000102227}`.

## Build

Requires Java 21 and Gradle (or the Gradle wrapper).

Run `gradlew.bat build` on Windows. The finished JAR is in `build/libs/`.

Put the JAR into Lunar Client's Fabric mods folder.

## Controls

F8 toggles the HUD.

This first version intentionally uses a fixed top-left position. A later version can add dragging, scale, opacity, colors, and settings.
