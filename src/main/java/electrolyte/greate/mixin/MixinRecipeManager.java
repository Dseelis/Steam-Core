package electrolyte.greate.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import electrolyte.greate.foundation.data.recipe.GreateRuntimeRecipes;
import electrolyte.greate.foundation.data.recipe.removal.GreateRecipeRemoval;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = RecipeManager.class, priority = 1099)
public abstract class MixinRecipeManager extends SimpleJsonResourceReloadListener {

    protected MixinRecipeManager(Gson gson, String directory) {
        super(gson, directory);
    }

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"), remap = false)
    private void greate$prepareRecipes(Map<ResourceLocation, JsonElement> recipes, ResourceManager resources,
                                       ProfilerFiller profiler, CallbackInfo ci,
                                       @Share("beforeScripts") LocalRef<Map<ResourceLocation, JsonElement>> beforeScripts,
                                       @Share("converted") LocalRef<Map<ResourceLocation, GreateRuntimeRecipes.GeneratedRecipe>> converted) {
        GreateRecipeRemoval.register(recipes::remove);
        if (ModList.get().isLoaded("kubejs")) {
            beforeScripts.set(new HashMap<>(recipes));
        }
        converted.set(GreateRuntimeRecipes.addConvertedRecipes(recipes, makeConditionalOps()));
    }

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager;makeConditionalOps()Lnet/neoforged/neoforge/common/conditions/ConditionalOps;"), remap = false)
    private void greate$updateScriptRecipes(Map<ResourceLocation, JsonElement> recipes, ResourceManager resources,
                                            ProfilerFiller profiler, CallbackInfo ci,
                                            @Share("beforeScripts") LocalRef<Map<ResourceLocation, JsonElement>> beforeScripts,
                                            @Share("converted") LocalRef<Map<ResourceLocation, GreateRuntimeRecipes.GeneratedRecipe>> converted) {
        if (beforeScripts.get() != null) {
            GreateRuntimeRecipes.updateAfterScripts(recipes, beforeScripts.get(), converted.get(), makeConditionalOps());
        }
    }
}
