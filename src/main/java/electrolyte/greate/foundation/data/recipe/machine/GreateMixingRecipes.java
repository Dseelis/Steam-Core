package electrolyte.greate.foundation.data.recipe.machine;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.mixer.TieredMixingRecipe;
import electrolyte.greate.content.processing.recipe.TieredStandardProcessingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import electrolyte.greate.content.gtceu.material.GreateMaterialFlags;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.block.Blocks;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.ingot;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Brass;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Copper;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Zinc;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MIXER_RECIPES;
import static electrolyte.greate.registry.GreateTagPrefixes.alloy;

public class GreateMixingRecipes {

    public static void register(RecipeOutput provider) {
        Ingredient copper = Ingredient.of(ChemicalHelper.get(ingot, Copper.get()));
        Ingredient zinc = Ingredient.of(ChemicalHelper.get(ingot, Zinc.get()));
        new TieredStandardProcessingRecipe.Builder<>(TieredMixingRecipe::new, Greate.id("brass_ingot"))
                .withItemIngredients(copper, copper, copper, zinc)
                .withItemOutputs(new ProcessingOutput(ChemicalHelper.get(ingot, Brass.get(), 4), 1))
                .requiresHeat(HeatCondition.HEATED)
                .build(provider);
    }

    public static void registerMaterialRecipes(RecipeOutput provider, Material material) {
        if(material.hasFlag(GreateMaterialFlags.GENERATE_ALLOY)) {
            MIXER_RECIPES
                    .recipeBuilder(material.getName() + "_alloy")
                    .inputItems(ChemicalHelper.get(ingot, material))
                    .inputItems(Blocks.ANDESITE.asItem())
                    .outputItems(alloy, material)
                    .duration(300)
                    .EUt(VA[LV])
                    .save(provider);
        }
    }
}
