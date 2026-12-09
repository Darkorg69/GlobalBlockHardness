package darkorg.globalblockhardness.config;

import darkorg.globalblockhardness.GlobalBlockHardnessCommon;
import darkorg.lightconfig.common.LightConfig;
import darkorg.lightconfig.common.api.ConfigBuilder;
import darkorg.lightconfig.common.api.ConfigRegistry;
import darkorg.lightconfig.common.api.ModConfig;
import darkorg.lightconfig.common.impl.value.BooleanValue;
import darkorg.lightconfig.common.impl.value.DoubleValue;
import darkorg.lightconfig.common.impl.value.ListStringValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GlobalBlockHardnessConfig {
    public static final Server SERVER;
    public static final ModConfig SERVER_SPEC;

    static {
        final Pair<Server, ModConfig> hardness = ConfigRegistry.configureServer(GlobalBlockHardnessCommon.MOD_ID, "hardness", Server::new);
        SERVER = hardness.getLeft();
        SERVER_SPEC = hardness.getRight();
    }

    public static void registerAll() {
        LightConfig.register(SERVER_SPEC);
    }

    public static final class Server {
        public final DoubleValue blockHardnessMultiplier;
        public final BooleanValue whitelistEnabled;
        public final ListStringValue whitelist;
        public final ListStringValue blacklist;
        public final ListStringValue override;

        public Server(ConfigBuilder pBuilder) {
            this.blockHardnessMultiplier = pBuilder.defineInRange("blockHardnessMultiplier", 2.0D, 0.0D, Double.MAX_VALUE,
                    "Block hardness multiplier. 1.0 = vanilla, 0.0 = instant-break, values above 1.0 make blocks harder.");

            this.whitelistEnabled = pBuilder.define("whitelistEnabled", false,
                    "If enabled, only blocks in the whitelist are affected. The blacklist is ignored.");

            this.whitelist = pBuilder.defineList("whitelist", List.of(),
                    "Blocks affected when whitelistEnabled is true. Accepts block IDs.");

            this.blacklist = pBuilder.defineList("blacklist", List.of(),
                    "Blocks ignored when whitelistEnabled is false. Accepts block IDs.");

            this.override = pBuilder.defineList("override", List.of(),
                    "Per-block multipliers applied regardless of whitelist/blacklist. Format: block_id=value.");
        }
    }

    private static List<String> cachedWhitelistSource;
    private static List<String> cachedBlacklistSource;
    private static List<String> cachedOverrideSource;

    private static Set<Block> whitelist = Set.of();
    private static Set<Block> blacklist = Set.of();
    private static Map<Block, Float> override = Map.of();

    public static float getMultiplier(Block pBlock) {
        ensureParsed();

        Float overrideValue = override.get(pBlock);
        if (overrideValue != null) {
            return overrideValue;
        }

        if (SERVER.whitelistEnabled.get()) {
            if (!whitelist.contains(pBlock)) {
                return 1.0F;
            }
        } else if (blacklist.contains(pBlock)) {
            return 1.0F;
        }

        return SERVER.blockHardnessMultiplier.get().floatValue();
    }

    private static void ensureParsed() {
        List<String> whitelistSource = SERVER.whitelist.get();
        List<String> blacklistSource = SERVER.blacklist.get();
        List<String> overrideSource = SERVER.override.get();

        if (whitelistSource != cachedWhitelistSource) {
            cachedWhitelistSource = whitelistSource;
            whitelist = parseBlocks(whitelistSource, "whitelist");
        }
        if (blacklistSource != cachedBlacklistSource) {
            cachedBlacklistSource = blacklistSource;
            blacklist = parseBlocks(blacklistSource, "blacklist");
        }
        if (overrideSource != cachedOverrideSource) {
            cachedOverrideSource = overrideSource;
            override = parseOverrides(overrideSource);
        }
    }

    private static Set<Block> parseBlocks(List<String> pEntries, String pKey) {
        Set<Block> blocks = new HashSet<>();
        for (String rawEntry : pEntries) {
            String entry = rawEntry == null ? "" : rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }

            ResourceLocation id = ResourceLocation.tryParse(entry);
            if (id == null) {
                GlobalBlockHardnessCommon.LOGGER.warn("Cannot parse malformed block in [{}]: [{}]", pKey, rawEntry);
                continue;
            }

            Block block = BuiltInRegistries.BLOCK.get(id);
            if (block == null) {
                GlobalBlockHardnessCommon.LOGGER.warn("Unknown block in [{}]: [{}]", pKey, rawEntry);
                continue;
            }
            blocks.add(block);
        }
        return blocks;
    }

    private static Map<Block, Float> parseOverrides(List<String> pEntries) {
        Map<Block, Float> overrides = new HashMap<>();
        for (String rawEntry : pEntries) {
            String entry = rawEntry == null ? "" : rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }

            int separator = entry.lastIndexOf('=');
            if (separator <= 0 || separator == entry.length() - 1) {
                GlobalBlockHardnessCommon.LOGGER.warn("Cannot parse override entry: [{}]", rawEntry);
                continue;
            }

            ResourceLocation id = ResourceLocation.tryParse(entry.substring(0, separator).trim());
            if (id == null) {
                GlobalBlockHardnessCommon.LOGGER.warn("Cannot parse malformed block in [override]: [{}]", rawEntry);
                continue;
            }

            Block block = BuiltInRegistries.BLOCK.get(id);
            if (block == null) {
                GlobalBlockHardnessCommon.LOGGER.warn("Unknown block in [override]: [{}]", rawEntry);
                continue;
            }

            try {
                float value = Float.parseFloat(entry.substring(separator + 1).trim());
                if (value <= 0.0F) {
                    GlobalBlockHardnessCommon.LOGGER.warn("Override value must be above 0.0: [{}]", rawEntry);
                    continue;
                }
                overrides.put(block, value);
            } catch (NumberFormatException pException) {
                GlobalBlockHardnessCommon.LOGGER.warn("Cannot parse override value: [{}]", rawEntry);
            }
        }
        return overrides;
    }
}
