package slimeknights.mantle.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.network.packet.ISimplePacket;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A small network implementation/wrapper, ported from Forge's SimpleChannel to NeoForge's payload
 * system. The whole channel registers a single payload type; individual packets are dispatched by
 * their registration index, preserving SimpleChannel semantics (and registration-order sensitivity).
 * Instantiate in your mod class and register your packets accordingly.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public class NetworkWrapper {
  /** All wrappers created so far, flushed into the payload registrar when the event fires */
  private static final List<NetworkWrapper> ALL_WRAPPERS = new ArrayList<>();

  private record PacketDef<MSG>(Class<MSG> clazz, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> consumer) {}

  /** Payload carrying any of this channel's packets plus the index needed to decode it */
  private record ChannelPayload(NetworkWrapper wrapper, Object packet) implements CustomPacketPayload {
    @Override
    public Type<? extends CustomPacketPayload> type() {
      return wrapper.type;
    }
  }

  private final List<PacketDef<?>> packets = new ArrayList<>();
  private final Map<Class<?>, Integer> classToIndex = new HashMap<>();
  private final CustomPacketPayload.Type<ChannelPayload> type;
  private final String version;

  /**
   * Creates a new network wrapper
   * @param channelName  Unique packet channel name
   * @deprecated Give your channel a version number.
   */
  @Deprecated
  public NetworkWrapper(ResourceLocation channelName) {
    this(channelName, "1");
  }

  public NetworkWrapper(ResourceLocation channelName, String version) {
    this.type = new CustomPacketPayload.Type<>(channelName);
    this.version = version;
    synchronized (ALL_WRAPPERS) {
      ALL_WRAPPERS.add(this);
    }
  }

  /** Registers every channel with the payload registrar; hooked to the mod bus by Mantle */
  public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
    synchronized (ALL_WRAPPERS) {
      for (NetworkWrapper wrapper : ALL_WRAPPERS) {
        PayloadRegistrar registrar = event.registrar(wrapper.version);
        registrar.playBidirectional(
          wrapper.type,
          StreamCodec.of(wrapper::encode, wrapper::decode),
          (payload, context) -> wrapper.handle(payload.packet(), () -> new NetworkEvent.Context(context)));
      }
    }
  }

  private void encode(RegistryFriendlyByteBuf buffer, ChannelPayload payload) {
    Object packet = payload.packet();
    Integer index = classToIndex.get(packet.getClass());
    if (index == null) {
      throw new IllegalArgumentException("Packet " + packet.getClass().getName() + " is not registered to channel " + type.id());
    }
    buffer.writeVarInt(index);
    encodeUnchecked(packets.get(index), packet, buffer);
  }

  @SuppressWarnings("unchecked")
  private static <MSG> void encodeUnchecked(PacketDef<MSG> def, Object packet, FriendlyByteBuf buffer) {
    def.encoder().accept((MSG) packet, buffer);
  }

  private ChannelPayload decode(RegistryFriendlyByteBuf buffer) {
    int index = buffer.readVarInt();
    if (index < 0 || index >= packets.size()) {
      throw new IllegalArgumentException("Unknown packet index " + index + " on channel " + type.id());
    }
    return new ChannelPayload(this, packets.get(index).decoder().apply(buffer));
  }

  @SuppressWarnings("unchecked")
  private <MSG> void handle(Object packet, Supplier<NetworkEvent.Context> context) {
    PacketDef<MSG> def = (PacketDef<MSG>) packets.get(classToIndex.get(packet.getClass()));
    def.consumer().accept((MSG) packet, context);
  }

  /**
   * Registers a new {@link ISimplePacket}
   * @param clazz    Packet class
   * @param decoder  Packet decoder, typically the constructor
   * @param <MSG>  Packet class type
   */
  public <MSG extends ISimplePacket> void registerPacket(Class<MSG> clazz, Function<FriendlyByteBuf, MSG> decoder, @Nullable NetworkDirection direction) {
    registerPacket(clazz, ISimplePacket::encode, decoder, ISimplePacket::handle, direction);
  }

  /**
   * Registers a new generic packet
   * @param clazz      Packet class
   * @param encoder    Encodes a packet to the buffer
   * @param decoder    Packet decoder, typically the constructor
   * @param consumer   Logic to handle a packet
   * @param direction  Unused, the payload system validates per payload type rather than per message
   * @param <MSG>  Packet class type
   */
  public <MSG> void registerPacket(Class<MSG> clazz, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> consumer, @Nullable NetworkDirection direction) {
    registerPacketNoLogger(clazz, encoder, wrapLogger(clazz, decoder), consumer, direction);
  }

  /** Registers a new packet without the automatic logging if the decoder fails */
  public <MSG> void registerPacketNoLogger(Class<MSG> clazz, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> consumer, @Nullable NetworkDirection direction) {
    classToIndex.put(clazz, packets.size());
    packets.add(new PacketDef<>(clazz, encoder, decoder, consumer));
  }

  /** Wraps the given decoder function */
  private static <MSG> Function<FriendlyByteBuf, MSG> wrapLogger(Class<MSG> clazz, Function<FriendlyByteBuf, MSG> decoder) {
    return buffer -> {
      try {
        return decoder.apply(buffer);
      } catch (Exception e) {
        Mantle.logger.error("Exception while decoding packet of class {}", clazz.getName(), e);
        throw e;
      }
    };
  }


  /* Sending packets */

  /** Wraps a message in this channel's payload */
  private ChannelPayload payload(Object msg) {
    return new ChannelPayload(this, msg);
  }

  /**
   * Sends a packet to the server
   * @param msg  Packet to send
   */
  public void sendToServer(Object msg) {
    PacketDistributor.sendToServer(payload(msg));
  }

  /**
   * Sends a vanilla packet to the given entity
   * @param player  Player receiving the packet
   * @param packet  Packet
   */
  public void sendVanillaPacket(Packet<?> packet, Entity player) {
    if (player instanceof ServerPlayer sPlayer) {
      sPlayer.connection.send(packet);
    }
  }

  /**
   * Sends a packet to a player
   * @param msg     Packet
   * @param player  Player to send
   */
  public void sendTo(Object msg, Player player) {
    if (player instanceof ServerPlayer) {
      sendTo(msg, (ServerPlayer) player);
    }
  }

  /**
   * Sends a packet to a player
   * @param msg     Packet
   * @param player  Player to send
   */
  public void sendTo(Object msg, ServerPlayer player) {
    if (!(player instanceof FakePlayer)) {
      PacketDistributor.sendToPlayer(player, payload(msg));
    }
  }

  /**
   * Sends a packet to players near a location
   * @param msg          Packet to send
   * @param serverWorld  World instance
   * @param position     Position within range
   */
  public void sendToClientsAround(Object msg, ServerLevel serverWorld, BlockPos position) {
    PacketDistributor.sendToPlayersTrackingChunk(serverWorld, new ChunkPos(position), payload(msg));
  }

  /**
   * Sends a packet to all entities tracking the given entity
   * @param msg     Packet
   * @param entity  Entity to check
   */
  public void sendToTrackingAndSelf(Object msg, Entity entity) {
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload(msg));
  }

  /**
   * Sends a packet to all entities tracking the given entity
   * @param msg     Packet
   * @param entity  Entity to check
   */
  public void sendToTracking(Object msg, Entity entity) {
    PacketDistributor.sendToPlayersTrackingEntity(entity, payload(msg));
  }
}
