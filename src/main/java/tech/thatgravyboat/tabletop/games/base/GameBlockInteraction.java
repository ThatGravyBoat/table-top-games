package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;
import tech.thatgravyboat.tabletop.games.WaitingTwoPlayerPage;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class GameBlockInteraction extends SimpleBlockInteraction {

    public static final BuilderCodec<GameBlockInteraction> CODEC = BuilderCodec.builder(GameBlockInteraction.class, GameBlockInteraction::new).build();

    @Override
    protected void interactWithBlock(@Nonnull World world, @Nonnull CommandBuffer<EntityStore> buffer, @Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack stack, @Nonnull Vector3i position, @Nonnull CooldownHandler cooldowns) {
        var state = GameBlockState.get(world, position);
        var game = state != null ? state.game() : null;
        var ref = context.getEntity();
        var player = ref.getStore().getComponent(ref, Player.getComponentType());
        var pref = ref.getStore().getComponent(ref, PlayerRef.getComponentType());
        if (state != null && player != null && pref != null && game != null && game.addPlayer(player, pref)) {
            if (!game.isStarted()) {
                player.getPageManager().openCustomPage(ref, ref.getStore(), new WaitingTwoPlayerPage(pref, game));
            }
        } else if (pref != null) {
            EventTitleUtil.showEventTitleToPlayer(
                    pref,
                    Message.raw("Game already in progress!"),
                    Message.raw("Try again later."),
                    false
            );
        }
    }

    @Override
    protected void simulateInteractWithBlock(@Nonnull InteractionType interactionType, @Nonnull InteractionContext interactionContext, @Nullable ItemStack itemStack, @Nonnull World world, @Nonnull Vector3i vector3i) {

    }
}
