package darkorg.globalblockhardness;

import net.fabricmc.api.ModInitializer;

public class GlobalBlockHardnessFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        GlobalBlockHardnessCommon.LOGGER.debug("Hello, Fabric!");
        GlobalBlockHardnessCommon.init();
    }
}
