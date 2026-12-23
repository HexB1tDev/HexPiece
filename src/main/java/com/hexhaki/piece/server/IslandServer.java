/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.server;

import com.hexhaki.piece.island.Atlas;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CIslands;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.IslandNames;
import com.hexhaki.piece.world.IslandSide;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The islands on the server: each has a name (world/IslandNames), shown on the screen of whoever reaches it; the first to reach one puts it
 * on the chart for everyone (island/Atlas, kept with the world; the log's Map page). A coast crossed back and forth names the island once.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class IslandServer {
    static final String DATA = "hexhaki_islands";
    /** How often a player's place is looked at (ticks), and how long they must have been away to be welcomed again. */
    static final int EVERY = 20;
    static final long AWAY = 2400L;
    /** How many goods the chart names of those made on an island and those wanted there. */
    static final int NAMED = 4;

    static final class Saved extends SavedData {
        Atlas atlas = new Atlas();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Pages");
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < n; i++) {
                text.append(tag.m_128461_("Page" + i));
            }
            saved.atlas = Atlas.read(text.toString());
            return saved;
        }

        /** In pages: a tag's text holds only so much. */
        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            String text = this.atlas.text();
            int page = 16_000;
            int n = (text.length() + page - 1) / page;
            for (int i = 0; i < n; i++) {
                tag.m_128359_("Page" + i, text.substring(i * page, Math.min(text.length(), (i + 1) * page)));
            }
            tag.m_128405_("Pages", n);
            return tag;
        }
    }

    /** Where a player last was: the island, and when they left its land (-1: still on it). */
    private static final class Stay {
        long island;
        long left = -1;
    }

    private static final Map<UUID, Stay> STAYS = WorldMemory.of(new HashMap<>());

    private IslandServer() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** The name of {@code island}. */
    public static String name(ServerLevel any, long island) {
        return IslandNames.name(any.m_7654_().m_129783_().m_7328_(), island);
    }

    /** Every island on the chart. */
    static List<Long> charted(ServerLevel any) {
        return saved(any).atlas.islands();
    }

    /** {@code island} as {@code player}'s chart shows it, or null if it is no island. */
    static Isle isle(ServerPlayer player, ServerLevel level, long island) {
        double[] is = WantedServer.shape(level.m_7654_().m_129783_(), island);
        Atlas.Found f = saved(level).atlas.of(island);
        if (is == null || f == null) {
            return null;
        }
        long seed = level.m_7328_();
        Town town = Towns.town(level, island);
        com.hexhaki.piece.island.Deeds.Deed deed = Realm.deed(level, island);
        return new Isle(island, name(level, island), (int) is[0], (int) is[1], (float) is[2], (float) is[3], (float) is[4], (float) is[5],
            IslandSide.of(island, seed), f.town(), f.townX(), f.townZ(), town == null ? 0 : town.people(), goods(seed, island, Market.MADE),
            goods(seed, island, Market.WANTED), f.by(), deed == null ? "" : deed.name(), deed != null && deed.owner().equals(player.m_20148_()),
            Realm.tax(level, island));
    }

    /** The first few goods of {@code island} that are {@code ware} there (market/Market: made, or wanted), "Wheat, Iron". */
    static String goods(long seed, long island, double ware) {
        List<String> out = new ArrayList<>();
        for (Goods.Good g : Goods.all()) {
            if (g.sold() && g.id().startsWith("minecraft:") && Market.ware(seed, island, g.id()) == ware && out.size() < NAMED) {
                out.add(g.name());
            }
        }
        return String.join(", ", out);
    }

    /** Puts {@code island} on the chart for {@code by}; true if no one had found it. */
    private static boolean find(ServerLevel level, long island, String by) {
        double[] is = WantedServer.shape(level, island);
        Saved saved = saved(level);
        if (is == null || saved.atlas.of(island) != null) {
            return false;
        }
        int[] town = VillageGround.chosen(is[0], is[1], level.m_7328_());
        saved.atlas.find(island, new Atlas.Found(by, HexServer.day(level), town != null, town == null ? 0 : town[0] * 16, town == null ? 0 : town[1] * 16));
        saved.m_77762_();
        return true;
    }

    /** {@code island} on the chart whatever happens (its deed is brought out, or signed): found by {@code player} if by no one before. */
    static void known(ServerLevel level, long island, ServerPlayer player) {
        if (find(level.m_7654_().m_129783_(), island, player.m_36316_().getName())) {
            told(level, island);
        }
    }

    /** The one island's place on everyone's chart, drawn again. */
    static void told(ServerLevel level, long island) {
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            Isle isle = isle(p, level, island);
            if (isle != null) {
                PieceNetwork.sendTo(p, new S2CIslands(false, List.of(isle)));
            }
        }
    }

    @SubscribeEvent
    public static void islandTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.f_19797_ % EVERY != 7 || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        double[] is = VillageGround.island(player.m_20185_(), player.m_20189_(), level.m_7328_());
        Stay stay = STAYS.computeIfAbsent(player.m_20148_(), id -> new Stay());
        if (is == null) {
            stay.left = stay.left < 0 ? now : stay.left;
            return;
        }
        long island = Islands.of((long) is[6], (long) is[7]);
        boolean welcome = stay.island != island || stay.left >= 0 && now - stay.left > AWAY;
        stay.island = island;
        stay.left = -1;
        boolean first = find(level, island, player.m_36316_().getName());
        if (first) {
            told(level, island);
            for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
                Say.to(p, Say.Look.ISLAND, name(level, island), p == player ? "On the chart now, for everyone" : "Found by " + player.m_36316_().getName());
            }
        }
        if (first || welcome) {
            Isle isle = isle(player, level, island);
            if (isle != null) {
                PieceNetwork.sendTo(player, S2CAlert.of(AlertView.Kind.ISLAND, first ? "DISCOVERED" : "", isle.name(), held(isle),
                    isle.people() > 0 ? isle.people() + " people live here" : isle.town() ? "A town stands here" : "No one lives here"));
                PieceNetwork.sendTo(player, new S2CIslands(false, List.of(isle)));
            }
        }
    }

    /** Who holds {@code isle}, in a few words. */
    public static String held(Isle isle) {
        int side = isle.side();
        return isle.mine() ? "Your territory" : !isle.owner().isEmpty() ? isle.owner() + "'s island" : side == IslandSide.MARINE ? "Held by the Marines" : side == IslandSide.PIRATE ? "Pirates' haunt" : "Free land";
    }

    /** At a login: the islands a player had explored before the chart was kept, and the whole chart. */
    @SubscribeEvent
    public static void islandsLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        ServerLevel over = level.m_7654_().m_129783_();
        for (String seen : Quests.explored(player)) {
            try {
                long island = Long.parseLong(seen);
                if (find(over, island, player.m_36316_().getName())) {
                    told(over, island);
                }
            } catch (NumberFormatException other) {
                // not an island's number
            }
        }
        List<Isle> all = new ArrayList<>();
        for (long island : saved(over).atlas.islands()) {
            Isle isle = isle(player, over, island);
            if (isle != null) {
                all.add(isle);
            }
        }
        PieceNetwork.sendTo(player, new S2CIslands(true, all));
    }
}
