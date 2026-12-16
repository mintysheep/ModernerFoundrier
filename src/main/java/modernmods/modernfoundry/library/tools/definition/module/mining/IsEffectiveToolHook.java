package modernmods.modernfoundry.library.tools.definition.module.mining;

import net.minecraft.world.level.block.state.BlockState;
import modernmods.modernfoundry.compat.neoforged.neoforge.common.TierSortingRegistry;
import modernmods.modernfoundry.library.tools.definition.module.ToolHooks;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;

/** Hook for checking if a block can be mined */
public interface IsEffectiveToolHook {
  /** Determines if the tool is effective against the given block. Modules check the mining tier unless set to ignore it. */
  boolean isToolEffective(IToolStackView tool, BlockState state);

  /**
   * Determines if the tool's kind suits the given block regardless of its mining tier, so a wooden pickaxe suits iron ore.
   * Hooks that do not tell the two apart report {@link #isToolEffective}. Used by harvest displays such as the Jade plugin.
   */
  default boolean isToolTypeEffective(IToolStackView tool, BlockState state) {
    return isToolEffective(tool, state);
  }

  /** Checks if this tool is effective against the given block considering mining tiers */
  static boolean isEffective(IToolStackView tool, BlockState state) {
    return !tool.isBroken() && tool.getHook(ToolHooks.IS_EFFECTIVE).isToolEffective(tool, state);
  }

  /** Checks if this tool's kind suits the given block, ignoring mining tiers and whether the tool is broken */
  static boolean isTypeEffective(IToolStackView tool, BlockState state) {
    return tool.getHook(ToolHooks.IS_EFFECTIVE).isToolTypeEffective(tool, state);
  }

  /** Checks if the tool's mining tier, after modifiers, is high enough to get drops from the given block */
  static boolean isCorrectTier(IToolStackView tool, BlockState state) {
    return TierSortingRegistry.isCorrectTierForDrops(MiningTierToolHook.getTier(tool), state);
  }
}
