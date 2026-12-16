package electrolyte.greate.compat.jade.provider;

import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.saw.TieredSawBlock;
import net.minecraft.core.Direction;
import electrolyte.greate.content.kinetics.saw.TieredSawBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum SawModeComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof TieredSawBlockEntity saw
                && saw.getBlockState().getValue(TieredSawBlock.FACING) == Direction.UP) {
            tooltip.add(Component.translatable("greate.tooltip.saw_recipe_mode", saw.recipeModeName()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return Greate.id("saw.active_recipe_type");
    }
}
