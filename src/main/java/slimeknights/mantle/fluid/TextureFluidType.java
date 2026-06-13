package slimeknights.mantle.fluid;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import slimeknights.mantle.fluid.texture.ClientTextureFluidType;

/**
 * Fluid type whose color and textures are determined by the model.
 * Client extension is registered via {@code RegisterClientExtensionsEvent}, see {@link ClientFluidExtensionProvider}.
 */
public class TextureFluidType extends FluidType implements ClientFluidExtensionProvider {
  public TextureFluidType(Properties properties) {
    super(properties);
  }

  @Override
  public IClientFluidTypeExtensions getClientFluidExtension() {
    return new ClientTextureFluidType(this);
  }
}
