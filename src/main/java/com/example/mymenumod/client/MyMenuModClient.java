package com.example.mymenumod.client;

import com.example.mymenumod.client.gui.CustomMenuScreen;
import com.example.mymenumod.client.gui.WelcomeScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class MyMenuModClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        EspRenderer.register();
        
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.bludhack.open_menu",
                GLFW.GLFW_KEY_R,
                "category.bludhack"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                while (openMenuKey.consumeClick()) {
                    if (client.screen instanceof WelcomeScreen || client.screen instanceof CustomMenuScreen) {
                        client.setScreen(null);
                    } else if (client.screen == null) {
                        client.setScreen(new WelcomeScreen());
                    }
                }
            }
        });
    }
}