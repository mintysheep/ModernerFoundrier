package modernmods.modernfoundry.plugin.jade;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HarvestVerdictTest {
  @Test
  void judge_fitsAndHarvests_rightTool() {
    assertThat(HarvestVerdict.judge(false, true, true)).isEqualTo(HarvestVerdict.RIGHT_TOOL);
  }

  @Test
  void judge_fitsButNoHarvest_tierTooLow() {
    assertThat(HarvestVerdict.judge(false, true, false)).isEqualTo(HarvestVerdict.TIER_TOO_LOW);
  }

  @Test
  void judge_doesNotFit_wrongTool() {
    assertThat(HarvestVerdict.judge(false, false, false)).isEqualTo(HarvestVerdict.WRONG_TOOL);
  }

  @Test
  void judge_broken_brokenBeforeAnyOtherReason() {
    assertThat(HarvestVerdict.judge(true, true, false)).isEqualTo(HarvestVerdict.BROKEN_TOOL);
    assertThat(HarvestVerdict.judge(true, false, false)).isEqualTo(HarvestVerdict.BROKEN_TOOL);
  }
}
