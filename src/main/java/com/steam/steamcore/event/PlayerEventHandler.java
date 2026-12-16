package com.steam.steamcore.event;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.command.DebugCommand;
import com.steam.steamcore.item.GammaIgniteItem;
import com.steam.steamcore.utils.PlayerDataKeys;
import com.steam.steamcore.utils.TeleportUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = SteamCore.MODID)
public final class PlayerEventHandler {
    private static final ResourceLocation REMOVED_CLOUDS = ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "clouds");

    private PlayerEventHandler() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        DebugCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var data = player.getPersistentData();
        boolean leftInRemovedDimension = data.getBoolean("steamcore_intro_pending")
                || player.level().dimension().location().equals(REMOVED_CLOUDS);
        if (!leftInRemovedDimension && data.getBoolean(PlayerDataKeys.SPAWNED)) return;

        var overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        BlockPos safe = TeleportUtils.findSafePosition(overworld, spawn.getX(), spawn.getZ(), 200);
        TeleportUtils.teleportTo(player, overworld, safe == null ? spawn.above() : safe);
        data.putBoolean(PlayerDataKeys.SPAWNED, true);
        data.remove("steamcore_intro_pending");
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            GammaIgniteItem.cancelPendingTeleport(player.getUUID());
        }
    }
}
