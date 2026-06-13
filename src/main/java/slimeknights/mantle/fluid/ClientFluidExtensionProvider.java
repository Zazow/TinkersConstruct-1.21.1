package slimeknights.mantle.fluid;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/**
 * Implemented by {@link net.neoforged.neoforge.fluids.FluidType}s that supply their own client
 * extension. NeoForge 1.21 removed {@code FluidType#initializeClient}; types implementing this are
 * picked up and registered on {@code RegisterClientExtensionsEvent} instead.
 */
public interface ClientFluidExtensionProvider {
  /** Creates the client extension for this fluid type */
  IClientFluidTypeExtensions getClientFluidExtension();
}
