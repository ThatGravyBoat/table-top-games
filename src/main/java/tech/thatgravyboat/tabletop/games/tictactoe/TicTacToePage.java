package tech.thatgravyboat.tabletop.games.tictactoe;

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

public class TicTacToePage extends Game.Page {

    public static final String BUTTON = """
    Button {
      Anchor: (Width: 150, Height: 150, Left: 8, Top: 8, Right: 8, Bottom: 8);
      Style: (
        Default: (Background: PatchStyle(TexturePath: "Common/SecondaryButton.png", Border: 4)),
        Hovered: (Background: PatchStyle(TexturePath: "Common/SecondaryButtonHovered.png", Border: 4))
      );
    
      Label {
        Style: (FontSize: 50, HorizontalAlignment: Center, VerticalAlignment: Center);
        Text: "%s";
      }
    }
    """;

    private final HytaleLogger logger = HytaleLogger.get("TicTacToePage");
    private final TicTacToeGame game;
    private final byte self;

    public TicTacToePage(@Nonnull PlayerRef playerRef, @Nonnull TicTacToeGame game, byte self) {
        super(playerRef);

        this.game = game;
        this.self = self;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        var board = this.game.board();
        var isTurn = this.game.turn() == this.self && !this.game.isEnded();

        ui.append("TableTop/TicTacToe.ui");
        ui.clear("#Board");
        ui.set("#YourTurn.Text", isTurn ? "Your Turn!" : this.game.isEnded() ? "Game Over!" : "");
        ui.set("#Player1Name.Text", this.game.player1() == null ? "Waiting for Player..." : this.game.player1().getUsername());
        ui.set("#Player2Name.Text", this.game.player2() == null ? "Waiting for Player..." : this.game.player2().getUsername());

        for (int row = 0; row < board.length; row++) {
            ui.appendInline("#Board", "Group { LayoutMode: Left; Anchor: (Top: 0); }");

            for (int col = 0; col < board[row].length; col++) {
                var value = board[row][col];
                if (value == 0) {
                    ui.appendInline("#Board[%d]".formatted(row), BUTTON.formatted(""));
                    if (isTurn) {
                        events.addEventBinding(
                                CustomUIEventBindingType.Activating,
                                "#Board[%d][%d]".formatted(row, col),
                                EventData.of("pos", "%d/%d".formatted(row, col))
                        );
                    }
                } else {
                    var base = switch (value) {
                        case 1 -> "X";
                        case 2 -> "O";
                        default -> "";
                    };
                    ui.appendInline("#Board[%d]".formatted(row), BUTTON.formatted(base));
                }
            }
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, String rawData) {
        try {
            var data = ((JsonObject) JsonParser.parseString(rawData));
            var pos = data.get("pos").getAsString().split("/");
            var row = Byte.parseByte(pos[0]);
            var column = Byte.parseByte(pos[1]);

            this.game.makeMove(column, row);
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
