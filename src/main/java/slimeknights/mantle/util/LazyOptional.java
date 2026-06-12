package slimeknights.mantle.util;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Port shim: NeoForge removed Forge's LazyOptional with the capability rewrite.
 * This preserves the call-site API; capability lookups now wrap nullable results.
 */
public class LazyOptional<T> {
  private static final LazyOptional<Void> EMPTY = new LazyOptional<>(null);

  @Nullable
  private final Supplier<T> supplier;
  private boolean cached = false;
  @Nullable
  private T value;

  private LazyOptional(@Nullable Supplier<T> supplier) {
    this.supplier = supplier;
  }

  public static <T> LazyOptional<T> of(@Nullable Supplier<T> supplier) {
    return supplier == null ? empty() : new LazyOptional<>(supplier);
  }

  /** Wraps a possibly-null instance, the common bridge from NeoForge capability lookups */
  public static <T> LazyOptional<T> ofNullable(@Nullable T instance) {
    return instance == null ? empty() : new LazyOptional<>(() -> instance);
  }

  @SuppressWarnings("unchecked")
  public static <T> LazyOptional<T> empty() {
    return (LazyOptional<T>) EMPTY;
  }

  @Nullable
  private T getValue() {
    if (!cached) {
      cached = true;
      value = supplier == null ? null : supplier.get();
    }
    return value;
  }

  public boolean isPresent() {
    return supplier != null && getValue() != null;
  }

  public boolean isEmpty() {
    return !isPresent();
  }

  public void ifPresent(Consumer<? super T> consumer) {
    T val = getValue();
    if (val != null) {
      consumer.accept(val);
    }
  }

  public <U> LazyOptional<U> map(Function<? super T, ? extends U> mapper) {
    return isPresent() ? LazyOptional.of(() -> mapper.apply(getValue())) : empty();
  }

  public <U> Optional<U> lazyMap(Function<? super T, ? extends U> mapper) {
    return isPresent() ? Optional.of(mapper.apply(getValue())) : Optional.empty();
  }

  public LazyOptional<T> filter(Predicate<? super T> predicate) {
    return isPresent() && predicate.test(getValue()) ? this : empty();
  }

  public Optional<T> resolve() {
    return Optional.ofNullable(getValue());
  }

  public T orElse(T other) {
    T val = getValue();
    return val != null ? val : other;
  }

  public T orElseGet(Supplier<? extends T> other) {
    T val = getValue();
    return val != null ? val : other.get();
  }

  public <X extends Throwable> T orElseThrow(Supplier<? extends X> exceptionSupplier) throws X {
    T val = getValue();
    if (val != null) {
      return val;
    }
    throw exceptionSupplier.get();
  }

  @SuppressWarnings("unchecked")
  public <X> LazyOptional<X> cast() {
    return (LazyOptional<X>) this;
  }

  /** Invalidation listeners are meaningless without Forge's capability cache; kept for source compat */
  public void addListener(Consumer<LazyOptional<T>> listener) {}

  public void invalidate() {
    cached = false;
    value = null;
  }
}
