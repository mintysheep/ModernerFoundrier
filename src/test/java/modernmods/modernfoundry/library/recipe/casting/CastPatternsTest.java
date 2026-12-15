package modernmods.modernfoundry.library.recipe.casting;

import modernmods.modernfoundry.test.BaseMcTest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CastPatternsTest extends BaseMcTest {
  @Test
  void flammableBlocks_burn() {
    assertThat(CastPatterns.isFlammable(new ItemStack(Items.OAK_PLANKS))).isTrue();
    assertThat(CastPatterns.isFlammable(new ItemStack(Items.WHITE_WOOL))).isTrue();
  }

  @Test
  void stoneAndMetal_doNotBurn() {
    assertThat(CastPatterns.isFlammable(new ItemStack(Items.STONE))).isFalse();
    assertThat(CastPatterns.isFlammable(new ItemStack(Items.IRON_INGOT))).isFalse();
    assertThat(CastPatterns.isFlammable(ItemStack.EMPTY)).isFalse();
  }

  @Test
  void itemWithoutMaterial_standsForItself() {
    ItemStack ingot = new ItemStack(Items.IRON_INGOT);
    assertThat(CastPatterns.materialItems(ingot)).isEqualTo(List.of(ingot));
  }

  @Test
  void nonCastResult_neverKeepsPattern() {
    assertThat(CastPatterns.keepsPattern(new ItemStack(Items.IRON_INGOT), new ItemStack(Items.DIAMOND))).isFalse();
  }
}
