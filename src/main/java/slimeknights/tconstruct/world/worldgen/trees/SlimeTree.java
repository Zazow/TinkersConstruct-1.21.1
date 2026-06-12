package slimeknights.tconstruct.world.worldgen.trees;

import net.minecraft.world.level.block.grower.TreeGrower;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.block.FoliageType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class SlimeTree {
  private static final Map<FoliageType, TreeGrower> GROWERS = new EnumMap<>(FoliageType.class);

  private SlimeTree() {}

  /** Gets the tree grower for the given foliage type */
  public static TreeGrower of(FoliageType foliageType) {
    return GROWERS.computeIfAbsent(foliageType, type -> switch (type) {
      case EARTH -> new TreeGrower(TConstruct.resourceString("earth_slime"), Optional.empty(), Optional.of(TinkerStructures.earthSlimeTree), Optional.empty());
      case SKY -> new TreeGrower(TConstruct.resourceString("sky_slime"), Optional.empty(), Optional.of(TinkerStructures.skySlimeTree), Optional.empty());
      case ENDER -> new TreeGrower(TConstruct.resourceString("ender_slime"), 0.85f, Optional.empty(), Optional.empty(), Optional.of(TinkerStructures.enderSlimeTree), Optional.of(TinkerStructures.enderSlimeTreeTall), Optional.empty(), Optional.empty());
      case BLOOD -> new TreeGrower(TConstruct.resourceString("blood_slime"), Optional.empty(), Optional.of(TinkerStructures.bloodSlimeFungus), Optional.empty());
      case ICHOR -> new TreeGrower(TConstruct.resourceString("ichor_slime"), Optional.empty(), Optional.of(TinkerStructures.ichorSlimeFungus), Optional.empty());
    });
  }
}
