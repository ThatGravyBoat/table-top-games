package tech.thatgravyboat.tabletop.games.tictactoe;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import tech.thatgravyboat.tabletop.games.base.AbstractTwoPlayerGame;
import tech.thatgravyboat.tabletop.games.base.GameBlockState;

import java.util.Arrays;

public class TicTacToeGame extends AbstractTwoPlayerGame<TicTacToePage> {

    private static final byte EMPTY = 0;
    private static final byte PLAYER_1 = 1;
    private static final byte PLAYER_2 = 2;

    private final byte[][] board = new byte[3][3];
    private byte turn = PLAYER_1;

    public TicTacToeGame() {
    }

    @Override
    public boolean addPlayer(Player player, PlayerRef playerRef) {
        if (this.player1 != null && this.player2 != null) return false;
        if (this.player1 == null) {
            this.player1 = player;
            this.playerRef1 = playerRef;
        } else {
            this.player2 = player;
            this.playerRef2 = playerRef;
            this.player1Page = new TicTacToePage(this.playerRef1, this, PLAYER_1);
            this.player2Page = new TicTacToePage(this.playerRef2, this, PLAYER_2);

            this.player1.getPageManager().openCustomPage(this.playerRef1.getReference(), this.playerRef1.getReference().getStore(), this.player1Page);
            this.player2.getPageManager().openCustomPage(this.playerRef2.getReference(), this.playerRef2.getReference().getStore(), this.player2Page);
        }
        return true;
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
            this.end(Message.raw("Game Over!"), Message.raw("Player %s wins!".formatted(this.turn == PLAYER_1 ? "1" : "2")));
        } else if (this.isTieState()) {
            this.end(Message.raw("Game Over!"), Message.raw("It's a tie!"));
        }else {
            this.turn = this.turn == PLAYER_1 ? PLAYER_2 : PLAYER_1;

            this.player1Page.rebuild();
            this.player2Page.rebuild();
        }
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
