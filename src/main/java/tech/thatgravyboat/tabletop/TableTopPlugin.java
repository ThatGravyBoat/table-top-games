package tech.thatgravyboat.tabletop;

import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import tech.thatgravyboat.tabletop.games.base.GameBlockInteraction;
import tech.thatgravyboat.tabletop.games.checkers.CheckersGame;
import tech.thatgravyboat.tabletop.games.connectfour.ConnectFourGame;
import tech.thatgravyboat.tabletop.games.tictactoe.TicTacToeGame;

import javax.annotation.Nonnull;

public class TableTopPlugin extends JavaPlugin {

    public TableTopPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        this.getCodecRegistry(Interaction.CODEC).register("TableTopGame", GameBlockInteraction.class, GameBlockInteraction.CODEC);
        this.getBlockStateRegistry().registerBlockState(ConnectFourGame.ConnectFourBlockState.class, "TableTopConnectFour", ConnectFourGame.ConnectFourBlockState.CODEC);
        this.getBlockStateRegistry().registerBlockState(TicTacToeGame.TicTacToeBlockState.class, "TableTopTicTacToe", TicTacToeGame.TicTacToeBlockState.CODEC);
        this.getBlockStateRegistry().registerBlockState(CheckersGame.CheckersBlockState.class, "TableTopCheckers", CheckersGame.CheckersBlockState.CODEC);
    }
}
