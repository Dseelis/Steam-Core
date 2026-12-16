package electrolyte.greate.content.kinetics.crusher;

import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.recipe.RecipeConditions;
import electrolyte.greate.foundation.data.recipe.TieredRecipeConditions;
import electrolyte.greate.foundation.recipe.TieredRecipeFinder;
import electrolyte.greate.foundation.recipe.TieredRecipeHelper;
import electrolyte.greate.registry.ModRecipeTypes;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TieredCrushingWheelControllerBlockEntity extends CrushingWheelControllerBlockEntity {

    private final RecipeWrapper wrapper;
    private static final Object CRUSHING_RECIPES_CACHE_KEY = new Object();
    private final int tier;

    public TieredCrushingWheelControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = new ProcessingInventory(stack -> refreshProcessingTime()) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return super.isItemValid(slot, stack) && processingEntity == null;
            }
        };
        wrapper = new RecipeWrapper(inventory);
        tier = ((TieredCrushingWheelControllerBlock) state.getBlock()).getTier();
    }

    public static void registerTieredCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntityTypes.TIERED_CRUSHING_WHEEL_CONTROLLER.get(),
                (controller, side) -> controller.inventory);
    }

    private Optional<RecipeHolder<? extends Recipe<?>>> findValidRecipe() {
        return TieredRecipeFinder.findRecipe(CRUSHING_RECIPES_CACHE_KEY, level, new SingleRecipeInput(wrapper.getItem(0)),
                RecipeConditions.isOfType(ModRecipeTypes.CRUSHING.getType(), ModRecipeTypes.MILLING.getType())
                        .and(TieredRecipeConditions.firstIngredientMatches(wrapper.getItem(0))),
                TieredRecipeConditions.isEqualOrAboveTier(tier)
                        .and(TieredRecipeConditions.firstIngredientCountMatches(wrapper.getItem(0))));
    }

    public void applyValidRecipe() {
        Optional<RecipeHolder<? extends Recipe<?>>> match = findValidRecipe();
        if (match.isEmpty()) {
            return;
        }
        var recipe = match.get().value();
        ItemStack input = inventory.getStackInSlot(0);
        int required = TieredRecipeConditions.firstIngredientCount(recipe, input);
        int rolls = input.getCount() / required;
        List<ItemStack> results = new ArrayList<>();
        for (int roll = 0; roll < rolls; roll++) {
            for (ItemStack result : TieredRecipeHelper.INSTANCE.getItemResults(recipe, tier, level.random)) {
                ItemHelper.addToList(result, results);
            }
        }
        inventory.setStackInSlot(0, input.copyWithCount(input.getCount() - rolls * required));
        for (int slot = 0; slot < results.size(); slot++) {
            ItemStack stack = results.get(slot);
            if (slot + 1 < inventory.getSlots()) {
                inventory.setStackInSlot(slot + 1, stack);
            } else {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5,
                        worldPosition.getY() - 0.5, worldPosition.getZ() + 0.5, stack);
            }
        }
    }

    public void refreshProcessingTime() {
        Optional<RecipeHolder<? extends Recipe<?>>> recipe = findValidRecipe();
        int remainingTime = 100;
        if(recipe.isPresent()) {
            if(recipe.get().value() instanceof ProcessingRecipe<?, ?> pr) {
                remainingTime = pr.getProcessingDuration();
            }
        }
        inventory.remainingTime = remainingTime;
        inventory.appliedRecipe = false;
    }
}
