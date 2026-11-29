package com.mobhighlight;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MobHighlight.MODID)
public class MobHighlight {
    public static final String MODID = "mobhighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MobHighlight.class);

    public MobHighlight(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "mobhighlight-client.toml");
    }
}
