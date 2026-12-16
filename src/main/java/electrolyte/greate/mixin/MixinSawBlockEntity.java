package electrolyte.greate.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import electrolyte.greate.content.kinetics.saw.TieredSawBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SawBlockEntity.class)
public abstract class MixinSawBlockEntity {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/saw/SawBlockEntity;applyRecipe()V"), remap = false)
    private void greate$applySawingRecipe(SawBlockEntity saw, Operation<Void> original) {
        if (saw instanceof TieredSawBlockEntity tiered) {
            tiered.applyValidRecipe();
        } else {
            original.call(saw);
        }
    }
}
