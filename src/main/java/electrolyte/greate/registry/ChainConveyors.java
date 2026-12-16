package electrolyte.greate.registry;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import electrolyte.greate.Greate;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorBlock;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

import static electrolyte.greate.Greate.REGISTRATE;
import static electrolyte.greate.registry.GreateTagPrefixes.chainConveyor;

public final class ChainConveyors {

    public static Table<TagPrefix, Material, BlockEntry<TieredChainConveyorBlock>> BLOCKS;

    private ChainConveyors() {
    }

    public static void register() {
        REGISTRATE.setCreativeTab(Greate.GREATE_TAB);
        var blocks = ImmutableTable.<TagPrefix, Material, BlockEntry<TieredChainConveyorBlock>>builder();
        for (Material material : GTRegistries.MATERIALS) {
            if (!material.hasProperty(GreatePropertyKeys.CHAIN_CONVEYOR)) {
                continue;
            }
            int tier = material.getProperty(GreatePropertyKeys.KINETIC).getTier();
            String texture = Greate.id("block/" + material.getName()).toString();
            var entry = REGISTRATE.block(material.getName() + "_chain_conveyor", TieredChainConveyorBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(properties -> properties.noOcclusion().mapColor(MapColor.PODZOL))
                    .transform(TagGen.axeOrPickaxe())
                    .transform(GStress.setImpact(1))
                    .onRegister(block -> block.setTier(tier))
                    .loot(RegistrateBlockLootTables::dropSelf)
                    .blockstate((context, provider) -> provider.simpleBlock(context.getEntry(),
                            provider.models().getExistingFile(Create.asResource("block/chain_conveyor/block"))))
                    .item()
                    .transform(GTItems.unificationItem(chainConveyor, material))
                    .model((context, provider) -> provider.withExistingParent(context.getName(),
                            Create.asResource("block/chain_conveyor/item"))
                            .texture("axis", texture + "/axis")
                            .texture("axis_top", texture + "/axis_top"))
                    .build()
                    .register();
            blocks.put(chainConveyor, material, entry);
        }
        BLOCKS = blocks.build();
    }
}
