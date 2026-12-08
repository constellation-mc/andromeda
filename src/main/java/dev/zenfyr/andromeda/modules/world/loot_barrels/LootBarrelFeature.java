package dev.zenfyr.andromeda.modules.world.loot_barrels;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zenfyr.andromeda.common.Andromeda;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.ai.behavior.ShufflingList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootTable;

public record LootBarrelFeature(ResourceKey<LootTable> loot, ShufflingList<BlockState> decorations)
    implements Feature {

  private static final Direction[] HORIZONTAL = Arrays.stream(Direction.values())
      .filter((direction) -> direction.getAxis().isHorizontal())
      .sorted(Comparator.comparingInt(Direction::get2DDataValue))
      .toArray(Direction[]::new);

  public static final MapCodec<LootBarrelFeature> CODEC =
      RecordCodecBuilder.mapCodec(data -> data.group(
              ResourceKey.codec(Registries.LOOT_TABLE)
                  .fieldOf("loot")
                  .forGetter(LootBarrelFeature::loot),
              ShufflingList.codec(BlockState.CODEC)
                  .fieldOf("decorations")
                  .forGetter(LootBarrelFeature::decorations))
          .apply(data, LootBarrelFeature::new));

  @Override
  public MapCodec<? extends Feature> codec() {
    return LootBarrelFeature.CODEC;
  }

  @Override
  public boolean place(
      WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
    if (!level.getBlockState(origin).isAir()
        || !level.getBlockState(origin.below()).canOcclude()) return false;

    Predicate<BlockState> predicate = s -> !s.is(BlockTags.FEATURES_CANNOT_REPLACE);
    this.safeSetBlock(
        level,
        origin,
        Blocks.BARREL
            .defaultBlockState()
            .setValue(BarrelBlock.FACING, Util.getRandom(HORIZONTAL, random)),
        predicate);

    RandomizableContainer.setBlockEntityLootTable(level, random, origin, this.loot());

    if (level.getBlockState(origin.above()).isAir()
        && this.decorations().stream().findAny().isPresent()) {
      this.safeSetBlock(
          level,
          origin.above(),
          this.decorations().shuffle().stream().findFirst().orElseThrow(),
          predicate);
    }
    return true;
  }

  public static void init() {
    Registry.register(
        BuiltInRegistries.FEATURE_TYPE, Andromeda.id("loot_barrel"), LootBarrelFeature.CODEC);

    ResourceKey<PlacedFeature> key = Andromeda.key(Registries.PLACED_FEATURE, "loot_barrel");
    BiomeModifications.addFeature(
        context -> context.canGenerateIn(LevelStem.OVERWORLD),
        GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
        key);
  }
}
