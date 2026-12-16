package electrolyte.greate.content.kinetics.saw;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.recipe.RecipeConditions;
import com.simibubi.create.foundation.recipe.RecipeFinder;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import electrolyte.greate.Greate;
import electrolyte.greate.compat.createfactorylogistics.CreateFactoryLogisticsCompat;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import electrolyte.greate.foundation.data.recipe.TieredRecipeConditions;
import electrolyte.greate.mixin.MixinSawBlockEntityAccessor;
import electrolyte.greate.registry.ModBlockEntityTypes;
import electrolyte.greate.registry.ModRecipeTypes;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.Containers;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

public class TieredSawBlockEntity extends SawBlockEntity implements ITieredKineticBlockEntity {

    private static final Object CUTTING_RECIPES = new Object();
    private static final Object STONECUTTING_RECIPES = new Object();

    private final int tier;
    private boolean stonecutting;
    private ScrollValueBehaviour targetCircuit;
    private SmartFluidTankBehaviour inputTank;
    private IFluidHandler fluidCapability;

    public TieredSawBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tier = ((ITieredBlock) state.getBlock()).getTier();
        inventory = new ProcessingInventory(this::start);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        var type = ModBlockEntityTypes.TIERED_SAW.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
                (saw, side) -> side != Direction.DOWN ? saw.fluidCapability : null);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
                (saw, side) -> side != Direction.DOWN ? saw.inventory : null);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        inputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 1, 16000, false);
        behaviours.add(inputTank);

        fluidCapability = new CombinedTankWrapper(inputTank.getCapability());
        targetCircuit = new ScrollValueBehaviour(Component.translatable("greate.tooltip.circuit_number"),
                this, new CircuitValueBoxTransform());
        targetCircuit.between(0, 32);
        behaviours.add(targetCircuit);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, tier, getTheoreticalSpeed());
        if (canProcess() && fluidCapability != null) {
            Lang.builder(Greate.MOD_ID).translate("tooltip.saw_recipe_mode", recipeModeName())
                    .style(ChatFormatting.GRAY).forGoggles(tooltip);
            LangBuilder mb = CreateLang.translate("generic.unit.millibuckets");
            FluidStack fluidStack = fluidCapability.getFluidInTank(0);
            if(!fluidStack.isEmpty()) {
                Lang.builder(Greate.MOD_ID).translate("gui.goggles.saw_contents").style(ChatFormatting.GRAY).forGoggles(tooltip);
                CreateLang.text("")
                        .add(CreateLang.fluidName(fluidStack)
                                .add(CreateLang.text(" ")).style(ChatFormatting.GRAY)
                                .add(CreateLang.number(fluidStack.getAmount()).add(mb).style(ChatFormatting.BLUE)))
                        .forGoggles(tooltip, 1);
            }
        }
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    public List<RecipeHolder<? extends Recipe<?>>> getValidRecipes() {
        ItemStack input = inventory.getStackInSlot(0);
        if (level == null || input.isEmpty() || (stonecutting && !allowsStonecutting())) {
            return List.of();
        }

        FilteringBehaviour filtering = ((MixinSawBlockEntityAccessor) this).getFilteringBehaviour();
        FluidStack fluid = inputTank.getCapability().getFluidInTank(0);
        if (!stonecutting) {
            Optional<RecipeHolder<CuttingRecipe>> assemblyRecipe = SequencedAssemblyRecipe.getRecipe(
                    level, input, AllRecipeTypes.CUTTING.getType(), CuttingRecipe.class);
            if (assemblyRecipe.isPresent() && matches(assemblyRecipe.get(), filtering, input, fluid)) {
                return List.of(assemblyRecipe.get());
            }
            Optional<RecipeHolder<TieredCuttingRecipe>> tieredAssemblyRecipe = SequencedAssemblyRecipe.getRecipe(
                    level, input, ModRecipeTypes.CUTTING.getType(), TieredCuttingRecipe.class);
            if (tieredAssemblyRecipe.isPresent() && matches(tieredAssemblyRecipe.get(), filtering, input, fluid)) {
                return List.of(tieredAssemblyRecipe.get());
            }
        }
        var recipes = stonecutting
                ? RecipeFinder.get(STONECUTTING_RECIPES, level, RecipeConditions.isOfType(RecipeType.STONECUTTING))
                : RecipeFinder.get(CUTTING_RECIPES, level,
                        RecipeConditions.isOfType(AllRecipeTypes.CUTTING.getType(), ModRecipeTypes.CUTTING.getType()));
        return recipes.stream()
                .filter(recipe -> matches(recipe, filtering, input, fluid))
                .filter(recipe -> !AllRecipeTypes.shouldIgnoreInAutomation(recipe))
                .filter(recipe -> !ModRecipeTypes.shouldIgnoreInAutomation(recipe))
                .toList();
    }

    private boolean matches(RecipeHolder<? extends Recipe<?>> recipe, FilteringBehaviour filtering,
                            ItemStack input, FluidStack fluid) {
        return TieredRecipeConditions.outputMatchesFilter(filtering)
                .and(TieredRecipeConditions.firstIngredientMatches(input))
                .and(TieredRecipeConditions.firstIngredientCountMatches(input))
                .and(TieredRecipeConditions.firstFluidMatches(fluid))
                .and(TieredRecipeConditions.isEqualOrAboveTier(tier))
                .and(TieredRecipeConditions.circuitMatches(targetCircuit.getValue()))
                .test(recipe);
    }

    public static boolean allowsStonecutting() {
        return AllConfigs.server().recipes.allowStonecuttingOnSaw.get();
    }

    public void cycleRecipeMode() {
        stonecutting = !stonecutting && allowsStonecutting();
        setChanged();
        sendData();
    }

    public Component recipeModeName() {
        return Component.translatable(stonecutting ? "greate.saw.mode.stonecutting" : "greate.saw.mode.cutting");
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        String recipeType = tag.getString("ActiveRecipeType");
        stonecutting = recipeType.equals(RecipeType.STONECUTTING.toString()) || recipeType.equals("minecraft:stonecutting");
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("ActiveRecipeType", stonecutting ? "minecraft:stonecutting" : "greate:cutting");
    }

    public void applyValidRecipe() {
        ItemStack input = inventory.getStackInSlot(0);
        List<ItemStack> list = new ArrayList<>();
        if(PackageItem.isPackage(input)) {
            IItemHandler results = CreateFactoryLogisticsCompat.getPackageContents(level.registryAccess(), input);
            if (results == null) {
                return;
            }
            inventory.clear();
            for(int i = 0; i < results.getSlots(); i++) {
                ItemStack stack = results.getStackInSlot(i);
                if(!stack.isEmpty()) {
                    ItemHelper.addToList(stack, list);
                }
            }
            for(int slot = 0; slot < list.size() && slot + 1 < inventory.getSlots(); slot++) {
                inventory.setStackInSlot(slot + 1, list.get(slot));
            }
            return;
        }
        List<RecipeHolder<? extends Recipe<?>>> recipes = getValidRecipes();
        int recipeIndex = ((MixinSawBlockEntityAccessor) this).getRecipeIndex();
        if(recipes.isEmpty()) return;
        RecipeHolder<? extends Recipe<?>> recipe = recipes.get(Math.floorMod(recipeIndex, recipes.size()));
        int requiredAmount = TieredRecipeConditions.firstIngredientCount(recipe.value(), input);
        int rolls = input.getCount() / requiredAmount;
        IFluidHandler availableFluid = inputTank.getCapability();
        if(availableFluid == null) return;
        int fluidPerRoll = recipe.value() instanceof ProcessingRecipe<?, ?> processing
                && !processing.getFluidIngredients().isEmpty() ? processing.getFluidIngredients().getFirst().amount() : 0;
        if (fluidPerRoll > 0) {
            rolls = Math.min(rolls, availableFluid.getFluidInTank(0).getAmount() / fluidPerRoll);
        }
        inventory.setStackInSlot(0, input.copyWithCount(input.getCount() - rolls * requiredAmount));
        for(int roll = 0; roll < rolls; roll++) {
            List<ItemStack> results = new LinkedList<>();
            if(recipe.value() instanceof ProcessingRecipe<?,?> pr) {
                results = pr.rollResults(this.level.random);
                if (fluidPerRoll > 0) {
                    availableFluid.drain(fluidPerRoll, FluidAction.EXECUTE);
                }
            } else if(recipe.value() instanceof StonecutterRecipe || recipe.value().getType() == woodcuttingRecipeType.get()) {
                results.add(recipe.value().getResultItem(level.registryAccess()).copy());
            }

            for(ItemStack stack : results) {
                ItemHelper.addToList(stack, list);
            }
        }

        for (int slot = 0; slot < list.size(); slot++) {
            ItemStack stack = list.get(slot);
            if (slot + 1 < inventory.getSlots()) {
                inventory.setStackInSlot(slot + 1, stack);
            } else {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1,
                        worldPosition.getZ() + 0.5, stack);
            }
        }
        award(AllAdvancements.SAW_PROCESSING);
    }

    @Override
    public void start(ItemStack inserted) {
        if(!canProcess()) return;
        if(inventory.isEmpty()) return;
        if(level == null || (level.isClientSide && !isVirtual())) return;

        List<RecipeHolder<? extends Recipe<?>>> recipes = getValidRecipes();
        int time = 50;

        if(recipes.isEmpty()) {
            inventory.remainingTime = inventory.recipeDuration = 10;
            inventory.appliedRecipe = false;
            sendData();
            return;
        }

        MixinSawBlockEntityAccessor saw = (MixinSawBlockEntityAccessor) this;
        int index = Math.floorMod(saw.getRecipeIndex() + 1, recipes.size());
        saw.setRecipeIndex(index);
        RecipeHolder<? extends Recipe<?>> recipe = recipes.get(index);
        if(recipe.value() instanceof ProcessingRecipe<?,?> pr) {
            time = pr.getProcessingDuration();
        }

        int timePer = inserted.getCount() / TieredRecipeConditions.firstIngredientCount(recipe.value(), inserted);
        inventory.remainingTime = time * Math.max(1, (timePer / 5));
        inventory.recipeDuration = inventory.remainingTime;
        inventory.appliedRecipe = false;
        sendData();
    }
    private class CircuitValueBoxTransform extends ValueBoxTransform.Sided {

        @Override
        public boolean testHit(LevelAccessor level, BlockPos pos, BlockState state, Vec3 localHit) {
            return localHit.y < 0.75 && super.testHit(level, pos, state, localHit);
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 6, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getValue(TieredSawBlock.FACING) == Direction.UP && direction.getAxis().isHorizontal()
                    && !((TieredSawBlock) state.getBlock()).hasShaftTowards(level, getBlockPos(), state, direction);
        }
    }
}
