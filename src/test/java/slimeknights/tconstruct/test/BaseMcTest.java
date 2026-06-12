package slimeknights.tconstruct.test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.neoforged.fml.ModLoadingContext;
import org.junit.jupiter.api.BeforeAll;

public class BaseMcTest {

  @SuppressWarnings({"ResultOfMethodCallIgnored", "unused"})
  @BeforeAll
  static void setUpRegistries() {
    // when running through the FML JUnit harness the version is already detected, setting ours would throw
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
    ModLoadingContext.get().setActiveContainer(new TestModContainer(TestModInfo.INSTANCE));
  }

  /** Sets up the tier sorting; in 1.21 {@code HarvestTiers} replaces the removed tier sorting registry and needs no setup */
  public static void setupTierSorting() {}
}
