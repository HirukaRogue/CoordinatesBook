package net.hirukarogue.coordinatesbook;

import net.hirukarogue.coordinatesbook.data.TPDataComponents;
import net.hirukarogue.coordinatesbook.events.TPBookCommandEvents;
import net.hirukarogue.coordinatesbook.events.TPBookServerEvents;
import net.hirukarogue.coordinatesbook.items.ItemRegistry;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(CoordinatesBook.MODID)
public class CoordinatesBook {

    public static final String MODID = "coordinatesbook";

    public static final Logger LOGGER = LogUtils.getLogger();

    public CoordinatesBook(IEventBus modEventBus, ModContainer modContainer) {
        //essa parte é sempre importante para salvar tudo, tudo que você fizer
        //fazendo mod você salva aqui

        //registro do livro
        ItemRegistry.register(modEventBus);

        //registro dos dados
        TPDataComponents.register(modEventBus);

        //registro de eventos de network
        modEventBus.addListener(TPBookServerEvents::registerNetworkStuff);

        //registro dos comandos novos
        TPBookCommandEvents commandEvents = new TPBookCommandEvents();
        NeoForge.EVENT_BUS.addListener(commandEvents::onRegisterCommands);


        //resto, basicamente tudo que vem por padrão do neoforge que é
        //cruxial para que o mod funcione
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);


        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        //para o livro aparecer no criativo, isso aqui é nescessário
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ItemRegistry.TPBOOK);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
}
