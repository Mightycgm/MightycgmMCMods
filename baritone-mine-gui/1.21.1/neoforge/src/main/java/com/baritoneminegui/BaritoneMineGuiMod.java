package com.baritoneminegui;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = BaritoneMineGuiMod.MOD_ID, dist = Dist.CLIENT)
public class BaritoneMineGuiMod {
    public static final String MOD_ID = "baritoneminegui";

    public BaritoneMineGuiMod(IEventBus modBus) {
        BaritoneMineClient.init(modBus);
    }
}
