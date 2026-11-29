package com.baritoneminegui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class BaritoneMineClient {
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping("Baritone Mine GUI", GLFW.GLFW_KEY_MINUS, "Baritone Mine GUI");
    private BaritoneMineClient() {}

    public static void init(IEventBus modBus) {
        MineConfig.load();
        modBus.addListener(BaritoneMineClient::onRegisterKeyMappings);
        NeoForge.EVENT_BUS.addListener(BaritoneMineClient::onClientTick);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GUI_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (OPEN_GUI_KEY.consumeClick()) {
            mc.setScreen(new MineGuiScreen(null));
        }
    }
}
