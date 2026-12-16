package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChainConveyorConnectionHandler.class)
public abstract class MixinChainConveyorConnectionHandler {

    @Shadow(remap = false)
    private static BlockPos firstPos;

    @WrapOperation(method = "onItemUsedOnBlock", at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
            remap = false)
    private static boolean greate$allowTieredConveyor(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return state.getBlock() instanceof TieredChainConveyorBlock || original.call(entry, state);
    }

    @ModifyExpressionValue(method = "onItemUsedOnBlock", at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object greate$selectedConveyorLimit(Object original, PlayerInteractEvent.RightClickBlock event) {
        return event.getLevel().getBlockState(event.getPos()).getBlock() instanceof TieredChainConveyorBlock conveyor
                ? conveyor.limits().getMaxConnections() : original;
    }

    @Inject(method = "validateAndConnect", at = @At("HEAD"), cancellable = true, remap = false)
    private static void greate$validateEndpoints(LevelAccessor level, BlockPos pos, Player player, ItemStack chain,
                                                 boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (firstPos != null && (simulate || !player.isShiftKeyDown())
                && !TieredChainConveyorBlock.validateConnection(level, firstPos, pos, player)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(method = "validateAndConnect", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object greate$distanceLimit(Object original, LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof TieredChainConveyorBlock conveyor
                ? (int) Math.ceil(conveyor.limits().getMaxLength()) : original;
    }

    @ModifyExpressionValue(method = "validateAndConnect", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object greate$connectionLimit(Object original, LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof TieredChainConveyorBlock conveyor
                ? conveyor.limits().getMaxConnections() : original;
    }

    @WrapOperation(method = "validateAndConnect", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlock;getBlockEntity(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"), remap = false)
    private static BlockEntity greate$findConveyor(ChainConveyorBlock block, net.minecraft.world.level.BlockGetter level,
                                                    BlockPos pos, Operation<BlockEntity> original) {
        if (level.getBlockState(pos).getBlock() instanceof TieredChainConveyorBlock tiered) {
            return tiered.getBlockEntity(level, pos);
        }
        return original.call(block, level, pos);
    }
}
