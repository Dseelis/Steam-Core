package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.content.kinetics.chainConveyor.TieredChainConveyorBlock;
import electrolyte.greate.registry.GreatePartialModels;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChainConveyorRenderer.class)
public abstract class MixinChainConveyorRenderer {
    @WrapOperation(method = "getRotatedModel(Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;",
            at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
            remap = false)
    private SuperByteBuffer greate$tieredShaftModel(PartialModel model, BlockState state, Operation<SuperByteBuffer> original) {
        if (state.getBlock() instanceof TieredChainConveyorBlock tiered) {
            model = GreatePartialModels.CHAIN_CONVEYOR_SHAFT_MODELS[tiered.getTier()];
        }
        return original.call(model, state);
    }
}
