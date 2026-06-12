package slimeknights.mantle.data.predicate.entity;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;

/**
 * Port shim: vanilla removed {@code net.minecraft.world.entity.MobType} in 1.20.5.
 * Matching is now backed by entity type tags where an equivalent exists.
 */
public class MobType {
  public static final MobType UNDEFINED = new MobType(null);
  public static final MobType UNDEAD = new MobType(EntityTypeTags.UNDEAD);
  public static final MobType ARTHROPOD = new MobType(EntityTypeTags.ARTHROPOD);
  public static final MobType ILLAGER = new MobType(EntityTypeTags.ILLAGER);
  public static final MobType WATER = new MobType(EntityTypeTags.AQUATIC);

  @Nullable
  private final TagKey<EntityType<?>> tag;

  public MobType(@Nullable TagKey<EntityType<?>> tag) {
    this.tag = tag;
  }

  /** Checks if the given entity type matches this mob type */
  public boolean matches(EntityType<?> type) {
    return tag != null && type.is(tag);
  }
}
