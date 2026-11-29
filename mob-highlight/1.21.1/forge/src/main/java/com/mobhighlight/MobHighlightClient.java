package com.mobhighlight;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class MobHighlightClient {
    public MobHighlightClient(IEventBus modEventBus) {
        // Register Forge In-Game Config Screen
        ModLoadingContext.get().registerExtensionPoint(
            ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new HighlightScreen(parent))
        );

        modEventBus.addListener(this::onRegisterKeyMappings);
        modEventBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        MobHighlight.LOGGER.info("Mob Highlight Forge client setup complete.");
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KeyBindings.HIGHLIGHT_MOBS_KEY);
        event.register(KeyBindings.OPEN_GUI_KEY);
        MobHighlight.LOGGER.info("Registered Mob Highlight Forge keybindings (= for GUI, H for Toggle)");
    }
}
