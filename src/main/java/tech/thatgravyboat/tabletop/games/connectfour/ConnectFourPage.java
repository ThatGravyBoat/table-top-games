package tech.thatgravyboat.tabletop.games.connectfour;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.tabletop.games.base.Game;

import javax.annotation.Nonnull;

public class ConnectFourPage extends Game.Page {

    public static final String BUTTON = """
    Button {
      Anchor: (Width: 84, Height: 84, Left: 3, Top: 3, Right: 3, Bottom: 3);
      Padding: (Full: 10);
      Style: (
        Default: (Background: "TableTop/ConnectFour/%s.png"),
        Hovered: (Background: "TableTop/ConnectFour/%s.png")
      );
    }
    """;

    private final HytaleLogger logger = HytaleLogger.get("ConnectFourPage");
    private final ConnectFourGame game;
    private final byte self;

    public ConnectFourPage(@Nonnull PlayerRef playerRef, @Nonnull ConnectFourGame game, byte self) {
        super(playerRef);

        this.game = game;
        this.self = self;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        var board = this.game.board();
        var isTurn = this.game.turn() == this.self && !this.game.isEnded();

        ui.append("TableTop/ConnectFour.ui");
        ui.clear("#Content");
        ui.set("#YourTurn.Text", isTurn ? "Your Turn!" : this.game.isEnded() ? "Game Over!" : "");
        ui.set("#Player1Name.Text", this.game.getPlayer1Name());
        ui.set("#Player2Name.Text", this.game.getPlayer2Name());

        for (int row = 0; row < board.length; row++) {
            ui.appendInline("#Content", "Group { LayoutMode: Left; Anchor: (Top: 0); }");

            for (int col = 0; col < board[row].length; col++) {
                var value = board[row][col];
                if (value == 0) {
                    ui.appendInline("#Content[%d]".formatted(row), BUTTON.formatted("Empty", "EmptyHovered"));
                    if (isTurn) {
                        events.addEventBinding(
                                CustomUIEventBindingType.Activating,
                                "#Content[%d][%d]".formatted(row, col),
                                EventData.of("column", String.valueOf(col))
                        );
                    }
                } else {
                    var base = switch (value) {
                        case 1 -> "Red";
                        case 2 -> "Yellow";
                        default -> "Empty";
                    };
                    ui.appendInline("#Content[%d]".formatted(row), BUTTON.formatted(base, base));
                }
            }
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, String rawData) {
        try {
            var data = ((JsonObject) JsonParser.parseString(rawData));
            var column = Byte.parseByte(data.get("column").getAsString());

            this.game.makeMove(column);
        } catch (Exception e) {
            logger.atSevere().withCause(e).log("Failed to handle data event: %s".formatted(rawData));
            this.game.stop();
        }
    }

    @Override
    public void onDismiss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        super.onDismiss(ref, store);
    }
}
