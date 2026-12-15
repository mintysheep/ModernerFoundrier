package modernmods.modernfoundry.tools.modules;

import net.minecraft.world.level.block.state.BlockState;
import modernmods.modernfoundry.compat.neoforged.neoforge.common.TierSortingRegistry;
import modernmods.hilt.data.loadable.primitive.BooleanLoadable;
import modernmods.hilt.data.loadable.primitive.IntLoadable;
import modernmods.hilt.data.loadable.record.RecordLoadable;
import modernmods.hilt.data.predicate.IJsonPredicate;
import modernmods.hilt.data.predicate.block.BlockPredicate;
import modernmods.modernfoundry.library.module.HookProvider;
import modernmods.modernfoundry.library.module.ModuleHook;
import modernmods.modernfoundry.library.recipe.melting.MeltingRecipeLookup;
import modernmods.modernfoundry.library.tools.capability.fluid.ToolTankHelper;
import modernmods.modernfoundry.library.tools.definition.module.ToolHooks;
import modernmods.modernfoundry.library.tools.definition.module.ToolModule;
import modernmods.modernfoundry.library.tools.definition.module.mining.IsEffectiveModule;
import modernmods.modernfoundry.library.tools.definition.module.mining.IsEffectiveToolHook;
import modernmods.modernfoundry.library.tools.definition.module.mining.MiningTierToolHook;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;

import java.util.List;

/**
 * Module that makes a tool with a tank effective on blocks that have a valid melting recipe at {@link #temperature}.
 * Tank contents are deliberately ignored: a block whose fluid does not fit (full tank, other fluid) used to count as
 * the wrong tool, and vanilla then dropped nothing. {@link MeltingModule#processLoot} only melts what fits and keeps the rest.
 */
public record MeltingFluidEffectiveModule(IJsonPredicate<BlockState> predicate, int temperature, boolean ignoreTier) implements ToolModule, IsEffectiveToolHook {
  private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<MeltingFluidEffectiveModule>defaultHooks(ToolHooks.IS_EFFECTIVE);
  public static final RecordLoadable<MeltingFluidEffectiveModule> LOADER = RecordLoadable.create(
    BlockPredicate.LOADER.directField("predicate_type", MeltingFluidEffectiveModule::predicate),
    IntLoadable.FROM_ZERO.requiredField("temperature", MeltingFluidEffectiveModule::temperature),
    BooleanLoadable.INSTANCE.defaultField("ignore_tier", false, MeltingFluidEffectiveModule::ignoreTier),
    MeltingFluidEffectiveModule::new);

  @Override
  public RecordLoadable<MeltingFluidEffectiveModule> getLoader() {
    return LOADER;
  }

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    return DEFAULT_HOOKS;
  }

  @Override
  public boolean isToolEffective(IToolStackView tool, BlockState state) {
    // outer predicate and a tank are required; the tank's contents are not (see class doc)
    return predicate.matches(state)
           && ToolTankHelper.TANK_HELPER.getCapacity(tool) > 0
           && !MeltingRecipeLookup.findResult(state.getBlock(), temperature).isEmpty()
           // tier must also match
           && (ignoreTier || TierSortingRegistry.isCorrectTierForDrops(MiningTierToolHook.getTier(tool), state));
  }
}
