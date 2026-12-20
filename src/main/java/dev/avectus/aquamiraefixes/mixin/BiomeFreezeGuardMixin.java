package dev.avectus.aquamiraefixes.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.avectus.aquamiraefixes.Config;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Aquamirae makes cold oceans freeze-capable (Ice Maze, temperature -1) and Alex's Caves
 * places lakes/features that call Biome.shouldFreeze near the edge of the world-gen region.
 * The vanilla check then reads a neighbour chunk that isn't in the region, which throws and
 * leaves empty chunks (seen in the Primordial Caves). Treat out-of-region positions as "don't freeze".
 */
@Mixin(value = Biome.class, priority = 2000)
public abstract class BiomeFreezeGuardMixin {

    @WrapMethod(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z")
    private boolean aquamirae_fixes$guard(LevelReader level, BlockPos pos, boolean mustBeAtEdge, Operation<Boolean> original) {
        if (!(level instanceof WorldGenRegion region) || !Config.get(Config.FREEZE_GUARD)) {
            return original.call(level, pos, mustBeAtEdge);
        }
        int minX = SectionPos.blockToSectionCoord(pos.getX() - 4);
        int maxX = SectionPos.blockToSectionCoord(pos.getX() + 4);
        int minZ = SectionPos.blockToSectionCoord(pos.getZ() - 4);
        int maxZ = SectionPos.blockToSectionCoord(pos.getZ() + 4);
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                if (!region.hasChunk(cx, cz)) return false;
            }
        }
        try {
            return original.call(level, pos, mustBeAtEdge);
        } catch (ReportedException e) {
            return false;
        }
    }
}
