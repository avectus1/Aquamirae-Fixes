package dev.avectus.aquamiraefixes;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SPAWN_ISLANDS = BUILDER
            .comment("Spawn x Aquamirae: keep Spawn's islands (Cold Island, Tide Pool, Dodo Island) out of",
                     "Aquamirae's Ice Maze biomes (#aquamirae:ice_maze). The fallback biomes are set in",
                     "data/aquamirae_fixes/neoforge/structure_modifier/spawn_islands.json. Needs a world restart.")
            .define("spawnIslandsOutOfIceMaze", true);

    public static final ModConfigSpec.BooleanValue FREEZE_GUARD = BUILDER
            .comment("Alex's Caves x Aquamirae: stop Biome.shouldFreeze from reading chunks outside the",
                     "world-gen region, which left empty chunks in the Primordial Caves.")
            .define("biomeFreezeGuard", true);

    public static final ModConfigSpec.BooleanValue NAN_HEALTH_FIX = BUILDER
            .comment("Aquamirae issue #54: being eaten by the Shipbreaker could set absorption to NaN instead",
                     "of killing the player. Makes the Shipbreaker's damage finite, never stores NaN health or",
                     "absorption, and repairs players that were already saved with NaN values.")
            .define("shipbreakerNaNFix", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}

    public static boolean get(ModConfigSpec.BooleanValue value) {
        try {
            return !SPEC.isLoaded() || value.getAsBoolean();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
