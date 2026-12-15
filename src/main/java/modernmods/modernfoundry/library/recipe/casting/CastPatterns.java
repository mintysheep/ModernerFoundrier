package modernmods.modernfoundry.library.recipe.casting;

import modernmods.modernfoundry.common.TinkerTags;
import modernmods.modernfoundry.library.materials.definition.IMaterial;
import modernmods.modernfoundry.library.materials.definition.MaterialVariantId;
import modernmods.modernfoundry.library.recipe.material.MaterialRecipeCache;
import modernmods.modernfoundry.library.tools.part.IMaterialItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;

import java.util.List;

/** Rules for the pattern item a gold cast is poured around: it burns away only if its material is flammable. */
public final class CastPatterns {
  private CastPatterns() {}

  /** Whether casting {@code result} around {@code pattern} leaves the pattern on the table: true for gold casts whose pattern's material does not burn. */
  public static boolean keepsPattern(ItemStack result, ItemStack pattern) {
    return result.is(TinkerTags.Items.GOLD_CASTS) && !isMaterialFlammable(pattern);
  }

  /** Whether the material of {@code pattern} burns. Material items such as tool parts check the items of their material; other items check themselves. */
  public static boolean isMaterialFlammable(ItemStack pattern) {
    return materialItems(pattern).stream().anyMatch(CastPatterns::isFlammable);
  }

  /** The items that stand for the material of {@code pattern}: its material's items, or {@code pattern} itself when it has no known material. */
  static List<ItemStack> materialItems(ItemStack pattern) {
    MaterialVariantId variant = IMaterialItem.getMaterialFromStack(pattern);
    if (IMaterial.UNKNOWN_ID.equals(variant)) {
      return List.of(pattern);
    }
    List<ItemStack> items = MaterialRecipeCache.getItems(variant);
    if (items.isEmpty()) {
      // a part may name the default variant while the recipes name specific ones, such as a kind of wood
      items = MaterialRecipeCache.getVariants(variant.getId()).stream().flatMap(other -> MaterialRecipeCache.getItems(other).stream()).toList();
    }
    return items.isEmpty() ? List.of(pattern) : items;
  }

  /** Whether {@code stack} burns: it is furnace fuel, or it places a block that catches fire. */
  public static boolean isFlammable(ItemStack stack) {
    return stack.getBurnTime(null) > 0
      || stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock().defaultBlockState().isFlammable(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP);
  }
}
