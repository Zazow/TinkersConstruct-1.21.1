package slimeknights.mantle.data.loadable.common;

import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.mapping.EnumMapLoadable;
import slimeknights.mantle.data.loadable.primitive.ResourceLocationLoadable;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Special loadable for display contexts. The display context registry was removed with NeoForge's
 * switch to enum extensions, so contexts are keyed by their serialized name (vanilla names are
 * treated as the minecraft namespace) and sent over network by enum index.
 */
public enum DisplayContextLoadable implements ResourceLocationLoadable<ItemDisplayContext> {
  INSTANCE;

  private static final Map<ResourceLocation, ItemDisplayContext> BY_NAME = Stream.of(ItemDisplayContext.values())
    .collect(Collectors.toMap(context -> parseName(context.getSerializedName()), Function.identity()));

  private static ResourceLocation parseName(String name) {
    return name.contains(":") ? ResourceLocation.parse(name) : ResourceLocation.withDefaultNamespace(name);
  }

  @Override
  public ItemDisplayContext fromKey(ResourceLocation name, String key, TypedMap context) {
    ItemDisplayContext value = BY_NAME.get(name);
    if (value != null) {
      return value;
    }
    throw new JsonSyntaxException("Unable to parse " + key + " as there is no ItemDisplayContext with ID " + name);
  }

  @Override
  public ResourceLocation getKey(ItemDisplayContext object) {
    return parseName(object.getSerializedName());
  }

  @Override
  public ItemDisplayContext decode(FriendlyByteBuf buffer, TypedMap context) {
    return ItemDisplayContext.BY_ID.apply(buffer.readVarInt());
  }

  @Override
  public void encode(FriendlyByteBuf buffer, ItemDisplayContext value) {
    buffer.writeVarInt(value.getId());
  }

  @Override
  public <V> Loadable<Map<ItemDisplayContext,V>> mapWithValues(Loadable<V> valueLoadable, int minSize) {
    return new EnumMapLoadable<>(ItemDisplayContext.class, this, valueLoadable, minSize);
  }
}
