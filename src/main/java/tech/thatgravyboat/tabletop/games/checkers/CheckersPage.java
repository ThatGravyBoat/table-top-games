package tech.thatgravyboat.tabletop.games.checkers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector2i;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.tabletop.games.base.Game;

import javax.annotation.Nonnull;
import java.util.List;

public class CheckersPage extends Game.Page {

    private final CheckersGame game;
    private final CheckersBoard.Player self;

    private Vector2i selected = null;
    private boolean canReselect = true;

    public CheckersPage(@Nonnull PlayerRef playerRef, @Nonnull CheckersGame game, CheckersBoard.Player self) {
        super(playerRef);

        this.game = game;
        this.self = self;
    }

    private CheckersBoard.Player self() {
        return this.self;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        var board = this.game.board();
        var rotate = this.self() == CheckersBoard.Player.BLACK;
        var isTurn = this.game.turn() == this.self() && !this.game.isEnded();

        ui.append("TableTop/Checkers.ui");
        ui.clear("#Content");
        ui.set("#YourTurn.Text", isTurn ? "Your Turn!" : this.game.isEnded() ? "Game Over!" : "");
        ui.set("#Player1Name.Text", this.game.getPlayer1Name());
        ui.set("#Player2Name.Text", this.game.getPlayer2Name());

        var possibleMoves = this.selected != null ?
                board.getPossibleJumps(this.self(), this.selected.x, this.selected.y, false) :
                List.<Vector2i>of();

        for (int row = 0; row < 8; row++) {
            ui.appendInline("#Content", "Group { LayoutMode: Left; Anchor: (Top: 0); }");

            ui.appendInline(
                    "#Content[%d]".formatted(row),
                    """
                    Label {
                        Anchor: (Top: 10, Width: 70);
                        Text: "%s";
                        Style: (
                            HorizontalAlignment: Center,
                            FontSize: 30,
                            FontName: "Secondary",
                            TextColor: #3d5a85
                        );
                    }
                    """.formatted("ABCDEFGH".charAt(rotate ? 7 - row : row))
            );

            for (int col = 0; col < 8; col++) {
                var x = rotate ? 7 - col : col;
                var y = rotate ? 7 - row : row;
                var piece = board.get(x, y);
                var isSelected = selected != null && selected.x == x && selected.y == y;
                var canMoveTo = possibleMoves.contains(new Vector2i(x, y));

                ui.appendInline(
                        "#Content[%d]".formatted(row),
                        CheckersPageComponent.create(piece, x, y, isSelected, canMoveTo)
                );

                if (isTurn) {
                    var canSelect = piece != null && piece.player() == this.self() && (this.selected == null || this.canReselect);

                    if (canSelect && !board.getPossibleJumps(this.self(), x, y, false).isEmpty()) {
                        events.addEventBinding(
                                CustomUIEventBindingType.Activating,
                                "#Content[%d][%d] #Piece".formatted(row, col + 1),
                                EventData.of("pos", "%d/%d".formatted(y, x))
                        );
                    } else if (piece == null && selected != null && canMoveTo) {
                        events.addEventBinding(
                                CustomUIEventBindingType.Activating,
                                "#Content[%d][%d]".formatted(row, col + 1),
                                EventData.of("pos", "%d/%d".formatted(y, x))
                        );
                    }
                }
            }
        }

        ui.appendInline("#Content", "Group { LayoutMode: Left; Anchor: (Top: 0, Left: 64); }");
        for (int col = 0; col < 8; col++) {
            ui.appendInline(
                    "#Content[8]",
                    """
                    Label {
                        Anchor: (Top: 10, Width: 70);
                        Text: "%s";
                        Style: (
                            HorizontalAlignment: Center,
                            FontSize: 30,
                            FontName: "Secondary",
                            TextColor: #3d5a85
                        );
                    }
                    """.formatted((rotate ? 7 - col : col) + 1)
            );
        }

        ui.clear("#Moves");

        for (var move : board.moves()) {
            var from = "%c%d".formatted("ABCDEFGH".charAt(move.fromY()), move.fromX() + 1);
            var to = "%c%d".formatted("ABCDEFGH".charAt(move.toY()), move.toX() + 1);
            var name = switch (move.piece().player()) {
                case WHITE -> "White";
                case BLACK -> "Black";
            };


            ui.appendInline("#Moves", "Label { Text: \"%s moved from %s -> %s\"; }".formatted(name, from, to));
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, String rawData) {
        try {
            var data = ((JsonObject) JsonParser.parseString(rawData));
            var pos = data.get("pos").getAsString().split("/");
            var row = Byte.parseByte(pos[0]);
            var column = Byte.parseByte(pos[1]);
            var board = this.game.board();

            var piece = board.get(column, row);
            if (piece != null && piece.player() == this.self() && (this.selected == null || this.canReselect)) {
                this.selected = new Vector2i(column, row);
                this.rebuild();
            } else if (this.selected != null && piece == null) {
                var result = board.move(this.self(), this.selected.x, this.selected.y, column, row);
                switch (result) {
                    case VALID, INVALID -> {
                        this.selected = null;
                        this.canReselect = true;
                        this.game.nextTurn();
                    }
                    case JUMP_AVAILABLE -> {
                        this.selected = new Vector2i(column, row);
                        this.canReselect = false;
                        this.rebuild();
                    }
                }
            }
        } catch (Exception e) {
            this.game.stop();
        }
    }
}
