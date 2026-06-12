package slimeknights.tconstruct.library;

import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * Custom transform types used for tinkers item rendering.
 * Values are created through NeoForge's enum extension system, see META-INF/enumextensions.json.
 */
public class TinkerItemDisplays {
  private TinkerItemDisplays() {}

  public static void init() {}

  public static final EnumProxy<ItemDisplayContext> MELTER_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:melter", (String) null);
  public static final EnumProxy<ItemDisplayContext> TABLE_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:table", (String) null);
  public static final EnumProxy<ItemDisplayContext> CASTING_TABLE_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:casting_table", "FIXED");
  public static final EnumProxy<ItemDisplayContext> CASTING_BASIN_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:casting_basin", (String) null);
  public static final EnumProxy<ItemDisplayContext> FLUID_CANNON_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:fluid_cannon", "FIXED");
  public static final EnumProxy<ItemDisplayContext> THROWN_PROXY = new EnumProxy<>(ItemDisplayContext.class, -1, "tconstruct:thrown", "FIXED");

  /** Used by the melter and smeltery for display of items its melting */
  public static final ItemDisplayContext MELTER = MELTER_PROXY.getValue();
  /** Used by the part builder, crafting station, tinkers station, and tinker anvil */
  public static final ItemDisplayContext TABLE = TABLE_PROXY.getValue();
  /** Used by the casting table for item rendering */
  public static final ItemDisplayContext CASTING_TABLE = CASTING_TABLE_PROXY.getValue();
  /** Used by the casting basin for item rendering */
  public static final ItemDisplayContext CASTING_BASIN = CASTING_BASIN_PROXY.getValue();
  /** Used by the fluid cannon for display of the item in front */
  public static final ItemDisplayContext FLUID_CANNON = FLUID_CANNON_PROXY.getValue();
  /** Used by throwing to allow adjusting the tool position */
  public static final ItemDisplayContext THROWN = THROWN_PROXY.getValue();
}
