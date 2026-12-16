package electrolyte.greate.foundation.data.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntCircuitIngredient;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateValues;
import electrolyte.greate.content.processing.recipe.TieredProcessingRecipe;
import electrolyte.greate.content.processing.recipe.TieredStandardProcessingRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BENDER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ORE_WASHER_RECIPES;

public final class GreateRuntimeRecipes {
    private GreateRuntimeRecipes() {
    }

    public static Map<ResourceLocation, GeneratedRecipe> addConvertedRecipes(Map<ResourceLocation, JsonElement> recipes,
                                                                             ConditionalOps<JsonElement> ops) {
        Map<ResourceLocation, GeneratedRecipe> generated = new LinkedHashMap<>();
        recipes.forEach((id, json) -> convertSource(id, json, ops).ifPresent(recipe -> generated.put(id, recipe)));
        generated.values().removeIf(recipe -> recipes.putIfAbsent(recipe.id(), recipe.output().deepCopy()) != null);
        Greate.LOGGER.info("Prepared {} tiered Create and GregTech recipes", generated.size());
        return generated;
    }

    public static void updateAfterScripts(Map<ResourceLocation, JsonElement> recipes,
                                          Map<ResourceLocation, JsonElement> beforeScripts,
                                          Map<ResourceLocation, GeneratedRecipe> initial,
                                          ConditionalOps<JsonElement> ops) {
        Map<ResourceLocation, JsonElement> additions = new LinkedHashMap<>();
        for (var entry : initial.entrySet()) {
            GeneratedRecipe generated = entry.getValue();
            if (!generated.output().equals(recipes.get(generated.id()))) {
                continue;
            }
            JsonElement sourceNow = recipes.get(entry.getKey());
            if (generated.source().equals(sourceNow)) {
                continue;
            }
            recipes.remove(generated.id());
            if (sourceNow != null) {
                convertSource(entry.getKey(), sourceNow, ops).ifPresent(recipe -> additions.put(recipe.id(), recipe.output()));
            }
        }
        recipes.forEach((id, json) -> {
            if (!initial.containsKey(id) && !json.equals(beforeScripts.get(id))) {
                convertSource(id, json, ops).ifPresent(recipe -> additions.put(recipe.id(), recipe.output()));
            }
        });
        additions.forEach(recipes::putIfAbsent);
    }

    private static Optional<GeneratedRecipe> convertSource(ResourceLocation id, JsonElement json,
                                                           ConditionalOps<JsonElement> ops) {
        if (id.getPath().startsWith("_") || id.getPath().endsWith("_electric_only")
                || id.getPath().endsWith("_manual_only") || !json.isJsonObject()
                || Arrays.asList(Greate.CONFIG.ignoredModIds).contains(id.getNamespace())) {
            return Optional.empty();
        }
        if (!(json.getAsJsonObject().get("type") instanceof JsonPrimitive type) || !type.isString()) {
            return Optional.empty();
        }
        ResourceLocation typeId = ResourceLocation.tryParse(type.getAsString());
        var factory = typeId == null ? null : GreateValues.getFactory(typeId);
        if (factory == null) {
            return Optional.empty();
        }
        return Recipe.CONDITIONAL_CODEC.parse(ops, json).result().flatMap(result -> result)
                .map(WithConditions::carrier).flatMap(recipe -> convert(factory, id, recipe)).flatMap(recipe -> {
                    ResourceLocation resultId = Greate.id(recipe.getTypeInfo().getId().getPath()
                            + "/integration/" + id.getNamespace() + "/" + id.getPath());
                    return Recipe.CODEC.encodeStart(ops, recipe).result()
                            .map(value -> new GeneratedRecipe(resultId, json.deepCopy(), value));
                });
    }

    public record GeneratedRecipe(ResourceLocation id, JsonElement source, JsonElement output) {
    }

    private static Optional<TieredStandardProcessingRecipe<?>> convert(
            TieredStandardProcessingRecipe.Factory<TieredStandardProcessingRecipe<?>> factory,
            ResourceLocation id, Recipe<?> recipe) {
        var builder = new TieredStandardProcessingRecipe.Builder<>(factory, id);
        if (recipe instanceof GTRecipe gt) {
            var items = gt.getInputContents(ItemRecipeCapability.CAP);
            var energy = gt.getTickInputContents(EURecipeCapability.CAP);
            var fluids = gt.getInputContents(FluidRecipeCapability.CAP);
            var itemOutputs = gt.getOutputContents(ItemRecipeCapability.CAP);
            var fluidOutputs = gt.getOutputContents(FluidRecipeCapability.CAP);
            if (!gt.conditions.isEmpty() || !gt.ingredientActions.isEmpty()
                    || items.stream().anyMatch(content -> content.chance() != content.maxChance()
                            && !(ItemRecipeCapability.CAP.of(content.content()).ingredient().getCustomIngredient()
                            instanceof IntCircuitIngredient))
                    || fluids.stream().anyMatch(content -> content.chance() != content.maxChance())
                    || itemOutputs.stream().anyMatch(content -> content.maxChance() == 0
                            || ItemRecipeCapability.CAP.of(content.content()).getItems().length != 1)) {
                return Optional.empty();
            }
            boolean washer = gt.recipeType == ORE_WASHER_RECIPES.get();
            var outputFluids = NonNullList.<FluidStack>create();
            for (var content : fluidOutputs) {
                var options = FluidRecipeCapability.CAP.of(content.content()).getFluids();
                if (options.length != 1 || content.chance() != content.maxChance()) {
                    return Optional.empty();
                }
                outputFluids.add(options[0].copy());
            }
            int circuit = TieredProcessingRecipe.getCircuitFromGTRecipe(items);
            if (washer && circuit != 2) {
                return Optional.empty();
            }
            builder.withItemIngredientsGT(items).withItemOutputsGT(itemOutputs)
                    .withFluidIngredientsGT(fluids)
                    .withFluidOutputs(outputFluids)
                    .duration(gt.recipeType == BENDER_RECIPES.get() || washer ? 0 : gt.duration)
                    .recipeTier(GreateValues.convertGTEUToTier(energy)).recipeCircuit(circuit);
        } else if (recipe instanceof ProcessingRecipe<?, ?> processing) {
            builder.withItemIngredients(processing.getIngredients()).withItemOutputs(processing.getRollableResults().toArray(ProcessingOutput[]::new))
                    .withFluidIngredients(processing.getFluidIngredients()).withFluidOutputs(processing.getFluidResults().toArray(FluidStack[]::new))
                    .duration(processing.getProcessingDuration()).requiresHeat(processing.getRequiredHeat());
        } else {
            return Optional.empty();
        }
        var result = builder.build();
        if (result.getIngredients().isEmpty() || (result.getRollableResults().isEmpty() && result.getFluidResults().isEmpty())
                || !result.validate().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(result);
    }
}
