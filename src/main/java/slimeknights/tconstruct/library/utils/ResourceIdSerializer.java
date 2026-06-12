package slimeknights.tconstruct.library.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import lombok.RequiredArgsConstructor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.lang.reflect.Type;
import java.util.function.Function;

/** Gson serializer for {@link ResourceId} subtypes, replacement for the Mantle serializer which requires a resource location subtype */
@RequiredArgsConstructor
public class ResourceIdSerializer<T extends ResourceId> implements JsonDeserializer<T>, JsonSerializer<T> {
  private final Function<ResourceLocation,T> constructor;
  private final String modId;

  @Override
  public JsonElement serialize(T id, Type type, JsonSerializationContext context) {
    return new JsonPrimitive(id.toString());
  }

  @Override
  public T deserialize(JsonElement element, Type type, JsonDeserializationContext context) throws JsonParseException {
    String text = GsonHelper.convertToString(element, "location");
    ResourceLocation location;
    if (text.contains(":")) {
      location = ResourceLocation.tryParse(text);
    } else {
      location = ResourceLocation.tryBuild(modId, text);
    }
    if (location == null) {
      throw new JsonParseException("Invalid resource location " + text);
    }
    return constructor.apply(location);
  }
}
