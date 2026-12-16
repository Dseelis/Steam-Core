package electrolyte.greate.mixin;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractSimpleShaftBlock;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import electrolyte.greate.GreateValues;
import electrolyte.greate.content.kinetics.belt.TieredBeltBlock;
import electrolyte.greate.registry.GreateTagPrefixes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SchematicannonBlockEntity.class)
public abstract class MixinSchematicannonBlockEntity {
    @WrapOperation(method = {"shouldIgnoreBlockState", "launchBlockOrBelt"}, at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
            remap = false)
    private boolean greate$recognizeTieredBelts(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return state.getBlock() instanceof TieredBeltBlock || original.call(entry, state);
    }

    @ModifyReturnValue(method = "stripBeltIfNotLast", at = @At("RETURN"), remap = false)
    private static BlockState greate$useTieredShaft(BlockState result, BlockState state) {
        if (state.getBlock() instanceof TieredBeltBlock belt && result.hasProperty(AbstractSimpleShaftBlock.AXIS)
                && !(result.getBlock() instanceof TieredBeltBlock)) {
            return ChemicalHelper.getBlock(GreateTagPrefixes.shaft, GreateValues.TM[belt.getTier()])
                    .defaultBlockState().setValue(AbstractSimpleShaftBlock.AXIS, result.getValue(AbstractSimpleShaftBlock.AXIS));
        }
        return result;
    }

    @WrapOperation(method = "launchBelt", at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/ItemEntry;asStack()Lnet/minecraft/world/item/ItemStack;"),
            remap = false)
    private ItemStack greate$launchTieredConnector(ItemEntry<?> item, Operation<ItemStack> original,
                                                    @Local(argsOnly = true) BlockState state) {
        if (state.getBlock() instanceof TieredBeltBlock belt) {
            return ChemicalHelper.get(GreateTagPrefixes.beltConnector, belt.getBeltMaterial());
        }
        return original.call(item);
    }
}
