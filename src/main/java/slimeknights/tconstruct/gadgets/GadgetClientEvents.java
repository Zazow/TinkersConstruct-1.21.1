package slimeknights.tconstruct.gadgets;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.ClientEventBase;
import slimeknights.tconstruct.gadgets.client.FancyItemFrameRenderer;
import slimeknights.tconstruct.gadgets.entity.shuriken.ShurikenEntityBase;
import slimeknights.tconstruct.tools.client.material.ThrownShurikenRenderer;

@SuppressWarnings("unused")
@EventBusSubscriber(modid=TConstruct.MOD_ID, value=Dist.CLIENT, bus=Bus.MOD)
public class GadgetClientEvents extends ClientEventBase {
  @SubscribeEvent
  static void registerClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
    // custom icons for the piggyback carry effect, formerly done via MobEffect#initializeClient
    event.registerMobEffect(new net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions() {
      private static final net.minecraft.resources.ResourceLocation[] ICONS = {
        TConstruct.getResource("carry"),
        TConstruct.getResource("carry_2"),
        TConstruct.getResource("carry_3")
      };

      /** Common logic to render the icon */
      private static void renderIcon(net.minecraft.world.effect.MobEffectInstance effect, net.minecraft.client.gui.GuiGraphics graphics, int x, int y) {
        int amplifier = effect.getAmplifier();
        if (amplifier > 2) {
          amplifier = 2;
        }
        graphics.blit(x, y, 0, 18, 18, net.minecraft.client.Minecraft.getInstance().getMobEffectTextures().getSprite(ICONS[amplifier]));
      }

      @Override
      public boolean renderInventoryIcon(net.minecraft.world.effect.MobEffectInstance effect, net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> gui, net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int z) {
        renderIcon(effect, graphics, x, y + 7);
        return true;
      }

      @Override
      public boolean renderGuiIcon(net.minecraft.world.effect.MobEffectInstance effect, net.minecraft.client.gui.Gui gui, net.minecraft.client.gui.GuiGraphics graphics, int x, int y, float z, float alpha) {
        renderIcon(effect, graphics, x + 3, y + 3);
        return true;
      }
    }, TinkerGadgets.carryEffect.get());
  }

  @SubscribeEvent
  static void registerModels(RegisterAdditional event) {
    FancyItemFrameRenderer.LOCATIONS_MODEL.values().forEach(event::register);
    FancyItemFrameRenderer.LOCATIONS_MODEL_MAP.values().forEach(event::register);
  }

  @SubscribeEvent
  static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(TinkerGadgets.itemFrameEntity.get(), FancyItemFrameRenderer::new);
    EntityRendererProvider<ThrowableItemProjectile> throwable = ThrownItemRenderer::new;
    event.registerEntityRenderer(TinkerGadgets.glowBallEntity.get(), throwable);
    event.registerEntityRenderer(TinkerGadgets.eflnEntity.get(), throwable);
    EntityRendererProvider<ShurikenEntityBase> shuriken = ThrownShurikenRenderer::new;
    event.registerEntityRenderer(TinkerGadgets.quartzShurikenEntity.get(), shuriken);
    event.registerEntityRenderer(TinkerGadgets.flintShurikenEntity.get(), shuriken);
  }
}
