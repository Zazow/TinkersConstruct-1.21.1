package slimeknights.tconstruct.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.fluids.item.ContainerFoodItem.FluidContainerFoodItem;
import slimeknights.tconstruct.fluids.item.PotionBucketItem;
import slimeknights.tconstruct.fluids.util.ConstantFluidContainerWrapper;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.item.CopperCanFluidHandler;
import slimeknights.tconstruct.smeltery.item.TankItem;
import slimeknights.tconstruct.smeltery.item.TankItemFluidHandler;
import slimeknights.tconstruct.tables.TinkerTables;

/**
 * Central registration for block entity and item capabilities, replacing the Forge getCapability overrides.
 * Sided logic from the old overrides lives in the lambdas below.
 */
public class TinkerBlockCapabilities {
  private TinkerBlockCapabilities() {}

  /** Registers all block entity and item capabilities */
  public static void register(RegisterCapabilitiesEvent event) {
    /* Fluid handlers on block entities */
    // simple tanks
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.tank.get(), (be, side) -> be.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.lantern.get(), (be, side) -> be.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.fluidCannon.get(), (be, side) -> be.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.castingTank.get(), (be, side) -> be.getTank());
    // casting blocks
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.basin.get(), (be, side) -> be.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.table.get(), (be, side) -> be.getTank());
    // controllers
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.melter.get(), (be, side) -> be.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.alloyer.get(), (be, side) -> be.getTank());
    // smeltery IO, the smeltery itself does not directly expose fluids, drains proxy the structure's tank
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.drain.get(), (be, side) -> be.getExposedHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.duct.get(), (be, side) -> be.getExposedHandler());
    // fluid transport
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.channel.get(), (be, side) -> be.getFluidHandler(side));
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TinkerSmeltery.proxyTank.get(), (be, side) -> be.getItemTank());

    /* Item handlers on block entities */
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.smeltery.get(), (be, side) -> be.getMeltingInventory());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.foundry.get(), (be, side) -> be.getMeltingInventory());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.melter.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.heater.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.duct.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.chute.get(), (be, side) -> be.getExposedHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.fluidCannon.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerSmeltery.proxyTank.get(), (be, side) -> be.getItemTank());
    // tables
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerTables.tinkersChestTile.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerTables.partChestTile.get(), (be, side) -> be.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TinkerTables.castChestTile.get(), (be, side) -> be.getItemHandler());

    /* Item fluid handlers */
    // tank items
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new TankItemFluidHandler((TankItem) stack.getItem(), stack),
      TinkerSmeltery.searedTank.values().stream().map(net.minecraft.world.level.ItemLike::asItem).toArray(net.minecraft.world.level.ItemLike[]::new));
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new TankItemFluidHandler((TankItem) stack.getItem(), stack),
      TinkerSmeltery.scorchedTank.values().stream().map(net.minecraft.world.level.ItemLike::asItem).toArray(net.minecraft.world.level.ItemLike[]::new));
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new TankItemFluidHandler((TankItem) stack.getItem(), stack),
      TinkerSmeltery.searedLantern.asItem(), TinkerSmeltery.scorchedLantern.asItem(), TinkerSmeltery.searedCastingTank.asItem());
    // copper can
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new CopperCanFluidHandler(stack), TinkerSmeltery.copperCan.asItem());
    // potion bucket
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new PotionBucketItem.PotionBucketWrapper(stack), TinkerFluids.potion.asItem());
    // magma bottle
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new ConstantFluidContainerWrapper(new FluidStack(TinkerFluids.magma.get(), FluidValues.BOTTLE), stack), TinkerFluids.magmaBottle.asItem());
    // food bottles containing fluids
    event.registerItem(Capabilities.FluidHandler.ITEM, TinkerBlockCapabilities::foodBottle, TinkerFluids.venomBottle.asItem());
    event.registerItem(Capabilities.FluidHandler.ITEM, TinkerBlockCapabilities::foodBottle,
      TinkerFluids.slimeBottle.values().stream().map(net.minecraft.world.level.ItemLike::asItem).toArray(net.minecraft.world.level.ItemLike[]::new));
    // powdered snow support on the vanilla bucket
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new ConstantFluidContainerWrapper(new FluidStack(TinkerFluids.powderedSnow.get(), FluidType.BUCKET_VOLUME), stack, Items.BUCKET.getDefaultInstance()),
      Items.POWDER_SNOW_BUCKET);
  }

  /** Creates a fluid handler for a fluid container food item */
  private static ConstantFluidContainerWrapper foodBottle(ItemStack stack, Void ctx) {
    return new ConstantFluidContainerWrapper(((FluidContainerFoodItem) stack.getItem()).getFluid(), stack);
  }
}
