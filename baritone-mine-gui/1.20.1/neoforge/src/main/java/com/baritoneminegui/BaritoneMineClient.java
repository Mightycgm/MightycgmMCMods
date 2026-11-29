package com.baritoneminegui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

public final class BaritoneMineClient {
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping("Baritone Mine GUI", GLFW.GLFW_KEY_MINUS, "Baritone Mine GUI");
    private BaritoneMineClient() {}

    public static void init() {
        MineConfig.load();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(BaritoneMineClient::onRegisterKeyMappings);
        MinecraftForge.EVENT_BUS.addListener(BaritoneMineClient::onClientTick);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GUI_KEY);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (OPEN_GUI_KEY.consumeClick()) {
            mc.setScreen(new MineGuiScreen(null));
        }
    }
}
