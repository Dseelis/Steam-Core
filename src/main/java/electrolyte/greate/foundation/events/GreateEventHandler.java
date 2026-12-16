package electrolyte.greate.foundation.events;

import com.steam.steamcore.SteamCore;
import electrolyte.greate.foundation.recipe.TieredRecipeFinder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

@EventBusSubscriber(modid = SteamCore.MODID)
public class GreateEventHandler {

    @SubscribeEvent
    public static void onResourceReload(AddReloadListenerEvent event) {
        event.addListener(TieredRecipeFinder.LISTENER);
    }
}
