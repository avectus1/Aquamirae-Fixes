package dev.avectus.aquamiraefixes.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.avectus.aquamiraefixes.AquamiraeFixes;
import dev.avectus.aquamiraefixes.Config;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo;
import net.neoforged.neoforge.common.world.StructureModifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Removes every biome in the excluded tag (Aquamirae's Ice Maze by default) from the
 * biomes a structure can generate in. If nothing is left, the fallback biomes are used.
 */
public record ExcludeIceMazeStructureModifier(
        HolderSet<Structure> structures,
        TagKey<Biome> exclude,
        HolderSet<Biome> fallback
) implements StructureModifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(AquamiraeFixes.MOD_ID);

    public static final TagKey<Biome> ICE_MAZE =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("aquamirae", "ice_maze"));

    public static final MapCodec<ExcludeIceMazeStructureModifier> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.homogeneousList(Registries.STRUCTURE).fieldOf("structures")
                    .forGetter(ExcludeIceMazeStructureModifier::structures),
            TagKey.codec(Registries.BIOME).optionalFieldOf("exclude", ICE_MAZE)
                    .forGetter(ExcludeIceMazeStructureModifier::exclude),
            RegistryCodecs.homogeneousList(Registries.BIOME).optionalFieldOf("fallback", HolderSet.direct())
                    .forGetter(ExcludeIceMazeStructureModifier::fallback)
    ).apply(i, ExcludeIceMazeStructureModifier::new));

    @Override
    public void modify(Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder) {
        if (phase != Phase.MODIFY || !structures.contains(structure) || !Config.get(Config.SPAWN_ISLANDS)) return;

        var settings = builder.getStructureSettings();
        HolderSet<Biome> original = settings.getBiomes();
        List<Holder<Biome>> kept = new ArrayList<>();
        int removed = 0;
        for (Holder<Biome> biome : original) {
            if (biome.is(exclude)) removed++;
            else kept.add(biome);
        }
        if (removed == 0) return;

        if (kept.isEmpty()) {
            fallback.forEach(kept::add);
            if (kept.isEmpty()) return; // nothing to move it to: leave it as it was
        }
        settings.setBiomes(HolderSet.direct(kept));
        LOGGER.info("Moved {} out of {} ({} biome(s) removed, now {} biome(s))",
                structure.getRegisteredName(), exclude.location(), removed, kept.size());
    }

    @Override
    public MapCodec<? extends StructureModifier> codec() {
        return CODEC;
    }
}
