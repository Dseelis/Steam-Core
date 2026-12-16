package electrolyte.greate.content.kinetics.fan.processing;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes.HauntingType;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes.SplashingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.fan.TieredEncasedFanBlockEntity;
import electrolyte.greate.foundation.data.recipe.TieredRecipeConditions;
import electrolyte.greate.foundation.recipe.TieredRecipeApplier;
import electrolyte.greate.registry.ModRecipeTypes;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import net.minecraft.core.Registry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GreateFanProcessingTypes {

    public static final TieredHauntingType TIERED_HAUNTING = register("haunting", new TieredHauntingType());
    public static final TieredSplashingType TIERED_SPLASHING = register("splashing", new TieredSplashingType());

    private static final Map<String, FanProcessingType> LEGACY_NAME_MAP;

    static {
        Object2ReferenceOpenHashMap<String, FanProcessingType> map = new Object2ReferenceOpenHashMap<>();
        map.put("TIERED_HAUNTING", TIERED_HAUNTING);
        map.put("TIERED_SPLASHING", TIERED_SPLASHING);
        map.trim();
        LEGACY_NAME_MAP = map;
    }

    private static <T extends FanProcessingType> T register(String id, T type) {
        return Registry.register(CreateBuiltInRegistries.FAN_PROCESSING_TYPE, Greate.id(id), type);
    }

    @Nullable
    public static FanProcessingType ofLegacyName(String name) {
        return LEGACY_NAME_MAP.get(name);
    }

    public static FanProcessingType parseLegacy(String name) {
        FanProcessingType type = ofLegacyName(name);
        if(type != null) {
            return type;
        }
        return FanProcessingType.parse(name);
    }

    public static void register() {}

    public static class TieredHauntingType extends HauntingType {

        @Override
        public int getPriority() {
            return 350;
        }

        public boolean canProcess(ItemStack stack, Level level, int machineTier) {
            if(super.canProcess(stack, level)) return true;
            Optional<RecipeHolder<Recipe<SingleRecipeInput>>> tieredRecipe = ModRecipeTypes.HAUNTING.find(new SingleRecipeInput(stack), level, machineTier);
            return tieredRecipe.isPresent();
        }

        @Nullable
        public List<ItemStack> process(ItemStack stack, Level level, int machineTier) {
            List<ItemStack> result = super.process(stack, level);
            if(result != null) return result;
            Optional<RecipeHolder<Recipe<SingleRecipeInput>>> tieredRecipe = ModRecipeTypes.HAUNTING.find(new SingleRecipeInput(stack), level, machineTier);
            return tieredRecipe.map(tieredHauntingRecipe ->
                    TieredRecipeApplier.applyRecipeOn(level, stack, tieredHauntingRecipe.value(), machineTier, true)).orElse(null);
        }
    }

    public static class TieredSplashingType extends SplashingType {

        @Override
        public int getPriority() {
            return 450;
        }

        public boolean canProcess(ItemStack stack, Level level, TieredEncasedFanBlockEntity fan) {
            return findRecipe(stack, level, fan).isPresent() || (canUseVanillaWashing(fan) && super.canProcess(stack, level));
        }

        @Nullable
        public List<ItemStack> process(ItemStack stack, Level level, TieredEncasedFanBlockEntity fan) {
            var match = findRecipe(stack, level, fan);
            if (match.isEmpty()) {
                return canUseVanillaWashing(fan) ? super.process(stack, level) : null;
            }
            TieredSplashingRecipe recipe = match.get().value();
            int required = TieredRecipeConditions.firstIngredientCount(recipe, stack);
            int count = stack.getCount();
            int fluidPerRoll = recipe.getFluidIngredients().isEmpty() ? 0 : recipe.getFluidIngredients().getFirst().amount();
            if (fluidPerRoll > 0) {
                int rolls = Math.min(count / required, fan.getFluidInTank().getAmount() / fluidPerRoll);
                count = rolls * required;
                if (count == 0) {
                    return null;
                }
                fan.consumeFluid(rolls * fluidPerRoll);
            }
            List<ItemStack> output = TieredRecipeApplier.applyRecipeOn(level, stack.copyWithCount(count), recipe, fan.getTier(), true);
            if (count < stack.getCount()) {
                ItemHelper.addToList(stack.copyWithCount(stack.getCount() - count), output);
            }
            return output;
        }

        private static boolean canUseVanillaWashing(TieredEncasedFanBlockEntity fan) {
            FluidStack fluid = fan.getFluidInTank();
            return fluid.isEmpty() || fluid.getFluid().isSame(Fluids.WATER);
        }

        private static Optional<RecipeHolder<TieredSplashingRecipe>> findRecipe(ItemStack stack, Level level,
                                                                                 TieredEncasedFanBlockEntity fan) {
            return level.getRecipeManager().getRecipesFor(ModRecipeTypes.SPLASHING
                            .<SingleRecipeInput, TieredSplashingRecipe>getType(), new SingleRecipeInput(stack), level)
                    .stream()
                    .filter(TieredRecipeConditions.firstIngredientCountMatches(stack))
                    .filter(TieredRecipeConditions.firstFluidMatches(fan.getFluidInTank()))
                    .filter(TieredRecipeConditions.isEqualOrAboveTier(fan.getTier()))
                    .filter(TieredRecipeConditions.circuitMatches(fan.getCircuitNumber()))
                    .findFirst();
        }
    }
}
