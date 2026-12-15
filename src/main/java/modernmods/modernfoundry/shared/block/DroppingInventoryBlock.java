package modernmods.modernfoundry.shared.block;

import modernmods.hilt.block.InventoryBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;

/**
 * Inventory block that drops its contents when broken.
 * <p>
 * Hilt's {@link InventoryBlock#onRemove} looks the item handler up by position only. By then the level already holds the new state,
 * so the lookup resolves the new block's providers, finds nothing, and the contents vanish with the block entity.
 */
public abstract class DroppingInventoryBlock extends InventoryBlock {
  protected DroppingInventoryBlock(Properties properties) {
    super(properties);
  }

  /**
   * The inventory to drop when {@code state} at {@code pos} is replaced by {@code newState}, or null if there is none or the block stays.
   * Passes the old state and the block entity, which are still known here, to the capability lookup.
   */
  @Nullable
  public static IItemHandler inventoryToDrop(BlockState state, Level level, BlockPos pos, BlockState newState) {
    if (state.is(newState.getBlock())) {
      return null;
    }
    BlockEntity blockEntity = level.getBlockEntity(pos);
    return blockEntity == null ? null : level.getCapability(Capabilities.ItemHandler.BLOCK, pos, state, blockEntity, null);
  }

  @SuppressWarnings("deprecation")
  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    IItemHandler inventory = inventoryToDrop(state, level, pos, newState);
    if (inventory != null) {
      // dropping empties the stacks, so Hilt's own drop in super finds nothing even if its lookup starts working
      dropInventoryItems(state, level, pos, inventory);
    }
    super.onRemove(state, level, pos, newState, isMoving);
  }
}
