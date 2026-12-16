package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.press.BeltPressingCallbacks;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import electrolyte.greate.content.kinetics.press.TieredMechanicalPressBlockEntity;
import electrolyte.greate.foundation.data.recipe.TieredRecipeConditions;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeltPressingCallbacks.class)
public abstract class MixinBeltPressingCallbacks {
    @WrapOperation(method = "whenItemHeld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), remap = false)
    private static void greate$consumeRecipeInput(ItemStack stack, int amount, Operation<Void> original,
                                                  @Local(argsOnly = true) PressingBehaviour pressing) {
        if (pressing.blockEntity instanceof TieredMechanicalPressBlockEntity tiered && tiered.getRecipe() != null) {
            amount = TieredRecipeConditions.firstIngredientCount(tiered.getRecipe(), stack);
        }
        original.call(stack, amount);
    }
}
