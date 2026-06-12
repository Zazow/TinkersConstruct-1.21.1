package slimeknights.mantle.registration;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.block.entity.MantleHangingSignBlockEntity;
import slimeknights.mantle.block.entity.MantleSignBlockEntity;
import slimeknights.mantle.registration.object.RegistryObject;

/**
 * Various objects registered under Mantle
 */
@SuppressWarnings("unchecked")
public class MantleRegistrations {
  private MantleRegistrations() {}

  /** Sign block entity, only registered if a mod registers a sign block */
  public static final RegistryObject<BlockEntityType<MantleSignBlockEntity>> SIGN = (RegistryObject<BlockEntityType<MantleSignBlockEntity>>)(RegistryObject<?>)RegistryObject.create(Mantle.getResource("sign"), Registries.BLOCK_ENTITY_TYPE);

  /** Hanging sign block entity, only registered if a mod registers a hanging sign block */
  public static final RegistryObject<BlockEntityType<MantleHangingSignBlockEntity>> HANGING_SIGN = (RegistryObject<BlockEntityType<MantleHangingSignBlockEntity>>)(RegistryObject<?>)RegistryObject.create(Mantle.getResource("hanging_sign"), Registries.BLOCK_ENTITY_TYPE);
}
