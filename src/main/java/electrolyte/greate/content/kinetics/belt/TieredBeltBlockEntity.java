package electrolyte.greate.content.kinetics.belt;

import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import electrolyte.greate.registry.ModBlockEntityTypes;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;
import java.util.Optional;

public class TieredBeltBlockEntity extends BeltBlockEntity implements ITieredKineticBlockEntity {

    private int tier;

    public TieredBeltBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.tier = ((TieredBeltBlock) state.getBlock()).getTier();
    }

    public static void registerTieredCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntityTypes.TIERED_BELT.get(),
                (belt, side) -> {
                    if (belt.isRemoved() || !BeltBlock.canTransportObjects(belt.getBlockState())) {
                        return null;
                    }
                    if (belt.itemHandler == null) {
                        belt.initializeItemHandler();
                    }
                    return belt.itemHandler;
                });
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Tier", this.tier);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("Tier")) {
            this.tier = compound.getInt("Tier");
        }
    }

    @Override
    public boolean applyColor(DyeColor colorIn) {
        if(colorIn == null) {
            if(color.isEmpty()) return false;
        } else if(color.isPresent() && color.get() == colorIn) return false;
        if(level.isClientSide()) return true;

        for(BlockPos pos : TieredBeltBlock.getBeltChain(level, getController())) {
            BeltBlockEntity bbe = BeltHelper.getSegmentBE(level, pos);
            if(bbe == null) continue;
            bbe.color = Optional.ofNullable(colorIn);
            bbe.setChanged();
            bbe.sendData();
        }
        return true;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, this.getTier(), getTheoreticalSpeed());
    }

    @Override
    public void updateFromNetwork(float maxStress, float currentStress, int networkSize) {
        super.updateFromNetwork(maxStress, currentStress, networkSize);
        notifyUpdate();
    }

}
