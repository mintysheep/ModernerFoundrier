package modernmods.modernfoundry.tools.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import modernmods.hilt.command.HiltCommand;
import modernmods.hilt.fluid.FluidTransferHelper;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.common.TinkerTags;
import modernmods.modernfoundry.common.config.Config;
import modernmods.modernfoundry.library.modifiers.ModifierId;
import modernmods.modernfoundry.library.tools.SlotType;
import modernmods.modernfoundry.library.tools.nbt.ModDataNBT;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import modernmods.modernfoundry.library.utils.TagUtil;
import modernmods.modernfoundry.library.utils.Util;
import modernmods.modernfoundry.tools.TinkerModifiers;
import modernmods.modernfoundry.tools.modifiers.slotless.CreativeSlotModifier;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class CreativeSlotItem extends Item {
  private static final String NBT_KEY = "slot";
  private static final String TOOLTIP = TConstruct.makeTranslationKey("item", "creative_slot.tooltip");
  private static final Component TOOLTIP_MISSING = TConstruct.makeTranslation("item", "creative_slot.missing").withStyle(ChatFormatting.RED);
  private static final Component CREATIVE_ONLY = TConstruct.makeTranslation("item", "creative_slot.only").withStyle(ChatFormatting.RED);

  public CreativeSlotItem(Properties properties) {
    super(properties);
  }

  /** Gets the value of the slot tag from the given stack */
  @Nullable
  public static SlotType getSlot(ItemStack stack) {
    CompoundTag nbt = TagUtil.getTag(stack);
    if (nbt != null && nbt.contains(NBT_KEY, Tag.TAG_STRING)) {
      return SlotType.getIfPresent(nbt.getString(NBT_KEY));
    }
    return null;
  }

  /** Makes an item stack with the given slot type */
  public static ItemStack withSlot(ItemStack stack, SlotType type) {
    CompoundTag tag = TagUtil.getOrCreateTag(stack);
    tag.putString(NBT_KEY, type.getName());
    TagUtil.setTag(stack, tag);
    return stack;
  }

  @Override
  public String getDescriptionId(ItemStack stack) {
    SlotType slot = getSlot(stack);
    String originalKey = getDescriptionId();
    if (slot != null) {
      String betterKey = originalKey + "." + slot.getName();
      if (Util.canTranslate(betterKey)) {
        return betterKey;
      }
    }
    return originalKey;
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    SlotType slot = getSlot(stack);
    if (slot != null) {
      tooltip.add(Component.translatable(TOOLTIP, slot.getDisplayName()).withStyle(ChatFormatting.GRAY));
    } else {
      tooltip.add(TOOLTIP_MISSING);
    }
  }

  /** Adds all variants of this slot item to the creative tab */
  public void addVariants(Consumer<ItemStack> items) {
    Collection<SlotType> allTypes = SlotType.getAllSlotTypes();
    if (allTypes.isEmpty()) {
      items.accept(new ItemStack(this));
    } else {
      for (SlotType type : allTypes) {
        items.accept(withSlot(new ItemStack(this), type));
      }
    }
  }

  /** Checks if the given player may apply this item */
  public static boolean canApply(Player player) {
    return player.isCreative() || (Config.COMMON.quickApplyToolModifiersSurvival.get() && player.hasPermissions(HiltCommand.PERMISSION_GAME_COMMANDS));
  }

  /**
   * Whether this side applies a creative slot or modifier crystal click. The server always does.
   * The client applies only in creative mode in the player's own inventory (the creative screen counts), as the server never sees those clicks; in other menus the server handles them.
   */
  public static boolean canApplyOnSide(boolean clientSide, boolean creative, int containerId) {
    return !clientSide || (creative && containerId == InventoryMenu.CONTAINER_ID);
  }

  /** {@link #canApplyOnSide(boolean, boolean, int)} for the player's side, game mode and open menu. */
  public static boolean canApplyOnSide(Player player) {
    return canApplyOnSide(player.level().isClientSide, player.isCreative(), player.containerMenu.containerId);
  }

  /** Returns a copy of the creative slot {@code counts} with {@code change} added to {@code slotName}; a count that reaches 0 is removed. */
  public static CompoundTag withSlotCount(CompoundTag counts, String slotName, int change) {
    CompoundTag updated = counts.copy();
    int count = updated.getInt(slotName) + change;
    if (count == 0) {
      updated.remove(slotName);
    } else {
      updated.putInt(slotName, count);
    }
    return updated;
  }

  /** Common logic between two stack methods */
  private static boolean handleStackOn(ItemStack stack, ItemStack toolItem, Player player, int amount) {
    SlotType slotType = getSlot(stack);
    if (slotType != null && !toolItem.isEmpty() && toolItem.is(TinkerTags.Items.MODIFIABLE)) {
      if (canApplyOnSide(player)) {
        if (canApply(player)) {
          ToolStack tool = ToolStack.from(toolItem);
          // do nothing if the tool already has 0 slots and we are removing
          if (tool.getFreeSlots(slotType) + amount < 0) {
            return true;
          }

          ModifierId creative = TinkerModifiers.creativeSlot.getId();
          int currentLevel = tool.getModifierLevel(creative);
          // put the new counts rather than editing the stored compound: only put and remove reach the item stack
          ModDataNBT persistentData = tool.getPersistentData();
          CompoundTag slots = withSlotCount(persistentData.getCompound(CreativeSlotModifier.KEY_SLOTS), slotType.getName(), amount);
          if (slots.isEmpty()) {
            // if no slots exist anymore, remove the creative modifier
            persistentData.remove(CreativeSlotModifier.KEY_SLOTS);
            tool.removeModifier(creative, currentLevel);
          } else {
            // counts go in first, the rebuild reads them
            persistentData.put(CreativeSlotModifier.KEY_SLOTS, slots);
            if (currentLevel == 0) {
              tool.addModifier(creative, 1);
            } else {
              tool.rebuildStats();
            }
          }
          if (amount > 0) {
            FluidTransferHelper.playUISound(player, SoundEvents.ENCHANTMENT_TABLE_USE);
          } else {
            FluidTransferHelper.playUISound(player, SoundEvents.GRINDSTONE_USE);
          }
        } else if (!player.isCreative()) {
          player.displayClientMessage(CREATIVE_ONLY, false);
        }
      }
      return true;
    }
    return false;
  }

  @Override
  public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
    if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
      // click tool with item - add slot
      return handleStackOn(stack, slot.getItem(), player, stack.getCount());
    }
    return false;
  }

  @Override
  public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack toolItem, Slot slot, ClickAction action, Player player, SlotAccess access) {
    if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
      // click item with tool - remove slot
      return handleStackOn(stack, toolItem, player, -stack.getCount());
    }
    return false;
  }
}
