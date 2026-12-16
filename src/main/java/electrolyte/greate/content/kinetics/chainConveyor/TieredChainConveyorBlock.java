package electrolyte.greate.content.kinetics.chainConveyor;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import electrolyte.greate.content.gtceu.material.ChainConveyorProperty;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.registry.ModBlockEntityTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;

import static electrolyte.greate.GreateValues.TM;

public class TieredChainConveyorBlock extends ChainConveyorBlock implements ITieredBlock {

    public static final int MAX_LENGTH = 256;

    private int tier;

    public TieredChainConveyorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int getTier() {
        return tier;
    }

    @Override
    public void setTier(int tier) {
        this.tier = tier;
    }

    public ChainConveyorProperty limits() {
        return TM[tier].getProperty(GreatePropertyKeys.CHAIN_CONVEYOR);
    }

    public static boolean validateConnection(LevelAccessor level, BlockPos from, BlockPos to, Player player) {
        if (!(level.getBlockEntity(from) instanceof ChainConveyorBlockEntity source)
                || !(level.getBlockEntity(to) instanceof ChainConveyorBlockEntity target)) {
            return fail(player, "create.chain_conveyor.blocks_invalid");
        }
        var sourceBlock = source.getBlockState().getBlock();
        var targetBlock = target.getBlockState().getBlock();
        if (!(sourceBlock instanceof TieredChainConveyorBlock) && !(targetBlock instanceof TieredChainConveyorBlock)) {
            return true;
        }
        if (!(sourceBlock instanceof TieredChainConveyorBlock tiered) || sourceBlock != targetBlock) {
            return fail(player, "greate.chain_conveyor.not_equal_tier");
        }
        if (!to.closerThan(from, tiered.limits().getMaxLength())) {
            return fail(player, "create.chain_conveyor.too_far");
        }
        BlockPos delta = to.subtract(from);
        double horizontal = Math.hypot(delta.getX(), delta.getZ()) - 1.5;
        if (to.closerThan(from, 2.5) || horizontal <= 0 || Math.abs(delta.getY()) > horizontal) {
            return fail(player, "greate.chain_conveyor.invalid_geometry");
        }
        if (source.connections.contains(delta) || target.connections.contains(from.subtract(to))) {
            return fail(player, "create.chain_conveyor.already_connected");
        }
        if (source.connections.size() >= tiered.limits().getMaxConnections()
                || target.connections.size() >= tiered.limits().getMaxConnections()) {
            return fail(player, "create.chain_conveyor.cannot_add_more_connections");
        }
        return true;
    }

    private static boolean fail(Player player, String key) {
        player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.RED), true);
        return false;
    }

    @Override
    public BlockEntityType<? extends ChainConveyorBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.TIERED_CHAIN_CONVEYOR.get();
    }
}
