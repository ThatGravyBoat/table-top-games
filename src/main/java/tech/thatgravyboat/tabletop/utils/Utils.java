package tech.thatgravyboat.tabletop.utils;

import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;

import javax.annotation.Nullable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Utils {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(
            10,
            runnable -> new Thread(runnable, "Scheduler-" + COUNTER.getAndIncrement())
    );

    public static void closePage(@Nullable Player player) {
        if (player == null) return;
        var ref = player.getReference();
        if (ref == null || !ref.isValid()) return;
        player.getPageManager().setPage(ref, ref.getStore(), Page.None);
    }

    public static void schedule(Runnable runnable, long delay, TimeUnit timeUnit) {
        if (delay <= 0) {
            runnable.run();
        } else {
            SCHEDULER.schedule(runnable, delay, timeUnit);
        }
    }
}
