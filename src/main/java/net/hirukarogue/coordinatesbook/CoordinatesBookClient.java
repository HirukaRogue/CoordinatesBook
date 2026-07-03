package net.hirukarogue.coordinatesbook;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.hirukarogue.coordinatesbook.events.TPBookClientEvents;


@Mod(value = CoordinatesBook.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = CoordinatesBook.MODID, value = Dist.CLIENT)
public class CoordinatesBookClient {
    public CoordinatesBookClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        // register client-only network handlers on the client event bus
        NeoForge.EVENT_BUS.addListener(TPBookClientEvents::registerClientNetworkStuff);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {

    }
}
