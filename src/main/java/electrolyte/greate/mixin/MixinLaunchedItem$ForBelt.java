package electrolyte.greate.mixin;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.cannon.LaunchedItem;
import com.tterrag.registrate.util.entry.BlockEntry;
import electrolyte.greate.GreateValues;
import electrolyte.greate.content.kinetics.belt.TieredBeltBlock;
import electrolyte.greate.content.kinetics.belt.item.TieredBeltConnectorItem;
import electrolyte.greate.registry.GreateTagPrefixes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LaunchedItem.ForBelt.class)
public abstract class MixinLaunchedItem$ForBelt extends LaunchedItem.ForBlockState {
    protected MixinLaunchedItem$ForBelt(BlockPos start, BlockPos target, ItemStack stack, BlockState state,
                                       CompoundTag data) {
        super(start, target, stack, state, data);
    }

    @WrapOperation(method = "place", at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;getDefaultState()Lnet/minecraft/world/level/block/state/BlockState;"),
            remap = false)
    private BlockState greate$placeTieredShaft(BlockEntry<?> entry, Operation<BlockState> original) {
        if (state.getBlock() instanceof TieredBeltBlock belt) {
            return ChemicalHelper.getBlock(GreateTagPrefixes.shaft, GreateValues.TM[belt.getTier()]).defaultBlockState();
        }
        return original.call(entry);
    }

    @WrapOperation(method = "place", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/belt/item/BeltConnectorItem;createBelts(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V"),
            remap = false)
    private void greate$placeTieredBelt(Level level, BlockPos start, BlockPos end, Operation<Void> original) {
        if (state.getBlock() instanceof TieredBeltBlock belt) {
            ItemStack connector = ChemicalHelper.get(GreateTagPrefixes.beltConnector, belt.getBeltMaterial());
            if (connector.getItem() instanceof TieredBeltConnectorItem tieredConnector) {
                tieredConnector.createBelts(level, start, end);
            }
        } else {
            original.call(level, start, end);
        }
    }
}
