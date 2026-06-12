package slimeknights.mantle.recipe.crafting;

import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.recipe.MantleRecipes;
import slimeknights.mantle.util.RetexturedHelper;

import javax.annotation.Nullable;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/** Recipe which sets the texture for a {@link slimeknights.mantle.block.RetexturedBlock} based on an ingredient input. */
// TODO 1.21: rework to be more like the ShapedMaterialsRecipe from Tinkers for more efficient network syncing
@SuppressWarnings("WeakerAccess")
public class ShapedRetexturedRecipe extends ShapedRecipe {
  /** Ingredient used to determine the texture on the output */
  @Getter
  private final Ingredient texture;
  private final boolean matchAll;
  /** Key in the pattern map used for the texture, for serialization */
  @Nullable
  private final String textureKey;

  /** Creates a new recipe using an existing shaped recipe */
  protected ShapedRetexturedRecipe(ShapedRecipe orig, Ingredient texture, boolean matchAll, @Nullable String textureKey) {
    super(orig.getGroup(), orig.category(), orig.pattern, orig.getResultItem(null), orig.showNotification());
    this.texture = texture;
    this.matchAll = matchAll;
    this.textureKey = textureKey;
  }

  /**
   * Gets the output using the given texture
   * @param texture  Texture to use
   * @return  Output with texture. Will be blank if the input is not a block
   */
  public ItemStack getResultItem(Item texture, HolderLookup.Provider access) {
    return RetexturedHelper.setTexture(getResultItem(access).copy(), Block.byItem(texture));
  }

  @Override
  public ItemStack assemble(CraftingInput craftMatrix, HolderLookup.Provider access) {
    ItemStack result = super.assemble(craftMatrix, access);
    Block currentTexture = null;
    for (int i = 0; i < craftMatrix.size(); i++) {
      ItemStack stack = craftMatrix.getItem(i);
      if (!stack.isEmpty() && texture.test(stack)) {
        // fetch texture from the block if it has one
        Block block = RetexturedHelper.getTexture(stack);
        // assuming it does not, use the block itself as the texture (provided it is not the result that is)
        if (block == Blocks.AIR && stack.getItem() != result.getItem()) {
          block = Block.byItem(stack.getItem());
        }
        // if no texture, skip
        if (block == Blocks.AIR) {
          continue;
        }

        // if we have not found a texture yet, store the found block
        if (currentTexture == null) {
          currentTexture = block;
          // match all means we must check the rest. If not match all, we can be done
          if (!matchAll) {
            break;
          }

          // if we found a texture before, must match or we do no texture
        } else if (currentTexture != block) {
          currentTexture = null;
          break;
        }
      }
    }

    // set the texture if found. No texture will use the fallback
    if (currentTexture != null) {
      return RetexturedHelper.setTexture(result, currentTexture);
    }
    return result;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return MantleRecipes.CRAFTING_SHAPED_RETEXTURED.get();
  }

  /**
   * Resolves a pattern key to its ingredient. The pattern does not expose its key map, so this round trips through the pattern codec.
   * @return resolved ingredient, or null if the key is not defined
   */
  @Nullable
  public static Ingredient resolveKey(ShapedRecipe recipe, char key) {
    JsonObject json = ShapedRecipePattern.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, recipe.pattern).result().map(element -> GsonHelper.convertToJsonObject(element, "pattern")).orElse(null);
    if (json == null || !json.has("key")) {
      return null;
    }
    JsonObject keys = GsonHelper.getAsJsonObject(json, "key");
    String name = String.valueOf(key);
    if (!keys.has(name)) {
      return null;
    }
    return Ingredient.CODEC_NONEMPTY.parse(JsonOps.INSTANCE, keys.get(name)).getOrThrow(JsonSyntaxException::new);
  }

  /** Resolves the texture key or ingredient from the codec */
  private static ShapedRetexturedRecipe fromCodec(ShapedRecipe base, Either<String,Ingredient> texture, boolean matchAll) {
    return texture.map(key -> {
      if (key.length() != 1) {
        throw new JsonSyntaxException("Invalid texture key: '" + key + "' is an invalid symbol (must be 1 character only).");
      }
      Ingredient resolved = resolveKey(base, key.charAt(0));
      if (resolved == null || resolved == Ingredient.EMPTY) {
        throw new JsonSyntaxException("Texture ingredient references symbol '" + key + "' but it's not defined in the key");
      }
      return new ShapedRetexturedRecipe(base, resolved, matchAll, key);
    }, ingredient -> new ShapedRetexturedRecipe(base, ingredient, matchAll, null));
  }

  public static class Serializer implements RecipeSerializer<ShapedRetexturedRecipe> {
    public static final MapCodec<ShapedRetexturedRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
      ShapedRecipe.Serializer.CODEC.forGetter((ShapedRetexturedRecipe recipe) -> recipe),
      Codec.either(Codec.STRING, Ingredient.CODEC_NONEMPTY).fieldOf("texture").forGetter(recipe -> recipe.textureKey != null ? Either.left(recipe.textureKey) : Either.right(recipe.texture)),
      Codec.BOOL.optionalFieldOf("match_all", false).forGetter(recipe -> recipe.matchAll)
    ).apply(inst, ShapedRetexturedRecipe::fromCodec));
    public static final StreamCodec<RegistryFriendlyByteBuf,ShapedRetexturedRecipe> STREAM_CODEC = StreamCodec.composite(
      ShapedRecipe.Serializer.STREAM_CODEC, (ShapedRetexturedRecipe recipe) -> recipe,
      Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.texture,
      ByteBufCodecs.BOOL, recipe -> recipe.matchAll,
      (base, texture, matchAll) -> new ShapedRetexturedRecipe(base, texture, matchAll, null));

    @Override
    public MapCodec<ShapedRetexturedRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf,ShapedRetexturedRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }
}
