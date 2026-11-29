package com.mobhighlight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobHighlightClient implements ClientModInitializer {
    public static final String MODID = "mobhighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override
    public void onInitializeClient() {
        Config.reloadConfig();
        KeyBindingHelper.registerKeyBinding(KeyBindings.HIGHLIGHT_MOBS_KEY);
        KeyBindingHelper.registerKeyBinding(KeyBindings.OPEN_GUI_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(MobHighlightHandler::onClientTick);
        LOGGER.info("Mob Highlight initialized for Fabric.");
    }
}
