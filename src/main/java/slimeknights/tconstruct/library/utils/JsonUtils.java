package slimeknights.tconstruct.library.utils;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import slimeknights.mantle.network.packet.ISimplePacket;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.tconstruct.common.network.TinkerNetwork;

/** Helpers for a few JSON related tasks */
public class JsonUtils {
  private JsonUtils() {}

  /** Called when the player logs in to send packets */
  public static void syncPackets(OnDatapackSyncEvent event, ISimplePacket... packets) {
    JsonHelper.syncPackets(event, TinkerNetwork.getInstance(), packets);
  }

  /** Creates a JSON object with the given key set to a resource location */
  public static JsonObject withLocation(String key, ResourceLocation value) {
    JsonObject json = new JsonObject();
    json.addProperty(key, value.toString());
    return json;
  }

  /** Creates a JSON object with the given type set, makes using {@link slimeknights.mantle.data.gson.GenericRegisteredSerializer} easier */
  public static JsonObject withType(ResourceLocation type) {
    return withLocation("type", type);
  }

  /** Parses a condition from JSON, replacement for the removed crafting helper method */
  public static net.neoforged.neoforge.common.conditions.ICondition readCondition(com.google.gson.JsonElement json) {
    return net.neoforged.neoforge.common.conditions.ICondition.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json)
      .getOrThrow(com.google.gson.JsonSyntaxException::new);
  }

  /** Serializes a condition to JSON, replacement for the removed crafting helper method */
  public static com.google.gson.JsonElement serializeCondition(net.neoforged.neoforge.common.conditions.ICondition condition) {
    return net.neoforged.neoforge.common.conditions.ICondition.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, condition)
      .getOrThrow(com.google.gson.JsonSyntaxException::new);
  }

  /** Parses a list of conditions from JSON, replacement for the removed crafting helper method */
  public static java.util.List<net.neoforged.neoforge.common.conditions.ICondition> readConditionList(com.google.gson.JsonElement json) {
    return net.neoforged.neoforge.common.conditions.ICondition.LIST_CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json)
      .getOrThrow(com.google.gson.JsonSyntaxException::new);
  }

  /** Serializes a list of conditions to JSON, replacement for the removed crafting helper method */
  public static com.google.gson.JsonElement serializeConditions(java.util.List<net.neoforged.neoforge.common.conditions.ICondition> conditions) {
    return net.neoforged.neoforge.common.conditions.ICondition.LIST_CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, conditions)
      .getOrThrow(com.google.gson.JsonSyntaxException::new);
  }
}
