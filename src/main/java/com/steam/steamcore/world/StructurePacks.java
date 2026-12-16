package com.steam.steamcore.world;

import com.steam.steamcore.SteamCore;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = SteamCore.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class StructurePacks {
    private StructurePacks() {}

    @SubscribeEvent
    public static void register(AddPackFindersEvent event) {
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "structure_examples"),
                PackType.SERVER_DATA, Component.translatable("pack.steamcore.structure_examples"),
                PackSource.FEATURE, false, Pack.Position.BOTTOM);
    }
}
