package com.simpehighlight;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Simpehighlight.MODID)
public class Simpehighlight {
    public static final String MODID = "simpehighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(Simpehighlight.class);

    public Simpehighlight() {
        LOGGER.info("Simple Highlight initializing for Minecraft 1.20.1 Forge...");

        // Register client configuration file
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "simpehighlight-client.toml");

        // Client-only initialization
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
            new SimpehighlightClient(modEventBus);
        });
    }
}
