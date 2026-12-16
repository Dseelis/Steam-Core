package electrolyte.greate.registry;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.tag.TagType;

import java.util.List;
import electrolyte.greate.content.gtceu.material.GreateMaterialFlags;
import electrolyte.greate.content.gtceu.material.GreateMaterialIconTypes;

import static com.gregtechceu.gtceu.api.GTValues.M;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class GreateTagPrefixes {
	public static final TagPrefix whisk = withTags("whisk", "whisks/%s", "whisks")
			.materialAmount(M * 7)
			.materialIconType(GreateMaterialIconTypes.whisk)
			.unificationEnabled(true)
			.generateRecycling(true)
			.generateItem(true)
			.generationCondition(m -> m.hasFlag(GreateMaterialFlags.GENERATE_WHISK));

	public static final TagPrefix alloy = withTags("alloy", "alloys/%s", "alloys")
			.materialAmount(M)
			.materialIconType(GreateMaterialIconTypes.alloy)
			.unificationEnabled(true)
			.generateRecycling(true)
			.generateItem(true)
			.generationCondition(m -> m.hasFlag(GreateMaterialFlags.GENERATE_ALLOY));

	public static final TagPrefix shaft = withTags("shaft", "shafts/%s", "shafts")
			.customLookupTable(() -> Shafts.NEW_SHAFTS)
			.materialAmount(M / 6)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix poweredShaft = new TagPrefix(GTCEu.id("powered_shaft"))
			.customLookupTable(() -> Shafts.POWERED_SHAFTS);

	public static final TagPrefix andesiteEncasedShaft = new TagPrefix(GTCEu.id("andesite_encased_shaft"))
			.customLookupTable(() -> Shafts.ANDESITE_ENCASED_SHAFTS);

	public static final TagPrefix brassEncasedShaft = new TagPrefix(GTCEu.id("brass_encased_shaft"))
			.customLookupTable(() -> Shafts.BRASS_ENCASED_SHAFTS);

	public static final TagPrefix girderEncasedShaft = new TagPrefix(GTCEu.id("girder_encased_shaft"))
			.customLookupTable(() -> Girders.GIRDERS);

	public static final TagPrefix cogwheel = withTags("cogwheel", "cogwheels/%s", "cogwheels")
			.customLookupTable(() -> Cogwheels.COGWHEELS)
			.materialAmount(M / 4)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix largeCogwheel = withTags("large_cogwheel", "large_cogwheels/%s", "large_cogwheels")
			.customLookupTable(() -> Cogwheels.LARGE_COGWHEELS)
			.materialAmount(M / 4)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix andesiteEncasedCogwheel = new TagPrefix(GTCEu.id("andesite_encased_cogwheel"))
			.customLookupTable(() -> Cogwheels.ANDESITE_ENCASED_COGWHEELS);

	public static final TagPrefix brassEncasedCogwheel = new TagPrefix(GTCEu.id("brass_encased_cogwheel"))
			.customLookupTable(() -> Cogwheels.BRASS_ENCASED_COGWHEELS);

	public static final TagPrefix andesiteEncasedLargeCogwheel = new TagPrefix(GTCEu.id("andesite_encased_large_cogwheel"))
			.customLookupTable(() -> Cogwheels.ANDESITE_ENCASED_LARGE_COGWHEELS);

	public static final TagPrefix brassEncasedLargeCogwheel = new TagPrefix(GTCEu.id("brass_encased_large_cogwheel"))
			.customLookupTable(() -> Cogwheels.BRASS_ENCASED_LARGE_COGWHEELS);

	public static final TagPrefix gearbox = withTags("gearbox", "gearboxes/%s", "gearboxes")
			.customLookupTable(() -> Gearboxes.GEARBOXES)
			.materialAmount(M)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix verticalGearbox = withTags("vertical_gearbox", "vertical_gearboxes/%s", "vertical_gearboxes")
			.customLookupTable(() -> Gearboxes.VERTICAL_GEARBOXES)
			.materialAmount(M)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix beltConnector = withTags("belt_connector", "belt_connectors/%s", "belt_connectors")
			.customLookupTable(() -> Belts.NEW_BELT_CONNECTORS)
			.materialAmount(M * 6)
			.unificationEnabled(true)
			.generateRecycling(true);

	public static final TagPrefix chainConveyor = withTags("chain_conveyor", "chain_conveyors/%s", "chain_conveyors")
			.customLookupTable(() -> ChainConveyors.BLOCKS)
			.materialAmount(M / 4)
			.unificationEnabled(true)
			.generateRecycling(true);

	private static TagPrefix withTags(String name, String materialTag, String commonTag) {
		TagPrefix prefix = new TagPrefix(GTCEu.id(name));
		prefix.setTags(List.of(TagType.withDefaultFormatter(materialTag, false), TagType.withNoFormatter(commonTag, false)));
		return prefix;
	}

	public static void register() {
		REGISTRATE.simple("whisk", GTRegistries.Keys.TAG_PREFIX, () -> whisk);
		REGISTRATE.simple("alloy", GTRegistries.Keys.TAG_PREFIX, () -> alloy);
		REGISTRATE.simple("shaft", GTRegistries.Keys.TAG_PREFIX, () -> shaft);
		REGISTRATE.simple("powered_shaft", GTRegistries.Keys.TAG_PREFIX, () -> poweredShaft);
		REGISTRATE.simple("andesite_encased_shaft", GTRegistries.Keys.TAG_PREFIX, () -> andesiteEncasedShaft);
		REGISTRATE.simple("brass_encased_shaft", GTRegistries.Keys.TAG_PREFIX, () -> brassEncasedShaft);
		REGISTRATE.simple("girder_encased_shaft", GTRegistries.Keys.TAG_PREFIX, () -> girderEncasedShaft);
		REGISTRATE.simple("cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> cogwheel);
		REGISTRATE.simple("large_cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> largeCogwheel);
		REGISTRATE.simple("andesite_encased_cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> andesiteEncasedCogwheel);
		REGISTRATE.simple("brass_encased_cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> brassEncasedCogwheel);
		REGISTRATE.simple("andesite_encased_large_cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> andesiteEncasedLargeCogwheel);
		REGISTRATE.simple("brass_encased_large_cogwheel", GTRegistries.Keys.TAG_PREFIX, () -> brassEncasedLargeCogwheel);
		REGISTRATE.simple("gearbox", GTRegistries.Keys.TAG_PREFIX, () -> gearbox);
		REGISTRATE.simple("vertical_gearbox", GTRegistries.Keys.TAG_PREFIX, () -> verticalGearbox);
		REGISTRATE.simple("belt_connector", GTRegistries.Keys.TAG_PREFIX, () -> beltConnector);
		REGISTRATE.simple("chain_conveyor", GTRegistries.Keys.TAG_PREFIX, () -> chainConveyor);
	}
}
