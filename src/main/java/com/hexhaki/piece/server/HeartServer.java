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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Standing;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartTalk;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Heart to heart (npc/HeartTalk has the words): the player's partner tells them something, the player answers with one of three things, and
 * hears what the partner makes of it. What there is to talk about is the player's own life: their name and bounty, their ship, the islands
 * on the chart, their children, the other players about. Every temper loves one kind of answer best, and trusts them more for it (so much a
 * day, {@link #A_DAY}). A partner begins one of their own accord too (server/Hearts), and waits for a right click; and a flirt with
 * somebody who likes the player already becomes a talk of its own. What was told is remembered, so that nothing is told twice before all
 * the rest is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HeartServer {
    /** The most trust a day's talks bring: with a partner, and with somebody not yet one. */
    static final int A_DAY = 9;
    static final int A_DAY_NEW = 6;
    /** How many conversations are remembered as told, and how long one the partner began waits for the player's ear (ticks). */
    static final int TOLD = 260;
    static final int TOLD_NEW = 40;
    static final int WAITS = 500;
    /** How far off the player's children are known of (blocks). */
    static final double CHILDREN = 96.0;

    /** One under way: with whom, what it is, the life it was filled in with, what was asked for (null: anything), until when it waits. */
    record Telling(UUID npc, HeartTalk.Talk talk, HeartTalk.Facts facts, HeartTalk.Topic asked, long until) {
    }

    private static final Map<UUID, Telling> TELLING = WorldMemory.of(new HashMap<>());

    private HeartServer() {
    }

    // ------------------------------------------------------------------------------------------------------ the player's life

    /** What {@code npc} knows of {@code player}'s life now. */
    static HeartTalk.Facts facts(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        HeartTalk.Facts f = new HeartTalk.Facts();
        SeaTalk.Family family = c.family();
        boolean she = family.playerFemale();
        f.is("dating", family.stage() == 1).is("married", family.married());
        f.name("player", player.m_36316_().getName()).name("pet", HeartTalk.pet(c.temper())).name("looks", she ? "beautiful" : "handsome")
            .name("spouse", she ? "wife" : "husband").name("self", c.female() ? "wife" : "husband").name("she", c.female() ? "she" : "he")
            .name("parent", she ? "mummy" : "daddy");
        // the name out there
        Standing standing = c.standing();
        Faction side = standing.side();
        f.is("pirate", side == Faction.PIRATE).is("marine", side == Faction.MARINE).is("drifter", side != Faction.PIRATE && side != Faction.MARINE);
        f.is("low", standing.level() == 0).is("known", standing.level() == 1).is("feared", standing.level() >= 2 && standing.level() < 4)
            .is("legend", standing.level() >= 4);
        f.name("title", standing.title());
        if (side.choice() && standing.renown() > 0) {
            f.name("bounty", standing.figure());
        }
        // their own work
        f.is("npcpirate", c.speaker() == SeaTalk.Speaker.PIRATE).is("npcmarine", c.speaker() == SeaTalk.Speaker.MARINE);
        if (c.trade() != null) {
            f.is(c.trade().name().toLowerCase(java.util.Locale.ROOT), true);
        }
        // the hour, and where they are
        long time = Math.floorMod(level.m_46468_(), 24000L);
        f.is("night", time > 13000L && time < 23000L).is("rain", level.m_46471_());
        FleetShip on = Activity.ship(player);
        boolean aboard = on != null && player.m_20148_().equals(on.owner);
        f.is("aboard", aboard).is("ashore", on == null);
        FleetShip ship = aboard ? on : ShipBoard.loaded(level.m_7654_(), player.m_20148_(), level, player.m_20185_(), player.m_20189_());
        f.is("ship", ship != null).name("ship", ship == null ? "" : ship.shownName());
        islands(player, level, f);
        // the days together, the children, the others
        CompoundTag mine = FamilyServer.family(player);
        String since = family.married() ? "Wed" : "Since";
        long days = family.partner() && mine.m_128441_(since) ? SeaTalkServer.day(player) - mine.m_128454_(since) : 0L;
        f.name("days", days >= 2L ? String.valueOf(days) : "");
        List<Child> children = level.m_6443_(Child.class, player.m_20191_().m_82400_(CHILDREN),
            one -> one.m_6084_() && one.parent().equals(player.m_20148_().toString()));
        // (a baby or a toddler has its own things said of it: it does not come home from a fight, nor bake)
        List<Child> small = new ArrayList<>(children);
        small.removeIf(one -> one.age().talks());
        boolean none = children.isEmpty();
        children = new ArrayList<>(children);
        children.removeAll(small);
        f.is("kid", !children.isEmpty()).is("kids", children.size() > 1).is("nokid", none && family.expecting() < 0.0).is("baby", !small.isEmpty());
        f.is("bearing", family.expecting() >= 0.0 && c.female()).is("awaiting", family.expecting() >= 0.0 && she);
        Random random = new Random(npc.m_217043_().m_188503_(1 << 30));
        if (!children.isEmpty()) {
            f.name("child", children.get(random.nextInt(children.size())).given());
        }
        if (!small.isEmpty()) {
            f.name("baby", small.get(random.nextInt(small.size())).given());
        }
        List<ServerPlayer> others = new ArrayList<>(level.m_7654_().m_6846_().m_11314_());
        others.remove(player);
        f.is("others", !others.isEmpty());
        if (!others.isEmpty()) {
            f.name("other", others.get(random.nextInt(others.size())).m_36316_().getName());
        }
        return f;
    }

    /** The island the player stands on, and another one on the chart. */
    private static void islands(ServerPlayer player, ServerLevel level, HeartTalk.Facts f) {
        long here = Long.MIN_VALUE;
        if (level.m_46472_() == Level.f_46428_) {
            double[] is = VillageGround.island(player.m_20185_(), player.m_20189_(), level.m_7328_());
            if (is != null) {
                here = Islands.of((long) is[6], (long) is[7]);
                f.is("island", true).name("island", IslandServer.name(level, here));
            }
        }
        List<Long> charted = IslandServer.charted(level);
        charted.remove((Long) here);
        if (!charted.isEmpty()) {
            f.is("far", true).name("far", IslandServer.name(level, charted.get(player.m_217043_().m_188503_(charted.size()))));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the talk

    /** One about {@code topic} (null: anything) told by {@code npc}, or null if there is none now. */
    private static Telling tell(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, HeartTalk.Topic topic) {
        HeartTalk.Facts facts = facts(player, npc, c);
        CompoundTag bond = SeaTalkServer.bond(npc, player, c.speaker(), c.player());
        List<Integer> told = new ArrayList<>();
        for (int id : bond.m_128465_("Told")) {
            told.add(id);
        }
        HeartTalk.Talk talk = HeartTalk.get().pick(topic, HeartTalk.voice(c.temper()), facts, told, new Random(npc.m_217043_().m_188503_(1 << 30)));
        if (talk == null) {
            return null;
        }
        told.remove((Integer) talk.id());
        told.add(talk.id());
        int most = topic == HeartTalk.Topic.NEW ? TOLD_NEW : TOLD;
        bond.m_128385_("Told", told.subList(Math.max(0, told.size() - most), told.size()).stream().mapToInt(Integer::intValue).toArray());
        keep(player, npc, bond);
        Telling telling = new Telling(npc.m_20148_(), talk, facts, topic, npc.m_9236_().m_46467_() + WAITS);
        TELLING.put(player.m_20148_(), telling);
        return telling;
    }

    private static void keep(ServerPlayer player, LivingEntity npc, CompoundTag bond) {
        SeaTalkServer.talks(npc).m_128365_(player.m_20148_().toString(), bond);
    }

    /** What it says, and the three answers: in an order of their own each time, so that the words are read and not the places. */
    private static void show(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Telling telling) {
        List<Integer> order = new ArrayList<>(List.of(0, 1, 2));
        Collections.shuffle(order, new Random(telling.talk().id() * 31L + npc.m_9236_().m_46467_()));
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i : order) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.SAY_1.ordinal() + i]);
            labels.add(HeartTalk.fill(telling.talk().says()[i], telling.facts()));
        }
        choices.add(SeaTalk.Choice.LEAVE);
        labels.add("");
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(HeartTalk.fill(telling.talk().opens(), telling.facts()), choices, labels), SeaTalkServer.Mode.SAY);
    }

    /** What there is to talk about, with {@code line} said to it. */
    static void about(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, String line) {
        topics(player, npc, c, line, false);
    }

    private static void topics(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, String line, boolean life) {
        HeartTalk.Facts facts = facts(player, npc, c);
        String voice = HeartTalk.voice(c.temper());
        List<SeaTalk.Choice> choices = new ArrayList<>();
        for (SeaTalk.Choice one : life ? SeaTalk.Choice.LIFE : SeaTalk.Choice.HEARTS) {
            if (one.heart() == null || !HeartTalk.get().about(one.heart(), voice, facts).isEmpty()) {
                choices.add(one);
            }
        }
        choices.add(SeaTalk.Choice.BACK);
        choices.add(SeaTalk.Choice.LEAVE);
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, choices, List.of()), life ? SeaTalkServer.Mode.HEART_MORE : SeaTalkServer.Mode.HEART);
    }

    /** The player's {@code choice} on one of these pages (or the way to them). */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, SeaTalk.Choice choice) {
        Telling telling = TELLING.get(player.m_20148_());
        if (telling != null && !telling.npc().equals(npc.m_20148_())) {
            telling = null;
        }
        boolean together = c.family().partner();
        if (choice.said() >= 0 && telling != null && telling.until() != Long.MIN_VALUE) {
            said(player, npc, c, telling, choice.said());
            return;
        }
        if (choice == SeaTalk.Choice.HEART || choice == SeaTalk.Choice.HEART_MORE) {
            topics(player, npc, c, SeaTalk.heart(c, choice == SeaTalk.Choice.HEART_MORE), choice == SeaTalk.Choice.HEART_MORE);
            return;
        }
        HeartTalk.Topic topic = choice.heart() != null ? choice.heart() : choice == SeaTalk.Choice.HEART_NEXT && telling != null ? telling.asked()
            : together ? null : HeartTalk.Topic.NEW;
        Telling next = tell(player, npc, c, topic);
        if (next == null) {
            topics(player, npc, c, SeaTalk.heart(c, false), false);
            return;
        }
        show(player, npc, c, next);
    }

    /** The player answered: what it says to that, its trust, and what may follow. */
    private static void said(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Telling telling, int answer) {
        boolean together = c.family().partner();
        boolean best = HeartTalk.favourite(c.temper()) == answer;
        CompoundTag bond = SeaTalkServer.bond(npc, player, c.speaker(), c.player());
        int day = (int) SeaTalkServer.day(player);
        int got = bond.m_128441_("HeartDay") && bond.m_128451_("HeartDay") == day ? bond.m_128451_("HeartGot") : 0;
        int more = Math.max(0, Math.min(HeartTalk.regard(c.temper(), answer), (together ? A_DAY : A_DAY_NEW) - got));
        bond.m_128405_("HeartDay", day);
        bond.m_128405_("HeartGot", got + more);
        bond.m_128405_("Regard", SeaBonds.clamp(bond.m_128451_("Regard") + more));
        keep(player, npc, bond);
        LongingServer.eases(player, npc, com.hexhaki.piece.family.Longing.TALKED);
        if (best) {
            // just what it hoped to hear
            RomanceActs.gesture(npc, answer == 1 ? Gesture.LAUGH : Gesture.BLUSH, npc.m_9236_().m_46467_());
            LoveTunes.play(npc, LoveSounds.Tune.HEART);
            if (answer == 1) {
                LoveTunes.voice(npc, LoveSounds.GIGGLE, 0.4F, 1.1F);
            }
        }
        // (had: kept only for what was asked for, and never opened on again)
        TELLING.put(player.m_20148_(), new Telling(telling.npc(), telling.talk(), telling.facts(), telling.asked(), Long.MIN_VALUE));
        SeaTalk.Context after = SeaTalkServer.context(player, npc);
        SeaTalk.Page page = SeaTalk.told(after);
        SeaTalkServer.send(player, npc, after, new SeaTalk.Page(HeartTalk.fill(telling.talk().answers()[answer], telling.facts()), page.choices(), page.labels()),
            SeaTalkServer.Mode.SAID);
    }

    // ------------------------------------------------------------------------------------------------------ begun some other way

    /** {@code player} flirted with {@code npc}, who likes them already: they talk; false if it was no more than a word in passing. */
    static boolean flirts(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        SeaTalk.Family f = c.family();
        if (f.partner() || f.playerTaken() || f.taken() || !f.opposite() || c.regard() < SeaBonds.FRIENDLY || c.speaker() == SeaTalk.Speaker.CHILD) {
            return false;
        }
        Telling telling = tell(player, npc, c, HeartTalk.Topic.NEW);
        if (telling == null) {
            return false;
        }
        show(player, npc, c, telling);
        return true;
    }

    /** {@code partner} begins one of their own accord: said over their head, and the player's ear waited for; false if there is none. */
    static boolean begins(ServerPlayer player, Mob partner) {
        SeaTalk.Context c = SeaTalkServer.context(player, partner);
        Telling telling = c == null ? null : tell(player, partner, c, null);
        if (telling == null) {
            return false;
        }
        NpcBarks.quiet(partner);
        Bubbles.say(partner, HeartTalk.fill(telling.talk().opens(), telling.facts()));
        Say.hint(player, Say.Look.LOVE, "Right click " + FamilyServer.name(partner) + " to answer");
        return true;
    }

    /** The player came to hear what {@code npc} began: the talk opens on it; false if there was nothing. */
    static boolean answered(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        Telling telling = TELLING.get(player.m_20148_());
        if (telling == null || telling.asked() != null || !telling.npc().equals(npc.m_20148_()) || !c.family().partner() || Hearts.hurt(npc)) {
            return false;
        }
        if (npc.m_9236_().m_46467_() > telling.until()) {
            return false;
        }
        show(player, npc, c, telling);
        return true;
    }

    @SubscribeEvent
    public static void heartLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        TELLING.remove(event.getEntity().m_20148_());
    }
}
