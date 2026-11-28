package onani;

import carpet.CarpetServer;
import net.fabricmc.api.ModInitializer;

public class OnaniAddon implements ModInitializer {
    @Override
    public void onInitialize() {
        CarpetServer.manageExtension(new OnaniExtension());
    }
}
