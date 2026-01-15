package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;

import javax.annotation.Nonnull;
import java.util.List;

public interface Game {

    boolean addPlayer(Player player, PlayerRef playerRef);

    boolean isStarted();

    void stop();

    List<Ref<EntityStore>> participants();

    default void end(Message title, Message subtitle) {
        for (Ref<EntityStore> participant : participants()) {
            PlayerRef pref = participant.getStore().getComponent(participant, PlayerRef.getComponentType());
            if (pref != null) {
                EventTitleUtil.showEventTitleToPlayer(pref, title, subtitle, false);
            }
        }
        stop();
    }

    abstract class Page extends CustomUIPage {

        public Page(@Nonnull PlayerRef playerRef) {
            super(playerRef, CustomPageLifetime.CanDismissOrCloseThroughInteraction);
        }

        @Override
        public void rebuild() {
            super.rebuild();
        }
    }
}
