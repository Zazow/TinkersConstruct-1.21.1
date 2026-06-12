package slimeknights.tconstruct.smeltery.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.TinkerDataComponents;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluid container holding 1 ingot of fluid
 */
public class CopperCanItem extends Item {
  public CopperCanItem(Properties properties) {
    super(properties);
  }

  // fluid handler capability registered in TinkerBlockCapabilities

  @Override
  public boolean hasCraftingRemainingItem(ItemStack stack) {
    return getFluid(stack) != Fluids.EMPTY;
  }

  @Override
  public ItemStack getCraftingRemainingItem(ItemStack stack) {
    if (hasCraftingRemainingItem(stack)) {
      return new ItemStack(this);
    }
    return ItemStack.EMPTY;
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    SimpleFluidContent content = stack.getOrDefault(TinkerDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY);
    if (!content.isEmpty()) {
      FluidStack displayFluid = content.copy();
      displayFluid.setAmount(FluidValues.INGOT);
      MutableComponent text = displayFluid.getDisplayName().plainCopy();
      tooltip.add(Component.translatable(this.getDescriptionId() + ".contents", text).withStyle(ChatFormatting.GRAY));
      if (flag.isAdvanced()) {
        tooltip.add(Component.translatable(TankItem.FLUID_ID, Loadables.FLUID.getKey(content.getFluid())).withStyle(ChatFormatting.DARK_GRAY));
      }
    } else {
      tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
  }

  /** Removes the fluid from the given stack */
  public static void removeFluid(ItemStack stack) {
    stack.remove(TinkerDataComponents.FLUID_CONTENT);
  }

  /** Sets the fluid on the given stack */
  public static ItemStack setFluid(ItemStack stack, Fluid fluid, @Nullable DataComponentPatch fluidComponents) {
    // if empty, try to remove the component, helps with recipes
    if (fluid == Fluids.EMPTY) {
      removeFluid(stack);
    } else {
      FluidStack fluidStack = new FluidStack(BuiltInRegistries.FLUID.wrapAsHolder(fluid), FluidValues.INGOT, fluidComponents == null ? DataComponentPatch.EMPTY : fluidComponents);
      stack.set(TinkerDataComponents.FLUID_CONTENT, SimpleFluidContent.copyOf(fluidStack));
    }
    return stack;
  }

  /** Sets the fluid on the given stack */
  public static ItemStack setFluid(ItemStack stack, FluidStack fluid) {
    return setFluid(stack, fluid.getFluid(), fluid.getComponentsPatch());
  }

  /** Gets the fluid from the given stack */
  public static Fluid getFluid(ItemStack stack) {
    return stack.getOrDefault(TinkerDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY).getFluid();
  }

  /** Gets the fluid content from the given stack, the amount is not meaningful */
  public static SimpleFluidContent getFluidContent(ItemStack stack) {
    return stack.getOrDefault(TinkerDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY);
  }

  /** Adds filled variants of the copper can to the given consumer */
  @SuppressWarnings("deprecation")
  public static void addFilledVariants(Consumer<ItemStack> output) {
    BuiltInRegistries.FLUID.holders().filter(holder -> {
      Fluid fluid = holder.value();
      return fluid.isSource(fluid.defaultFluidState()) && !holder.is(TinkerTags.Fluids.HIDE_IN_CREATIVE_TANKS);
    }).forEachOrdered(holder -> {
      output.accept(CopperCanItem.setFluid(new ItemStack(TinkerSmeltery.copperCan), holder.value(), null));
    });
  }

  /**
   * Gets a string variant name for the given stack
   * @param stack  Stack instance to check
   * @return  String variant name
   */
  public static String getSubtype(ItemStack stack) {
    SimpleFluidContent content = stack.getOrDefault(TinkerDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY);
    if (!content.isEmpty()) {
      return BuiltInRegistries.FLUID.getKey(content.getFluid()).toString();
    }
    return "";
  }
}
