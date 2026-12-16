package electrolyte.greate.content.kinetics.simpleRelays;

import com.simibubi.create.foundation.utility.CreateLang;
import electrolyte.greate.Greate;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public interface ITieredKineticBlockEntity {

    default boolean addToGoggleTooltip(List<Component> tooltip, int tier, float speed) {
        float limit = ITieredBlock.maxSpeedForTier(tier);
        if (!Float.isFinite(limit)) {
            return false;
        }
        if (tooltip.isEmpty()) {
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        }
        Lang.builder(Greate.MOD_ID).translate("tooltip.rotation_speed",
                CreateLang.number(Math.abs(speed)).component(), CreateLang.number(limit).component())
                .style(ChatFormatting.AQUA).forGoggles(tooltip, 1);
        return true;
    }
}
