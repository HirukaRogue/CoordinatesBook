package net.hirukarogue.coordinatesbook.network;

import net.hirukarogue.coordinatesbook.data.TPBookPlayerBind;
import net.hirukarogue.coordinatesbook.data.TPDataComponents;
import net.hirukarogue.coordinatesbook.data.TPData;
import net.hirukarogue.coordinatesbook.data.placeNaming.ConfirmRegistrationPayload;
import net.hirukarogue.coordinatesbook.items.coordinatesbook.CoordinatesBookItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TPBookPayloadHandler {
    // esse aqui é o algoritmo para apagar um lugar onde o jogador clicou no X
    public static void executeDeleteLogic(ServerPlayer player, int targetIndex) {
        // essa parte é para pegar o livro na mão principal
        ItemStack tpBook = player.getMainHandItem();

        // se n tiver na mão principal, ele tenta
        // pegar o livro na mão secundária do jogador
        if (!(tpBook.getItem() instanceof CoordinatesBookItem)) {
            tpBook = player.getOffhandItem();
        }

        // se o jogador n ta segurando o livro em nenhuma das mãos
        // ae apenas barra e da return
        if (!(tpBook.getItem() instanceof CoordinatesBookItem)) {
            player.sendSystemMessage(Component.literal("§cERROR: Você não tem o livro para usar esse comando"));
            return;
        }

        // aqui serve para checar se o jogador tem permissão para usar o comando /tp
        var dispatcher = player.level().getServer().getCommands().getDispatcher();
        var tpNode = dispatcher.getRoot().getChild("tp");

        // se ele tiver permissão para usar o comando /tp...
        if (tpNode != null && tpNode.getRequirement().test(player.createCommandSourceStack())) {
            // ele pega a lista de lugares salvos
            List<TPData> placeList = new ArrayList<>(tpBook.getOrDefault(
                    TPDataComponents.REGISTERED_PLACES.get(), List.of()
            ));

            // verifica se o indice é maior ou igual a 0 e se o indice
            // é menor que a quantidade de lugares
            if (targetIndex >= 0 && targetIndex < placeList.size()) {
                // e então apaga o lugar que foi clicado
                placeList.remove(targetIndex);
                tpBook.set(TPDataComponents.REGISTERED_PLACES.get(), placeList);

                PacketDistributor.sendToPlayer(player, new net.hirukarogue.coordinatesbook.data.CoordinateList(placeList));
            }
        } else {
            // se o jogador n tiver permissão para usar /tp, ae só manda uma mensagem de erro
            player.sendSystemMessage(Component.literal("§cERROR: Você não tem poder para usar esse comando"));
        }
    }

    // após o jogador clicar em confirmar, o registro será feito aqui (server-side)
    public static void handleConfirmRegistration(final ConfirmRegistrationPayload data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // aqui verifica se é server side
            if (context.player() instanceof ServerPlayer player) {
                // pega o livro na mão do jogador
                ItemStack tpBook = player.getItemInHand(player.getUsedItemHand());

                // registra o comando de teleporte para o jogador
                String tp = "/execute as " + player.getName().getString() + " run tp " + player.getName().getString() +
                        " " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ();

                // pega a lista de lugares registrado no livro
                List<TPData> placeList = new ArrayList<>(tpBook.getOrDefault(
                        TPDataComponents.REGISTERED_PLACES.get(), List.of()
                ));

                // registra o novo lugar
                TPData newPlace = new TPData(data.placeName(), tp);
                placeList.add(newPlace);

                // salva ele na lista
                tpBook.set(TPDataComponents.REGISTERED_PLACES.get(), placeList);

                // manda uma mensagem dizendo que foi registrado
                player.sendSystemMessage(Component.literal("Local '" + data.placeName() + "' registrado com sucesso!"));
            }
        });
    }

    // getter para recuperar o owner (dono) do livro
    // retorna null se o livro não estiver ligado a nenhum jogador
    public static UUID getBookOwner(ItemStack tpBook) {
        TPBookPlayerBind binding = tpBook.get(TPDataComponents.BIND_CODEC.get());
        return binding != null ? binding.player() : null;
    }

    // verifica se o livro tem um dono definido
    public static boolean hasOwner(ItemStack tpBook) {
        return tpBook.get(TPDataComponents.BIND_CODEC.get()) != null;
    }

    // handler para binding do livro ao jogador (server-side)
    public static void handlePlayerBinding(final TPBookPlayerBind data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // aqui verifica se é server side
            if (context.player() instanceof ServerPlayer player) {
                // pega o livro na mão do jogador
                ItemStack tpBook = player.getItemInHand(player.getUsedItemHand());

                // salva o dono do livro
                tpBook.set(TPDataComponents.BIND_CODEC.get(), data);

                // manda uma mensagem dizendo que foi registrado
                player.sendSystemMessage(Component.literal("Você sente sua alma sendo conectada com o livro!"));
            }
        });
    }
}
