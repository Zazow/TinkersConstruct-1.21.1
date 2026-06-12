package slimeknights.tconstruct.common;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability.EntityModifiersData;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.tools.logic.EquipmentChangeWatcher.PlayerLastEquipment;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** Data attachment types used by Tinkers, replacing the old Forge entity capabilities */
public class TinkerAttachments {
  private TinkerAttachments() {}

  public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TConstruct.MOD_ID);

  /** Transient modifier data on living entities, see {@link TinkerDataCapability} */
  public static final Supplier<AttachmentType<TinkerDataCapability.Holder>> TINKER_DATA = ATTACHMENT_TYPES.register("modifier_data", () -> AttachmentType.builder(TinkerDataCapability.Holder::new).build());

  /** Persistent NBT on entities, see {@link PersistentDataCapability} */
  public static final Supplier<AttachmentType<ModDataNBT>> PERSISTENT_DATA = ATTACHMENT_TYPES.register("persistent_data", () -> AttachmentType.builder(ModDataNBT::new).serialize(new IAttachmentSerializer<CompoundTag,ModDataNBT>() {
    @Override
    public ModDataNBT read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
      return ModDataNBT.readFromNBT(tag);
    }

    @Nullable
    @Override
    public CompoundTag write(ModDataNBT attachment, HolderLookup.Provider provider) {
      CompoundTag tag = attachment.getCopy();
      return tag.isEmpty() ? null : tag;
    }
  }).copyOnDeath().build());

  /** Modifiers on arbitrary entities (mostly projectiles), see {@link EntityModifierCapability} */
  public static final Supplier<AttachmentType<EntityModifiersData>> ENTITY_MODIFIERS = ATTACHMENT_TYPES.register("modifiers", () -> AttachmentType.builder(EntityModifiersData::new).serialize(new IAttachmentSerializer<ListTag,EntityModifiersData>() {
    @Override
    public EntityModifiersData read(IAttachmentHolder holder, ListTag tag, HolderLookup.Provider provider) {
      EntityModifiersData data = new EntityModifiersData();
      data.setModifiers(ModifierNBT.readFromNBT(tag));
      return data;
    }

    @Nullable
    @Override
    public ListTag write(EntityModifiersData attachment, HolderLookup.Provider provider) {
      ModifierNBT modifiers = attachment.getModifiers();
      return modifiers.isEmpty() ? null : modifiers.serializeToNBT();
    }
  }).build());

  /** Client side tracker for the player's last equipment, see {@link slimeknights.tconstruct.tools.logic.EquipmentChangeWatcher} */
  public static final Supplier<AttachmentType<PlayerLastEquipment>> LAST_EQUIPMENT = ATTACHMENT_TYPES.register("last_equipment", () -> AttachmentType.builder(PlayerLastEquipment::new).build());
}
