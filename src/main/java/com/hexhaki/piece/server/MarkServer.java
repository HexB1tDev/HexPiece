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

import com.hexhaki.piece.island.Marks;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CMarks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Every player's own marks on the chart (island/Marks) and what they are led to, kept with the world and sent to nobody but them. */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class MarkServer {
    static final String DATA = "hexhaki_marks";

    static final class Saved extends WorldData {
        final Map<UUID, List<Marks.Mark>> marks = new HashMap<>();
        final Map<UUID, String> follow = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "Count");
            for (int i = 0; i < n; i++) {
                if (!tag.m_128403_("Player" + i)) {
                    continue;
                }
                UUID who = tag.m_128342_("Player" + i);
                saved.marks.put(who, Marks.read(tag.m_128461_("Marks" + i)));
                String to = tag.m_128461_("Follow" + i);
                if (!to.isEmpty() && Marks.target(to)) {
                    saved.follow.put(who, to);
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<UUID, List<Marks.Mark>> one : this.marks.entrySet()) {
                tag.m_128362_("Player" + i, one.getKey());
                tag.m_128359_("Marks" + i, Marks.text(one.getValue()));
                tag.m_128359_("Follow" + i, this.follow.getOrDefault(one.getKey(), ""));
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    private MarkServer() {
    }

    private static Saved saved(ServerPlayer player) {
        return player.m_284548_().m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    private static void send(ServerPlayer player, Saved saved) {
        PieceNetwork.sendTo(player, new S2CMarks(saved.marks.getOrDefault(player.m_20148_(), List.of()), saved.follow.getOrDefault(player.m_20148_(), "")));
    }

    /** A press on {@code player}'s chart (network/C2SMark). */
    public static void act(ServerPlayer player, int op, Marks.Mark mark) {
        Saved saved = saved(player);
        UUID who = player.m_20148_();
        List<Marks.Mark> had = saved.marks.getOrDefault(who, List.of());
        if (op == Marks.FOLLOW) {
            saved.marks.putIfAbsent(who, had);
            if (mark.name().isEmpty() || !Marks.target(mark.name())) {
                saved.follow.remove(who);
            } else {
                saved.follow.put(who, mark.name());
            }
        } else {
            saved.marks.put(who, Marks.after(had, op, mark));
            if (op == Marks.REMOVE) {
                saved.follow.remove(who, Marks.mark(mark.id()));
            }
        }
        saved.m_77762_();
        send(player, saved);
    }

    @SubscribeEvent
    public static void marksLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            send(player, saved(player));
        }
    }
}
