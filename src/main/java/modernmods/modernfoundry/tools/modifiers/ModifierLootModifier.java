package modernmods.modernfoundry.tools.modifiers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import modernmods.hilt.loot.AbstractLootModifierBuilder.GenericLootModifierBuilder;
import modernmods.modernfoundry.common.TinkerTags;
import modernmods.modernfoundry.library.modifiers.ModifierEntry;
import modernmods.modernfoundry.library.modifiers.ModifierHooks;
import modernmods.modernfoundry.library.tools.capability.EntityModifierCapability;
import modernmods.modernfoundry.library.tools.capability.PersistentDataCapability;
import modernmods.modernfoundry.library.tools.helper.ModifierLootingHandler;
import modernmods.modernfoundry.library.tools.nbt.DummyToolStack;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import modernmods.modernfoundry.library.tools.nbt.ModDataNBT;
import modernmods.modernfoundry.library.tools.nbt.ModifierNBT;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import net.neoforged.neoforge.fluids.FluidStack;

import static modernmods.modernfoundry.library.tools.capability.fluid.ToolTankHelper.TANK_HELPER;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Global loot modifier for modifiers */
public class ModifierLootModifier extends LootModifier {
  public static final MapCodec<ModifierLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, ModifierLootModifier::new));

  protected ModifierLootModifier(LootItemCondition[] conditionsIn) {
    super(conditionsIn);
  }

  /** Creates a builder for datagen */
  public static GenericLootModifierBuilder<ModifierLootModifier> builder() {
    return new GenericLootModifierBuilder<>(ModifierLootModifier::new);
  }

  @Nonnull
  @Override
  protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    // tool is for harvest
    ItemStack stack = context.getParamOrNull(LootContextParams.TOOL);
    // block loot runs on a copy of the held tool; remember its tank so a change can be copied back (see heldOriginal)
    ItemStack lootTool = stack;
    ItemStack held = heldOriginal(lootTool, context);
    FluidStack tankBefore = held == null ? FluidStack.EMPTY : tankOf(lootTool);

    // if null, try killer entity
    if (stack == null) {
      // if this loot is due to a projectile fired by one of our tools, then use that projectile as the loot source
      // prevents weirdness when held tool switches after firing a projectile
      if (context.getParamOrNull(LootContextParams.DIRECT_ATTACKING_ENTITY) instanceof Projectile projectile) {
        ModifierNBT modifiers = EntityModifierCapability.getOrEmpty(projectile);

        // no need to build the dummy tool if we lack modifiers
        if (!modifiers.isEmpty()) {
          ModDataNBT persistentData = PersistentDataCapability.getCapability(projectile).orElseGet(ModDataNBT::new);
          IToolStackView dummyTool = new DummyToolStack(Items.AIR, modifiers, persistentData);
          for (ModifierEntry entry : modifiers) {
            entry.getHook(ModifierHooks.PROCESS_LOOT).processLoot(dummyTool, entry, generatedLoot, context);
          }
        }
        // don't run held item hook for projectiles, if you didn't put the modifier on the projectile we shouldn't count it
        return generatedLoot;
      }

      // not a projectile causing it, fetch the killer entity directly from loot context
      if (context.getParamOrNull(LootContextParams.ATTACKING_ENTITY) instanceof LivingEntity living) {
        stack = living.getItemBySlot(ModifierLootingHandler.getLootingSlot(living));
      }
    }
    // hopefully one of the two worked
    if (stack != null && stack.is(TinkerTags.Items.LOOT_CAPABLE_TOOL)) {
      ToolStack tool = ToolStack.from(stack);
      if (!tool.isBroken()) {
        for (ModifierEntry entry : tool.getModifierList()) {
          entry.getHook(ModifierHooks.PROCESS_LOOT).processLoot(tool, entry, generatedLoot, context);
        }
      }
    }
    if (held != null) {
      FluidStack copyBack = tankToCopyBack(tankBefore, tankOf(lootTool), tankOf(held));
      if (copyBack != null) {
        TANK_HELPER.setFluid(ToolStack.from(held), copyBack);
      }
    }
    return generatedLoot;
  }

  /**
   * NeoForge 21.1's {@code ServerPlayerGameMode.destroyBlock} computes block loot with {@code getMainHandItem().copy()},
   * so a tank filled during loot (Melting) only fills that copy.
   * @return the held tool {@code lootTool} was copied from; null when there is no {@code TOOL} param, it is the held
   *   stack itself (no copy), or the breaker's main hand is not the same modifiable item
   */
  @Nullable
  static ItemStack heldOriginal(@Nullable ItemStack lootTool, LootContext context) {
    if (lootTool == null || !(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity living)) {
      return null;
    }
    ItemStack held = living.getMainHandItem();
    return held != lootTool && held.getItem() instanceof IModifiable && ItemStack.isSameItem(lootTool, held) ? held : null;
  }

  /**
   * @param before the loot copy's tank before modifiers ran
   * @param after  the loot copy's tank after modifiers ran
   * @param held   the held tool's tank now
   * @return {@code after} when loot changed the copy's tank and the held tool still has the tank the copy started from;
   *   null when nothing changed, or when the held tank changed meanwhile and must not be overwritten
   */
  @Nullable
  static FluidStack tankToCopyBack(FluidStack before, FluidStack after, FluidStack held) {
    return !FluidStack.matches(before, after) && FluidStack.matches(held, before) ? after : null;
  }

  /** Reads a tool's tank without touching the stack ({@link ToolStack#copyFrom} neither creates custom data nor logs). */
  private static FluidStack tankOf(ItemStack stack) {
    return TANK_HELPER.getFluid(ToolStack.copyFrom(stack));
  }

  @Override
  public MapCodec<? extends IGlobalLootModifier> codec() {
    return CODEC;
  }
}
