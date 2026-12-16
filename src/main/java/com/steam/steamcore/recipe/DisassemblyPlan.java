package com.steam.steamcore.recipe;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record DisassemblyPlan(ResourceLocation id, ItemStack input, List<ItemStack> components, boolean essence) {
    public static final ResourceLocation ESSENCE_ID = ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "relic_to_essence");
    public static final int MIN_ESSENCE = 2;
    public static final int MAX_ESSENCE = 5;

    private static final TagKey<Item> RELICS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "disassembles_to_essence"));

    public static List<DisassemblyPlan> options(ItemStack input, RecipeManager recipes, HolderLookup.Provider registries) {
        if (input.isEmpty()) return List.of();
        if (isRelic(input)) return List.of(relic(input));

        String namespace = BuiltInRegistries.ITEM.getKey(input.getItem()).getNamespace();
        List<DisassemblyPlan> options = new ArrayList<>();
        for (var holder : recipes.getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack result = holder.value().getResultItem(registries);
            if (!result.is(input.getItem())) continue;
            DisassemblyPlan plan = fromCrafting(holder, result);
            if (plan != null) options.add(plan);
        }
        options.sort(Comparator.comparing((DisassemblyPlan plan) -> !plan.id().getNamespace().equals(namespace))
                .thenComparing(Comparator.comparingInt((DisassemblyPlan plan) -> plan.input().getCount()).reversed())
                .thenComparing(Comparator.comparingInt((DisassemblyPlan plan) -> plan.components().size()).reversed())
                .thenComparing(DisassemblyPlan::id));
        return List.copyOf(options);
    }

    public static DisassemblyPlan resolve(ResourceLocation id, ItemStack input, RecipeManager recipes, HolderLookup.Provider registries) {
        if (input.isEmpty()) return null;
        if (isRelic(input)) return ESSENCE_ID.equals(id) ? relic(input) : null;

        var holder = recipes.byKey(id).orElse(null);
        if (holder == null || !(holder.value() instanceof CraftingRecipe crafting)) return null;
        ItemStack result = crafting.getResultItem(registries);
        return result.is(input.getItem()) ? fromCrafting(holder, result) : null;
    }

    public static DisassemblyPlan fromCrafting(RecipeHolder<?> holder, ItemStack result) {
        if (!(holder.value() instanceof CraftingRecipe crafting) || crafting.isSpecial()
                || result.isEmpty() || isRelic(result)) return null;

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(result.getItem());
        List<ItemStack> outputs = new ArrayList<>();
        for (var ingredient : crafting.getIngredients()) {
            if (ingredient.isEmpty()) continue;
            ItemStack[] choices = ingredient.getItems();
            if (choices.length == 0) return null;
            ItemStack component = representative(choices, itemId);
            if (!component.hasCraftingRemainingItem()) {
                outputs.add(component.copyWithCount(1));
            }
        }
        return outputs.isEmpty() ? null : new DisassemblyPlan(holder.id(), result.copy(), List.copyOf(outputs), false);
    }

    private static ItemStack representative(ItemStack[] choices, ResourceLocation resultId) {
        ItemStack fallback = choices[0];
        for (ItemStack choice : choices) {
            if (choice.is(Items.BAMBOO) && choices.length > 1 && !resultId.getPath().contains("bamboo")) continue;
            if (fallback.is(Items.BAMBOO)) fallback = choice;
            if (BuiltInRegistries.ITEM.getKey(choice.getItem()).getNamespace().equals(resultId.getNamespace())) return choice;
        }
        return fallback;
    }

    public static boolean isRelic(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String namespace = id.getNamespace();
        return stack.is(RELICS) || namespace.equals("accessories") || namespace.equals("enigmaticlegacy")
                || namespace.contains("relic") || namespace.contains("artifact")
                || namespace.equals(SteamCore.MODID) && id.getPath().endsWith("_core_plate");
    }

    public static DisassemblyPlan relic(ItemStack input) {
        return new DisassemblyPlan(ESSENCE_ID, input.copyWithCount(1),
                List.of(new ItemStack(ModItems.FORGOTTEN_ESSENCE.get(), MAX_ESSENCE)), true);
    }

    public List<ItemStack> preview() {
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack component : components) {
            ItemStack match = merged.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, component))
                    .findFirst().orElse(null);
            if (match == null) merged.add(component.copy());
            else match.grow(component.getCount());
        }
        return merged;
    }

    public List<ItemStack> roll(RandomSource random, double failChance) {
        if (essence) {
            int count = random.nextIntBetweenInclusive(MIN_ESSENCE, MAX_ESSENCE);
            return List.of(components.getFirst().copyWithCount(count));
        }
        return components.stream().filter(stack -> random.nextDouble() >= failChance).toList();
    }
}
