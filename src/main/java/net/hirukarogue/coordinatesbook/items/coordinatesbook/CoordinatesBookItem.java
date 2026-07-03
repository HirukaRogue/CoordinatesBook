package net.hirukarogue.coordinatesbook.items.coordinatesbook;

import net.hirukarogue.coordinatesbook.data.CoordinateList;
import net.hirukarogue.coordinatesbook.data.TPBookPlayerBind;
import net.hirukarogue.coordinatesbook.data.TPDataComponents;
import net.hirukarogue.coordinatesbook.data.TPData;
import net.hirukarogue.coordinatesbook.data.placeNaming.OpenNamingScreenPayload;
import net.hirukarogue.coordinatesbook.network.TPBookPayloadHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

public class CoordinatesBookItem extends Item {
    public CoordinatesBookItem(Properties properties) {
        super(properties);
    }

    //aqui registra-se a funcionalidade do item
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        //verifica se é lado server
        if (!level.isClientSide()) {
            //aqui é para verificar se o jogador tem permissão para usar o comando /tp
            var dispatcher = player.level().getServer().getCommands().getDispatcher();
            var tpNode = dispatcher.getRoot().getChild("tp");

            //se tiver permissão...
            if (tpNode != null && tpNode.getRequirement().test(player.createCommandSourceStack())) {
                //pega o item na mão do jogador
                ItemStack itemStack = player.getItemInHand(usedHand);

                UUID owner = TPBookPayloadHandler.getBookOwner(itemStack);

                if (owner == null) {
                    if (!(player instanceof ServerPlayer)) {
                        player.sendSystemMessage(Component.literal("§cERROR: Você não é um jogador de servidor"));
                        return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide());
                    }
                    PacketDistributor.sendToServer(new TPBookPlayerBind(player.getUUID()));
                } else if (!owner.equals(player.getUUID())) {
                    player.sendSystemMessage(Component.literal("Este livro já está conectado com a alma de outra pessoa para poder usar"));
                    return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide());
                }

                //verifica se o player está apertando shift
                if (player.isCrouching()) {
                    //abre o pop up de registro do local
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayer(serverPlayer, new OpenNamingScreenPayload());
                    }

                    return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide());
                } else {
                    //pega a lista de itens salvos
                    List<TPData> locaisSalvos = itemStack.getOrDefault(
                            TPDataComponents.REGISTERED_PLACES.get(),
                            List.of()
                    );

                    //abre o livro
                    if (player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayer(serverPlayer, new CoordinateList(locaisSalvos));
                    }

                    return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
                }
            } else {
                //caso o jogador não tenha permissão para usar /tp, manda essa mensagem temática
                player.sendSystemMessage(Component.literal("Você não tem poder para usar esse livro"));
                return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide());
            }
        }

        return super.use(level, player, usedHand);
    }
}
