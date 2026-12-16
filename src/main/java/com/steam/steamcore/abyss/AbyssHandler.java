package com.steam.steamcore.abyss;

import com.steam.steamcore.Config;
import com.steam.steamcore.SteamCore;
import com.steam.steamcore.utils.PlayerDataKeys;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SteamCore.MODID)
public final class AbyssHandler {
    private static final int TRANSFER_COOLDOWN_TICKS = 60;
    private static final int RETRY_COOLDOWN_TICKS = 20;

    private AbyssHandler() {}

    @SubscribeEvent
    public static void registerRoutes(AddReloadListenerEvent event) {
        event.addListener(new AbyssRoutes());
    }

    @SubscribeEvent
    public static void clearCooldownOnLogin(PlayerEvent.PlayerLoggedInEvent event) {
        event.getEntity().getPersistentData().remove(PlayerDataKeys.ABYSS_COOLDOWN);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !Config.ENABLE_ABYSS.get()) return;

        var data = player.getPersistentData();
        int remaining = data.getInt(PlayerDataKeys.ABYSS_COOLDOWN);
        if (remaining > 0) {
            if (remaining == 1) data.remove(PlayerDataKeys.ABYSS_COOLDOWN);
            else data.putInt(PlayerDataKeys.ABYSS_COOLDOWN, remaining - 1);
            return;
        }
        tryTransfer(player);
    }

    public static boolean tryTransfer(ServerPlayer player) {
        if (!Config.ENABLE_ABYSS.get() || !player.isAlive() || player.isSpectator()
                || player.isSleeping() || player.isPassenger() || player.isVehicle()) return false;

        for (var route : AbyssRoutes.from(player.level().dimension().location())) {
            if (!route.contains(player.getY())) continue;

            boolean transferred = transfer(player, route);
            player.getPersistentData().putInt(PlayerDataKeys.ABYSS_COOLDOWN,
                    transferred ? TRANSFER_COOLDOWN_TICKS : RETRY_COOLDOWN_TICKS);
            return transferred;
        }
        return false;
    }

    private static boolean transfer(ServerPlayer player, AbyssRoutes.Route route) {
        ServerLevel destination = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, route.to()));
        if (destination == null || !player.canChangeDimensions(player.level(), destination)) return false;

        var landing = AbyssLanding.find(player, destination, route);
        if (landing == null) return false;

        var transition = new DimensionTransition(destination, landing.position(), Vec3.ZERO,
                player.getYRot(), player.getXRot(), entity -> landing.prepare(destination));
        if (player.changeDimension(transition) == null) return false;

        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
        if (route.protectionTicks() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, route.protectionTicks()));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, route.protectionTicks()));
        }
        return true;
    }

    @SubscribeEvent
    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        if (!Config.ENABLE_PORTALS.get()) event.setCanceled(true);
    }
}
