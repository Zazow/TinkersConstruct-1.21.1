package slimeknights.tconstruct.library.tools.capability;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.entity.Entity;
import slimeknights.tconstruct.common.TinkerAttachments;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Data attachment to allow an entity to store modifiers, used on projectiles fired from modifiable items.
 * The attachment type is always registered (via {@link TinkerAttachments}), but the getters only fetch data for entities matching a registered predicate.
 */
public class EntityModifierCapability {
  /** Default instance to use when the entity does not support modifiers */
  public static final EntityModifiers EMPTY = new EntityModifiers() {
    @Override
    public ModifierNBT getModifiers() {
      return ModifierNBT.EMPTY;
    }

    @Override
    public void setModifiers(ModifierNBT nbt) {}

    @Override
    public void addModifiers(ModifierNBT nbt) {}
  };

  private EntityModifierCapability() {}

  /* Static helpers */

  /** List of predicates to check if the entity supports this data */
  private static final List<Predicate<Entity>> ENTITY_PREDICATES = new ArrayList<>();

  /** Gets the modifiers for the entity, or {@link #EMPTY} if the entity does not support modifiers */
  public static EntityModifiers get(Entity entity) {
    if (supportCapability(entity)) {
      return entity.getData(TinkerAttachments.ENTITY_MODIFIERS);
    }
    return EMPTY;
  }

  /** Gets the modifiers for the entity, or {@link #EMPTY} if the entity does not support modifiers */
  public static EntityModifiers getCapability(Entity entity) {
    return get(entity);
  }

  /** Gets the data or an empty instance if missing */
  public static ModifierNBT getOrEmpty(Entity entity) {
    return get(entity).getModifiers();
  }

  /** Checks if the given entity supports this data */
  public static boolean supportCapability(Entity entity) {
    for (Predicate<Entity> entityPredicate : ENTITY_PREDICATES) {
      if (entityPredicate.test(entity)) {
        return true;
      }
    }
    return false;
  }

  /** Registers a predicate of entites that need this data */
  public static void registerEntityPredicate(Predicate<Entity> predicate) {
    ENTITY_PREDICATES.add(predicate);
  }

  /** Mutable modifier store used as the attachment value */
  public static class EntityModifiersData implements EntityModifiers {
    @Getter @Setter
    private ModifierNBT modifiers = ModifierNBT.EMPTY;
  }

  /** Interface for callers to use */
  public interface EntityModifiers {
    /** Gets the stored modifiers */
    ModifierNBT getModifiers();

    /** Sets the stored modifiers */
    void setModifiers(ModifierNBT nbt);

    /** Adds additional modifiers to the stored modifiers */
    default void addModifiers(ModifierNBT nbt) {
      ModifierNBT existing = getModifiers();
      if (existing.isEmpty()) {
        setModifiers(nbt);
      } else {
        setModifiers(ModifierNBT.builder().add(existing).add(nbt).build());
      }
    }
  }
}
