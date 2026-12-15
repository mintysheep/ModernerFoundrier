package modernmods.modernfoundry.library.tools.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import modernmods.modernfoundry.library.tools.SlotType;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** Change listener on {@link ModDataNBT}/{@link ToolDataNBT}; the {@link ToolStack} side is in {@link ToolStackTest}. */
class ModDataNBTTest {
  private static final ResourceLocation KEY = ResourceLocation.fromNamespaceAndPath("test", "key");

  @Test
  void noListener_mutatesWithoutError() {
    ModDataNBT data = new ModDataNBT();
    data.putInt(KEY, 3);
    data.remove(KEY);
    assertThat(data.contains(KEY)).isFalse();
  }

  @Test
  void listener_calledOncePerMutation() {
    AtomicInteger calls = new AtomicInteger();
    ToolDataNBT data = new ToolDataNBT();
    data.setChangeListener(calls::incrementAndGet);
    data.put(KEY, IntTag.valueOf(1));
    data.putInt(KEY, 2);
    data.putBoolean(KEY, true);
    data.putFloat(KEY, 1f);
    data.putString(KEY, "s");
    data.remove(KEY);
    data.copyFrom(new CompoundTag());
    data.setSlots(SlotType.UPGRADE, 1);
    data.addSlots(SlotType.UPGRADE, 1);
    assertThat(calls.get()).isEqualTo(9);
  }

  @Test
  void listener_notCalledByReads() {
    AtomicInteger calls = new AtomicInteger();
    ToolDataNBT data = new ToolDataNBT();
    data.putInt(KEY, 1);
    data.setChangeListener(calls::incrementAndGet);
    data.getInt(KEY);
    data.contains(KEY);
    data.getSlots(SlotType.UPGRADE);
    data.getCopy();
    assertThat(calls.get()).isZero();
  }

  @Test
  void listener_addSlotsZeroIsNoChange() {
    AtomicInteger calls = new AtomicInteger();
    ToolDataNBT data = new ToolDataNBT();
    data.setChangeListener(calls::incrementAndGet);
    data.addSlots(SlotType.UPGRADE, 0);
    assertThat(calls.get()).isZero();
  }

  @Test
  void listener_canBeCleared() {
    AtomicInteger calls = new AtomicInteger();
    ModDataNBT data = new ModDataNBT();
    data.setChangeListener(calls::incrementAndGet);
    data.setChangeListener(null);
    data.putInt(KEY, 1);
    assertThat(calls.get()).isZero();
  }

  @Test
  void listener_notPartOfEquality() {
    ModDataNBT tracked = new ModDataNBT();
    tracked.setChangeListener(() -> {});
    tracked.putInt(KEY, 1);
    ModDataNBT plain = new ModDataNBT();
    plain.putInt(KEY, 1);
    assertThat(tracked).isEqualTo(plain);
    assertThat(tracked.hashCode()).isEqualTo(plain.hashCode());
  }
}
