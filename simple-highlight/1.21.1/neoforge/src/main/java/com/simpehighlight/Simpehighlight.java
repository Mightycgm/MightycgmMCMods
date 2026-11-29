package com.simpehighlight;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Simpehighlight.MODID)
public class Simpehighlight {
    public static final String MODID = "simpehighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(Simpehighlight.class);

    public Simpehighlight(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "simpehighlight-client.toml");
    }
}
