package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeltTunnelBlockEntity.class)
public abstract class MixinBeltTunnelBlockEntity {

    @WrapOperation(method = "lambda$registerCapabilities$0", at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
            remap = false)
    private static boolean greate$allowTieredBelt(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return state.getBlock() instanceof BeltBlock || original.call(entry, state);
    }
}
