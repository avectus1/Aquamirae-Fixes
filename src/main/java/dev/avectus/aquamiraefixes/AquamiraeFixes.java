package dev.avectus.aquamiraefixes;

import com.mojang.serialization.MapCodec;
import dev.avectus.aquamiraefixes.worldgen.ExcludeIceMazeStructureModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(AquamiraeFixes.MOD_ID)
public final class AquamiraeFixes {
    public static final String MOD_ID = "aquamirae_fixes";

    private static final DeferredRegister<MapCodec<? extends StructureModifier>> STRUCTURE_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, MOD_ID);

    static {
        STRUCTURE_MODIFIERS.register("exclude_ice_maze", () -> ExcludeIceMazeStructureModifier.CODEC);
    }

    public AquamiraeFixes(IEventBus modBus, ModContainer container) {
        STRUCTURE_MODIFIERS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
