package electrolyte.greate.mixin;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.infrastructure.config.GreateConfigs;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KineticBlockEntity.class)
public abstract class MixinKineticBlockEntity {

    @Inject(method = "validateKinetics", at = @At("RETURN"), remap = false)
    private void greate$validateTierSpeed(CallbackInfo ci) {
        KineticBlockEntity kinetic = (KineticBlockEntity) (Object) this;
        Level level = kinetic.getLevel();
        if (level == null || level.isClientSide || kinetic.isRemoved()) {
            return;
        }
        if ((kinetic.getBlockState().getBlock() instanceof ITieredBlock tiered
                && Math.abs(kinetic.getTheoreticalSpeed()) > tiered.getMaxSpeed())
                || greate$exceedsWaterWheelLimit(kinetic)) {
            level.destroyBlock(kinetic.getBlockPos(), true);
        }
    }

    @Unique
    private static boolean greate$exceedsWaterWheelLimit(KineticBlockEntity kinetic) {
        if (!(kinetic instanceof WaterWheelBlockEntity) || !kinetic.hasNetwork()) {
            return false;
        }
        boolean large = kinetic instanceof LargeWaterWheelBlockEntity;
        var config = GreateConfigs.server().kinetics;
        int limit = (large ? config.maxLargeWaterWheelCount : config.maxWaterWheelCount).get();
        if (limit < 0) {
            return false;
        }
        int wheelsBefore = 0;
        for (KineticBlockEntity member : kinetic.getOrCreateNetwork().members.keySet()) {
            if (member instanceof WaterWheelBlockEntity && (member instanceof LargeWaterWheelBlockEntity) == large
                    && member.getBlockPos().compareTo(kinetic.getBlockPos()) < 0) {
                wheelsBefore++;
            }
        }
        return wheelsBefore >= limit;
    }
}
