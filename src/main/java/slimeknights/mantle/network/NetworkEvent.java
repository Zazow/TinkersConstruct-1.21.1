package slimeknights.mantle.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;

/**
 * Port shim: recreates the Forge NetworkEvent.Context surface that all Mantle/TiC packets were
 * written against, backed by NeoForge's {@link IPayloadContext}.
 */
public class NetworkEvent {
  private NetworkEvent() {}

  public static class Context {
    private final IPayloadContext context;

    public Context(IPayloadContext context) {
      this.context = context;
    }

    public void enqueueWork(Runnable work) {
      context.enqueueWork(work);
    }

    /** Sending player for serverbound packets, null when received on the client */
    @Nullable
    public ServerPlayer getSender() {
      return context.player() instanceof ServerPlayer server ? server : null;
    }

    /** Payload handlers mark packets handled automatically; kept for source compatibility */
    public void setPacketHandled(boolean handled) {}

    public IPayloadContext getPayloadContext() {
      return context;
    }
  }
}
