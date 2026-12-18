package com.darkere.crashutils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;

/**
 * Client side entrypoint, declared as the "client" entrypoint in fabric.mod.json.
 */
public class CrashUtilsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientEvents.registerKeybindings();
        ClientEvents.registerClientNetworking();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CrashUtils.onClientTick();
            ClientEvents.keyEvent();
        });

        // ScreenEvents exposes per-screen events, so hook them when a screen is created.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenEvents.beforeExtract(screen).register(ClientEvents::drawEvent);
            ScreenKeyboardEvents.afterKeyPress(screen).register((s, keyEvent) -> ClientEvents.guiKeyEvent(s));
        });
    }
}
