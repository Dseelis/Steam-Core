package com.steam.steamcore.inventory;

import com.steam.steamcore.block.EngineeringTableBlockEntity;
import com.steam.steamcore.integration.kubejs.EngineeringTableEvent;
import com.steam.steamcore.integration.kubejs.SteamCoreKubeJSEvents;
import com.steam.steamcore.registry.ModBlocks;
import com.steam.steamcore.registry.ModDataComponents;
import com.steam.steamcore.registry.ModMenuTypes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.List;
import java.util.function.Supplier;

public class EngineeringTableMenu extends AbstractContainerMenu {
    private static final int ARMOR_SLOT = 0;
    private static final int FIRST_MATERIAL_SLOT = 1;
    private static final int SECOND_MATERIAL_SLOT = 2;
    private static final int OUTPUT_SLOT = 3;

    private static final Upgrade GOGGLES = new Upgrade(FIRST_MATERIAL_SLOT, ResourceLocation.parse("create:goggles"),
            ModDataComponents.HAS_GOGGLES);
    private static final Upgrade SPYGLASS = new Upgrade(SECOND_MATERIAL_SLOT, ResourceLocation.parse("minecraft:spyglass"),
            ModDataComponents.HAS_SPYGLASS);
    private static final List<Upgrade> HELMET_UPGRADES = List.of(GOGGLES, SPYGLASS);
    private static final List<Upgrade> CHESTPLATE_UPGRADES = List.of(
            new Upgrade(FIRST_MATERIAL_SLOT, ResourceLocation.parse("create:iron_sheet"), ModDataComponents.PRESSED_IRON_ARMOR),
            new Upgrade(SECOND_MATERIAL_SLOT, ResourceLocation.parse("tfmg:steel_ingot"), ModDataComponents.STEEL_TOUGHNESS));

    public final EngineeringTableBlockEntity blockEntity;
    private final ContainerLevelAccess levelAccess;

    public EngineeringTableMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, playerInventory.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    public EngineeringTableMenu(int containerId, Inventory playerInventory, BlockEntity entity) {
        super(ModMenuTypes.ENGINEERING_TABLE_MENU.get(), containerId);
        this.blockEntity = (EngineeringTableBlockEntity) entity;
        this.levelAccess = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        // Slot 0: helmet or chestplate input
        this.addSlot(new SlotItemHandler(blockEntity.inventory, ARMOR_SLOT, 22, 35));

        this.addSlot(new SlotItemHandler(blockEntity.inventory, FIRST_MATERIAL_SLOT, 56, 35));

        this.addSlot(new SlotItemHandler(blockEntity.inventory, SECOND_MATERIAL_SLOT, 90, 35));

        // Slot 3: Output slot
        this.addSlot(new SlotItemHandler(blockEntity.inventory, OUTPUT_SLOT, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false; // Output slot, cannot insert directly
            }
        });

