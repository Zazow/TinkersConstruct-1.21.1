package slimeknights.mantle.registration.object;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Port shim: NeoForge replaced Forge's RegistryObject with DeferredHolder.
 * Wrapping keeps the hundreds of call sites (get/getId/getKey) source compatible.
 */
public class RegistryObject<T> implements Supplier<T> {
  private final DeferredHolder<? super T, T> holder;

  private RegistryObject(DeferredHolder<? super T, T> holder) {
    this.holder = holder;
  }

  public static <R, T extends R> RegistryObject<T> of(DeferredHolder<R, T> holder) {
    return new RegistryObject<>(holder);
  }

  public static <R, T extends R> RegistryObject<T> create(ResourceLocation id, ResourceKey<? extends Registry<R>> registry) {
    return new RegistryObject<>(DeferredHolder.create(registry, id));
  }

  @Override
  public T get() {
    return holder.get();
  }

  public ResourceLocation getId() {
    return holder.getId();
  }

  @SuppressWarnings("unchecked")
  public ResourceKey<T> getKey() {
    return (ResourceKey<T>) holder.getKey();
  }

  public boolean isPresent() {
    return holder.isBound();
  }

  public void ifPresent(Consumer<? super T> consumer) {
    if (isPresent()) {
      consumer.accept(get());
    }
  }

  public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
    return isPresent() ? Optional.ofNullable(mapper.apply(get())) : Optional.empty();
  }

  @SuppressWarnings("unchecked")
  public Holder<T> getHolder() {
    return (Holder<T>) holder;
  }
}
