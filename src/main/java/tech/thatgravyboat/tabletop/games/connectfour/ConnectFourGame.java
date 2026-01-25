package tech.thatgravyboat.tabletop.games.connectfour;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.math.vector.Vector2i;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import tech.thatgravyboat.tabletop.games.base.AbstractTwoPlayerGame;
import tech.thatgravyboat.tabletop.games.base.GameBlockState;

import java.util.Arrays;
import java.util.List;

public class ConnectFourGame extends AbstractTwoPlayerGame<ConnectFourPage> {

    private final byte[][] board = new byte[6][7];
    private byte turn = PLAYER_1;

    public ConnectFourGame() {
    }

    @Override
    protected ConnectFourPage createPage(PlayerRef playerRef, byte playerNumber) {
        return new ConnectFourPage(playerRef, this, playerNumber);
    }

    @Override
    public void stop() {
        super.stop();

        this.turn = PLAYER_1;
        for (byte[] row : this.board) {
            Arrays.fill(row, EMPTY);
        }
    }

    private List<Vector2i> getWinningSpaces() {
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
                    return List.of(
                        new Vector2i(x, y),
                        new Vector2i(x + 1, y),
                        new Vector2i(x + 2, y),
                        new Vector2i(x + 3, y)
                    );
                }

                if (
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x] == player &&
                    this.board[y + 2][x] == player &&
                    this.board[y + 3][x] == player
                ) {
                    return List.of(
                        new Vector2i(x, y),
                        new Vector2i(x, y + 1),
                        new Vector2i(x, y + 2),
                        new Vector2i(x, y + 3)
                    );
                }

                if (
                    x < this.board[y].length - 3 &&
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x + 1] == player &&
                    this.board[y + 2][x + 2] == player &&
                    this.board[y + 3][x + 3] == player
                ) {
                    return List.of(
                        new Vector2i(x, y),
                        new Vector2i(x + 1, y + 1),
                        new Vector2i(x + 2, y + 2),
                        new Vector2i(x + 3, y + 3)
                    );
                }

                if (
                    x >= 3 &&
                    y < this.board.length - 3 &&
                    this.board[y][x] == player &&
                    this.board[y + 1][x - 1] == player &&
                    this.board[y + 2][x - 2] == player &&
                    this.board[y + 3][x - 3] == player
                ) {
                    return List.of(
                        new Vector2i(x, y),
                        new Vector2i(x - 1, y + 1),
                        new Vector2i(x - 2, y + 2),
                        new Vector2i(x - 3, y + 3)
                    );
                }
            }
        }

        return List.of();
    }

    public void makeMove(byte column) {
        for (int row = this.board.length - 1; row >= 0; row--) {
            if (this.board[row][column] == EMPTY) {
                this.board[row][column] = this.turn;
                break;
            }
        }

        var spaces = this.getWinningSpaces();

        if (!spaces.isEmpty()) {
            this.end(this.turn);
        } else {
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
