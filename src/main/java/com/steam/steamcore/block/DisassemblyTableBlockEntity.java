package com.steam.steamcore.block;

import com.steam.steamcore.Config;
import com.steam.steamcore.integration.kubejs.SteamCoreKubeJSEvents;
import com.steam.steamcore.recipe.DisassemblyPlan;
import com.steam.steamcore.registry.ModBlockEntities;
import com.steam.steamcore.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DisassemblyTableBlockEntity extends BlockEntity {

    // 1 input slot (0), 6 output slots (1-6)
    public final ItemStackHandler inventory = new ItemStackHandler(7) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public DisassemblyTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISASSEMBLY_TABLE_BE_TYPE.get(), pos, state);
    }

    public enum Result { SUCCESS, INVALID_RECIPE, BLOCKED, CANCELLED }

    public Result disassemble(ResourceLocation recipeId) {
        if (level == null || level.isClientSide) return Result.INVALID_RECIPE;
        ItemStack input = inventory.getStackInSlot(0).copy();
        var plan = DisassemblyPlan.resolve(recipeId, input, level.getRecipeManager(), level.registryAccess());
        if (plan == null || input.getCount() < plan.input().getCount()) return Result.INVALID_RECIPE;

        var event = SteamCoreKubeJSEvents.fireDisassemblyEvent(level, input.copy());
        if (isRemoved() || !ItemStack.matches(input, inventory.getStackInSlot(0))) return Result.CANCELLED;

        List<ItemStack> outputs;
        int consumed = plan.input().getCount();
        if (event.isCancelled()) {
            if (!event.hasCustomOutputs()) return Result.CANCELLED;
            outputs = Arrays.asList(event.getCustomOutputs());
            consumed = 1;
        } else {
            if (placementFor(plan.components()) == null) return Result.BLOCKED;
            outputs = plan.roll(level.random, Config.DISASSEMBLY_FAIL_CHANCE.get());
        }

        List<ItemStack> placement = placementFor(outputs);
        if (placement == null) return Result.BLOCKED;

        inventory.extractItem(0, consumed, false);
        for (int i = 0; i < placement.size(); i++) {
            inventory.setStackInSlot(i + 1, placement.get(i));
        }
        if (Config.ENABLE_DISASSEMBLY_SOUND.get()) {
            level.playSound(null, worldPosition, ModSounds.DISASSEMBLE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return Result.SUCCESS;
    }

    private List<ItemStack> placementFor(List<ItemStack> outputs) {
        List<ItemStack> slots = new ArrayList<>();
        for (int slot = 1; slot < inventory.getSlots(); slot++) {
            slots.add(inventory.getStackInSlot(slot).copy());
        }
        for (ItemStack output : outputs) {
            if (output == null || output.isEmpty()) continue;
            int remaining = output.getCount();
            for (ItemStack stack : slots) {
                if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, output)) continue;
                int added = Math.min(remaining, Math.max(0, stack.getMaxStackSize() - stack.getCount()));
                stack.grow(added);
                remaining -= added;
                if (remaining == 0) break;
            }
            for (int i = 0; i < slots.size() && remaining > 0; i++) {
                if (!slots.get(i).isEmpty()) continue;
                int added = Math.min(remaining, output.getMaxStackSize());
                slots.set(i, output.copyWithCount(added));
                remaining -= added;
            }
            if (remaining > 0) return null;
        }
        return slots;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
