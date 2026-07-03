package net.hirukarogue.coordinatesbook.events;

import net.hirukarogue.coordinatesbook.data.CoordinateList;
import net.hirukarogue.coordinatesbook.data.placeNaming.OpenNamingScreenPayload;
import net.hirukarogue.coordinatesbook.network.TPBookClientHandlers;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class TPBookClientEvents {
    public static void registerClientNetworkStuff(final RegisterPayloadHandlersEvent event) {
        //payload dos registros
        final PayloadRegistrar registrar = event.registrar("1.0.0");

        //registro dos lugares salvos
        registrar.playToClient(
                CoordinateList.TYPE,
                CoordinateList.CODEC,
                TPBookClientHandlers::handleTPDataNetwork
        );

        //registro do pop up
        registrar.playToClient(
                OpenNamingScreenPayload.TYPE,
                OpenNamingScreenPayload.CODEC,
                TPBookClientHandlers::handleOpenNamingScreen
        );
    }
}
