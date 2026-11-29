package com.mobhighlight;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MobHighlight.MODID)
public class MobHighlight {
    public static final String MODID = "mobhighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MobHighlight.class);

    public MobHighlight(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "mobhighlight-client.toml");
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            IEventBus modEventBus = context.getModEventBus();
            new MobHighlightClient(modEventBus);
        });
    }
}
