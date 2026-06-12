package slimeknights.tconstruct.library.data.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;

/** Helper to add NBT to vanilla recipe results. Since 1.21 this applies the tag as custom data components on the result stack. */
public class CraftingNBTWrapper {
  private CraftingNBTWrapper() {}

  /** Creates a wrapped consumer, renaming the recipe result via the custom name component */
  public static RecipeOutput wrapName(RecipeOutput base, net.minecraft.network.chat.Component name) {
    return new RecipeOutput() {
      @Override
      public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
        if (recipe instanceof ShapedRecipe shaped) {
          ItemStack result = shaped.getResultItem(null).copy();
          result.set(DataComponents.CUSTOM_NAME, name);
          recipe = new ShapedRecipe(shaped.getGroup(), shaped.category(), shaped.pattern, result, shaped.showNotification());
        } else if (recipe instanceof ShapelessRecipe shapeless) {
          ItemStack result = shapeless.getResultItem(null).copy();
          result.set(DataComponents.CUSTOM_NAME, name);
          recipe = new ShapelessRecipe(shapeless.getGroup(), shapeless.category(), result, shapeless.getIngredients());
        } else {
          TConstruct.LOG.error("Cannot rename result of recipe {} of type {}", id, recipe.getClass().getName());
        }
        base.accept(id, recipe, advancement, conditions);
      }

      @Override
      public Advancement.Builder advancement() {
        return base.advancement();
      }
    };
  }

  /** Creates a wrapped consumer, adding the given NBT to the recipe result */
  public static RecipeOutput wrap(RecipeOutput base, CompoundTag nbt) {
    return new RecipeOutput() {
      @Override
      public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
        if (recipe instanceof ShapedRecipe shaped) {
          ItemStack result = shaped.getResultItem(null).copy();
          CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.merge(nbt));
          recipe = new ShapedRecipe(shaped.getGroup(), shaped.category(), shaped.pattern, result, shaped.showNotification());
        } else if (recipe instanceof ShapelessRecipe shapeless) {
          ItemStack result = shapeless.getResultItem(null).copy();
          CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.merge(nbt));
          recipe = new ShapelessRecipe(shapeless.getGroup(), shapeless.category(), result, shapeless.getIngredients());
        } else {
          TConstruct.LOG.error("Cannot add NBT to recipe {} of type {}", id, recipe.getClass().getName());
        }
        base.accept(id, recipe, advancement, conditions);
      }

      @Override
      public Advancement.Builder advancement() {
        return base.advancement();
      }
    };
  }
}
