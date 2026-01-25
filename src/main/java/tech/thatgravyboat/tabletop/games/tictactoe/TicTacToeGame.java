package tech.thatgravyboat.tabletop.games.tictactoe;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import tech.thatgravyboat.tabletop.games.base.AbstractTwoPlayerGame;
import tech.thatgravyboat.tabletop.games.base.GameBlockState;

import java.util.Arrays;

public class TicTacToeGame extends AbstractTwoPlayerGame<TicTacToePage> {

    private final byte[][] board = new byte[3][3];
    private byte turn = PLAYER_1;

    public TicTacToeGame() {
    }

    @Override
    protected TicTacToePage createPage(PlayerRef playerRef, byte playerNumber) {
        return new TicTacToePage(playerRef, this, playerNumber);
    }

    @Override
    public void stop() {
        super.stop();

        this.turn = PLAYER_1;
        for (byte[] row : this.board) {
            Arrays.fill(row, EMPTY);
        }
    }

    private boolean isWinningState() {
        if (this.board[0][0] == this.turn && this.board[0][1] == this.turn && this.board[0][2] == this.turn) return true;
        if (this.board[1][0] == this.turn && this.board[1][1] == this.turn && this.board[1][2] == this.turn) return true;
        if (this.board[2][0] == this.turn && this.board[2][1] == this.turn && this.board[2][2] == this.turn) return true;

        if (this.board[0][0] == this.turn && this.board[1][0] == this.turn && this.board[2][0] == this.turn) return true;
        if (this.board[0][1] == this.turn && this.board[1][1] == this.turn && this.board[2][1] == this.turn) return true;
        if (this.board[0][2] == this.turn && this.board[1][2] == this.turn && this.board[2][2] == this.turn) return true;

        if (this.board[0][0] == this.turn && this.board[1][1] == this.turn && this.board[2][2] == this.turn) return true;
        if (this.board[0][2] == this.turn && this.board[1][1] == this.turn && this.board[2][0] == this.turn) return true;

        return false;
    }

    private boolean isTieState() {
        for (byte[] row : this.board) {
            for (byte cell : row) {
                if (cell == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public void makeMove(byte x, byte y) {
        if (this.board[y][x] != EMPTY) return;
        this.board[y][x] = this.turn;

        if (this.isWinningState()) {
            this.end(this.turn);
        } else if (this.isTieState()) {
            this.end(EMPTY);
        }else {
            this.turn = this.turn == PLAYER_1 ? PLAYER_2 : PLAYER_1;
        }
        this.rebuild();
    }

    public byte[][] board() {
        return this.board;
    }

    public byte turn() {
        return this.turn;
    }

    @SuppressWarnings("removal")
    public static class TicTacToeBlockState extends GameBlockState {

        public static final Codec<TicTacToeBlockState> CODEC = BuilderCodec.builder(
                TicTacToeBlockState.class,
                TicTacToeBlockState::new,
                BlockState.BASE_CODEC
        ).build();

        protected TicTacToeBlockState() {
            super(TicTacToeGame::new);
        }
    }
}
