package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChainConveyorConnectionPacket.class)
public abstract class MixinChainConveyorConnectionPacket {

    @Shadow(remap = false) @Final private BlockPos targetPos;
    @Shadow(remap = false) @Final private boolean connect;

    @ModifyReturnValue(method = "maxRange", at = @At("RETURN"), remap = false)
    private int greate$allowTieredRange(int original) {
        return Math.max(original, TieredChainConveyorBlock.MAX_LENGTH + 16);
    }

    @Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void greate$validateBeforeCharging(ServerPlayer player, ChainConveyorBlockEntity source, CallbackInfo ci) {
        Level level = source.getLevel();
        BlockPos from = source.getBlockPos();
        if (level == null || !level.hasChunkAt(targetPos) || !player.mayBuild()
                || !(level.getBlockEntity(targetPos) instanceof ChainConveyorBlockEntity target)) {
            ci.cancel();
            return;
        }
        int length = source.getBlockState().getBlock() instanceof TieredChainConveyorBlock tiered
                ? (int) Math.ceil(tiered.limits().getMaxLength())
                : AllConfigs.server().kinetics.maxChainConveyorLength.get();
        if (!from.closerThan(targetPos, length + 1)
                || !from.closerThan(player.blockPosition(), length + 16)
                || (connect && !TieredChainConveyorBlock.validateConnection(level, from, targetPos, player))
                || (!connect && !source.connections.contains(targetPos.subtract(from)))) {
            ci.cancel();
            return;
        }
        source.prepareStats();
        target.prepareStats();
    }
}
