package electrolyte.greate.foundation.data.recipe;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeCategories;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import electrolyte.greate.Greate;
import electrolyte.greate.foundation.data.recipe.machine.*;
import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.COMPRESSOR_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.FORGE_HAMMER_RECIPES;

public class GreateRecipes {
    public static void register(RecipeOutput provider) {
        if(Greate.CONFIG.enableHardCreateRecipes) {
            GreateCraftingTableRecipes.registerHardCreateRecipes(provider);
        } else GreateCraftingTableRecipes.registerEasyCreateRecipes(provider);

        GreateAssemblerRecipes.register(provider);
        GreateChemicalBathRecipes.register(provider);
        COMPRESSOR_RECIPES.recipeBuilder("compress_zinc_to_raw_ore_block")
                .inputItems(AllItems.RAW_ZINC, 9)
                .outputItems(AllBlocks.RAW_ZINC_BLOCK.asStack())
                .duration(300)
                .EUt(2)
                .save(provider);
        FORGE_HAMMER_RECIPES.recipeBuilder("decompress_zinc_to_raw_ore")
                .category(GTRecipeCategories.ORE_FORGING)
                .inputItems(AllBlocks.RAW_ZINC_BLOCK.asStack())
                .outputItems(AllItems.RAW_ZINC, 9)
                .duration(300)
                .EUt(2)
                .save(provider);
        GreateCraftingTableRecipes.register(provider);
        GreateCraftingTableRecipes.registerWindowRecipes(provider);
        GreateCraftingTableRecipes.registerCreateRecipes(provider);
        GreateCuttingMachineRecipes.register(provider);
        GreateMillstoneRecipes.register(provider);
        GreateMixingRecipes.register(provider);
        GreateMechanicalCraftingRecipes.register(provider);
        GreateSequencedAssemblyRecipes.register(provider);

        for(Material material : GTRegistries.MATERIALS) {
            //TODO:fix
            //if(material.hasFlag(MaterialFlags.NO_UNIFICATION)) continue;
            GreateCraftingTableRecipes.registerMaterialRecipes(provider, material);
            GreateCuttingMachineRecipes.registerMaterialRecipes(provider, material);
            GreateDeployerRecipes.registerMaterialRecipes(provider, material);
            GreateMixingRecipes.registerMaterialRecipes(provider, material);
            GreateSequencedAssemblyRecipes.registerMaterialRecipes(provider, material);
            GreateSpoutRecipes.registerCableRecipes(provider, material);
        }
    }
}
