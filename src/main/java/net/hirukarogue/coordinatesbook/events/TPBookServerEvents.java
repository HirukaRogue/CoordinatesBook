package net.hirukarogue.coordinatesbook.events;

import net.hirukarogue.coordinatesbook.data.CoordinateList;
import net.hirukarogue.coordinatesbook.data.placeNaming.ConfirmRegistrationPayload;
import net.hirukarogue.coordinatesbook.data.placeNaming.OpenNamingScreenPayload;
import net.hirukarogue.coordinatesbook.network.TPBookPayloadHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

//aqui é onde ficam os eventos do livro
public class TPBookServerEvents {
    public static void registerNetworkStuff(final RegisterPayloadHandlersEvent event) {
        //payload dos registros
        final PayloadRegistrar registrar = event.registrar("1.0.0");

        //registro da registragem do lugar
        registrar.playToServer(
                ConfirmRegistrationPayload.TYPE,
                ConfirmRegistrationPayload.CODEC,
                TPBookPayloadHandler::handleConfirmRegistration
        );
    }
}
