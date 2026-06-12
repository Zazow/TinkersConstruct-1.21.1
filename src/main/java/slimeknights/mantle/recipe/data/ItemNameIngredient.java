package slimeknights.mantle.recipe.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.array.ArrayLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Ingredient for a non-NBT sensitive item from another mod, should never be used outside datagen
 */
public class ItemNameIngredient implements ICustomIngredient {
  /** Loadable for this ingredient */
  public static final RecordLoadable<ItemNameIngredient> LOADABLE = RecordLoadable.create(
    Loadables.RESOURCE_LOCATION.list(ArrayLoadable.COMPACT).requiredField("item", i -> i.names),
    ItemNameIngredient::new);
  /** Ingredient type instance */
  public static final IngredientType<ItemNameIngredient> TYPE = new IngredientType<>(LOADABLE.mapCodec(), LOADABLE.streamCodec());

  private final List<ResourceLocation> names;
  protected ItemNameIngredient(List<ResourceLocation> names) {
    this.names = names;
  }

  /** Creates a new ingredient from a list of names */
  public static Ingredient from(List<ResourceLocation> names) {
    return new ItemNameIngredient(names).toVanilla();
  }

  /** Creates a new ingredient from a list of names */
  public static Ingredient from(ResourceLocation... names) {
    return from(Arrays.asList(names));
  }

  @Override
  public boolean test(ItemStack stack) {
    return names.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
  }

  @Override
  public Stream<ItemStack> getItems() {
    return names.stream()
                .map(BuiltInRegistries.ITEM::getOptional)
                .filter(Optional::isPresent)
                .map(item -> new ItemStack(item.orElseThrow()));
  }

  @Override
  public boolean isSimple() {
    return false;
  }

  @Override
  public IngredientType<?> getType() {
    return TYPE;
  }
}
