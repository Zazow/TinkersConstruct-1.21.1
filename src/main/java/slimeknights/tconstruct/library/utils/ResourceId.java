package slimeknights.tconstruct.library.utils;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.function.BiFunction;

/**
 * Helper for type safe IDs. Formerly extended {@link ResourceLocation}, but that class is final as
 * of 1.21, so this wraps instead.
 *
 * <p>Equality is intentionally asymmetric for migration: a ResourceId equals both other ResourceIds
 * and plain {@link ResourceLocation}s with the same namespace and path, and hashes like a
 * ResourceLocation. That keeps {@code Map<ResourceLocation, V>} lookups using a ResourceId query
 * working as they did when this was a subclass. The reverse direction (querying a ResourceId-keyed
 * map with a plain ResourceLocation) no longer matches; use {@link #getId()} at such boundaries.
 * @see IdParser
 */
public abstract class ResourceId implements Comparable<ResourceId>, slimeknights.mantle.registration.object.IdAwareObject {
  /** Marker for the legacy validation-skipping constructor */
  protected static final class Dummy {}

  private final ResourceLocation location;

  protected ResourceId(String namespace, String path, @Nullable Dummy dummy) {
    this.location = ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public ResourceId(ResourceLocation location) {
    this.location = location;
  }

  public ResourceId(String namespace, String path) {
    this.location = ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public ResourceId(String location) {
    this.location = ResourceLocation.parse(location);
  }

  /** Gets this ID as a plain resource location */
  public ResourceLocation getId() {
    return location;
  }

  /** Gets this ID as a plain resource location. Alias for {@link #getId()} for types where getId has another meaning. */
  public ResourceLocation location() {
    return location;
  }

  public String getNamespace() {
    return location.getNamespace();
  }

  public String getPath() {
    return location.getPath();
  }

  /* Returning plain locations from with* matches the old behavior, there is little use extending an ID */

  public ResourceLocation withPath(String path) {
    return location.withPath(path);
  }

  public ResourceLocation withPrefix(String prefix) {
    return location.withPrefix(prefix);
  }

  public ResourceLocation withSuffix(String suffix) {
    return location.withSuffix(suffix);
  }

  @Override
  public String toString() {
    return location.toString();
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (obj instanceof ResourceId other) {
      return location.equals(other.location);
    }
    return obj instanceof ResourceLocation other && location.equals(other);
  }

  @Override
  public int hashCode() {
    return location.hashCode();
  }

  @Override
  public int compareTo(ResourceId other) {
    return location.compareTo(other.location);
  }


  /* Helpers for static constructors */

  /**
   * Creates a new ID from the given string
   * @param string  String
   * @return  ID, or null if invalid
   */
  @Nullable
  protected static <T extends ResourceId> T tryParse(String string, BiFunction<String,String,T> constructor) {
    ResourceLocation location = ResourceLocation.tryParse(string);
    return location == null ? null : constructor.apply(location.getNamespace(), location.getPath());
  }

  /**
   * Creates a new ID from the given namespace and path
   * @param namespace  Namespace
   * @param path       Path
   * @return  ID, or null if invalid
   */
  @Nullable
  protected static <T extends ResourceId> T tryBuild(String namespace, String path, BiFunction<String,String,T> constructor) {
    ResourceLocation location = ResourceLocation.tryBuild(namespace, path);
    return location == null ? null : constructor.apply(namespace, path);
  }
}
