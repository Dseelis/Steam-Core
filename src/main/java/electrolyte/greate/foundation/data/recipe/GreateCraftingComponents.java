package electrolyte.greate.foundation.data.recipe;

import com.gregtechceu.gtceu.data.recipe.CraftingComponent;
import com.simibubi.create.AllItems;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.registry.GreateMaterials.AndesiteAlloy;
import static electrolyte.greate.registry.GreateTagPrefixes.*;
import static electrolyte.greate.registry.Pumps.MECHANICAL_PUMPS;

public class GreateCraftingComponents {

    public static CraftingComponent SHAFT;
    public static CraftingComponent ALLOY;
    public static CraftingComponent COGWHEEL;
    public static CraftingComponent LARGE_COGWHEEL;
    public static CraftingComponent GEARBOX;
    public static CraftingComponent VERTICAL_GEARBOX;
    public static CraftingComponent PUMP;


    public static void register() {
        SHAFT = CraftingComponent.of("shaft", shaft.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(ULV, shaft.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, shaft.getRegistryHolder(), Steel)
                .add(MV, shaft.getRegistryHolder(), Aluminium)
                .add(HV, shaft.getRegistryHolder(), StainlessSteel)
                .add(EV, shaft.getRegistryHolder(), Titanium)
                .add(IV, shaft.getRegistryHolder(), TungstenSteel)
                .add(LuV, shaft.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, shaft.getRegistryHolder(), NaquadahAlloy)
                .add(UV, shaft.getRegistryHolder(), Darmstadtium)
                .add(UHV, shaft.getRegistryHolder(), Neutronium);

        ALLOY = CraftingComponent.of("alloy", AllItems.ANDESITE_ALLOY.asStack())
                .add(ULV, alloy.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, alloy.getRegistryHolder(), Steel)
                .add(MV, alloy.getRegistryHolder(), Aluminium)
                .add(HV, alloy.getRegistryHolder(), StainlessSteel)
                .add(EV, alloy.getRegistryHolder(), Titanium)
                .add(IV, alloy.getRegistryHolder(), TungstenSteel)
                .add(LuV, alloy.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, alloy.getRegistryHolder(), NaquadahAlloy)
                .add(UV, alloy.getRegistryHolder(), Darmstadtium)
                .add(UHV, alloy.getRegistryHolder(), Neutronium);

        COGWHEEL = CraftingComponent.of("cogwheel", cogwheel.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(ULV, cogwheel.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, cogwheel.getRegistryHolder(), Steel)
                .add(MV, cogwheel.getRegistryHolder(), Aluminium)
                .add(HV, cogwheel.getRegistryHolder(), StainlessSteel)
                .add(EV, cogwheel.getRegistryHolder(), Titanium)
                .add(IV, cogwheel.getRegistryHolder(), TungstenSteel)
                .add(LuV, cogwheel.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, cogwheel.getRegistryHolder(), NaquadahAlloy)
                .add(UV, cogwheel.getRegistryHolder(), Darmstadtium)
                .add(UHV, cogwheel.getRegistryHolder(), Neutronium);

        LARGE_COGWHEEL = CraftingComponent.of("large_cogwheel", largeCogwheel.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(ULV, largeCogwheel.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, largeCogwheel.getRegistryHolder(), Steel)
                .add(MV, largeCogwheel.getRegistryHolder(), Aluminium)
                .add(HV, largeCogwheel.getRegistryHolder(), StainlessSteel)
                .add(EV, largeCogwheel.getRegistryHolder(), Titanium)
                .add(IV, largeCogwheel.getRegistryHolder(), TungstenSteel)
                .add(LuV, largeCogwheel.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, largeCogwheel.getRegistryHolder(), NaquadahAlloy)
                .add(UV, largeCogwheel.getRegistryHolder(), Darmstadtium)
                .add(UHV, largeCogwheel.getRegistryHolder(), Neutronium);

        GEARBOX = CraftingComponent.of("gearbox", gearbox.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(ULV, gearbox.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, gearbox.getRegistryHolder(), Steel)
                .add(MV, gearbox.getRegistryHolder(), Aluminium)
                .add(HV, gearbox.getRegistryHolder(), StainlessSteel)
                .add(EV, gearbox.getRegistryHolder(), Titanium)
                .add(IV, gearbox.getRegistryHolder(), TungstenSteel)
                .add(LuV, gearbox.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, gearbox.getRegistryHolder(), NaquadahAlloy)
                .add(UV, gearbox.getRegistryHolder(), Darmstadtium)
                .add(UHV, gearbox.getRegistryHolder(), Neutronium);

        VERTICAL_GEARBOX = CraftingComponent.of("vertical_gearbox", verticalGearbox.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(ULV, verticalGearbox.getRegistryHolder(), AndesiteAlloy.getRegistryHolder())
                .add(LV, verticalGearbox.getRegistryHolder(), Steel)
                .add(MV, verticalGearbox.getRegistryHolder(), Aluminium)
                .add(HV, verticalGearbox.getRegistryHolder(), StainlessSteel)
                .add(EV, verticalGearbox.getRegistryHolder(), Titanium)
                .add(IV, verticalGearbox.getRegistryHolder(), TungstenSteel)
                .add(LuV, verticalGearbox.getRegistryHolder(), RhodiumPlatedPalladium)
                .add(ZPM, verticalGearbox.getRegistryHolder(), NaquadahAlloy)
                .add(UV, verticalGearbox.getRegistryHolder(), Darmstadtium)
                .add(UHV, verticalGearbox.getRegistryHolder(), Neutronium);

        PUMP = CraftingComponent.of("mechanical_pump", MECHANICAL_PUMPS[ULV].asStack())
                .add(ULV, MECHANICAL_PUMPS[ULV].asStack())
                .add(LV, MECHANICAL_PUMPS[LV].asStack())
                .add(MV, MECHANICAL_PUMPS[MV].asStack())
                .add(HV, MECHANICAL_PUMPS[HV].asStack())
                .add(EV, MECHANICAL_PUMPS[EV].asStack())
                .add(IV, MECHANICAL_PUMPS[IV].asStack())
                .add(LuV, MECHANICAL_PUMPS[LuV].asStack())
                .add(ZPM, MECHANICAL_PUMPS[ZPM].asStack())
                .add(UV, MECHANICAL_PUMPS[UV].asStack())
                .add(UHV, MECHANICAL_PUMPS[UHV].asStack());
    }
}
