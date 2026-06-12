package slimeknights.tconstruct.plugin.jei.material;

import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.tconstruct.library.recipe.material.ShapelessMaterialsRecipe;

/**
 * Logic to show {@link ShapelessMaterialsRecipe} in JEI.
 * @deprecated use {@link MaterialsCraftingExtension#SHAPELESS}
 */
@Deprecated(forRemoval = true)
public class ShapelessMaterialsExtension extends MaterialsCraftingExtension<ShapelessMaterialsRecipe> {
  /** Singleton instance */
  public static final ShapelessMaterialsExtension INSTANCE = new ShapelessMaterialsExtension();

  private ShapelessMaterialsExtension() {}

  @Override
  protected int[] getMaterialSlots(ShapelessMaterialsRecipe recipe, Ingredient firstPart) {
    return new int[] {0};
  }
}
