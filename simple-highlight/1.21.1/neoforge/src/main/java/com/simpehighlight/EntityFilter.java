package com.simpehighlight;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class EntityFilter {
    public static boolean shouldHighlight(LivingEntity entity) {
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (entity instanceof Player) {
            return Config.highlightPlayers;
        }
        if (Config.highlightNamedEntities && entity.hasCustomName()) {
            return true;
        }
        EntityType<?> type = entity.getType();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id == null) {
            return false;
        }
        return matchesWhitelist(id);
    }

    public static boolean matchesWhitelist(ResourceLocation id) {
        if (Config.entityWhitelist == null || Config.entityWhitelist.isEmpty()) {
            return false;
        }
        String fullId = id.toString().toLowerCase();
        String namespace = id.getNamespace().toLowerCase();
        String path = id.getPath().toLowerCase();
        for (String pattern : Config.entityWhitelist) {
            if (pattern == null) continue;
            String p = pattern.trim().toLowerCase();
            if (p.isEmpty()) continue;
            if (p.endsWith(":*")) {
                String modNamespace = p.substring(0, p.length() - 2);
                if (modNamespace.equals(namespace)) {
                    return true;
                }
                continue;
            }
            if (p.equals(fullId) || p.equals(path)) {
                return true;
            }
        }
        return false;
    }
}
