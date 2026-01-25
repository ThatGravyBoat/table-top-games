package tech.thatgravyboat.tabletop.games.checkers;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import tech.thatgravyboat.tabletop.games.base.AbstractTwoPlayerGame;
import tech.thatgravyboat.tabletop.games.base.Game;
import tech.thatgravyboat.tabletop.games.base.GameBlockState;

public class CheckersGame extends AbstractTwoPlayerGame<Game.Page> {

    private CheckersBoard board = new CheckersBoard();
    private CheckersBoard.Player turn = CheckersBoard.Player.BLACK;

    public CheckersBoard.Player turn() {
        return this.turn;
    }

    public CheckersBoard board() {
        return this.board;
    }

    public void nextTurn() {
        this.turn = this.turn == CheckersBoard.Player.WHITE ? CheckersBoard.Player.BLACK : CheckersBoard.Player.WHITE;
        var winner = this.board.getWinner();
        if (winner != null) {
            this.end(winner == CheckersBoard.Player.WHITE ? PLAYER_2 : PLAYER_1);
        }
        this.rebuild();
    }

    @Override
    public void stop() {
        super.stop();

        this.turn = CheckersBoard.Player.BLACK;
        this.board = new CheckersBoard();
    }

    @Override
    protected Page createPage(PlayerRef playerRef, byte playerNumber) {
        return switch (playerNumber) {
            case PLAYER_1 -> new CheckersPage(playerRef, this, CheckersBoard.Player.BLACK);
            case PLAYER_2 -> new CheckersPage(playerRef, this, CheckersBoard.Player.WHITE);
            default -> throw new IllegalArgumentException("Invalid player number: " + playerNumber);
        };
    }

    @SuppressWarnings("removal")
    public static class CheckersBlockState extends GameBlockState {

        public static final Codec<CheckersBlockState> CODEC = BuilderCodec.builder(
                CheckersBlockState.class,
                CheckersBlockState::new,
                BlockState.BASE_CODEC
        ).build();

        protected CheckersBlockState() {
            super(CheckersGame::new);
        }
    }
}
