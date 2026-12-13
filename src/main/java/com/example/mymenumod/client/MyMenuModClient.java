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
        // 1. РЕГИСТРАЦИЯ ESP РЕНДЕРЕРА
        // Это включает отрисовку 3D-рамок, трассеров и Block ESP в мире
        EspRenderer.register();

        // 2. РЕГИСТРАЦИЯ КЛАВИШИ R
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.bludhack.open_menu", // Название клавиши
                GLFW.GLFW_KEY_R,          // Сама клавиша (английская R)
                "category.bludhack"       // Категория в настройках управления
        ));

        // 3. ЛОГИКА НАЖАТИЯ КЛАВИШИ (Открытие / Закрытие)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                while (openMenuKey.consumeClick()) {
                    // Если открыт любой из наших экранов - закрываем его
                    if (client.screen instanceof WelcomeScreen || client.screen instanceof CustomMenuScreen) {
                        client.setScreen(null); 
                    } 
                    // Если экранов нет - открываем приветствие
                    else if (client.screen == null) {
                        client.setScreen(new WelcomeScreen());
                    }
                }
            }
        });
    }
  }
