package tech.thatgravyboat.tabletop.games.checkers;

public class CheckersPageComponent {

    private static final String WHITE_BG = "#b0985e";
    private static final String BLACK_BG = "#212121";

    private static final String ANCHOR = "(Width: 70, Height: 70, Left: -1, Top: -1)";
    private static final String PIECE_BUTTON = """
    Group {
      Anchor: %1$s;
      Background: %2$s;
      Button #Piece {
        Anchor: (Width: 64, Height: 64);
        Disabled: %4$b;
        Style: (
          Default: (Background: "TableTop/Checkers/%3$s.png"),
          Hovered: (Background: "TableTop/Checkers/%3$sHovered.png"),
          Disabled: (Background: "TableTop/Checkers/%3$sSelected.png")
        );
    
        Group {
          Anchor: (Width: 64, Height: 64);
          Background: "TableTop/Checkers/King.png";
          MaskTexturePath: "TextGradient.png";
          Visible: %5$b;
        }
      }
    }
    """;
    private static final String EMPTY_BUTTON = """
    Button {
      Anchor: %s;
      Background: %s;
    }
    """;
    private static final String EMPTY_SELECTABLE_BUTTON = """
    Button {
        Anchor: %s;
        Background: %s;
        Style: (Hovered: (Background: "TableTop/Checkers/Highlighted.png"));
    }
    """;

    public static String create(CheckersBoard.Piece piece, int x, int y, boolean selected, boolean canMoveTo) {
        var bg = (x + y) % 2 == 0 ? WHITE_BG : BLACK_BG;

        if (piece == null && canMoveTo) {
            return EMPTY_SELECTABLE_BUTTON.formatted(ANCHOR, bg);
        } else if (piece == null) {
            return EMPTY_BUTTON.formatted(ANCHOR, bg);
        } else {
            return PIECE_BUTTON.formatted(
                    ANCHOR,
                    bg,
                    piece.player() == CheckersBoard.Player.WHITE ? "White" : "Black",
                    selected,
                    piece.isKing()
            );
        }
    }
}
