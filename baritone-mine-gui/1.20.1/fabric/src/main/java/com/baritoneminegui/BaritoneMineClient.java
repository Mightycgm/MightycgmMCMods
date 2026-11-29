package com.baritoneminegui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class BaritoneMineClient implements ClientModInitializer {
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping("Baritone Mine GUI", GLFW.GLFW_KEY_MINUS, "Baritone Mine GUI");

    @Override
    public void onInitializeClient() {
        MineConfig.load();
        KeyBindingHelper.registerKeyBinding(OPEN_GUI_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (OPEN_GUI_KEY.consumeClick()) {
                mc.setScreen(new MineGuiScreen(null));
            }
        });
    }
}
