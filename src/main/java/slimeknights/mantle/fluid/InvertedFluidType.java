package slimeknights.mantle.fluid;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import slimeknights.mantle.fluid.texture.ClientInvertedFluidType;

/** Fluid type adding an extra flipped texture for the in world block */
public class InvertedFluidType extends FluidType implements ClientFluidExtensionProvider {
  public InvertedFluidType(Properties properties) {
    super(properties);
  }

  @Override
  public IClientFluidTypeExtensions getClientFluidExtension() {
    return new ClientInvertedFluidType(this);
  }
}
