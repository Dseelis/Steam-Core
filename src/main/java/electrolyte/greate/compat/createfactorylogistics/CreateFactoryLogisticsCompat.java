package electrolyte.greate.compat.createfactorylogistics;

import com.simibubi.create.content.logistics.box.PackageItem;
import electrolyte.greate.Greate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

public final class CreateFactoryLogisticsCompat {
    private static final String MOD_ID = "create_factory_logistics";
    private static final String PACKAGE_CLASS =
            "ru.zznty.create_factory_logistics.logistics.composite.CompositePackageItem";

    private CreateFactoryLogisticsCompat() {
    }

    @Nullable
    public static IItemHandler getPackageContents(HolderLookup.Provider registries, ItemStack stack) {
        if (!ModList.get().isLoaded(MOD_ID) || !isCompositePackage(stack)) {
            return PackageItem.getContents(stack);
        }
        Method getContents = Api.GET_CONTENTS;
        if (getContents == null) {
            return null;
        }
        try {
            return (IItemHandler) getContents.invoke(null, registries, stack);
        } catch (ReflectiveOperationException exception) {
            Greate.LOGGER.warn("Could not read a Create Factory Logistics composite package", exception);
            return null;
        }
    }

    private static boolean isCompositePackage(ItemStack stack) {
        for (Class<?> type = stack.getItem().getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(PACKAGE_CLASS)) {
                return true;
            }
        }
        return false;
    }

    private static class Api {
        private static final Method GET_CONTENTS = findContentsMethod();

        @Nullable
        private static Method findContentsMethod() {
            try {
                return Class.forName(PACKAGE_CLASS).getMethod("getContents", HolderLookup.Provider.class, ItemStack.class);
            } catch (ReflectiveOperationException exception) {
                Greate.LOGGER.warn("Create Factory Logistics composite package API is unavailable", exception);
                return null;
            }
        }
    }
}
