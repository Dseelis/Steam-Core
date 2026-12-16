package electrolyte.greate;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.steam.steamcore.SteamCore;
import electrolyte.greate.foundation.data.recipe.GreateRecipes;
import net.minecraft.data.recipes.RecipeOutput;

@GTAddon(SteamCore.MODID)
public class GreateAddon implements IGTAddon {

	@Override
	public GTRegistrate getRegistrate() {
		return Greate.GT_REGISTRATE;
	}

	@Override
	public boolean requiresHighTier() {
		return true;
	}

	@Override
	public void addRecipes(RecipeOutput provider) {
		GreateRecipes.register(provider);
	}
}
