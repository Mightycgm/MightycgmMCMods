package com.baritoneminegui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(BaritoneMineGuiMod.MOD_ID)
public class BaritoneMineGuiMod {
    public static final String MOD_ID = "baritoneminegui";

    public BaritoneMineGuiMod(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BaritoneMineClient.init(context.getModEventBus());
        }
    }
}
