package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.tabletop.utils.Utils;

import java.util.List;

public abstract class AbstractTwoPlayerGame<T extends Game.Page> implements Game {

    protected static final byte EMPTY = 0;
    protected static final byte PLAYER_1 = 1;
    protected static final byte PLAYER_2 = 2;

    protected Player player1;
    protected PlayerRef playerRef1;
    protected Player player2;
    protected PlayerRef playerRef2;
    protected T player1Page;
    protected T player2Page;

    protected boolean ended = false;

    protected abstract T createPage(PlayerRef playerRef, byte playerNumber);

    @Override
    public boolean addPlayer(Player player, PlayerRef playerRef) {
        if (this.player1 != null && this.player2 != null) return false;
        if (this.player1 == null) {
            this.player1 = player;
            this.playerRef1 = playerRef;
        } else {
            this.player2 = player;
            this.playerRef2 = playerRef;
            this.player1Page = createPage(this.playerRef1, PLAYER_1);
            this.player2Page = createPage(this.playerRef2, PLAYER_2);

            this.player1.getPageManager().openCustomPage(this.playerRef1.getReference(), this.playerRef1.getReference().getStore(), this.player1Page);
            this.player2.getPageManager().openCustomPage(this.playerRef2.getReference(), this.playerRef2.getReference().getStore(), this.player2Page);
        }
        return true;
    }

    @Override
    public void stop() {
        if (this.player1Page != null || this.player2Page != null) {
            this.player1Page = null;
            this.player2Page = null;

            Utils.closePage(this.player1);
            Utils.closePage(this.player2);
        }
        this.playerRef1 = null;
        this.playerRef2 = null;
        this.player1 = null;
        this.player2 = null;
    }

    @Override
    public boolean isStarted() {
        return this.player1 != null && this.player2 != null;
    }

    @Override
    public boolean isEnded() {
        return this.ended;
    }

    @Override
    public List<Ref<EntityStore>> participants() {
        var ref1 = this.playerRef1 == null ? null : this.playerRef1.getReference();
        var ref2 = this.playerRef2 == null ? null : this.playerRef2.getReference();
        if (ref1 != null && ref2 != null) {
            return List.of(ref1, ref2);
        } else if (ref1 != null) {
            return List.of(ref1);
        } else if (ref2 != null) {
            return List.of(ref2);
        }
        return List.of();
    }

    public void end(Message title, Message subtitle) {
        this.ended = true;
        Game.super.end(title, subtitle, 2.5f);
    }

    public void end(byte winner) {
        var title = Message.raw("Game Over!");
        var subtitle = switch (winner) {
            case PLAYER_1 -> Message.raw("%s wins!".formatted(this.getPlayer1Name()));
            case PLAYER_2 -> Message.raw("%s wins!".formatted(this.getPlayer2Name()));
            default -> Message.raw("It's a draw!");
        };
        this.end(title, subtitle);
    }

    public void rebuild() {
        if (this.player1Page != null) this.player1Page.rebuild();
        if (this.player2Page != null) this.player2Page.rebuild();
    }

    public PlayerRef player1() {
        return playerRef1;
    }

    public String getPlayer1Name() {
        return playerRef1 != null ? playerRef1.getUsername() : "...";
    }

    public PlayerRef player2() {
        return playerRef2;
    }

    public String getPlayer2Name() {
        return playerRef2 != null ? playerRef2.getUsername() : "...";
    }
}
