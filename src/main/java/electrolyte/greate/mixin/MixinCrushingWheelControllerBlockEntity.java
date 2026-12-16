package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import electrolyte.greate.content.kinetics.crusher.TieredCrushingWheelControllerBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrushingWheelControllerBlockEntity.class)
public abstract class MixinCrushingWheelControllerBlockEntity {

    @Inject(method = "intakeItem", at = @At("RETURN"), remap = false)
    private void greate$setTieredProcessingTime(ItemEntity entity, CallbackInfo ci) {
        if ((Object) this instanceof TieredCrushingWheelControllerBlockEntity tiered) {
            tiered.refreshProcessingTime();
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/crusher/CrushingWheelControllerBlockEntity;applyRecipe()V"),
            remap = false)
    private void greate$applyCrushingRecipe(CrushingWheelControllerBlockEntity controller, Operation<Void> original) {
        if (controller instanceof TieredCrushingWheelControllerBlockEntity tiered) {
            tiered.applyValidRecipe();
        } else {
            original.call(controller);
        }
    }
}
