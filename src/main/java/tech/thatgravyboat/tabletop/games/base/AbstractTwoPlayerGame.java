package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.tabletop.utils.PlayerUtils;

import java.util.List;

public abstract class AbstractTwoPlayerGame<T extends Game.Page> implements Game {

    protected Player player1;
    protected PlayerRef playerRef1;
    protected Player player2;
    protected PlayerRef playerRef2;
    protected T player1Page;
    protected T player2Page;

    @Override
    public void stop() {
        if (this.player1Page != null || this.player2Page != null) {
            this.player1Page = null;
            this.player2Page = null;

            PlayerUtils.closePage(this.player1);
            PlayerUtils.closePage(this.player2);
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

    public PlayerRef player1() {
        return playerRef1;
    }

    public PlayerRef player2() {
        return playerRef2;
    }
}
