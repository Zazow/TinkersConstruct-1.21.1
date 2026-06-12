package slimeknights.tconstruct.common.registration;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredRegister;
import slimeknights.tconstruct.TConstruct;

import java.util.function.Supplier;

/**
 * Data component types for the port. Tool data keeps the legacy 1.20.1 NBT format verbatim inside
 * a single component; ToolStack and friends read and write that tag exactly as they used to.
 */
public class TinkerDataComponents {
  private TinkerDataComponents() {}

  public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TConstruct.MOD_ID);

  /**
   * Holds the legacy tool NBT: materials, stats, multipliers, upgrades, modifiers, persistent and
   * volatile mod data, damage, and broken state.
   * Mutable-tag warning: ToolStack mutates the contained tag in place after binding a private copy
   * to the stack, so the component value must never be shared between stacks. {@code ToolStack.from}
   * enforces that by copy-on-bind.
   */
  public static final Supplier<DataComponentType<CompoundTag>> TOOL_DATA = DATA_COMPONENTS.registerComponentType(
    "tool_data", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.TRUSTED_COMPOUND_TAG));

  /**
   * Fluid contained in a fluid container item (tank items, lanterns, copper cans).
   * Always stored relative to a single item; stack-size scaling happens in the fluid handlers.
   */
  public static final Supplier<DataComponentType<SimpleFluidContent>> FLUID_CONTENT = DATA_COMPONENTS.registerComponentType(
    "fluid_content", builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

  public static void register(IEventBus bus) {
    DATA_COMPONENTS.register(bus);
  }
}
