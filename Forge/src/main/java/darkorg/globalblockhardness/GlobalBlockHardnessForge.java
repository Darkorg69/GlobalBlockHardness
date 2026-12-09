package darkorg.globalblockhardness;

import net.minecraftforge.fml.common.Mod;

@Mod(GlobalBlockHardnessCommon.MOD_ID)
public class GlobalBlockHardnessForge {
    public GlobalBlockHardnessForge() {
        GlobalBlockHardnessCommon.LOGGER.debug("Hello, Forge!");
        GlobalBlockHardnessCommon.init();
    }
}
