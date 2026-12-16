package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RotationPropagator.class)
public abstract class MixinRotationPropagator {

    @Inject(method = "propagateNewSource", at = @At("HEAD"), cancellable = true, remap = false)
    private static void greate$checkTierSpeed(KineticBlockEntity kinetic, CallbackInfo ci) {
        Level level = kinetic.getLevel();
        if (level != null && !level.isClientSide && kinetic.getBlockState().getBlock() instanceof ITieredBlock tiered
                && Math.abs(kinetic.getTheoreticalSpeed()) > tiered.getMaxSpeed()) {
            level.destroyBlock(kinetic.getBlockPos(), true);
            ci.cancel();
        }
    }
}
