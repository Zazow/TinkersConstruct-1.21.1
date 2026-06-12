package slimeknights.tconstruct.tools.recipe.severing;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.recipe.data.AbstractRecipeBuilder;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipe;

/** Builder for severing recipes that have only the base chance and looting bonus as fields */
@Setter
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "severing")
public class SpecialSeveringRecipeBuilder extends AbstractRecipeBuilder<SpecialSeveringRecipeBuilder> {
  private final Factory factory;
  private float baseChance = 0.05f;
  private float lootingBonus = 0.01f;

  /** Doubles the drop chances for this rare mob */
  public SpecialSeveringRecipeBuilder rareMob() {
    baseChance = 0.1f;
    lootingBonus = 0.02f;
    return this;
  }

  @Override
  public void save(RecipeOutput consumer) {
    throw new UnsupportedOperationException("Special severing recipes must specify a recipe ID");
  }

  @Override
  public void save(RecipeOutput consumer, ResourceLocation id) {
    saveRecipe(consumer, id, factory.create(id, baseChance, lootingBonus), null);
  }

  /** Constructor for a special severing recipe */
  @FunctionalInterface
  public interface Factory {
    SeveringRecipe create(ResourceLocation id, float baseChance, float lootingBonus);
  }
}
