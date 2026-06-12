package slimeknights.tconstruct.library.tools.item.armor;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

/** Armor material that returns 0 for stats, since we bypass all the usages. Since 1.21 armor materials are records, so this is just a factory. */
public class DummyArmorMaterial {
  private DummyArmorMaterial() {}

  /** Creates a direct holder for a dummy armor material with the given ID and equip sound */
  public static Holder<ArmorMaterial> createHolder(ResourceLocation id, SoundEvent equipSound) {
    return Holder.direct(new ArmorMaterial(Map.of(), 0, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(equipSound), () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(id)), 0, 0));
  }
}
