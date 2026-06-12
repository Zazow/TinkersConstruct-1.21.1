package slimeknights.tconstruct.library.utils;

import com.google.common.collect.HashBiMap;
import com.google.common.collect.BiMap;
import com.google.common.collect.Maps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.ResourceColorManager;
import slimeknights.mantle.data.listener.ISafeManagerReloadListener;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Harvest level display names, and replacement for the removed {@code TierSortingRegistry} in 1.21.
 * Tiers are sorted by registration order, with the vanilla tiers pre-registered in the standard order.
 */
public class HarvestTiers {
  private HarvestTiers() {}

  /** Name to tier mapping, insertion order determines sort order */
  private static final BiMap<ResourceLocation,Tier> TIERS = HashBiMap.create();
  /** Sorted view of registered tiers */
  private static final List<Tier> SORTED = new ArrayList<>();
  private static final ResourceLocation UNKNOWN_NAME = TConstruct.getResource("unknown");
  static {
    register(ResourceLocation.withDefaultNamespace("wood"), Tiers.WOOD);
    register(ResourceLocation.withDefaultNamespace("gold"), Tiers.GOLD);
    register(ResourceLocation.withDefaultNamespace("stone"), Tiers.STONE);
    register(ResourceLocation.withDefaultNamespace("iron"), Tiers.IRON);
    register(ResourceLocation.withDefaultNamespace("diamond"), Tiers.DIAMOND);
    register(ResourceLocation.withDefaultNamespace("netherite"), Tiers.NETHERITE);
  }

  /** Cache of name for each tier */
  private static final Map<Tier, Component> harvestLevelNames = Maps.newHashMap();
  /** Listener to clear name cache so we get new colors */
  public static final ISafeManagerReloadListener RELOAD_LISTENER = manager -> harvestLevelNames.clear();

  /** Registers a named tier. Tiers registered later sort higher than earlier ones beyond the vanilla tiers. */
  public static synchronized void register(ResourceLocation name, Tier tier) {
    if (TIERS.putIfAbsent(name, tier) == null) {
      SORTED.add(tier);
    }
  }

  /** Gets the name for a tier, or {@code tconstruct:unknown} if unregistered */
  public static ResourceLocation getTierName(Tier tier) {
    ResourceLocation name = TIERS.inverse().get(tier);
    return name == null ? UNKNOWN_NAME : name;
  }

  /** Gets a tier by name, or null if unregistered */
  @Nullable
  public static Tier byName(ResourceLocation name) {
    return TIERS.get(name);
  }

  /** Gets the list of tiers in sorted order */
  public static List<Tier> getSortedTiers() {
    return Collections.unmodifiableList(SORTED);
  }

  /** Checks if the given tier is sufficient for drops of the given state, replacement for the removed tier sorting registry check */
  public static boolean isCorrectTierForDrops(Tier tier, BlockState state) {
    return !state.is(tier.getIncorrectBlocksForDrops());
  }

  /** Makes a translation key for the given name */
  private static MutableComponent makeLevelKey(Tier tier) {
    String key = Util.makeTranslationKey("harvest_tier", getTierName(tier));
    TextColor color = ResourceColorManager.getTextColor(key);
    return TConstruct.makeTranslation("stat", key).withStyle(style -> style.withColor(color));
  }

  /**
   * Gets the harvest level name for the given level number
   * @param tier  Tier
   * @return  Level name
   */
  public static Component getName(Tier tier) {
    return harvestLevelNames.computeIfAbsent(tier, n -> makeLevelKey(tier));
  }

  /** Gets the larger of two tiers */
  public static Tier max(Tier a, Tier b) {
    List<Tier> sorted = getSortedTiers();
    // note indexOf returns -1 if the tier is missing, so the larger of an unsorted tier and a sorted one is the sorted one
    if (sorted.indexOf(b) > sorted.indexOf(a)) {
      return b;
    }
    return a;
  }

  /** Gets the smaller of two tiers */
  public static Tier min(Tier a, Tier b) {
    List<Tier> sorted = getSortedTiers();
    // note indexOf returns -1 if the tier is missing, so the smaller of an unsorted tier and a sorted one is the unsorted one
    if (sorted.indexOf(b) < sorted.indexOf(a)) {
      return b;
    }
    return a;
  }

  /** Gets the smallest tier in the sorting registry */
  public static Tier minTier() {
    List<Tier> sortedTiers = getSortedTiers();
    if (sortedTiers.isEmpty()) {
      TConstruct.LOG.error("No sorted tiers exist, this should not happen");
      return Tiers.WOOD;
    }
    return sortedTiers.get(0);
  }
}
