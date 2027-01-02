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

import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.KissChance;
import com.hexhaki.piece.npc.KissLines;
import com.hexhaki.piece.npc.RomanceRules;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A kiss nobody asked for: the player sneaks up to a townsperson, a pirate or a Marine, face to face, and holds it. They look up, the two lean
 * in, and npc/KissChance has what comes of it: the very kiss a partner gives, held for as long as the key is, or a shove, or a slap
 * (server/RomanceActs plays all three). Taken, they want to know what it was supposed to mean: a date, more than that, a fancy, or nothing at
 * all. A first date goes as any other does (server/Hearts) and ends in the same question. One's own partner simply kisses back.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StolenKiss {
    /** One player leaning in: to whom (-1: nobody yet), for how long, whether it has been given (the key comes up first), when the next may be. */
    private static final class Lean {
        int npc = -1;
        int held;
        boolean spent;
        long rest;
    }

    private static final Map<UUID, Lean> LEANS = WorldMemory.of(new HashMap<>());

    /** What an answer of the player's stands for. */
    enum Say {
        DATE("Go on a date with me."), MINE("I want you to be mine."), LIKE("I like you. That's all I know."), JUST("It was just a kiss."),
        SORRY("I shouldn't have. I'm with somebody."), YES("Yes. You and me."), FRIENDS("Let's stay friends.");

        final String text;

        Say(String text) {
            this.text = text;
        }
    }

    /** Asked what it meant: by whom, and what the answers stand for. */
    private record Talk(int npc, List<Say> answers) {
    }

    private static final Map<UUID, Talk> TALKS = WorldMemory.of(new HashMap<>());
    /** On the bond (server/SeaTalkServer): the day they last turned the player down, and how often that day. */
    private static final String DAY = "KissDay";
    private static final String TIMES = "KissNo";

    private StolenKiss() {
    }

    // ------------------------------------------------------------------------------------------------------ leaning in

    @SubscribeEvent
    public static void leansIn(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Lean lean = LEANS.get(player.m_20148_());
        if (!player.m_6144_()) {
            if (lean != null) {
                lean.npc = -1;
                lean.held = 0;
                lean.spent = false;
            }
            return;
        }
        if (lean != null && lean.spent || lean != null && lean.npc < 0 && player.f_19797_ % 3 != 0 || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (lean == null) {
            lean = new Lean();
            LEANS.put(player.m_20148_(), lean);
        }
        try {
            long now = level.m_46467_();
            if (now < lean.rest && lean.rest - now <= KissChance.REST) {
                return;
            }
            Mob npc = ready(player) ? faced(player, level, now) : null;
            if (npc == null || npc.m_19879_() != lean.npc) {
                lean.npc = npc == null ? -1 : npc.m_19879_();
                lean.held = 0;
                return;
            }
            lean.held++;
            if (lean.held >= KissChance.LOOKS) {
                npc.m_21573_().m_26573_(); // they stop, and look up
                npc.m_21563_().m_24960_(player, 40.0F, 40.0F);
            }
            if (lean.held >= KissChance.HELD) {
                lean.spent = true;
                lean.held = 0;
                lean.npc = -1;
                lean.rest = now + KissChance.REST;
                tries(player, npc);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "StolenKiss.leansIn");
            lean.spent = true;
        }
    }

    /** Whether {@code player} has nothing else on: on their feet, unhurt, in no talk and no scene, nothing drawn back or held up. */
    private static boolean ready(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && !player.m_20159_() && player.m_20096_() && player.f_20916_ <= 0 && !player.m_6117_()
            && !SeaTalkServer.talking(player) && !RomanceActs.held(player) && !RomanceActs.busy(player);
    }

    /** Whom {@code player} stands nose to nose with and looks in the face, or null: a grown townsperson, pirate or Marine with nothing else on. */
    private static Mob faced(ServerPlayer player, ServerLevel level, long now) {
        Vec3 eyes = player.m_146892_();
        Vec3 look = player.m_20252_(1.0F);
        Mob best = null;
        double most = -1.0;
        for (Mob mob : level.m_6443_(Mob.class, player.m_20191_().m_82400_(KissChance.CLOSE), one -> one instanceof Civilian || one instanceof SeaFighter)) {
            Vec3 to = mob.m_146892_().m_82546_(eyes);
            double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
            double square = to.m_82541_().m_82526_(look);
            if (square > most && KissChance.near(flat, mob.m_20186_() - player.m_20186_(), square) && open(mob, player, now)) {
                most = square;
                best = mob;
            }
        }
        return best;
    }

    private static boolean open(Mob mob, ServerPlayer player, long now) {
        return mob.m_6084_() && mob.f_20916_ <= 0 && mob.m_5448_() == null && Hearts.free(mob, now) && !(mob instanceof SeaFighter fighter && fighter.fighting())
            && !(mob instanceof Civilian witness && Minds.shuns(witness, player, now));
    }

    /** {@code player} leans in to {@code npc}: what comes of it. */
    private static void tries(ServerPlayer player, Mob npc) {
        if (FamilyServer.stage(player, npc) > 0) {
            if (Hearts.hurt(npc)) {
                NpcBarks.quiet(npc);
                Bubbles.say(npc, Hearts.cross(npc, player, "sulk"));
                RomanceActs.sulks(player, npc);
            } else {
                RomanceActs.takes(player, npc, Kiss.LIPS, null, null);
            }
            return;
        }
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c == null) {
            return;
        }
        CompoundTag bond = SeaTalkServer.bond(npc, player, c.speaker(), c.player());
        int day = (int) SeaTalkServer.day(player);
        int before = bond.m_128441_(DAY) && bond.m_128451_(DAY) == day ? bond.m_128451_(TIMES) : 0;
        if (before >= KissChance.ENOUGH) {
            says(npc, player, "enough");
            RomanceActs.sulks(player, npc);
            return;
        }
        boolean taken = c.family().taken();
        boolean drawn = drawn(c);
        KissChance.Outcome came = KissChance.of(KissChance.chance(c.regard(), c.temper(), drawn, taken, before, bounty(c)), KissChance.slap(c.regard(), c.temper(), before),
            npc.m_217043_().m_188500_(), npc.m_217043_().m_188500_());
        boolean melts = came == KissChance.Outcome.MELTS;
        String word = melts ? "melt" : taken ? "taken" : !drawn && npc.m_217043_().m_188503_(2) == 0 ? "type" : came == KissChance.Outcome.SLAPS ? "slap" : "shove";
        if (!RomanceActs.takes(player, npc, came.kiss, () -> says(npc, player, word), melts ? () -> asks(player, npc) : null)) {
            return;
        }
        Hearts.flirted(player, npc); // their partner may be looking on
        if (!melts) {
            bond.m_128405_(DAY, day);
            bond.m_128405_(TIMES, before + 1);
            SeaTalkServer.talks(npc).m_128365_(player.m_20148_().toString(), bond);
            Hearts.regard(player, npc, came == KissChance.Outcome.SLAPS ? KissChance.SLAP : KissChance.SHOVE);
        }
    }

    /** What is on the player's head as everybody knows it: a pirate's alone turns heads. */
    private static long bounty(SeaTalk.Context c) {
        return c.standing().side() == com.hexhaki.piece.Faction.PIRATE ? c.standing().renown() : 0L;
    }

    /** Whether they could ever be the player's (npc/SeaTalk has the same rule for being courted). */
    private static boolean drawn(SeaTalk.Context c) {
        return c.family().opposite() && (c.speaker() == SeaTalk.Speaker.CIVILIAN || c.sameSide());
    }

    static void says(LivingEntity npc, ServerPlayer player, String word) {
        NpcBarks.quiet(npc);
        Bubbles.say(npc, line(npc, player, word));
    }

    private static String line(LivingEntity npc, ServerPlayer player, String word) {
        return KissLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
    }

    // ------------------------------------------------------------------------------------------------------ what it was supposed to mean

    /** The kiss is over: what was that? */
    private static void asks(ServerPlayer player, LivingEntity npc) {
        Hearts.regard(player, npc, KissChance.TAKEN);
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c == null || !npc.m_6084_() || npc instanceof SeaFighter fighter && fighter.fighting()) {
            return;
        }
        if (npc.m_20280_(player) > RomanceRules.AWAY * RomanceRules.AWAY) {
            unsaid(player, npc);
            return;
        }
        boolean free = !c.family().playerTaken() && !c.family().taken();
        List<Say> answers = new ArrayList<>();
        if (drawn(c) && free) {
            answers.add(Say.DATE);
            answers.add(Say.MINE);
        }
        answers.add(Say.LIKE);
        answers.add(Say.JUST);
        if (c.family().playerTaken()) {
            answers.add(Say.SORRY);
        }
        page(player, npc, c, line(npc, player, !drawn(c) ? "ask_type" : c.regard() >= SeaBonds.FRIENDLY ? "ask_known" : "ask"), Dialogue.Mood.SHY, answers);
    }

    /** A first date is over (server/Hearts): are the two of them something now? */
    static void wonders(ServerPlayer player, LivingEntity npc) {
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c == null || !drawn(c) || c.family().taken() || c.family().playerTaken()) {
            says(npc, player, "first_end");
            return;
        }
        page(player, npc, c, line(npc, player, "first_end"), Dialogue.Mood.TENDER, List.of(Say.YES, Say.FRIENDS));
    }

    /** Whether {@code player} was asked by {@code npc} and has not answered (server/SeaTalkServer). */
    static boolean talks(ServerPlayer player, LivingEntity npc) {
        Talk going = TALKS.get(player.m_20148_());
        return going != null && going.npc == npc.m_19879_();
    }

    /** Another talk began. */
    static void silent(ServerPlayer player) {
        TALKS.remove(player.m_20148_());
    }

    /** The player's {@code at}-th answer; below 0: none, and off they go. */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, int at) {
        Talk going = TALKS.remove(player.m_20148_());
        if (going == null || at < 0 || at >= going.answers.size()) {
            SeaTalkServer.close(player, npc);
            unsaid(player, npc);
            return;
        }
        boolean free = drawn(c) && !c.family().taken() && !c.family().playerTaken();
        switch (going.answers.get(at)) {
            case DATE -> {
                String asked = free ? Hearts.first(player, npc) : "";
                Hearts.regard(player, npc, KissChance.FUN);
                last(player, npc, asked.isEmpty() ? line(npc, player, "tomorrow") : asked, asked.isEmpty() ? Dialogue.Mood.TENDER : Dialogue.Mood.GLAD);
            }
            case MINE -> {
                if (free && npc.m_217043_().m_188500_() < KissChance.mine(c.regard(), bounty(c))) {
                    together(player, npc, "mine_yes");
                } else {
                    page(player, npc, c, line(npc, player, "mine_no"), Dialogue.Mood.AMUSED, free ? List.of(Say.DATE, Say.LIKE) : List.of(Say.LIKE));
                }
            }
            case YES -> {
                if (free) {
                    together(player, npc, "first_yes");
                } else {
                    SeaTalkServer.close(player, npc); // somebody else's by now
                }
            }
            case LIKE -> {
                Hearts.regard(player, npc, KissChance.LIKED);
                last(player, npc, line(npc, player, "like"), Dialogue.Mood.TENDER);
            }
            case JUST -> {
                boolean laughs = KissChance.laughs(c.temper());
                Hearts.regard(player, npc, laughs ? KissChance.FUN : KissChance.HURT);
                last(player, npc, line(npc, player, laughs ? "fun" : "hurt"), laughs ? Dialogue.Mood.AMUSED : Dialogue.Mood.HURT);
            }
            case SORRY -> {
                Hearts.regard(player, npc, KissChance.SHOVE);
                last(player, npc, line(npc, player, "other"), Dialogue.Mood.SAD);
            }
            case FRIENDS -> last(player, npc, line(npc, player, "friends"), Dialogue.Mood.CALM);
        }
    }

    /** They are the player's from now on, and trust them as anybody courted does. */
    private static void together(ServerPlayer player, LivingEntity npc, String word) {
        if (!FamilyServer.join(player, npc, FamilyServer.PARTNER)) {
            SeaTalkServer.close(player, npc);
            return;
        }
        CompoundTag bond = SeaTalkServer.talks(npc).m_128469_(player.m_20148_().toString());
        Hearts.regard(player, npc, Math.max(0, SeaBonds.ROMANCE - bond.m_128451_("Regard")) + SeaBonds.PARTNERED);
        LoveTunes.play(npc, LoveSounds.Tune.FULL);
        JewelGifts.hearts(npc, 14);
        last(player, npc, line(npc, player, word), Dialogue.Mood.GLAD);
    }

    /** Asked, and the player walked off without a word. */
    private static void unsaid(ServerPlayer player, LivingEntity npc) {
        Hearts.regard(player, npc, KissChance.UNSAID);
        says(npc, player, "left");
        RomanceActs.gesture(npc, Gesture.CROSS, npc.m_9236_().m_46467_());
    }

    /** Their last word of it, and only the way out. */
    private static void last(ServerPlayer player, LivingEntity npc, String line, Dialogue.Mood mood) {
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c != null) {
            page(player, npc, c, line, mood, List.of());
            TALKS.remove(player.m_20148_());
        }
    }

    private static void page(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, String line, Dialogue.Mood mood, List<Say> answers) {
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < answers.size(); i++) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.ANSWER_1.ordinal() + i]);
            labels.add(answers.get(i).text);
        }
        choices.add(SeaTalk.Choice.LEAVE);
        labels.add("");
        TALKS.put(player.m_20148_(), new Talk(npc.m_19879_(), answers));
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, choices, labels), SeaTalkServer.Mode.SCENE, new SeaTalkServer.Tone("That kiss", mood.ordinal(), new int[labels.size() - 1]));
    }
}
