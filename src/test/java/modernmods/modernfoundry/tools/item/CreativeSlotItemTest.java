package modernmods.modernfoundry.tools.item;

import modernmods.modernfoundry.test.BaseMcTest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.InventoryMenu;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Pure helpers of {@link CreativeSlotItem}, also used by {@link ModifierCrystalItem}. */
class CreativeSlotItemTest extends BaseMcTest {
  private static final int CHEST_MENU_ID = 3;

  @Test
  void server_alwaysApplies() {
    assertThat(CreativeSlotItem.canApplyOnSide(false, false, CHEST_MENU_ID)).isTrue();
    assertThat(CreativeSlotItem.canApplyOnSide(false, true, InventoryMenu.CONTAINER_ID)).isTrue();
  }

  /** The creative screen's menu shares the inventory menu's ID, and its clicks never reach the server. */
  @Test
  void client_appliesOnlyInCreativeInventory() {
    assertThat(CreativeSlotItem.canApplyOnSide(true, true, InventoryMenu.CONTAINER_ID)).isTrue();
    assertThat(CreativeSlotItem.canApplyOnSide(true, true, CHEST_MENU_ID)).isFalse();
    assertThat(CreativeSlotItem.canApplyOnSide(true, false, InventoryMenu.CONTAINER_ID)).isFalse();
  }

  @Test
  void withSlotCount_addsAndRemoves() {
    CompoundTag none = new CompoundTag();
    CompoundTag one = CreativeSlotItem.withSlotCount(none, "upgrades", 1);
    assertThat(one.getInt("upgrades")).isEqualTo(1);
    CompoundTag three = CreativeSlotItem.withSlotCount(one, "upgrades", 2);
    assertThat(three.getInt("upgrades")).isEqualTo(3);
    assertThat(CreativeSlotItem.withSlotCount(three, "upgrades", -3).contains("upgrades")).isFalse();
  }

  @Test
  void withSlotCount_keepsOtherSlotsAndInput() {
    CompoundTag counts = new CompoundTag();
    counts.putInt("abilities", 2);
    CompoundTag updated = CreativeSlotItem.withSlotCount(counts, "upgrades", -1);
    assertThat(updated.getInt("abilities")).isEqualTo(2);
    assertThat(updated.getInt("upgrades")).isEqualTo(-1);
    assertThat(counts.contains("upgrades")).isFalse();
  }
}
