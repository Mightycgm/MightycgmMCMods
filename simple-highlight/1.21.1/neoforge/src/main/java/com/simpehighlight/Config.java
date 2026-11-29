package com.simpehighlight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = Simpehighlight.MODID, bus = EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue HIGHLIGHT_RANGE = BUILDER
            .comment("Highlight detection range in blocks (1 to 256)")
            .defineInRange("highlightRange", 64.0, 1.0, 256.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WHITELIST = BUILDER
            .comment("Strict Whitelist: ONLY entities in this list will be highlighted!")
            .defineListAllowEmpty(List.of("entityWhitelist"), Collections.emptyList(), obj -> obj instanceof String);

    public static final ModConfigSpec.BooleanValue HIGHLIGHT_NAMED_ENTITIES = BUILDER
            .comment("Always highlight entities with custom nametags")
            .define("highlightNamedEntities", false);

    public static final ModConfigSpec.BooleanValue HIGHLIGHT_PLAYERS = BUILDER
            .comment("Highlight other players in multiplayer")
            .define("highlightPlayers", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static double highlightRange = 64.0;
    public static List<String> entityWhitelist = new ArrayList<>();
    public static boolean highlightNamedEntities = false;
    public static boolean highlightPlayers = false;

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) reloadConfig();
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) reloadConfig();
    }

    public static void reloadConfig() {
        highlightRange = HIGHLIGHT_RANGE.get();
        entityWhitelist = new ArrayList<>(ENTITY_WHITELIST.get());
        highlightNamedEntities = HIGHLIGHT_NAMED_ENTITIES.get();
        highlightPlayers = HIGHLIGHT_PLAYERS.get();
    }

    public static void saveConfig() {
        HIGHLIGHT_RANGE.set(highlightRange);
        ENTITY_WHITELIST.set(entityWhitelist);
        HIGHLIGHT_NAMED_ENTITIES.set(highlightNamedEntities);
        HIGHLIGHT_PLAYERS.set(highlightPlayers);
        SPEC.save();
    }

    public static void toggleWhitelist(String id) {
        if (entityWhitelist.contains(id)) entityWhitelist.remove(id);
        else entityWhitelist.add(id);
        saveConfig();
    }
}
