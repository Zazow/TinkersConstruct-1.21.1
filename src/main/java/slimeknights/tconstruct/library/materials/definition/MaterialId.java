package slimeknights.tconstruct.library.materials.definition;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.utils.IdParser;
import slimeknights.tconstruct.library.utils.ResourceId;

import javax.annotation.Nullable;

/**
 * This is just a copy of ResourceLocation for type safety in material JSON.
 * Unlike other typed IDs this does not extend {@link ResourceId} as {@link MaterialVariantId#getId()} requires a
 * conflicting return type for {@code getId()}; use {@link #location()} to convert to a plain resource location.
 */
public final class MaterialId implements MaterialVariantId, Comparable<MaterialId> {
  public static final IdParser<MaterialId> PARSER = new IdParser<>(MaterialId::new, "Material");

  private final ResourceLocation location;

  public MaterialId(String resourceName) {
    this.location = ResourceLocation.parse(resourceName);
  }

  public MaterialId(String namespaceIn, String pathIn) {
    this.location = ResourceLocation.fromNamespaceAndPath(namespaceIn, pathIn);
  }

  public MaterialId(ResourceLocation location) {
    this.location = location;
  }

  /** Gets this ID as a plain resource location */
  public ResourceLocation location() {
    return location;
  }

  public String getNamespace() {
    return location.getNamespace();
  }

  public String getPath() {
    return location.getPath();
  }

  /** Checks if this ID matches the given material */
  public boolean matches(IMaterial material) {
    return this.equals(material.getIdentifier());
  }

  /** Checks if this ID matches the given stack */
  public boolean matches(ItemStack stack) {
    return !stack.isEmpty() && this.equals(IMaterialItem.getMaterialFromStack(stack));
  }

  @Override
  public MaterialId getId() {
    return this;
  }

  @Override
  public String getVariant() {
    return "";
  }

  @Override
  public boolean hasVariant() {
    return false;
  }

  @Override
  public ResourceLocation getLocation(char separator) {
    return location;
  }

  @Override
  public String getSuffix() {
    return getNamespace() + '_' + getPath();
  }

  @Override
  public boolean matchesVariant(MaterialVariantId other) {
    return this.equals(other.getId());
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
    if (obj instanceof MaterialId other) {
      return location.equals(other.location);
    }
    // intentionally asymmetric for migration, see ResourceId
    return obj instanceof ResourceLocation other && location.equals(other);
  }

  @Override
  public int hashCode() {
    return location.hashCode();
  }

  @Override
  public int compareTo(MaterialId other) {
    return location.compareTo(other.location);
  }


  /* Helpers */

  /** {@return Material ID, or null if invalid} */
  @Nullable
  public static MaterialId tryParse(String string) {
    ResourceLocation location = ResourceLocation.tryParse(string);
    return location == null ? null : new MaterialId(location);
  }

  /** {@return Material ID, or null if invalid} */
  @Nullable
  public static MaterialId tryBuild(String namespace, String path) {
    ResourceLocation location = ResourceLocation.tryBuild(namespace, path);
    return location == null ? null : new MaterialId(location);
  }
}
