package modernmods.modernfoundry.library.utils;

import modernmods.modernfoundry.test.BaseMcTest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Item saving in {@link TagUtil}. */
class TagUtilTest extends BaseMcTest {
  @Test
  void saveItem_writesIntoGivenTag() {
    CompoundTag tag = new CompoundTag();
    tag.putInt("Slot", 4);
    CompoundTag returned = TagUtil.saveItem(new ItemStack(Items.STICK, 3), tag);
    assertThat(returned).isSameAs(tag);
    assertThat(tag.getInt("Slot")).isEqualTo(4);
    assertThat(tag.getString("id")).isEqualTo("minecraft:stick");
    assertThat(tag.getInt("count")).isEqualTo(3);
  }

  @Test
  void saveItem_roundTrips() {
    ItemStack stack = new ItemStack(Items.TORCH, 7);
    assertThat(ItemStack.matches(TagUtil.readItem(TagUtil.saveItem(stack)), stack)).isTrue();
  }
}
