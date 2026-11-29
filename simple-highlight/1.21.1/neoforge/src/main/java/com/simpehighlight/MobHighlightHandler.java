package com.simpehighlight;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Simpehighlight.MODID, value = Dist.CLIENT)
public class MobHighlightHandler {
    private static boolean isHighlighting = true;
    private static final Set<Integer> activeGlowingEntityIds = new HashSet<>();

    // Reflection accessor for Entity.setSharedFlag(int flag, boolean value)
    // Flag 6 is DATA_SHARED_FLAGS_ID bit 6 (GLOWING).
    // Direct invocation bypasses client-side bugs and guarantees multiplayer glowing!
    private static Method SET_SHARED_FLAG = null;

    static {
        try {
            for (Method m : Entity.class.getDeclaredMethods()) {
                if (m.getParameterCount() == 2 && 
                    m.getParameterTypes()[0] == int.class && 
                    m.getParameterTypes()[1] == boolean.class && 
                    m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    SET_SHARED_FLAG = m;
                    break;
                }
            }
        } catch (Throwable t) {
            // Fallback will use setGlowingTag
        }
    }

    public static void setEntityGlowing(Entity entity, boolean glowing) {
        if (entity == null) return;
        boolean invoked = false;
        if (SET_SHARED_FLAG != null) {
            try {
                SET_SHARED_FLAG.invoke(entity, 6, glowing);
                invoked = true;
            } catch (Throwable ignored) {}
        }
        if (!invoked) {
            try {
                entity.setGlowingTag(glowing);
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isHighlighting() {
        return isHighlighting;
    }

    public static void setHighlighting(boolean enable) {
        isHighlighting = enable;
        if (!enable) {
            clearGlowingEntities();
        }
    }

    public static int getActiveGlowingCount() {
        return activeGlowingEntityIds.size();
    }

    public static void clearGlowingEntities() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null) {
            for (int id : activeGlowingEntityIds) {
                Entity entity = mc.level.getEntity(id);
                if (entity != null) {
                    setEntityGlowing(entity, false);
                }
            }
        }
        activeGlowingEntityIds.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        // Open in-game GUI keybind (=)
        if (KeyBindings.OPEN_GUI_KEY.consumeClick()) {
            minecraft.setScreen(new HighlightScreen(null));
            return;
        }

        // Toggle highlight keybind (H)
        if (KeyBindings.HIGHLIGHT_MOBS_KEY.consumeClick()) {
            setHighlighting(!isHighlighting);
            if (isHighlighting) {
                minecraft.player.displayClientMessage(
                    Component.literal("§a[Simple Highlight] Enabled! (Range: " + (int)Config.highlightRange + "m, Whitelist: " + Config.entityWhitelist.size() + ")"),
                    true
                );
            } else {
                minecraft.player.displayClientMessage(
                    Component.literal("§c[Simple Highlight] Disabled"),
                    true
                );
            }
        }

        if (isHighlighting) {
            applyGlowEffect(minecraft);
        } else {
            if (!activeGlowingEntityIds.isEmpty()) {
                clearGlowingEntities();
            }
        }
    }

    private static void applyGlowEffect(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }

        double range = Config.highlightRange;
        AABB searchBox = new AABB(
            player.getX() - range, player.getY() - range, player.getZ() - range,
            player.getX() + range, player.getY() + range, player.getZ() + range
        );

        Set<Integer> currentFrameIds = new HashSet<>();

        // Method A: Nearby entities in client bounding box
        List<LivingEntity> clientEntities = minecraft.level.getEntitiesOfClass(
            LivingEntity.class,
            searchBox,
            entity -> entity != player && entity.isAlive() && EntityFilter.shouldHighlight(entity)
        );

        for (LivingEntity entity : clientEntities) {
            setEntityGlowing(entity, true);
            currentFrameIds.add(entity.getId());
        }

        // Method B: Rendered entities
        for (Entity e : minecraft.level.entitiesForRendering()) {
            if (e instanceof LivingEntity living && living != player && living.isAlive()) {
                int id = living.getId();
                if (!currentFrameIds.contains(id)) {
                    if (player.distanceToSqr(living) <= range * range) {
                        if (EntityFilter.shouldHighlight(living)) {
                            setEntityGlowing(living, true);
                            currentFrameIds.add(id);
                        }
                    }
                }
            }
        }

        // Reset entities that are no longer matched or walked out of range
        for (int oldId : activeGlowingEntityIds) {
            if (!currentFrameIds.contains(oldId)) {
                Entity oldEntity = minecraft.level.getEntity(oldId);
                if (oldEntity != null) {
                    setEntityGlowing(oldEntity, false);
                }
            }
        }

        activeGlowingEntityIds.clear();
        activeGlowingEntityIds.addAll(currentFrameIds);
    }
}
