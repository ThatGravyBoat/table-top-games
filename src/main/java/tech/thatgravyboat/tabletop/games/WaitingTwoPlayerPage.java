package tech.thatgravyboat.tabletop.games;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.tabletop.games.base.Game;

import javax.annotation.Nonnull;

public class WaitingTwoPlayerPage extends CustomUIPage {

    private final Game game;

    public WaitingTwoPlayerPage(@Nonnull PlayerRef playerRef, Game game) {
        super(playerRef, CustomPageLifetime.CanDismissOrCloseThroughInteraction);
        this.game = game;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder ui, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        ui.append("TableTop/Waiting/TwoPlayer.ui");
        ui.set("#Player1Name.Text", ref.getStore().getComponent(ref, PlayerRef.getComponentType()).getUsername());
        ui.set("#Player2Name.Text", "Waiting for Player...");
    }

    @Override
    public void onDismiss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        super.onDismiss(ref, store);
        if (!this.game.isStarted()) {
            this.game.stop();
        }
    }
}
