package modernmods.modernfoundry.plugin.jade;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.common.TinkerTags;
import modernmods.modernfoundry.library.materials.MaterialRegistry;
import modernmods.modernfoundry.library.materials.definition.MaterialVariant;
import modernmods.modernfoundry.library.tools.definition.module.mining.IsEffectiveToolHook;
import modernmods.modernfoundry.library.tools.helper.ToolBuildHandler;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import modernmods.modernfoundry.library.utils.HarvestTiers;
import modernmods.modernfoundry.tools.data.material.MaterialIds;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElement.Align;
import snownee.jade.api.ui.IElementHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adds the Foundry tools that suit the looked-at block to Jade's harvest tool row, plus a line saying whether the held item is the right one.
 * <p>
 * Jade only lists vanilla tools. This lists one wooden tool of each kind in {@link TinkerTags.Items#HARVEST} whose
 * {@link IsEffectiveToolHook#isTypeEffective} accepts the block, so a high tier requirement hides no kind; the verdict line
 * ({@link HarvestVerdict}) names the tier instead. Gating copies Jade's own harvest tool provider (creative, adventure,
 * unbreakable and effective tool options) so both appear together. Client only, registered by {@link JadePlugin}.
 */
public enum HarvestToolsProvider implements IBlockComponentProvider {
  INSTANCE;

  /** Jade option and element tag of this provider */
  private static final ResourceLocation UID = TConstruct.getResource("harvest_tools");
  /** Jade's harvest tool provider runs at -8000, so running right after it finds its row already built */
  private static final int PRIORITY = -7999;
  /** Icon scale, offset and size copied from Jade's harvest tool row so both sets of icons line up */
  private static final float ICON_SCALE = 0.75F;
  private static final Vec2 ICON_OFFSET = new Vec2(-1, -3);
  private static final Vec2 ICON_SIZE = new Vec2(10, 0);
  /** Translation key wrapping a verdict with the lowest tier that harvests the block */
  private static final String NEEDS_TIER_KEY = TConstruct.makeTranslationKey("jade", "harvest_tools.needs_tier");

  /** Wooden Foundry harvest tools, or null until they are built from the synced materials */
  @Nullable
  private List<ItemStack> woodenTools = null;
  /** Wooden tools whose kind suits each block state */
  private final Map<BlockState, List<ItemStack>> suitedTools = new HashMap<>();

  /** Forgets the built tools; called when the client receives new recipes, the last of tags, materials and recipes to arrive */
  void clearCache() {
    woodenTools = null;
    suitedTools.clear();
  }

  @Override
  public ResourceLocation getUid() {
    return UID;
  }

  @Override
  public int getDefaultPriority() {
    return PRIORITY;
  }

  @Override
  public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
    Player player = accessor.getPlayer();
    Level level = accessor.getLevel();
    BlockPos pos = accessor.getPosition();
    BlockState state = accessor.getBlockState();
    MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
    GameType gameType = gameMode == null ? GameType.SURVIVAL : gameMode.getPlayerMode();
    if (((player.isCreative() || player.isSpectator()) && !config.get(JadeIds.MC_HARVEST_TOOL_CREATIVE))
        || (gameType == GameType.ADVENTURE && player.blockActionRestricted(level, pos, gameType))
        // Jade shows "Unbreakable" instead
        || state.getDestroyProgress(player, level, pos) <= 0
        || (!state.requiresCorrectToolForDrops() && !config.get(JadeIds.MC_EFFECTIVE_TOOL))) {
      return;
    }
    List<ItemStack> tools = suitedTools(state);
    // read before adding icons, which may join Jade's row
    boolean jadeListsTools = !tooltip.get(JadeIds.MC_HARVEST_TOOL).isEmpty();
    if (!tools.isEmpty()) {
      appendIcons(tooltip, tools, config.get(JadeIds.MC_HARVEST_TOOL_NEW_LINE));
    }
    // blocks no tool suits, such as glass, only need a verdict when they drop nothing without a tool
    if (jadeListsTools || !tools.isEmpty() || state.requiresCorrectToolForDrops()) {
      tooltip.add(IElementHelper.get().text(verdictLine(player, level, pos, state)));
    }
  }

  /** Gets the wooden tools whose kind suits the block, empty until the client has the materials to build them */
  private List<ItemStack> suitedTools(BlockState state) {
    List<ItemStack> tools = woodenTools();
    if (tools == null) {
      return List.of();
    }
    return suitedTools.computeIfAbsent(state, key -> tools.stream().filter(tool -> IsEffectiveToolHook.isTypeEffective(ToolStack.from(tool), key)).toList());
  }

  /** Builds one wooden tool per harvest tool item once materials are synced, or returns null before that */
  @Nullable
  private List<ItemStack> woodenTools() {
    if (woodenTools == null && MaterialRegistry.isFullyLoaded()) {
      MaterialVariant wood = MaterialVariant.of(MaterialRegistry.getMaterial(MaterialIds.wood));
      List<ItemStack> tools = new ArrayList<>();
      for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(TinkerTags.Items.HARVEST)) {
        // a tool without its definition data cannot mine anything, so it suits no block
        if (holder.value() instanceof IModifiable modifiable && modifiable.getToolDefinition().isDataLoaded()) {
          ItemStack tool = ToolBuildHandler.createSingleMaterial(modifiable, wood);
          if (tool.isEmpty()) {
            TConstruct.LOG.warn("Jade harvest tools: no part of {} accepts {}, so it is not listed", holder.getRegisteredName(), MaterialIds.wood);
          } else {
            tools.add(tool);
          }
        }
      }
      woodenTools = List.copyOf(tools);
    }
    return woodenTools;
  }

  /** Adds the icons after Jade's own harvest icons, or starts a row laid out like Jade's when it lists none */
  private static void appendIcons(ITooltip tooltip, List<ItemStack> tools, boolean newLine) {
    IElementHelper helper = IElementHelper.get();
    List<IElement> icons = new ArrayList<>(tools.size() + 1);
    for (ItemStack tool : tools) {
      icons.add(helper.item(tool, ICON_SCALE).translate(ICON_OFFSET).size(ICON_SIZE).tag(UID).message(null));
    }
    boolean joinedJadeRow = tooltip.replace(JadeIds.MC_HARVEST_TOOL, rows -> {
      // Jade's elements all sit on one row; its spacer comes first and carries the row's alignment
      List<IElement> row = new ArrayList<>(rows.getFirst());
      Align align = row.getFirst().getAlignment();
      icons.forEach(icon -> icon.align(align));
      row.addAll(icons);
      List<List<IElement>> joinedRows = new ArrayList<>(rows);
      joinedRows.set(0, row);
      return joinedRows;
    });
    if (!joinedJadeRow) {
      icons.addFirst(helper.spacer(newLine ? -2 : 5, newLine ? 10 : 0).tag(UID));
      if (newLine) {
        tooltip.add(icons);
      } else {
        icons.forEach(icon -> icon.align(Align.RIGHT));
        tooltip.append(0, icons);
      }
    }
  }

  /** Says whether the held item is the right one for the block: green if so, red if the block would drop nothing, yellow if it only mines slowly */
  private static Component verdictLine(Player player, Level level, BlockPos pos, BlockState state) {
    boolean drops = player.hasCorrectToolForDrops(state, level, pos);
    HarvestVerdict verdict = HarvestVerdict.of(player.getMainHandItem(), state, drops);
    IThemeHelper theme = IThemeHelper.get();
    MutableComponent text = Component.translatable(verdict.translationKey());
    if (verdict == HarvestVerdict.RIGHT_TOOL) {
      return theme.success(text);
    }
    Tier neededTier = HarvestTiers.lowestCorrectTier(state);
    if (neededTier != null && neededTier != HarvestTiers.minTier()) {
      text = Component.translatable(NEEDS_TIER_KEY, text, HarvestTiers.getName(neededTier));
    }
    return drops ? theme.warning(text) : theme.danger(text);
  }
}
