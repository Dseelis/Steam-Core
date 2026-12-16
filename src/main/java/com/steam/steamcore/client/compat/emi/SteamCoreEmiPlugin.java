package com.steam.steamcore.client.compat.emi;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.recipe.DisassemblyPlan;
import com.steam.steamcore.registry.ModItems;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

@EmiEntrypoint
public final class SteamCoreEmiPlugin implements EmiPlugin {
    private static final EmiStack TABLE = EmiStack.of(ModItems.DISASSEMBLY_TABLE_ITEM.get());
    private static final EmiRecipeCategory CATEGORY = new EmiRecipeCategory(id("disassembly"), TABLE);

    @Override
    public void register(EmiRegistry registry) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        registry.addCategory(CATEGORY);
        registry.addWorkstation(CATEGORY, TABLE);
        for (var holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            var plan = DisassemblyPlan.fromCrafting(holder, holder.value().getResultItem(level.registryAccess()));
            if (plan != null) {
                registry.addRecipe(new Entry(id("/disassembly/" + holder.id().getNamespace() + "/" + holder.id().getPath()), plan));
            }
        }

        for (var item : BuiltInRegistries.ITEM) {
            ItemStack stack = item.getDefaultInstance();
            if (!stack.isEmpty() && DisassemblyPlan.isRelic(stack)) {
                var itemId = BuiltInRegistries.ITEM.getKey(item);
                registry.addRecipe(new Entry(id("/essence/" + itemId.getNamespace() + "/" + itemId.getPath()),
                        DisassemblyPlan.relic(stack)));
            }
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, path);
    }

    private static final class Entry extends BasicEmiRecipe {
        private final DisassemblyPlan plan;

        private Entry(ResourceLocation id, DisassemblyPlan plan) {
            super(CATEGORY, id, 166, 18 * Math.max(1, (plan.preview().size() + 5) / 6) + 13);
            this.plan = plan;
            this.inputs = java.util.List.of(EmiStack.of(plan.input()));
            this.outputs = plan.preview().stream().map(EmiStack::of).toList();
        }

        @Override
        public boolean supportsRecipeTree() {
            return false;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.getFirst(), 0, 0);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 25, 1);
            for (int i = 0; i < outputs.size(); i++) {
                widgets.addSlot(outputs.get(i), 55 + (i % 6) * 18, (i / 6) * 18).recipeContext(this);
            }
            widgets.addText(Component.translatable("gui.steamcore.disassembly_table."
                    + (plan.essence() ? "essence_range" : "possible_outputs")), 0, height - 10, 0xFF555555, false);
        }
    }
}
