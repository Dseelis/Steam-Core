package electrolyte.greate.content.kinetics.fan;

import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.List;

public class TieredEncasedFanBlockEntity extends EncasedFanBlockEntity implements ITieredKineticBlockEntity {
    private final int tier;
    private SmartFluidTankBehaviour inputTank;
    private ScrollValueBehaviour targetCircuit;

    public TieredEncasedFanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tier = ((TieredEncasedFanBlock) state.getBlock()).getTier();
        airCurrent = new TieredAirCurrent(this);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntityTypes.TIERED_FAN.get(),
                (fan, side) -> fan.inputTank.getCapability());
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        int tier = ((TieredEncasedFanBlock) getBlockState().getBlock()).getTier();
        inputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 1,
                GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier), false);
        inputTank.whenFluidUpdates(() -> updateAirFlow = true);
        behaviours.add(inputTank);
        targetCircuit = new ScrollValueBehaviour(Component.translatable("greate.tooltip.circuit_number"),
                this, new CircuitSlot());
        targetCircuit.between(0, 32);
        behaviours.add(targetCircuit);
    }

    public int getTier() {
        return tier;
    }

    public int getCircuitNumber() {
        return targetCircuit.getValue();
    }

    public FluidStack getFluidInTank() {
        return inputTank.getPrimaryHandler().getFluid();
    }

    public void consumeFluid(int amount) {
        inputTank.getPrimaryHandler().drain(amount, FluidAction.EXECUTE);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, tier, getTheoreticalSpeed());
        containedFluidTooltip(tooltip, isPlayerSneaking, inputTank.getCapability());
        return true;
    }

    private class CircuitSlot extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction side) {
            return side != state.getValue(TieredEncasedFanBlock.FACING) && !((TieredEncasedFanBlock) state.getBlock())
                    .hasShaftTowards(level, getBlockPos(), state, side);
        }
    }
}
