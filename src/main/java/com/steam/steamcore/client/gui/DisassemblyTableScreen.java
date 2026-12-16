package com.steam.steamcore.client.gui;

import com.steam.steamcore.inventory.DisassemblyTableMenu;
import com.steam.steamcore.network.DisassemblePayload;
import com.steam.steamcore.recipe.DisassemblyPlan;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collection;
import java.util.List;

public class DisassemblyTableScreen extends AbstractContainerScreen<DisassemblyTableMenu> {
    private static final String TEXT_PREFIX = "gui.steamcore.disassembly_table.";
    private static final int PREVIEW_X = 8;
    private static final int PREVIEW_Y = 90;
    private static final int PREVIEW_SLOTS = 9;

    private Button disassembleButton;
    private Button previousButton;
    private Button nextButton;
    private ItemStack lastInput = ItemStack.EMPTY;
    private Collection<RecipeHolder<?>> lastRecipes;
    private List<DisassemblyPlan> options = List.of();
    private List<ItemStack> preview = List.of();
    private int selected;

    public DisassemblyTableScreen(DisassemblyTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 201;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        disassembleButton = addRenderableWidget(Button.builder(Component.translatable(TEXT_PREFIX + "button"), button -> {
            var plan = selectedPlan();
            if (plan != null) PacketDistributor.sendToServer(new DisassemblePayload(menu.containerId, plan.id()));
        }).bounds(leftPos + 8, topPos + 48, 82, 20).build());
        previousButton = addRenderableWidget(Button.builder(Component.literal("<"), button -> select(selected - 1))
                .bounds(leftPos + 8, topPos + 23, 18, 18).build());
        nextButton = addRenderableWidget(Button.builder(Component.literal(">"), button -> select(selected + 1))
                .bounds(leftPos + 72, topPos + 23, 18, 18).build());
        refreshOptions();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshOptions();
    }

    private void refreshOptions() {
        if (minecraft == null || minecraft.level == null) return;
        ItemStack input = menu.getSlot(0).getItem();
        var recipes = minecraft.level.getRecipeManager();
        if (!ItemStack.isSameItemSameComponents(input, lastInput) || lastRecipes != recipes.getRecipes()) {
            var previous = selectedPlan();
            lastInput = input.copy();
            lastRecipes = recipes.getRecipes();
            options = DisassemblyPlan.options(input, recipes, minecraft.level.registryAccess());
            selected = 0;
            if (previous != null) {
                for (int i = 0; i < options.size(); i++) {
                    if (options.get(i).id().equals(previous.id())) {
                        selected = i;
                        break;
                    }
                }
            }
            updatePreview();
        }
        updateButtons();
    }

    private DisassemblyPlan selectedPlan() {
        return options.isEmpty() ? null : options.get(selected);
    }

    private void select(int index) {
        if (index < 0 || index >= options.size()) return;
        selected = index;
        updatePreview();
        updateButtons();
    }

    private void updatePreview() {
        var plan = selectedPlan();
        preview = plan == null ? List.of() : plan.preview();
    }

    private void updateButtons() {
        var plan = selectedPlan();
        disassembleButton.active = plan != null && menu.getSlot(0).getItem().getCount() >= plan.input().getCount();
        previousButton.visible = nextButton.visible = options.size() > 1;
        previousButton.active = selected > 0;
        nextButton.active = selected + 1 < options.size();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        SteamCoreGuiStyle.drawFrame(graphics, leftPos, topPos, imageWidth, imageHeight);
        SteamCoreGuiStyle.drawSlot(graphics, leftPos + 120, topPos + 20);
        SteamCoreGuiStyle.drawPanel(graphics, leftPos + 97, topPos + 40, 64, 40);
        for (int i = 0; i < 6; i++) {
            SteamCoreGuiStyle.drawSlot(graphics, leftPos + 102 + i % 3 * 18, topPos + 45 + i / 3 * 18);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, SteamCoreGuiStyle.TEXT, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, SteamCoreGuiStyle.TEXT, false);
        var plan = selectedPlan();
        if (plan == null) return;

        graphics.drawCenteredString(font, Component.literal((selected + 1) + "/" + options.size()), 49, 29, SteamCoreGuiStyle.TEXT);
        graphics.drawString(font, Component.translatable(TEXT_PREFIX + "consume", plan.input().getCount()),
                8, 70, SteamCoreGuiStyle.TEXT, false);
        graphics.drawString(font, Component.translatable(TEXT_PREFIX + (plan.essence() ? "essence_range" : "possible_outputs")),
                PREVIEW_X, 81, SteamCoreGuiStyle.TEXT_MUTED, false);
        for (int i = 0; i < Math.min(preview.size(), PREVIEW_SLOTS); i++) {
            int x = PREVIEW_X + i * 18;
            ItemStack stack = preview.get(i);
            SteamCoreGuiStyle.drawSlot(graphics, x, PREVIEW_Y);
            graphics.renderItem(stack, x, PREVIEW_Y);
            if (!plan.essence()) graphics.renderItemDecorations(font, stack, x, PREVIEW_Y);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (options.isEmpty()) return;

        if (isHovering(28, 23, 42, 18, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(selectedPlan().id().toString()), mouseX, mouseY);
        }
        for (int i = 0; i < Math.min(preview.size(), PREVIEW_SLOTS); i++) {
            if (isHovering(PREVIEW_X + i * 18, PREVIEW_Y, 16, 16, mouseX, mouseY)) {
                graphics.renderTooltip(font, preview.get(i), mouseX, mouseY);
                break;
            }
        }
    }
}
