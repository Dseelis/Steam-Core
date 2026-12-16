package com.steam.steamcore.network;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.inventory.DisassemblyTableMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = SteamCore.MODID, bus = EventBusSubscriber.Bus.MOD)
public record DisassemblePayload(int containerId, ResourceLocation recipeId) implements CustomPacketPayload {
    private static final Type<DisassemblePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "disassemble"));
    private static final StreamCodec<RegistryFriendlyByteBuf, DisassemblePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DisassemblePayload::containerId,
            ResourceLocation.STREAM_CODEC, DisassemblePayload::recipeId,
            DisassemblePayload::new);

    @Override
    public Type<DisassemblePayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.containerMenu instanceof DisassemblyTableMenu menu)
                    || menu.containerId != payload.containerId() || !menu.stillValid(player)) return;

            switch (menu.disassemble(payload.recipeId())) {
                case BLOCKED -> player.displayClientMessage(Component.translatable("gui.steamcore.disassembly_table.no_room"), true);
                case INVALID_RECIPE -> player.displayClientMessage(Component.translatable("gui.steamcore.disassembly_table.unavailable"), true);
                default -> {}
            }
            menu.broadcastChanges();
        });
    }
}
