package modernmods.modernfoundry.tools.modifiers;

import modernmods.modernfoundry.test.BaseMcTest;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** {@link ModifierLootModifier#tankToCopyBack}: when a block-loot copy's tank change may be written to the held tool. */
class ModifierLootModifierTest extends BaseMcTest {
  private static FluidStack lava(int amount) { return new FluidStack(Fluids.LAVA, amount); }

  @Test
  void unchangedTank_nothingToCopy() {
    assertThat(ModifierLootModifier.tankToCopyBack(lava(500), lava(500), lava(500))).isNull();
    assertThat(ModifierLootModifier.tankToCopyBack(FluidStack.EMPTY, FluidStack.EMPTY, FluidStack.EMPTY)).isNull();
  }

  @Test
  void emptyTankFilled_copiedBack() {
    FluidStack after = lava(1000);
    assertThat(ModifierLootModifier.tankToCopyBack(FluidStack.EMPTY, after, FluidStack.EMPTY)).isSameAs(after);
  }

  @Test
  void tankGrown_copiedBack() {
    FluidStack after = lava(1500);
    assertThat(ModifierLootModifier.tankToCopyBack(lava(500), after, lava(500))).isSameAs(after);
  }

  @Test
  void heldTankChangedMeanwhile_notOverwritten() {
    assertThat(ModifierLootModifier.tankToCopyBack(lava(500), lava(1500), lava(700))).isNull();
    assertThat(ModifierLootModifier.tankToCopyBack(lava(500), lava(1500), new FluidStack(Fluids.WATER, 500))).isNull();
  }

  @Test
  void sameAmountOtherFluid_countsAsChange() {
    FluidStack after = new FluidStack(Fluids.WATER, 500);
    assertThat(ModifierLootModifier.tankToCopyBack(lava(500), after, lava(500))).isSameAs(after);
  }
}
