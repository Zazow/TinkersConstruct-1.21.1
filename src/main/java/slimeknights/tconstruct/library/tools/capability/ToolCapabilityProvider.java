package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.common.util.Lazy;
import slimeknights.mantle.util.LazyOptional;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/** Capability provider logic for tool stacks, returns the proper cap for the tool. Since 1.21 this is queried through item capability registration rather than being attached to the stack. */
public class ToolCapabilityProvider {
  private static final List<BiFunction<ItemStack,Supplier<? extends IToolStackView>,IToolCapabilityProvider>> PROVIDER_CONSTRUCTORS = new ArrayList<>();

  private ToolCapabilityProvider() {}

  /**
   * Queries all registered tool capability providers for the given capability.
   * Intended to be used as the lookup behind registered item capabilities on modifiable items.
   */
  @Nullable
  public static <T> T getCapability(ItemStack stack, ItemCapability<T,?> cap) {
    Lazy<ToolStack> tool = Lazy.of(() -> ToolStack.from(stack));
    for (BiFunction<ItemStack,Supplier<? extends IToolStackView>,IToolCapabilityProvider> constructor : PROVIDER_CONSTRUCTORS) {
      IToolCapabilityProvider provider = constructor.apply(stack, tool);
      if (provider != null) {
        LazyOptional<T> optional = provider.getCapability(tool.get(), cap);
        if (optional.isPresent()) {
          return optional.orElse(null);
        }
      }
    }
    return null;
  }

  /** Registers a tool capability provider constructor. Every capability query will call this constructor to create your provider.
   * Is it valid for this constructor to return null, just note that it will not be called a second time if the tools state changes. Thus you should avoid conditioning on anything other than item type */
  public static void register(BiFunction<ItemStack,Supplier<? extends IToolStackView>,IToolCapabilityProvider> constructor) {
    PROVIDER_CONSTRUCTORS.add(constructor);
  }

  /** Interface to get a capability on a tool */
  @FunctionalInterface
  public interface IToolCapabilityProvider {
    /** Gets a capability on the given tool */
    <T> LazyOptional<T> getCapability(IToolStackView tool, ItemCapability<T,?> cap);

    /** Called to clear the cache of the provider */
    default void clearCache() {}
  }
}
