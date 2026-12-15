package modernmods.modernfoundry.library.tools.capability;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import modernmods.modernfoundry.compat.neoforged.neoforge.capabilities.Capability;
import modernmods.modernfoundry.compat.neoforged.neoforge.capabilities.ForgeCapabilities;
import modernmods.modernfoundry.compat.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.util.Lazy;
import modernmods.modernfoundry.compat.neoforged.neoforge.common.util.LazyOptional;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Capability provider for tool stacks, returns the proper cap for  */
public class ToolCapabilityProvider implements ICapabilityProvider {
  private static final List<BiFunction<ItemStack,Supplier<? extends IToolStackView>,IToolCapabilityProvider>> PROVIDER_CONSTRUCTORS = new ArrayList<>();

  private final Lazy<ToolStack> tool;
  private final List<IToolCapabilityProvider> providers;

  public ToolCapabilityProvider(ItemStack stack) {
    // NBT is not yet initialized when capabilities are created, so delay tool stack creation
    this.tool = Lazy.of(() -> ToolStack.from(stack));
    this.providers = PROVIDER_CONSTRUCTORS.stream().map(con -> con.apply(stack, tool)).filter(Objects::nonNull).collect(Collectors.toList());
  }

  @Nonnull
  @Override
  public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
    // the tool stack re-reads the item whenever its data changed, so no refresh is needed here
    ToolStack toolStack = tool.get();
    // return the first successful provider
    for (IToolCapabilityProvider provider : providers) {
      provider.clearCache();
      LazyOptional<T> optional = provider.getCapability(toolStack, cap);
      if (optional.isPresent()) {
        return optional;
      }
    }
    return LazyOptional.empty();
  }

  /**
   * Exposes the item, fluid and energy handlers of {@code tools} as NeoForge item capabilities.
   * NeoForge never calls the Forge-era {@code initCapabilities} hook, so without this nothing could reach a tool's inventory, tank or energy.
   * Each lookup builds a fresh provider, which reads the stack's current data.
   */
  public static void registerItemCapabilities(RegisterCapabilitiesEvent event, Item... tools) {
    event.registerItem(Capabilities.ItemHandler.ITEM, (stack, context) -> legacyCapability(stack, ForgeCapabilities.ITEM_HANDLER), tools);
    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> legacyCapability(stack, ForgeCapabilities.FLUID_HANDLER_ITEM), tools);
    event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> legacyCapability(stack, ForgeCapabilities.ENERGY), tools);
  }

  /** The handler the registered tool providers give {@code stack} for {@code capability}, or null if none applies. */
  @Nullable
  private static <T> T legacyCapability(ItemStack stack, Capability<T> capability) {
    return new ToolCapabilityProvider(stack).getCapability(capability, null).orElse(null);
  }

  /** Registers a tool capability provider constructor. Every new tool will call this constructor to create your provider.
   * Is it valid for this constructor to return null, just note that it will not be called a second time if the tools state changes. Thus you should avoid conditioning on anything other than item type */
  public static void register(BiFunction<ItemStack,Supplier<? extends IToolStackView>,IToolCapabilityProvider> constructor) {
    PROVIDER_CONSTRUCTORS.add(constructor);
  }

  /** Interface to get a capability on a tool */
  @FunctionalInterface
  public interface IToolCapabilityProvider {
    /** Gets a capability on the given tool */
    <T> LazyOptional<T> getCapability(IToolStackView tool, Capability<T> cap);

    /** Called to clear the cache of the provider */
    default void clearCache() {}
  }
}
