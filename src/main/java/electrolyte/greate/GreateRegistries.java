package electrolyte.greate;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.steam.steamcore.SteamCore;
import electrolyte.greate.content.gtceu.machines.GreateMultiblockMachines;
import electrolyte.greate.content.kinetics.fan.processing.GreateFanProcessingTypes;
import electrolyte.greate.registry.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = SteamCore.MODID)
public final class GreateRegistries {
    private GreateRegistries() {}

    public static void register() {
        GreateTagPrefixes.register();
        GreateMaterials.register();
        Windows.register();
        GreateMultiblockMachines.register();
    }

    @SubscribeEvent
    public static void afterMaterialRegistration(PostMaterialEvent event) {
        GreateMaterials.configure();
        Shafts.register();
        Belts.register();
        Cogwheels.register();
        ChainConveyors.register();
        CrushingWheels.register();
        EncasedFans.register();
        Gearboxes.register();
        Girders.register();
        MechanicalPresses.register();
        MechanicalMixers.register();
        Millstones.register();
        Saws.register();
        Pumps.register();
        ModBlockEntityTypes.register();
    }

    @SubscribeEvent
    public static void registerFanProcessing(RegisterEvent event) {
        GreateFanProcessingTypes.register();
    }
}
