package slimeknights.tconstruct.test;

import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import slimeknights.tconstruct.common.registration.TinkerDataComponents;

import javax.annotation.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.ToolDefinitionData;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.nbt.DummyToolStack;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.MultiplierNBT;
import slimeknights.tconstruct.library.tools.nbt.StatsNBT;
import slimeknights.tconstruct.library.tools.stat.INumericToolStat;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import java.util.List;

/** Helpers for running tests */
public class TestHelper {
  private TestHelper() {}

  /** Registers a test entry into a (possibly frozen) builtin registry */
  public static <T> T register(Registry<? super T> registry, ResourceLocation id, T value) {
    ((MappedRegistry<? super T>)registry).unfreeze();
    Registry.register(registry, id, value);
    return value;
  }

  /** Gets the tool data tag from a stack, the 1.21 replacement for {@code ItemStack#getTag} on tools */
  @Nullable
  public static CompoundTag getToolData(ItemStack stack) {
    return stack.get(TinkerDataComponents.TOOL_DATA.get());
  }

  /** Gets or creates the tool data tag on a stack, the 1.21 replacement for {@code ItemStack#getOrCreateTag} on tools */
  public static CompoundTag getOrCreateToolData(ItemStack stack) {
    CompoundTag tag = stack.get(TinkerDataComponents.TOOL_DATA.get());
    if (tag == null) {
      tag = new CompoundTag();
      stack.set(TinkerDataComponents.TOOL_DATA.get(), tag);
    }
    return tag;
  }

  /** Helper to fetch traits from the trait hook */
  public static List<ModifierEntry> getTraits(ToolDefinitionData data) {
    ModifierNBT.Builder builder = ModifierNBT.builder();
    data.getHook(ToolHooks.TOOL_TRAITS).addTraits(ToolDefinition.EMPTY, MaterialNBT.EMPTY, builder);
    return builder.build().getModifiers();
  }

  public record ToolDefinitionStats(StatsNBT base, MultiplierNBT multipliers) {}

  /** Computes the stats for the given tool */
  public static ToolDefinitionStats buildStats(ToolDefinitionData data) {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    data.getHook(ToolHooks.TOOL_STATS).addToolStats(new DummyToolStack(Items.AIR, ModifierNBT.EMPTY, new ModDataNBT()), builder);
    MultiplierNBT multipliers = builder.buildMultipliers();
    // cancel out multipliers on the base stats, as people expect base stats to be comparable to be usable in the modifier stats builder
    for (INumericToolStat<?> stat : multipliers.getContainedStats()) {
      stat.multiply(builder, 1 / multipliers.get(stat));
    }
    return new ToolDefinitionStats(builder.build(), multipliers);
  }
}
