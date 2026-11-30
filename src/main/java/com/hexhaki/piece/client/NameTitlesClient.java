package com.hexhaki.piece.client;

import com.hexhaki.piece.network.S2CProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.5.1: the title before a player's name on this client (over their head, in the player list's chat lines): as server/NameTitles
 * writes it, from what this client was told of them (PieceClient: their side and renown). Refreshed when their profile comes.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NameTitlesClient {
    private NameTitlesClient() {
    }

    @SubscribeEvent
    public static void format(PlayerEvent.NameFormat event) {
        if (event.getEntity() instanceof ServerPlayer) {
            return; // the integrated server's own players: server/NameTitles
        }
        S2CProfile seen = PieceClient.seen(event.getEntity().m_19879_());
        if (seen != null && seen.faction() != 0) {
            event.setDisplayname(com.hexhaki.piece.server.NameTitles.titled(event.getDisplayname(),
                com.hexhaki.piece.Faction.byOrdinal(seen.faction()), seen.renown()));
        }
    }

    /** A profile came: the player's name asked for again (Minecraft keeps it until then). */
    static void refresh(int entity) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ != null && minecraft.f_91073_.m_6815_(entity) instanceof net.minecraft.world.entity.player.Player player) {
            player.refreshDisplayName();
        }
    }
}
