package electrolyte.greate.compat.kubejs;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import dev.latvian.mods.kubejs.create.recipe.CreateRecipeComponents;
import dev.latvian.mods.kubejs.create.recipe.ProcessingOutputRecipeComponent;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.EitherRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ListRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import electrolyte.greate.Greate;
import electrolyte.greate.content.processing.recipe.TieredProcessingRecipeParams;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import electrolyte.greate.registry.ModRecipeTypes;

public class TieredProcessingRecipeSchema extends KubeRecipe {
    private static final RecipeKey<Integer> RECIPE_TIER =
            NumberComponent.intRange(0, 9).inputKey("recipe_tier").optional(0).alt("recipeTier");
    private static final RecipeKey<Integer> CIRCUIT_NUMBER =
            NumberComponent.intRange(-1, 32).inputKey("circuit_number").optional(-1).alt("circuitNumber");
    private static final RecipeKey<Integer> PROCESSING_TIME =
            NumberComponent.intRange(0, Integer.MAX_VALUE).inputKey("processing_time").optional(0);
    private static final RecipeKey<HeatCondition> HEAT =
            CreateRecipeComponents.HEAT_CONDITION.inputKey("heat_requirement").optional(HeatCondition.NONE);

    static void register(RecipeSchemaRegistry registry) {
        var fluidIngredient = CreateRecipeComponents.SIZED_FLUID_INGREDIENT.instance();
        var itemIngredient = IngredientComponent.INGREDIENT.instance();
        var either = new EitherRecipeComponent<>(fluidIngredient, itemIngredient);
        var countedInputs = new EitherRecipeComponent<SizedFluidIngredient, Ingredient>(fluidIngredient, itemIngredient,
                TieredProcessingRecipeParams.INPUT_CODEC, either.typeInfo());
        var ingredients = ListRecipeComponent.create(countedInputs, false, false).inputKey("ingredients");
        var results = ListRecipeComponent.create(new EitherRecipeComponent<>(
                FluidStackComponent.FLUID_STACK.instance(), ProcessingOutputRecipeComponent.TYPE.instance()),
                false, false).outputKey("results");
        var factory = new KubeRecipeFactory(Greate.id("tiered_processing"), TieredProcessingRecipeSchema.class,
                TieredProcessingRecipeSchema::new);
        for (ModRecipeTypes type : ModRecipeTypes.values()) {
            registry.register(type.getId(), new RecipeSchema(results, ingredients, PROCESSING_TIME, HEAT,
                    RECIPE_TIER, CIRCUIT_NUMBER).constructor(results, ingredients).factory(factory)
                    .setOpFunction("heated", HEAT, HeatCondition.HEATED)
                    .setOpFunction("superheated", HEAT, HeatCondition.SUPERHEATED));
        }
    }

    public KubeRecipe recipeTier(int tier) {
        return setValue(RECIPE_TIER, tier);
    }

    public KubeRecipe circuitNumber(int circuit) {
        return setValue(CIRCUIT_NUMBER, circuit);
    }

    public KubeRecipe processingTime(int ticks) {
        return setValue(PROCESSING_TIME, ticks);
    }
}
