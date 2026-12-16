package modernmods.modernfoundry.plugin.jade;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.library.tools.definition.module.mining.IsEffectiveToolHook;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;

import java.util.Locale;

/**
 * Whether the held item is the right one to mine a block and, if not, the first reason why.
 * Free of client and Jade classes so tests can run it; {@link HarvestToolsProvider} shows the result in Jade.
 */
public enum HarvestVerdict {
  /** Mines the block at full speed and gets its drops */
  RIGHT_TOOL,
  /** A Foundry tool with no durability left, which mines slower than a bare hand */
  BROKEN_TOOL,
  /** The item's kind does not suit the block, such as a shovel on stone or an empty hand */
  WRONG_TOOL,
  /** The item's kind suits the block but its tier cannot harvest it, such as a wooden pickaxe on iron ore */
  TIER_TOO_LOW;

  /** Translation key of the line Jade shows for this verdict */
  public String translationKey() {
    return TConstruct.makeTranslationKey("jade", "harvest_tools." + name().toLowerCase(Locale.ROOT));
  }

  /**
   * Judges the held item, reporting the first problem found.
   * @param broken    item is a broken Foundry tool
   * @param kindFits  item's kind suits the block, whatever its tier
   * @param harvests  item mines the block at full speed and the block drops its items
   * @return  Verdict to show
   */
  public static HarvestVerdict judge(boolean broken, boolean kindFits, boolean harvests) {
    if (broken) {
      return BROKEN_TOOL;
    }
    if (!kindFits) {
      return WRONG_TOOL;
    }
    return harvests ? RIGHT_TOOL : TIER_TOO_LOW;
  }

  /**
   * Judges an item against a block. Foundry tools answer through {@link IsEffectiveToolHook}; other items fold their tier
   * into the drop check, and their speed rules say which blocks suit them.
   * @param held   item to judge, normally the player's main hand
   * @param state  block being mined
   * @param drops  whether the block drops its items when mined, from {@link Player#hasCorrectToolForDrops(BlockState, Level, BlockPos)}
   * @return  Verdict to show
   */
  public static HarvestVerdict of(ItemStack held, BlockState state, boolean drops) {
    if (held.getItem() instanceof IModifiable) {
      ToolStack tool = ToolStack.from(held);
      return judge(tool.isBroken(), IsEffectiveToolHook.isTypeEffective(tool, state), IsEffectiveToolHook.isEffective(tool, state) && drops);
    }
    boolean kindFits = held.getDestroySpeed(state) > 1 || held.isCorrectToolForDrops(state);
    return judge(false, kindFits, kindFits && drops);
  }
}
