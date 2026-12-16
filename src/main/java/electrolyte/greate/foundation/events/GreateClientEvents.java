package electrolyte.greate.foundation.events;

import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.steam.steamcore.SteamCore;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.belt.item.TieredBeltConnectorHandler;
import electrolyte.greate.content.kinetics.fan.TieredAirCurrent;
import electrolyte.greate.infrastructure.ponder.GreatePonderPlugin;
import electrolyte.greate.registry.GreatePartialModels;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = SteamCore.MODID)
public class GreateClientEvents {

    @SubscribeEvent
    public static void addClientPackNamespace(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            GTDynamicResourcePack.addNamespace(Greate.MOD_ID);
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            GreatePartialModels.register();
            PonderIndex.addPlugin(new GreatePonderPlugin());
        });
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        onClientTick(true);
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        onClientTick(false);
    }

    public static void onClientTick(boolean preEvent) {
        if(!isGameActive()) return;
        if(preEvent) {
        TieredAirCurrent.tickClientPlayerSounds();
        }
        TieredBeltConnectorHandler.tick();
    }

    protected static boolean isGameActive() {
        return !(Minecraft.getInstance().level == null || Minecraft.getInstance().player == null);
    }
}
