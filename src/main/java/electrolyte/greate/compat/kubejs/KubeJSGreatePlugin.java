package electrolyte.greate.compat.kubejs;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import electrolyte.greate.GreateValues;
import electrolyte.greate.content.gtceu.material.GreateMaterialFlags;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.foundation.data.recipe.GreateCraftingComponents;
import net.neoforged.fml.ModList;

public class KubeJSGreatePlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry event) {
        if (ModList.get().isLoaded("kubejs_create")) {
            TieredProcessingRecipeSchema.register(event);
        }
    }

    @Override
    public void registerBindings(BindingRegistry event) {
        event.add("GreateValues", GreateValues.class);
        event.add("GreateCraftingComponents", GreateCraftingComponents.class);
        event.add("GreateMaterialFlags", GreateMaterialFlags.class);
        event.add("GreatePropertyKeys", GreatePropertyKeys.class);
    }
}
