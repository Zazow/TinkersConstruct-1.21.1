package slimeknights.tconstruct.fluids.util;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.brewing.BrewingRecipe;

/** Recipe for transforming a bottle, mirroring the ingredient of the matching vanilla container brewing recipe */
public class BottleBrewingRecipe extends BrewingRecipe {
  public BottleBrewingRecipe(Ingredient input, Item from, Item to, ItemStack output) {
    super(input, ingredientFor(from, to), output);
  }

  /**
   * Gets the reagent used by the vanilla container mix from {@code from} to {@code to}.
   * The container mix list is no longer statically accessible, so the vanilla pairs are mirrored here.
   */
  private static Ingredient ingredientFor(Item from, Item to) {
    if (from == Items.POTION && to == Items.SPLASH_POTION) {
      return Ingredient.of(Items.GUNPOWDER);
    }
    if (from == Items.SPLASH_POTION && to == Items.LINGERING_POTION) {
      return Ingredient.of(Items.DRAGON_BREATH);
    }
    return Ingredient.EMPTY;
  }
}
