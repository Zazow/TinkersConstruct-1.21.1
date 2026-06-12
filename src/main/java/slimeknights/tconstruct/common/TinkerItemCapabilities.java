package slimeknights.tconstruct.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import slimeknights.tconstruct.library.tools.capability.BlockItemProviderCapability;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.item.IModifiable;

/**
 * Central registration of item capabilities for modifiable items.
 * Replaces the old per stack {@code ICapabilityProvider} attachment from Forge.
 */
public class TinkerItemCapabilities {
  private TinkerItemCapabilities() {}

  /** Registers item capabilities, called from the mod bus */
  public static void register(RegisterCapabilitiesEvent event) {
    // register the tool capability provider lookup for every modifiable item
    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof IModifiable) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> ToolCapabilityProvider.getCapability(stack, Capabilities.FluidHandler.ITEM), item);
        event.registerItem(Capabilities.ItemHandler.ITEM, (stack, ctx) -> ToolCapabilityProvider.getCapability(stack, Capabilities.ItemHandler.ITEM), item);
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, ctx) -> ToolCapabilityProvider.getCapability(stack, Capabilities.EnergyStorage.ITEM), item);
        event.registerItem(BlockItemProviderCapability.CAPABILITY, (stack, ctx) -> ToolCapabilityProvider.getCapability(stack, BlockItemProviderCapability.CAPABILITY), item);
      }
    }
    // default block item provider for vanilla block items
    BlockItemProviderCapability.register(event);
  }
}