        layoutPlayerInventorySlots(playerInventory, 8, 104);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide || !stillValid(player)) return false;

        if (id == 0 && canAttach()) {
            attachUpgrades(player);
            return true;
        }
        if (id == 1 && canDetach()) {
            detachUpgrades(player);
            return true;
        }
        return false;
    }

    public boolean canAttach() {
        var inventory = blockEntity.inventory;
        ItemStack armor = inventory.getStackInSlot(ARMOR_SLOT);
        if (armor.isEmpty() || !inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) return false;

        boolean hasMaterial = false;
        for (Upgrade upgrade : upgradesFor(armor)) {
            ItemStack material = inventory.getStackInSlot(upgrade.slot());
            if (material.isEmpty()) continue;
            if (!upgrade.matches(material) || upgrade.isInstalledOn(armor)) return false;
            hasMaterial = true;
        }
        return hasMaterial;
    }

    public boolean canDetach() {
        var inventory = blockEntity.inventory;
        ItemStack armor = inventory.getStackInSlot(ARMOR_SLOT);
        if (armor.isEmpty() || !inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) return false;

        boolean hasUpgrade = false;
        for (Upgrade upgrade : upgradesFor(armor)) {
            if (!upgrade.isInstalledOn(armor)) continue;
            if (!inventory.getStackInSlot(upgrade.slot()).isEmpty() || upgrade.material() == Items.AIR) return false;
            hasUpgrade = true;
        }
        return hasUpgrade;
    }

    private void attachUpgrades(Player player) {
        var inventory = blockEntity.inventory;
        ItemStack armor = inventory.getStackInSlot(ARMOR_SLOT);
        if (!isChestplate(armor) && !allowHelmetChange(player, EngineeringTableEvent.Type.ATTACH)) return;

        ItemStack result = armor.copyWithCount(1);
        for (Upgrade upgrade : upgradesFor(armor)) {
            if (inventory.getStackInSlot(upgrade.slot()).isEmpty()) continue;
            result.set(upgrade.component().get(), true);
            inventory.extractItem(upgrade.slot(), 1, false);
        }
        inventory.extractItem(ARMOR_SLOT, 1, false);
        inventory.setStackInSlot(OUTPUT_SLOT, result);
    }

    private void detachUpgrades(Player player) {
        var inventory = blockEntity.inventory;
        ItemStack armor = inventory.getStackInSlot(ARMOR_SLOT);
        if (!isChestplate(armor) && !allowHelmetChange(player, EngineeringTableEvent.Type.DETACH)) return;

        ItemStack result = armor.copyWithCount(1);
        for (Upgrade upgrade : upgradesFor(armor)) {
            if (!upgrade.isInstalledOn(armor)) continue;
            result.remove(upgrade.component().get());
            inventory.setStackInSlot(upgrade.slot(), new ItemStack(upgrade.material()));
        }
        inventory.extractItem(ARMOR_SLOT, 1, false);
        inventory.setStackInSlot(OUTPUT_SLOT, result);
    }

    private boolean allowHelmetChange(Player player, EngineeringTableEvent.Type type) {
        var inventory = blockEntity.inventory;
        ItemStack helmet = inventory.getStackInSlot(ARMOR_SLOT).copy();
        ItemStack firstSlot = inventory.getStackInSlot(GOGGLES.slot()).copy();
        ItemStack secondSlot = inventory.getStackInSlot(SPYGLASS.slot()).copy();
        boolean attaching = type == EngineeringTableEvent.Type.ATTACH;
        ItemStack goggles = attaching ? firstSlot.copy() : GOGGLES.removedFrom(helmet);
        ItemStack spyglass = attaching ? secondSlot.copy() : SPYGLASS.removedFrom(helmet);
        EngineeringTableEvent event = SteamCoreKubeJSEvents.fireEngineeringTableEvent(
                blockEntity.getLevel(), helmet.copy(), goggles, spyglass, type);
        if (event.isCancelled()) {
            if (attaching) {
                String reason = event.getCancelMessage();
                player.displayClientMessage(reason == null || reason.isBlank()
                        ? Component.translatable("message.steamcore.engineering.cancelled_by_script")
                        : Component.literal(reason), true);
            }
            return false;
        }

        // A script can change the table while handling the event.
        return !blockEntity.isRemoved()
                && ItemStack.matches(helmet, inventory.getStackInSlot(ARMOR_SLOT))
                && ItemStack.matches(firstSlot, inventory.getStackInSlot(GOGGLES.slot()))
                && ItemStack.matches(secondSlot, inventory.getStackInSlot(SPYGLASS.slot()))
                && inventory.getStackInSlot(OUTPUT_SLOT).isEmpty();
    }

    private static List<Upgrade> upgradesFor(ItemStack armor) {
        return isChestplate(armor) ? CHESTPLATE_UPGRADES : HELMET_UPGRADES;
    }

    private static boolean isChestplate(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == EquipmentSlot.CHEST;
    }

    private record Upgrade(int slot, ResourceLocation itemId, Supplier<DataComponentType<Boolean>> component) {
        boolean matches(ItemStack stack) {
            return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(itemId);
        }

        boolean isInstalledOn(ItemStack armor) {
            return armor.getOrDefault(component.get(), false);
        }

        Item material() {
            return BuiltInRegistries.ITEM.get(itemId);
        }

        ItemStack removedFrom(ItemStack armor) {
            return isInstalledOn(armor) ? new ItemStack(material()) : ItemStack.EMPTY;
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index <= OUTPUT_SLOT) {
                if (!this.moveItemStackTo(itemstack1, OUTPUT_SLOT + 1, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                int targetSlot = inputSlotFor(itemstack1);
                if (!this.moveItemStackTo(itemstack1, targetSlot, targetSlot + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    private int inputSlotFor(ItemStack stack) {
        if (blockEntity.inventory.isItemValid(FIRST_MATERIAL_SLOT, stack)) return FIRST_MATERIAL_SLOT;
        if (blockEntity.inventory.isItemValid(SECOND_MATERIAL_SLOT, stack)) return SECOND_MATERIAL_SLOT;
        return ARMOR_SLOT;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ModBlocks.ENGINEERING_TABLE.get());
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
