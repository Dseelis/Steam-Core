package com.steam.steamcore.event;

import com.steam.steamcore.SteamCore;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = SteamCore.MODID)
public final class LegacyWorldMigration {
    private LegacyWorldMigration() {}

    @SubscribeEvent
    public static void onEntityLoad(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk() || !(event.getEntity() instanceof Mob mob)) return;
        if (mob instanceof Villager && mob.getTags().contains("steamcore_mechanic_npc")) {
            mob.discard();
            event.setCanceled(true);
            return;
        }

        var data = mob.getPersistentData();
        if (!data.getBoolean("steamcore_mob_level_applied")) return;
        removeModifier(mob, Attributes.MAX_HEALTH, "mob_level_health");
        removeModifier(mob, Attributes.ATTACK_DAMAGE, "mob_level_damage");
        removeModifier(mob, Attributes.MOVEMENT_SPEED, "mob_level_speed");
        mob.setHealth(Math.min(mob.getHealth(), mob.getMaxHealth()));

        var name = mob.getCustomName();
        if (name != null && name.getSiblings().size() == 2
                && name.getSiblings().getFirst().getContents() instanceof TranslatableContents prefix
                && prefix.getKey().equals("steamcore.mob.level_prefix")) {
            var original = name.getSiblings().getLast();
            mob.setCustomName(original.equals(mob.getType().getDescription()) ? null : original);
        }

        data.remove("steamcore_mob_level");
        data.remove("steamcore_mob_level_applied");
    }

    private static void removeModifier(Mob mob, Holder<Attribute> attribute, String id) {
        var instance = mob.getAttribute(attribute);
        if (instance != null) instance.removeModifier(ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, id));
    }
}
