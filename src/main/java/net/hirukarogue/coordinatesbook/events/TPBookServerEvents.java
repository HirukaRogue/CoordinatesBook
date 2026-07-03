package net.hirukarogue.coordinatesbook.events;

import net.hirukarogue.coordinatesbook.data.TPBookPlayerBind;
import net.hirukarogue.coordinatesbook.data.placeNaming.ConfirmRegistrationPayload;
import net.hirukarogue.coordinatesbook.network.TPBookPayloadHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

//aqui é onde ficam os eventos do livro (server-side only)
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

        //registro do binding do livro ao jogador
        registrar.playToServer(
                TPBookPlayerBind.TYPE,
                TPBookPlayerBind.STREAM_CODEC,
                TPBookPayloadHandler::handlePlayerBinding
        );
    }
}
