package tech.thatgravyboat.tabletop.games.checkers;

import com.hypixel.hytale.math.vector.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class CheckersBoard {

    private final Piece[][] board;
    private final List<Move> moves = new ArrayList<>();

    public CheckersBoard() {
        var black = new Piece(Player.WHITE, false);
        var white = new Piece(Player.BLACK, false);
        this.board = new Piece[][]{
                new Piece[] {null, white, null, white, null, white, null, white},
                new Piece[] {white, null, white, null, white, null, white, null},
                new Piece[] {null, white, null, white, null, white, null, white},
                new Piece[8],
                new Piece[8],
                new Piece[] {black, null, black, null, black, null, black, null},
                new Piece[] {null, black, null, black, null, black, null, black},
                new Piece[] {black, null, black, null, black, null, black, null},
        };
    }

    public Player getWinner() {
        Player winner = null;
        for (var pieces : this.board) {
            for (var piece : pieces) {
                if (piece != null) {
                    if (winner == null) {
                        winner = piece.player();
                    } else if (winner != piece.player()) {
                        return null;
                    }
                }
            }
        }
        return winner;
    }

    public List<Move> moves() {
        return this.moves;
    }

    public Piece get(int x, int y) {
        return this.board[y][x];
    }

    public MoveResult move(Player player, int fromX, int fromY, int toX, int toY) {
        var piece = this.board[fromY][fromX];
        if (piece == null || piece.player() != player) return MoveResult.INVALID;
        if (this.board[toY][toX] != null) return MoveResult.INVALID;

        int dx = toX - fromX;
        int dy = toY - fromY;
        if (Math.abs(dx) != Math.abs(dy)) return MoveResult.INVALID;
        if (!piece.isKing()) {
            if (player == Player.WHITE && dy >= 1) return MoveResult.INVALID;
            if (player == Player.BLACK && dy <= -1) return MoveResult.INVALID;
        }

        if (Math.abs(dx) == 1) {
            this.board[toY][toX] = piece;
            this.board[fromY][fromX] = null;
            this.moves.addFirst(new Move(piece, fromX, fromY, toX, toY));

            if ((player == Player.WHITE && toY == 0) || (player == Player.BLACK && toY == 7)) {
                this.board[toY][toX] = new Piece(player, true);
            }
        } else if (Math.abs(dx) == 2) {
            int midX = fromX + dx / 2;
            int midY = fromY + dy / 2;
            var midPiece = this.board[midY][midX];
            if (midPiece == null || midPiece.player() == player) return MoveResult.INVALID;

            this.board[toY][toX] = piece;
            this.board[fromY][fromX] = null;
            this.board[midY][midX] = null;
            this.moves.addFirst(new Move(piece, fromX, fromY, toX, toY));

            if ((player == Player.WHITE && toY == 0) || (player == Player.BLACK && toY == 7)) {
                this.board[toY][toX] = new Piece(player, true);
            }

            return getPossibleJumps(player, toX, toY, true).isEmpty() ? MoveResult.VALID : MoveResult.JUMP_AVAILABLE;
        }
        return MoveResult.VALID;
    }

    public List<Vector2i> getPossibleJumps(Player player, int x, int y, boolean onlyTakes) {
        var piece = this.board[y][x];
        if (piece == null || piece.player() != player) return List.of();
        var jumps = new ArrayList<Vector2i>();
        var direction = player == Player.WHITE ? -1 : 1;

        if (isValidTakeOver(x, y, x - 2, y + 2 * direction, player)) jumps.add(new Vector2i(x - 2, y + 2 * direction));
        if (!onlyTakes && isEmpty(x - 1, y + direction)) jumps.add(new Vector2i(x - 1, y + direction));
        if (isValidTakeOver(x, y, x + 2, y + 2 * direction, player)) jumps.add(new Vector2i(x + 2, y + 2 * direction));
        if (!onlyTakes && isEmpty(x + 1, y + direction)) jumps.add(new Vector2i(x + 1, y + direction));

        if (piece.isKing()) {
            if (isValidTakeOver(x, y, x - 2, y - 2 * direction, player)) jumps.add(new Vector2i(x - 2, y - 2 * direction));
            if (!onlyTakes && isEmpty(x - 1, y - direction)) jumps.add(new Vector2i(x - 1, y - direction));
            if (isValidTakeOver(x, y, x + 2, y - 2 * direction, player)) jumps.add(new Vector2i(x + 2, y - 2 * direction));
            if (!onlyTakes && isEmpty(x + 1, y - direction)) jumps.add(new Vector2i(x + 1, y - direction));
        }
        return jumps;
    }

    private boolean isEmpty(int x, int y) {
        if (x < 0 || x >= 8 || y < 0 || y >= 8) return false;
        return this.board[y][x] == null;
    }

    private boolean isValidTakeOver(int fromX, int fromY, int toX, int toY, Player player) {
        if (toX < 0 || toX >= 8 || toY < 0 || toY >= 8) return false;
        var toPiece = this.board[toY][toX];
        if (toPiece != null) return false;

        int midX = (fromX + toX) / 2;
        int midY = (fromY + toY) / 2;
        var midPiece = this.board[midY][midX];
        return midPiece != null && midPiece.player() != player;
    }

    public enum Player { WHITE, BLACK }
    public enum MoveResult { INVALID, VALID, JUMP_AVAILABLE }
    public record Piece(Player player, boolean isKing) {}
    public record Move(Piece piece, int fromX, int fromY, int toX, int toY) {}
}
