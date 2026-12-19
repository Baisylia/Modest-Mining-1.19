package com.baisylia.modestmining.world;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.config.ModConfig;
import com.baisylia.modestmining.entity.ModEntityTypes;
import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LeadGolemGeneration {
    public static final TagKey<Structure> HAS_LEAD_GOLEMS = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "has_lead_golems"));

    private static final int ROOF_SEARCH = 8;

    public static void placeInChunk(StructureStart start, WorldGenLevel level, BoundingBox chunkBox) {
        if (!ModConfig.GENERATE_LEAD_GOLEMS.get()) {
            return;
        }
        List<StructurePiece> pieces = start.getPieces();
        if (pieces.isEmpty() || !level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                .wrapAsHolder(start.getStructure()).is(HAS_LEAD_GOLEMS)) {
            return;
        }

        RandomSource random = RandomSource.create(level.getSeed() ^ (start.getChunkPos().toLong() * 0x9E3779B97F4A7C15L) ^ 0x1EADL);
        int count = 1 + random.nextInt(2);
        Set<BlockPos> used = new HashSet<>();

        for (int i = 0; i < count; i++) {
            StructurePiece piece = pieces.get(random.nextInt(pieces.size()));
            BoundingBox box = piece.getBoundingBox();
            int x = box.minX() + random.nextInt(box.getXSpan());
            int z = box.minZ() + random.nextInt(box.getZSpan());
            long golemSeed = random.nextLong();
            if (x < chunkBox.minX() || x > chunkBox.maxX() || z < chunkBox.minZ() || z > chunkBox.maxZ()) {
                continue;
            }

            BlockPos pos = findSpot(level, pieces, chunkBox, x, z, RandomSource.create(golemSeed), used);
            if (pos == null) {
                continue;
            }
            LeadGolemEntity golem = ModEntityTypes.LEAD_GOLEM.get().create(level.getLevel());
            if (golem == null) {
                continue;
            }
            used.add(pos);
            golem.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            golem.makeNatural(golemSeed);
            level.addFreshEntity(golem);
        }
    }

    private static BlockPos findSpot(WorldGenLevel level, List<StructurePiece> pieces, BoundingBox chunkBox,
                                     int startX, int startZ, RandomSource random, Set<BlockPos> used) {
        List<int[]> columns = new ArrayList<>();
        for (int x = chunkBox.minX(); x <= chunkBox.maxX(); x++) {
            for (int z = chunkBox.minZ(); z <= chunkBox.maxZ(); z++) {
                if (x != startX || z != startZ) {
                    columns.add(new int[]{x, z});
                }
            }
        }
        for (int i = columns.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] tmp = columns.get(i);
            columns.set(i, columns.get(j));
            columns.set(j, tmp);
        }
        columns.addFirst(new int[]{startX, startZ});

        for (boolean needRoof : new boolean[]{true, false}) {
            for (int[] column : columns) {
                for (StructurePiece piece : pieces) {
                    BoundingBox box = piece.getBoundingBox();
                    if (!box.isInside(column[0], box.minY(), column[1])) {
                        continue;
                    }
                    for (int y = box.maxY(); y > box.minY(); y--) {
                        BlockPos pos = new BlockPos(column[0], y, column[1]);
                        if (!used.contains(pos) && isValidSpot(level, pos, needRoof)) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean isValidSpot(WorldGenLevel level, BlockPos pos, boolean needRoof) {
        BlockPos below = pos.below();
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()
                || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                || !level.getFluidState(below).isEmpty()) {
            return false;
        }
        if (!needRoof) {
            return true;
        }
        for (int dy = 2; dy <= ROOF_SEARCH; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return true;
            }
        }
        return false;
    }
}
