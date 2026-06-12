package slimeknights.tconstruct.tools.modifiers.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Recreation of the formulas from {@link net.minecraft.world.level.storage.loot.functions.ApplyBonusCount},
 * which are no longer accessible outside that class as of 1.21.
 */
public interface BonusFormula {
  /** Calculates the new drop count given the level */
  int calculateNewCount(RandomSource random, int originalCount, int level);

  /** Gets the type of this formula */
  Type getType();

  /** Formula type for serialization */
  record Type(ResourceLocation id, Codec<? extends BonusFormula> codec) {}

  /** All known formulas, using the same IDs as vanilla */
  Map<ResourceLocation,Type> FORMULAS = Stream.of(BinomialWithBonusCount.TYPE, OreDrops.TYPE, UniformBonusCount.TYPE)
                                              .collect(Collectors.toMap(Type::id, Function.identity()));

  /** Codec for a formula type by ID */
  Codec<Type> TYPE_CODEC = ResourceLocation.CODEC.comapFlatMap(
    id -> {
      Type type = FORMULAS.get(id);
      return type != null ? DataResult.success(type) : DataResult.error(() -> "No formula type with id: '" + id + "'");
    }, Type::id);

  /** Dispatch codec matching the vanilla formula format */
  MapCodec<BonusFormula> CODEC = ExtraCodecs.dispatchOptionalValue("formula", "parameters", TYPE_CODEC, BonusFormula::getType, Type::codec);

  /** Applies a bonus based on a binomial distribution with {@code n = level + extraRounds} and {@code p = probability} */
  record BinomialWithBonusCount(int extraRounds, float probability) implements BonusFormula {
    public static final Codec<BinomialWithBonusCount> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      Codec.INT.fieldOf("extra").forGetter(BinomialWithBonusCount::extraRounds),
      Codec.FLOAT.fieldOf("probability").forGetter(BinomialWithBonusCount::probability)
    ).apply(inst, BinomialWithBonusCount::new));
    public static final Type TYPE = new Type(ResourceLocation.withDefaultNamespace("binomial_with_bonus_count"), CODEC);

    @Override
    public int calculateNewCount(RandomSource random, int originalCount, int level) {
      for (int i = 0; i < level + this.extraRounds; i++) {
        if (random.nextFloat() < this.probability) {
          originalCount++;
        }
      }
      return originalCount;
    }

    @Override
    public Type getType() {
      return TYPE;
    }
  }

  /** Applies a bonus count with the same formula as fortune ore drops */
  record OreDrops() implements BonusFormula {
    public static final Codec<OreDrops> CODEC = Codec.unit(OreDrops::new);
    public static final Type TYPE = new Type(ResourceLocation.withDefaultNamespace("ore_drops"), CODEC);

    @Override
    public int calculateNewCount(RandomSource random, int originalCount, int level) {
      if (level > 0) {
        int i = random.nextInt(level + 2) - 1;
        if (i < 0) {
          i = 0;
        }
        return originalCount * (i + 1);
      }
      return originalCount;
    }

    @Override
    public Type getType() {
      return TYPE;
    }
  }

  /** Adds a bonus count based on the level scaled by a constant multiplier */
  record UniformBonusCount(int bonusMultiplier) implements BonusFormula {
    public static final Codec<UniformBonusCount> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      Codec.INT.fieldOf("bonusMultiplier").forGetter(UniformBonusCount::bonusMultiplier)
    ).apply(inst, UniformBonusCount::new));
    public static final Type TYPE = new Type(ResourceLocation.withDefaultNamespace("uniform_bonus_count"), CODEC);

    @Override
    public int calculateNewCount(RandomSource random, int originalCount, int level) {
      return originalCount + random.nextInt(this.bonusMultiplier * level + 1);
    }

    @Override
    public Type getType() {
      return TYPE;
    }
  }
}
