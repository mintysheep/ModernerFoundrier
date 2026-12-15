package modernmods.modernfoundry.library.tools.capability.inventory;

import modernmods.modernfoundry.test.BaseMcTest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static modernmods.modernfoundry.library.tools.capability.inventory.InventoryModule.TAG_SLOT;
import static modernmods.modernfoundry.library.tools.capability.inventory.InventoryModule.withSlotEntry;
import static org.assertj.core.api.Assertions.assertThat;

/** {@link InventoryModule#withSlotEntry}: the pure slot-list update behind {@link InventoryModule#setStack}. */
class InventoryModuleTest extends BaseMcTest {
  /** A slot entry; {@code label} stands in for the saved item. */
  private static CompoundTag entry(int slot, String label) {
    CompoundTag tag = new CompoundTag();
    tag.putInt(TAG_SLOT, slot);
    tag.putString("label", label);
    return tag;
  }

  private static ListTag list(CompoundTag... entries) {
    ListTag list = new ListTag();
    list.addAll(List.of(entries));
    return list;
  }

  /** "slot:label" for each entry, in list order. */
  private static List<String> describe(ListTag list) {
    List<String> result = new ArrayList<>();
    for (int i = 0; i < list.size(); i++) {
      result.add(list.getCompound(i).getInt(TAG_SLOT) + ":" + list.getCompound(i).getString("label"));
    }
    return result;
  }

  @Test
  void emptyList_addsEntry() {
    assertThat(describe(withSlotEntry(new ListTag(), 2, entry(2, "a")))).containsExactly("2:a");
  }

  @Test
  void newSlot_insertedInOrder() {
    ListTag entries = list(entry(0, "a"), entry(3, "c"));
    assertThat(describe(withSlotEntry(entries, 1, entry(1, "b")))).containsExactly("0:a", "1:b", "3:c");
    assertThat(describe(withSlotEntry(entries, 5, entry(5, "d")))).containsExactly("0:a", "3:c", "5:d");
  }

  @Test
  void existingSlot_replacedInPlace() {
    ListTag entries = list(entry(0, "a"), entry(1, "b"), entry(2, "c"));
    assertThat(describe(withSlotEntry(entries, 1, entry(1, "B")))).containsExactly("0:a", "1:B", "2:c");
  }

  @Test
  void nullEntry_removesSlot() {
    ListTag entries = list(entry(0, "a"), entry(1, "b"));
    assertThat(describe(withSlotEntry(entries, 0, null))).containsExactly("1:b");
  }

  @Test
  void nullEntryForMissingSlot_unchanged() {
    ListTag entries = list(entry(0, "a"));
    assertThat(withSlotEntry(entries, 4, null)).isEqualTo(entries);
    assertThat(withSlotEntry(new ListTag(), 4, null)).isEmpty();
  }

  /** Validation can leave the list out of order; the entry for the slot must still be found, not duplicated. */
  @Test
  void unsortedList_replacesMatchingSlot() {
    ListTag entries = list(entry(3, "c"), entry(1, "b"));
    assertThat(describe(withSlotEntry(entries, 1, entry(1, "B")))).containsExactly("3:c", "1:B");
    assertThat(describe(withSlotEntry(entries, 1, null))).containsExactly("3:c");
  }

  @Test
  void inputNotModified() {
    ListTag entries = list(entry(0, "a"), entry(1, "b"));
    ListTag before = entries.copy();
    withSlotEntry(entries, 1, entry(1, "B"));
    withSlotEntry(entries, 0, null);
    withSlotEntry(entries, 5, entry(5, "e"));
    assertThat(entries).isEqualTo(before);
  }
}
