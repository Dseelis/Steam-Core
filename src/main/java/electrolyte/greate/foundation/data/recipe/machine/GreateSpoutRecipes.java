package electrolyte.greate.foundation.data.recipe.machine;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.WireProperties;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import electrolyte.greate.Greate;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.Util;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static electrolyte.greate.content.gtceu.machines.GreateRecipeTypes.WIRE_COATING_RECIPES;

public class GreateSpoutRecipes {

    private static final Reference2IntMap<TagPrefix> INSULATION_AMOUNT = Util.make(new Reference2IntOpenHashMap<>(),
            map -> {
            map.put(cableGtSingle.get(), 1);
            map.put(cableGtDouble.get(), 1);
            map.put(cableGtQuadruple.get(), 2);
            map.put(cableGtOctal.get(), 3);
            map.put(cableGtHex.get(), 5);
    });

    public static void registerCableRecipes(RecipeOutput provider, Material material) {
        WireProperties property = material.getProperty(PropertyKey.WIRE);
        if(property != null) {
            addRecipe(provider, property, wireGtSingle.get(), material);
            addRecipe(provider, property, wireGtDouble.get(), material);
            addRecipe(provider, property, wireGtQuadruple.get(), material);
            addRecipe(provider, property, wireGtOctal.get(), material);
            addRecipe(provider, property, wireGtHex.get(), material);
        }
    }

    public static void addRecipe(RecipeOutput provider, WireProperties property, TagPrefix wirePrefix, Material material) {
        if(property.isSuperconductor()) return;
        int cableAmount = (int) (wirePrefix.getMaterialAmount(material) * 2 / M);
        TagPrefix cablePrefix = GTRegistries.TAG_PREFIXES.get(GTCEu.id("cable" + wirePrefix.name.substring(4)));
        int voltageTier = GTUtil.getTierByVoltage(property.getVoltage());
        int insulationAmount = INSULATION_AMOUNT.getInt(cablePrefix);

        if(voltageTier < EV) {
            new StandardProcessingRecipe.Builder<>(FillingRecipe::new, Greate.id(String.format("%s_cable_%d_rubber", material.getName(), cableAmount)))
                    .withItemIngredients(Ingredient.of(ChemicalHelper.get(wirePrefix, material)))
                    .withFluidIngredients(SizedFluidIngredient.of(Rubber.getFluid(), L * insulationAmount))
                    .withSingleItemOutput(ChemicalHelper.get(cablePrefix, material))
                    .build(provider);

            WIRE_COATING_RECIPES
                    .recipeBuilder(Greate.id(String.format("cover_%s_%s_rubber", material.getName(), cableAmount)))
                    .EUt(VA[ULV]).duration(100)
                    .inputItems(wirePrefix, material)
                    .inputFluids(Rubber.getFluid(L * insulationAmount))
                    .outputItems(cablePrefix, material)
                    .save(provider);


            new StandardProcessingRecipe.Builder<>(FillingRecipe::new, Greate.id(String.format("%s_cable_%d_slicone", material.getName(), cableAmount)))
                    .withItemIngredients(Ingredient.of(ChemicalHelper.get(wirePrefix, material)))
                    .withFluidIngredients(SizedFluidIngredient.of(SiliconeRubber.getFluid(), L * insulationAmount / 2))
                    .withSingleItemOutput(ChemicalHelper.get(cablePrefix, material))
                    .build(provider);

            WIRE_COATING_RECIPES
                    .recipeBuilder(Greate.id(String.format("cover_%s_%s_silicone", material.getName(), cableAmount)))
                    .EUt(VA[ULV]).duration(100)
                    .inputItems(wirePrefix, material)
                    .inputFluids(SiliconeRubber.getFluid(L * insulationAmount / 2))
                    .outputItems(cablePrefix, material)
                    .save(provider);


            new StandardProcessingRecipe.Builder<>(FillingRecipe::new, Greate.id(String.format("%s_cable_%d_styrene_butadiene", material.getName(), cableAmount)))
                    .withItemIngredients(Ingredient.of(ChemicalHelper.get(wirePrefix, material)))
                    .withFluidIngredients(SizedFluidIngredient.of(StyreneButadieneRubber.getFluid(), L * insulationAmount / 4))
                    .withSingleItemOutput(ChemicalHelper.get(cablePrefix, material))
                    .build(provider);

           WIRE_COATING_RECIPES
                   .recipeBuilder(Greate.id(String.format("cover_%s_%s_styrene_butadiene", material.getName(), cableAmount)))
                   .EUt(VA[ULV]).duration(100)
                   .inputItems(wirePrefix, material)
                   .inputFluids(StyreneButadieneRubber.getFluid(L * insulationAmount / 4))
                   .outputItems(cablePrefix, material)
                   .save(provider);
        }
    }
}
