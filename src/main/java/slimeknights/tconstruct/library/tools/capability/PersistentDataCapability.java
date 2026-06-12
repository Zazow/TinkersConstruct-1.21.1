package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import slimeknights.mantle.util.LazyOptional;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerAttachments;
import slimeknights.tconstruct.common.network.SyncPersistentDataPacket;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

/**
 * Data attachment to store persistent NBT data on an entity. For players, this is automatically synced to the client on load, but not during gameplay.
 * Persists after death via {@code copyOnDeath} on the attachment type, will reassess if we need some data to not persist death.
 * Registered via {@link TinkerAttachments}.
 */
public class PersistentDataCapability {
  private PersistentDataCapability() {}

  /** Checks if the entity supports persistent data; must be on living entities as we use this for potions, but also support anything else with modifiers */
  private static boolean supportsData(Entity entity) {
    return entity instanceof LivingEntity || EntityModifierCapability.supportCapability(entity);
  }

  /** Gets the data attachment, or empty if the entity does not support it */
  public static LazyOptional<ModDataNBT> get(Entity entity) {
    if (supportsData(entity)) {
      return LazyOptional.of(() -> entity.getData(TinkerAttachments.PERSISTENT_DATA));
    }
    return LazyOptional.empty();
  }

  /** Gets the data or warns if the entity does not support it */
  public static ModDataNBT getOrWarn(Entity entity) {
    if (!supportsData(entity)) {
      TConstruct.LOG.warn("Missing Tinkers NBT on entity {}, this should not happen", entity.getType());
      return new ModDataNBT();
    }
    return entity.getData(TinkerAttachments.PERSISTENT_DATA);
  }

  /** Registers event listeners to sync this data */
  public static void register() {
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerRespawnEvent.class, PersistentDataCapability::playerRespawn);
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerChangedDimensionEvent.class, PersistentDataCapability::playerChangeDimension);
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedInEvent.class, PersistentDataCapability::playerLoggedIn);
  }

  /** Syncs the data to the given player */
  private static void sync(Player player) {
    get(player).ifPresent(data -> TinkerNetwork.getInstance().sendTo(new SyncPersistentDataPacket(data.getCopy()), player));
  }

  /** sync data when the player respawns/returns from the end */
  private static void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
    sync(event.getEntity());
  }

  /** sync data when the player changes dimensions */
  private static void playerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
    sync(event.getEntity());
  }

  /** sync data when the player logs in */
  private static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
    sync(event.getEntity());
  }
}
