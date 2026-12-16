package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import electrolyte.greate.content.gtceu.material.BeltProperty;
import electrolyte.greate.content.gtceu.material.ChainConveyorProperty;
import electrolyte.greate.content.gtceu.material.CogwheelProperty;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.gtceu.material.KineticProperty;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.M;
import static com.gregtechceu.gtceu.api.item.tool.GTToolType.BUZZSAW_LV;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTElements.Ma;
import static com.gregtechceu.gtceu.common.data.GTElements.Sp;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.Greate.GT_REGISTRATE;
import static electrolyte.greate.content.gtceu.material.GreateMaterialFlags.GENERATE_ALLOY;
import static electrolyte.greate.content.gtceu.material.GreateMaterialFlags.GENERATE_WHISK;
import static electrolyte.greate.registry.GreateTagPrefixes.alloy;

public class GreateMaterials {

	public static Material AndesiteAlloy;
	public static Material RoseQuartz;
	public static Material ChromaticCompound;
	public static Material RefinedRadiance;
	public static Material ShadowSteel;

	private static final MaterialRegistryEntry ANDESITE_ALLOY = GT_REGISTRATE.material("andesite_alloy", builder -> builder
			.ingot().fluid()
			.appendFlags(STD_METAL, GENERATE_BOLT_SCREW, GENERATE_ROTOR)
			.color(0xDADBCA).secondaryColor(0xABC7B5).iconSet(DULL)
			.toolStats(ToolProperty.Builder.of(1, 1, 64, 0, BUZZSAW_LV).build())
			.components(Andesite, 1, WroughtIron, 1));
	private static final MaterialRegistryEntry ROSE_QUARTZ = GT_REGISTRATE.material("rose_quartz", builder -> builder
			.gem()
			.color(0xF44471).secondaryColor(0xC63163).iconSet(QUARTZ)
			.flags(NO_SMELTING, CRYSTALLIZABLE, DISABLE_DECOMPOSITION)
			.components(NetherQuartz, 1, Redstone, 8));
	private static final MaterialRegistryEntry CHROMATIC_COMPOUND = GT_REGISTRATE.material("chromatic_compound", builder -> builder
			.ingot().fluid()
			.color(0x744B71).iconSet(DULL)
			.components(Glowstone, 3, Obsidian, 3, ROSE_QUARTZ, 1));
	private static final MaterialRegistryEntry REFINED_RADIANCE = GT_REGISTRATE.material("refined_radiance", builder -> builder
			.ingot().fluid().color(0xffffff).iconSet(METALLIC).appendFlags(EXT2_METAL));
	private static final MaterialRegistryEntry SHADOW_STEEL = GT_REGISTRATE.material("shadow_steel", builder -> builder
			.ingot().fluid().color(0x35333c).iconSet(METALLIC).appendFlags(EXT2_METAL));

	public static void register() {}

	public static void configure() {
		AndesiteAlloy = ANDESITE_ALLOY.get();
		RoseQuartz = ROSE_QUARTZ.get();
		ChromaticCompound = CHROMATIC_COMPOUND.get();
		RefinedRadiance = REFINED_RADIANCE.get();
		ShadowSteel = SHADOW_STEEL.get();

		RefinedRadiance.setFormula(ChromaticCompound.getChemicalFormula() + Ma.get().symbol());
		ShadowSteel.setFormula(ChromaticCompound.getChemicalFormula() + Sp.get().symbol());

		WroughtIron.get().addFlags(GENERATE_ROTOR);

		AndesiteAlloy.setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(0, 25));
		Steel.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(1, 50));
		Aluminium.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(2, 75));
		StainlessSteel.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(3, 100));
		Titanium.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(4, 125));
		TungstenSteel.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(5, 150));
		RhodiumPlatedPalladium.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(6, 175));
		NaquadahAlloy.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(7, 200));
		Darmstadtium.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(8, 225));
		Neutronium.get().setProperty(GreatePropertyKeys.KINETIC, new KineticProperty(9, 256));

		AndesiteAlloy.setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(2, 8));
		Steel.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(3, 16));
		Aluminium.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(4, 32));
		StainlessSteel.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(5, 64));
		Titanium.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(6, 96));
		TungstenSteel.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(7, 128));
		RhodiumPlatedPalladium.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(8, 144));
		NaquadahAlloy.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(9, 196));
		Darmstadtium.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(10, 225));
		Neutronium.get().setProperty(GreatePropertyKeys.CHAIN_CONVEYOR, new ChainConveyorProperty(11, 256));

		AndesiteAlloy.setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(Wood.get()));
		Steel.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(AndesiteAlloy));
		Aluminium.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(Steel.get()));
		StainlessSteel.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(Aluminium.get()));
		Titanium.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(StainlessSteel.get()));
		TungstenSteel.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(Titanium.get()));
		RhodiumPlatedPalladium.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(TungstenSteel.get()));
		NaquadahAlloy.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(RhodiumPlatedPalladium.get()));
		Darmstadtium.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(NaquadahAlloy.get()));
		Neutronium.get().setProperty(GreatePropertyKeys.COGWHEEL, new CogwheelProperty(Darmstadtium.get()));

		AndesiteAlloy.addFlags(GENERATE_WHISK, DISABLE_DECOMPOSITION);
		WroughtIron.get().addFlags(GENERATE_ALLOY);
		Steel.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		Aluminium.get().addFlags(GENERATE_ROTOR, GENERATE_WHISK, GENERATE_ALLOY);
		StainlessSteel.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		Titanium.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		TungstenSteel.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		RhodiumPlatedPalladium.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		NaquadahAlloy.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		Darmstadtium.get().addFlags(GENERATE_WHISK, GENERATE_ALLOY);
		Neutronium.get().addFlags(GENERATE_ROTOR, GENERATE_WHISK, GENERATE_ALLOY);

		Darmstadtium.get().setProperty(PropertyKey.TOOL, ToolProperty.Builder.of(50.0F, 15.0F, 5120, 5, BUZZSAW_LV).build());
		RhodiumPlatedPalladium.get().setProperty(PropertyKey.TOOL, ToolProperty.Builder.of(35.0F, 10.0F, 2560, 4, BUZZSAW_LV).build());

		Rubber.get().setProperty(GreatePropertyKeys.BELT, new BeltProperty(List.of(AndesiteAlloy, Steel.get())));
		SiliconeRubber.get().setProperty(GreatePropertyKeys.BELT, new BeltProperty(List.of(Aluminium.get(), StainlessSteel.get())));
		Polyethylene.get().setProperty(GreatePropertyKeys.BELT, new BeltProperty(List.of(Titanium.get(), TungstenSteel.get())));
		Polytetrafluoroethylene.get().setProperty(GreatePropertyKeys.BELT, new BeltProperty(List.of(RhodiumPlatedPalladium.get(), NaquadahAlloy.get())));
		Polybenzimidazole.get().setProperty(GreatePropertyKeys.BELT, new BeltProperty(List.of(Darmstadtium.get(), Neutronium.get())));

		alloy.addSecondaryMaterial(new MaterialStack(Andesite.get(), M));
		alloy.setIgnored(WroughtIron.get(), () -> AllItems.ANDESITE_ALLOY);
		block.setIgnored(AndesiteAlloy, () -> AllBlocks.ANDESITE_ALLOY_BLOCK);
		ingot.setIgnored(AndesiteAlloy, () -> AllItems.ANDESITE_ALLOY);
		gem.setIgnored(RoseQuartz, () -> AllItems.ROSE_QUARTZ);
	}

}
