package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;
import tech.thatgravyboat.tabletop.utils.Utils;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public interface Game {

    boolean addPlayer(Player player, PlayerRef playerRef);

    boolean isStarted();

    boolean isEnded();

    void stop();

    List<Ref<EntityStore>> participants();

    default void end(Message title, Message subtitle, float seconds) {
        var participants = this.participants()
                .stream()
                .map(participant -> participant.getStore().getComponent(participant, PlayerRef.getComponentType()))
                .filter(Objects::nonNull)
                .toList();
        Utils.schedule(() -> {
            for (var participant : participants) {
                EventTitleUtil.showEventTitleToPlayer(participant, title, subtitle, false);
            }
            stop();
        }, (long) (seconds * 1000), TimeUnit.MILLISECONDS);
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
