package tech.thatgravyboat.tabletop.games.base;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.state.TickableBlockState;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nullable;
import java.util.function.Supplier;

@SuppressWarnings({"removal", "deprecation"})
public abstract class GameBlockState extends BlockState implements TickableBlockState {

    private final Supplier<Game> factory;
    private Game game;

    protected GameBlockState(Supplier<Game> factory) {
        this.factory = factory;
    }

    @Nullable
    public Game game() {
        if (this.game == null) this.game = this.factory.get();
        return this.game;
    }

    @Override
    public void tick(float partialTicks, int i, ArchetypeChunk<ChunkStore> chunk, Store<ChunkStore> store, CommandBuffer<ChunkStore> buffer) {
        var world = store.getExternalData().getWorld();
        var game = this.game();
        if (game == null) return;

        var participants = game.participants();
        var entities = SpatialResource.<EntityStore>getThreadLocalReferenceList();
        world.getEntityStore()
                .getStore()
                .getResource(EntityModule.get().getPlayerSpatialResourceType())
                .getSpatialStructure()
                .collect(this.getCenteredBlockPosition(), 10f, entities);

        for (Ref<EntityStore> participant : participants) {
            if (!entities.contains(participant)) {
                game.stop();
                break;
            }
        }
    }

    public static GameBlockState get(World world, Vector3i pos) {
        return world.getState(pos.x, pos.y, pos.z, false) instanceof GameBlockState state ? state : null;
    }
}
