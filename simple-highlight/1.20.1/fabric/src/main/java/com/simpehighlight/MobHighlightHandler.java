package com.simpehighlight;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public class MobHighlightHandler {
    private static boolean isHighlighting = true;
    private static final Set<Integer> activeGlowingEntityIds = new HashSet<>();
    private static Method SET_SHARED_FLAG = null;

    static {
        for (Method m : Entity.class.getDeclaredMethods()) {
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 2 && params[0] == int.class && params[1] == boolean.class) {
                if (m.getName().equals("setSharedFlag") || m.getName().equals("m_20115_")) {
                    m.setAccessible(true);
                    SET_SHARED_FLAG = m;
                    break;
                }
            }
        }
    }

    public static void setEntityGlowing(Entity entity, boolean glowing) {
        if (entity == null) return;
        boolean ok = false;
        if (SET_SHARED_FLAG != null) {
            try {
                SET_SHARED_FLAG.invoke(entity, 6, glowing);
                ok = true;
            } catch (Throwable ignored) {}
        }
        if (!ok) {
            try {
                entity.setGlowingTag(glowing);
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isHighlighting() { return isHighlighting; }

    public static void setHighlighting(boolean val) {
        isHighlighting = val;
        if (!val) clearGlowingEntities();
    }

    public static int getActiveGlowingCount() { return activeGlowingEntityIds.size(); }

    public static void clearGlowingEntities() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null) {
            for (int id : activeGlowingEntityIds) {
                Entity e = mc.level.getEntity(id);
                if (e != null) setEntityGlowing(e, false);
            }
        }
        activeGlowingEntityIds.clear();
    }

    public static void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        if (KeyBindings.OPEN_GUI_KEY.consumeClick()) {
            mc.setScreen(new HighlightScreen(null));
            return;
        }
        if (KeyBindings.HIGHLIGHT_MOBS_KEY.consumeClick()) {
            setHighlighting(!isHighlighting);
            if (isHighlighting) {
                mc.player.displayClientMessage(Component.literal("\u00a7a[Highlight] Enabled! Range: " + (int) Config.highlightRange + "m"), true);
            } else {
                mc.player.displayClientMessage(Component.literal("\u00a7c[Highlight] Disabled"), true);
            }
        }
        if (isHighlighting) {
            applyGlowEffect(mc);
        } else if (!activeGlowingEntityIds.isEmpty()) {
            clearGlowingEntities();
        }
    }

    private static void applyGlowEffect(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        double r = Config.highlightRange;
        AABB box = new AABB(mc.player.getX() - r, mc.player.getY() - r, mc.player.getZ() - r,
                            mc.player.getX() + r, mc.player.getY() + r, mc.player.getZ() + r);
        if (mc.getSingleplayerServer() != null) {
            ServerLevel sl = mc.getSingleplayerServer().getLevel(mc.player.level().dimension());
            if (sl != null) {
                ServerPlayer sp = sl.getServer().getPlayerList().getPlayer(mc.player.getUUID());
                if (sp != null) {
                    for (LivingEntity le : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != sp && EntityFilter.shouldHighlight(e))) {
                        le.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 0, false, false));
                    }
                }
            }
        }
        Set<Integer> current = new HashSet<>();
        List<LivingEntity> entities = mc.level.getEntitiesOfClass(LivingEntity.class, box, e -> e != mc.player && EntityFilter.shouldHighlight(e));
        for (LivingEntity le : entities) {
            setEntityGlowing(le, true);
            current.add(le.getId());
        }
        for (int oldId : activeGlowingEntityIds) {
            if (!current.contains(oldId)) {
                Entity e = mc.level.getEntity(oldId);
                if (e != null) setEntityGlowing(e, false);
            }
        }
        activeGlowingEntityIds.clear();
        activeGlowingEntityIds.addAll(current);
    }
}
