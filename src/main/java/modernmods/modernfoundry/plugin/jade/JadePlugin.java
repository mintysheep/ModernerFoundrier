package modernmods.modernfoundry.plugin.jade;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.common.NeoForge;
import modernmods.modernfoundry.TConstruct;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration, found by Jade through {@link WailaPlugin} and only loaded when Jade is installed.
 * Adds {@link HarvestToolsProvider} on the client; nothing runs on the server.
 */
@WailaPlugin(TConstruct.MOD_ID)
public class JadePlugin implements IWailaPlugin {
  @Override
  public void registerClient(IWailaClientRegistration registration) {
    registration.registerBlockComponent(HarvestToolsProvider.INSTANCE, Block.class);
    // tags, materials and melting recipes decide which tools suit a block, and the client gets new recipes after the others
    NeoForge.EVENT_BUS.addListener(RecipesUpdatedEvent.class, event -> HarvestToolsProvider.INSTANCE.clearCache());
  }
}
