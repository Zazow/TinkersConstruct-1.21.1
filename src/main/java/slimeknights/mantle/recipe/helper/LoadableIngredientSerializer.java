package slimeknights.mantle.recipe.helper;

import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

/** Helpers for creating ingredient types from loadables */
public class LoadableIngredientSerializer {
  private LoadableIngredientSerializer() {}

  /** Creates an ingredient type from the given loadable */
  public static <T extends ICustomIngredient> IngredientType<T> type(RecordLoadable<T> loadable) {
    return new IngredientType<>(loadable.mapCodec(), loadable.streamCodec());
  }
}
