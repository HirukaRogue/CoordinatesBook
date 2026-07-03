package net.hirukarogue.coordinatesbook.network;

import net.hirukarogue.coordinatesbook.data.CoordinateList;
import net.hirukarogue.coordinatesbook.data.TPData;
import net.hirukarogue.coordinatesbook.data.placeNaming.OpenNamingScreenPayload;
import net.hirukarogue.coordinatesbook.screens.PlaceNamingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public class TPBookClientHandlers {
    public static void handleTPDataNetwork(final CoordinateList data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!context.player().level().isClientSide()) {
                return;
            }

            List<Component> pages = new ArrayList<>();
            MutableComponent pageText = Component.literal("");

            int num = 0;
            int index = 0;

            for (TPData place : data.registeredPlaces()) {
                Component hyperlink = Component.literal("- [" + place.name() + "]")
                        .withStyle(style -> style
                                .withColor(0x00AAFF)
                                .withUnderlined(false)
                                .withClickEvent(new ClickEvent(
                                        ClickEvent.Action.RUN_COMMAND,
                                        place.command()
                                ))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Clique para teleportar!")))
                        );

                final int currentIndex = index;
                Component delete = Component.literal("[❌]\n")
                        .withStyle(style -> style
                                .withColor(0xFF0000)
                                .withUnderlined(false)
                                .withClickEvent(new ClickEvent(
                                        ClickEvent.Action.RUN_COMMAND,
                                        "/coordinates delete " + currentIndex
                                ))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("§cExcluir este local")))
                        );

                pageText.append(hyperlink).append(" ").append(delete);

                num++;
                index++;

                if (place.name().length() > 15) {
                    num++;
                }

                if (num >= 14) {
                    pages.add(pageText);
                    pageText = Component.literal("");
                    num = 0;
                }
            }

            if (num > 0) {
                pages.add(pageText);
            }

            Filterable<String> titleFilterable = Filterable.passThrough("Livro de locais");

            List<Filterable<Component>> pagesFilterable = new ArrayList<>();
            for (Component page : pages) {
                pagesFilterable.add(Filterable.passThrough(page));
            }

            WrittenBookContent content = new WrittenBookContent(
                    titleFilterable,
                    Minecraft.getInstance().player.getName().getString(),
                    0,
                    pagesFilterable,
                    false
            );

            BookViewScreen.BookAccess bookAccess = new BookViewScreen.BookAccess(
                    content.pages().stream().map(net.minecraft.server.network.Filterable::raw).toList()
            );

            Minecraft.getInstance().setScreen(new BookViewScreen(bookAccess));
        });
    }

    public static void handleOpenNamingScreen(final OpenNamingScreenPayload data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!context.player().level().isClientSide()) {
                return;
            }

            Minecraft.getInstance().setScreen(new PlaceNamingScreen());
        });
    }
}

