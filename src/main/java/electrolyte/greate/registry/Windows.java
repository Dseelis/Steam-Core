package electrolyte.greate.registry;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.GlassPaneCTBehaviour;
import com.simibubi.create.foundation.block.connected.HorizontalCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import electrolyte.greate.Greate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.Tags;

import static electrolyte.greate.Greate.REGISTRATE;

public final class Windows {

    public static BlockEntry<WindowBlock> RUBBER_WINDOW;
    public static BlockEntry<WindowBlock> TREATED_WOOD_WINDOW;
    public static BlockEntry<ConnectedGlassPaneBlock> RUBBER_PANE;
    public static BlockEntry<ConnectedGlassPaneBlock> TREATED_WOOD_PANE;

    private Windows() {
    }

    public static void register() {
        REGISTRATE.setCreativeTab(Greate.GREATE_TAB);
        RUBBER_WINDOW = window("rubber_window", GTBlocks.RUBBER_PLANK, MapColor.PODZOL);
        TREATED_WOOD_WINDOW = window("treated_wood_window", GTBlocks.TREATED_WOOD_PLANK, MapColor.TERRACOTTA_GRAY);
        RUBBER_PANE = pane(RUBBER_WINDOW, GTBlocks.RUBBER_PLANK, MapColor.PODZOL);
        TREATED_WOOD_PANE = pane(TREATED_WOOD_WINDOW, GTBlocks.TREATED_WOOD_PLANK, MapColor.TERRACOTTA_GRAY);
    }

    private static BlockEntry<WindowBlock> window(String name, BlockEntry<Block> planks, MapColor frameColor) {
        ResourceLocation glass = Greate.id("block/palettes/" + name);
        ResourceLocation frame = planks.getId().withPrefix("block/");
        return REGISTRATE.block(name, properties -> new WindowBlock(properties, true))
                .initialProperties(() -> Blocks.GLASS)
                .properties(properties -> properties.mapColor(frameColor)
                        .isValidSpawn((state, level, pos, type) -> false)
                        .isRedstoneConductor((state, level, pos) -> false)
                        .isSuffocating((state, level, pos) -> false)
                        .isViewBlocking((state, level, pos) -> false))
                .onRegister(CreateRegistrate.connectedTextures(() -> new HorizontalCTBehaviour(
                        CTSpriteShifter.getCT(AllCTTypes.VERTICAL, glass, glass.withSuffix("_connected")))))
                .blockstate((context, provider) -> provider.simpleBlock(context.getEntry(),
                        provider.models().cubeColumn(name, glass, frame).renderType("translucent")))
                .loot(RegistrateBlockLootTables::dropWhenSilkTouch)
                .tag(BlockTags.IMPERMEABLE)
                .simpleItem()
                .register();
    }

    private static BlockEntry<ConnectedGlassPaneBlock> pane(BlockEntry<WindowBlock> window, BlockEntry<Block> planks, MapColor frameColor) {
        String name = window.getId().getPath() + "_pane";
        ResourceLocation glass = Greate.id("block/palettes/" + window.getId().getPath());
        ResourceLocation frame = planks.getId().withPrefix("block/");
        return REGISTRATE.block(name, ConnectedGlassPaneBlock::new)
                .initialProperties(() -> Blocks.GLASS_PANE)
                .properties(properties -> properties.mapColor(frameColor))
                .onRegister(CreateRegistrate.connectedTextures(() -> new GlassPaneCTBehaviour(
                        CTSpriteShifter.getCT(AllCTTypes.VERTICAL, glass, glass.withSuffix("_connected")))))
                .blockstate((context, provider) -> {
                    var models = provider.models();
                    String[] variants = {"post", "side", "side_alt", "noside", "noside_alt"};
                    ModelFile[] parts = new ModelFile[variants.length];
                    for (int i = 0; i < variants.length; i++) {
                        String part = variants[i];
                        parts[i] = models.withExistingParent(name + "_" + part,
                                        Create.asResource("block/connected_glass_pane/" + part))
                                .texture("pane", glass).texture("edge", frame).renderType("translucent");
                    }
                    provider.paneBlock(context.getEntry(), parts[0], parts[1], parts[2], parts[3], parts[4]);
                })
                .loot(RegistrateBlockLootTables::dropWhenSilkTouch)
                .tag(Tags.Blocks.GLASS_PANES)
                .item().tag(Tags.Items.GLASS_PANES)
                .model((context, provider) -> provider.generated(context, glass))
                .build()
                .register();
    }
}
