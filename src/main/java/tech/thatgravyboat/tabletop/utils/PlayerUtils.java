package tech.thatgravyboat.tabletop.utils;

import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;

import javax.annotation.Nullable;

public class PlayerUtils {

    public static void closePage(@Nullable Player player) {
        if (player == null) return;
        var ref = player.getReference();
        if (ref == null || !ref.isValid()) return;
        player.getPageManager().setPage(ref, ref.getStore(), Page.None);
    }
}
