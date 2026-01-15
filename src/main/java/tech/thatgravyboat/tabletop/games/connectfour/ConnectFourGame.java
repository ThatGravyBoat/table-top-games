package tech.thatgravyboat.tabletop.games.connectfour;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import tech.thatgravyboat.tabletop.games.base.AbstractTwoPlayerGame;
import tech.thatgravyboat.tabletop.games.base.GameBlockState;

import java.util.Arrays;

public class ConnectFourGame extends AbstractTwoPlayerGame<ConnectFourPage> {

    private static final byte EMPTY = 0;
    private static final byte PLAYER_1 = 1;
    private static final byte PLAYER_2 = 2;

    private final byte[][] board = new byte[6][7];
    private byte turn = PLAYER_1;

    public ConnectFourGame() {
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
            this.player1Page = new ConnectFourPage(this.playerRef1, this, PLAYER_1);
            this.player2Page = new ConnectFourPage(this.playerRef2, this, PLAYER_2);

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
        for (int y = 0; y < this.board.length; y++) {
            for (int x = 0; x < this.board[y].length; x++) {
                byte player = this.board[y][x];
                if (player == EMPTY) continue;

                if (
                    x < this.board[y].length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y][x + 1] == player &&
                    this.board[y][x + 2] == player &&
                    this.board[y][x + 3] == player
                ) {
                    return true;
                }

                if (
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x] == player &&
                    this.board[y + 2][x] == player &&
                    this.board[y + 3][x] == player
                ) {
                    return true;
                }

                if (
                    x < this.board[y].length - 3 &&
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x + 1] == player &&
                    this.board[y + 2][x + 2] == player &&
                    this.board[y + 3][x + 3] == player
                ) {
                    return true;
                }

                if (
                    x >= 3 &&
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x - 1] == player &&
                    this.board[y + 2][x - 2] == player &&
                    this.board[y + 3][x - 3] == player
                ) {
                    return true;
                }
            }
        }

        return false;
    }

    public void makeMove(byte column) {
        for (int row = this.board.length - 1; row >= 0; row--) {
            if (this.board[row][column] == EMPTY) {
                this.board[row][column] = this.turn;
                break;
            }
        }

        if (this.isWinningState()) {
            this.end(Message.raw("Game Over!"), Message.raw("Player %s wins!".formatted(this.turn == PLAYER_1 ? "1" : "2")));
        } else {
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
    public static class ConnectFourBlockState extends GameBlockState {

        public static final Codec<ConnectFourBlockState> CODEC = BuilderCodec.builder(
                ConnectFourBlockState.class,
                ConnectFourBlockState::new,
                BlockState.BASE_CODEC
        ).build();

        protected ConnectFourBlockState() {
            super(ConnectFourGame::new);
        }
    }
}
