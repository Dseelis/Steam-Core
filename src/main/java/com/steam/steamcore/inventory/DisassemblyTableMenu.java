package com.steam.steamcore.inventory;

import com.steam.steamcore.block.DisassemblyTableBlockEntity;
import com.steam.steamcore.registry.ModBlocks;
import com.steam.steamcore.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class DisassemblyTableMenu extends AbstractContainerMenu {
    private final DisassemblyTableBlockEntity blockEntity;
    private final ContainerLevelAccess levelAccess;

    // The client receives slot data from the menu, even if its block entity has not arrived yet.
    public DisassemblyTableMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, null,
                ContainerLevelAccess.create(playerInventory.player.level(), extraData.readBlockPos()));
    }

    public DisassemblyTableMenu(int containerId, Inventory playerInventory, DisassemblyTableBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity,
                ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()));
    }

    private DisassemblyTableMenu(int containerId, Inventory playerInventory, DisassemblyTableBlockEntity blockEntity,
                                 ContainerLevelAccess levelAccess) {
        super(ModMenuTypes.DISASSEMBLY_TABLE_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.levelAccess = levelAccess;
        ItemStackHandler inventory = blockEntity == null ? new ItemStackHandler(7) : blockEntity.inventory;

        addSlot(new SlotItemHandler(inventory, 0, 120, 20));
        for (int i = 0; i < 6; i++) {
            addSlot(new SlotItemHandler(inventory, i + 1, 102 + i % 3 * 18, 45 + i / 3 * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        layoutPlayerInventorySlots(playerInventory, 8, 119);
    }

    public DisassemblyTableBlockEntity.Result disassemble(ResourceLocation recipeId) {
        return blockEntity == null ? DisassemblyTableBlockEntity.Result.INVALID_RECIPE : blockEntity.disassemble(recipeId);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < 7) {
                if (!this.moveItemStackTo(itemstack1, 7, 43, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ModBlocks.DISASSEMBLY_TABLE.get());
    }

    private void layoutPlayerInventorySlots(Inventory playerInventory, int x, int y) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, x + j * 18, y + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, x + i * 18, y + 58));
        }
    }
}
