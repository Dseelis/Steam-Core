package electrolyte.greate.content.processing.recipe;

import electrolyte.greate.Greate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.Stream;

public record CountedIngredient(SizedIngredient sized) implements ICustomIngredient {
    private static final DeferredRegister<IngredientType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.INGREDIENT_TYPES, Greate.MOD_ID);
    private static final Supplier<IngredientType<CountedIngredient>> TYPE = TYPES.register("counted",
            () -> new IngredientType<>(SizedIngredient.NESTED_CODEC.fieldOf("input").xmap(CountedIngredient::new, CountedIngredient::sized)));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    @Override
    public boolean test(ItemStack stack) {
        return sized.ingredient().test(stack);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Arrays.stream(sized.getItems());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE.get();
    }
}
