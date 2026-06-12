package slimeknights.mantle.recipe.data;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.conditions.ICondition;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a recipe output wrapper, which adds some extra properties to wrap the result of another recipe.
 * Note that since 1.21 serializer overrides are no longer supported as recipes serialize through their own serializer's codec.
 */
@SuppressWarnings("unused")  // API
public class ConsumerWrapperBuilder {
  private final List<ICondition> conditions = new ArrayList<>();
  @Nullable
  private final ResourceLocation overrideName;

  private ConsumerWrapperBuilder(@Nullable ResourceLocation overrideName) {
    this.overrideName = overrideName;
  }

  /**
   * Creates a wrapper builder with the default serializer
   * @return Default serializer builder
   */
  public static ConsumerWrapperBuilder wrap() {
    return new ConsumerWrapperBuilder(null);
  }

  /**
   * Creates a wrapper builder with a serializer override
   * @param override Serializer override
   * @return Default serializer builder
   * @deprecated serializer overrides no longer function since 1.21, recipes serialize through their own codec
   */
  @Deprecated(forRemoval = true)
  public static ConsumerWrapperBuilder wrap(RecipeSerializer<?> override) {
    return new ConsumerWrapperBuilder(null);
  }

  /**
   * Creates a wrapper builder with a serializer name override
   * @param override Serializer override
   * @return Default serializer builder
   * @deprecated serializer overrides no longer function since 1.21, recipes serialize through their own codec
   */
  @Deprecated(forRemoval = true)
  public static ConsumerWrapperBuilder wrap(ResourceLocation override) {
    return new ConsumerWrapperBuilder(override);
  }

  /**
   * Adds a conditional to the consumer
   * @param condition Condition to add
   * @return Added condition
   */
  @CanIgnoreReturnValue
  public ConsumerWrapperBuilder addCondition(ICondition condition) {
    conditions.add(condition);
    return this;
  }

  /**
   * Builds the output for the wrapper builder
   * @param output Base recipe output
   * @return Built wrapper output
   */
  public RecipeOutput build(RecipeOutput output) {
    if (overrideName != null) {
      Mantle.logger.error("Recipe type override to {} is no longer supported since 1.21, recipe will use its own serializer", overrideName);
    }
    ICondition[] added = conditions.toArray(new ICondition[0]);
    return new RecipeOutput() {
      @Override
      public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... extraConditions) {
        ICondition[] merged = added;
        if (extraConditions.length > 0) {
          merged = new ICondition[added.length + extraConditions.length];
          System.arraycopy(added, 0, merged, 0, added.length);
          System.arraycopy(extraConditions, 0, merged, added.length, extraConditions.length);
        }
        output.accept(id, recipe, advancement, merged);
      }

      @Override
      public Advancement.Builder advancement() {
        return output.advancement();
      }
    };
  }
}
