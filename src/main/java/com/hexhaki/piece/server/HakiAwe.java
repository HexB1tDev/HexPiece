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
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Dread;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.ConquerorLines;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's Conqueror's Haki as everybody about them takes it (the rules: mind/Awe; the words: npc/ConquerorLines). Whoever it fells gets
 * up again, looks at whoever did it and kneels, steps back, runs or stares; past its reach they are thrown off balance by it and do the same;
 * a pirate or a Marine who is a match for the player only leans into it. The player's own are proud: the partner, the children, the crew.
 *
 * <p>One look round per release finds everybody it concerns, {@link #CROWD} at the most. A few of them speak, one after another, and a
 * release soon after another is taken without words.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HakiAwe {
    /** How far past its reach it is still felt (blocks); a tap's gust, only close by it, and by few. */
    static final double FELT = 24.0;
    static final double GUST = 8.0;
    static final int CROWD = 40;
    static final int GUST_CROWD = 4;
    /** How many speak of one release: the player's own, and everybody else; the ticks between two of them, and how long one waits for a turn. */
    static final int OWN_WORDS = 2;
    static final int WORDS = 3;
    static final int APART = 46;
    static final int PATIENCE = 70;
    /** A release this soon after the last one (ticks) is met without words, and by the player's own with a nod at most. */
    static final long AGAIN = 700;
    /** Nobody is held by it for longer than this, or by somebody this far away. */
    static final int MOST = 1200;
    static final double GONE = 72.0;
    /** One this much weaker than whoever let it out does not go on with the fight they were in. */
    static final double MATCH = 0.5;

    /** One release, and who has spoken of it so far. */
    private static final class Release {
        final ServerPlayer player;
        final ConquerorWill will;
        final long at;
        int own = OWN_WORDS;
        int words = WORDS;
        long next;
        /** Whether it has had anybody on the ground. */
        boolean fell;

        Release(ServerPlayer player, ConquerorWill will, long at) {
            this.player = player;
            this.will = will;
            this.at = at;
        }
    }

    private static final class Feel {
        final Release of;
        final Awe awe;
        /** Until when they look for a moment to say something (-1: they have nothing to say). */
        long wants = -1;

        Feel(Release of, Awe awe) {
            this.of = of;
            this.awe = awe;
        }
    }

    private static final Map<Integer, Feel> FEELS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> LAST = WorldMemory.of(new HashMap<>());

    private HakiAwe() {
    }

    /** {@code player} lets their Conqueror's Haki out over {@code radius} with {@code power} (0 to 1); {@code tapped}: only its gust. */
    static void released(ServerPlayer player, double radius, float power, boolean tapped) {
        try {
            if (!(player.m_9236_() instanceof ServerLevel level) || player.m_5833_()) {
                return;
            }
            long now = level.m_46467_();
            Long last = LAST.get(player.m_20148_());
            boolean again = last != null && now - last < AGAIN;
            if (!tapped || !again) {
                LAST.put(player.m_20148_(), now);
            }
            Release release = new Release(player, WillServer.will(player), now);
            if (again) {
                release.own = 0;
                release.words = 0;
            } else if (tapped) {
                release.own = 0;
                release.words = 1;
            }
            FEELS.values().removeIf(f -> now - f.of.at > MOST);
            double reach = radius + (tapped ? GUST : FELT);
            double danger = Minds.danger(player, now);
            int lasts = tapped ? 0 : ConquerorStorm.holdTicks(power);
            int left = tapped ? GUST_CROWD : CROWD;
            Minds.take(MindBudget.Cost.LOOK, now); // (one look for all of them: counted, and never refused)
            for (PathfinderMob body : about(level, player, reach, now)) {
                Awe.Who who = who(player, body);
                double far = Math.sqrt(body.m_20280_(player));
                if (left <= 0 || who.own() && (tapped || again && body.m_217043_().m_188503_(3) != 0) || tapped && far < radius) {
                    continue; // (whom a gust reaches it blows over: server/ConquerorGust)
                }
                boolean unbowed = body instanceof SeaFighter fighter && !who.own() && (SiegeServer.foe(fighter) || tapped
                    || Danger.fighter(fighter.seaRank(), fighter.might(), fighter.gun() != null, fighter.m_21223_() / Math.max(1.0F, fighter.m_21233_()))
                        > danger * MATCH);
                if (unbowed && ((SeaFighter) body).busy()) {
                    continue; // a match for them, and in the middle of a fight
                }
                left--;
                ends(body, now);
                FEELS.put(body.m_19879_(), new Feel(release, new Awe(who, temper(body), body.m_20148_().hashCode(), release.will, power, far, unbowed, now,
                    lasts)));
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HakiAwe.released");
            // what they make of it never stops the release
        }
    }

    /** Everybody it may concern, the nearest first. */
    private static List<PathfinderMob> about(ServerLevel level, ServerPlayer player, double reach, long now) {
        List<PathfinderMob> out = new ArrayList<>(level.m_6443_(PathfinderMob.class, player.m_20191_().m_82400_(reach),
            e -> ShipFamily.kind(e) && e.m_20280_(player) < reach * reach && open(e, now)));
        out.sort(Comparator.comparingDouble(e -> e.m_20280_(player)));
        return out;
    }

    /** Whether {@code body} has nothing on it that comes before this: asleep, sitting, in an embrace, in a talk, on the run already. */
    private static boolean open(Mob body, long now) {
        Gesture gesture = ((Acts) body).gesture();
        Fear fear = Minds.fear(body);
        return body.m_6084_() && !BossGuard.immovable(body) && !body.m_5803_() && !body.m_20159_() && !gesture.together() && !gesture.down()
            && !gesture.solo() && !Wreck.wrecked(body) && !RomanceActs.holds(body) && !ShipFamily.talking(body, now) && (fear == null || !fear.on())
            && !(body instanceof Child child && !child.age().walks());
    }

    /** Who {@code body} is to {@code player}. */
    static Awe.Who who(ServerPlayer player, LivingEntity body) {
        boolean own = Kin.of(player, body);
        if (body instanceof Child) {
            return own ? Awe.Who.CHILD : Awe.Who.FOLK;
        }
        if (FamilyServer.stage(player, body) >= FamilyServer.PARTNER) {
            return Awe.Who.LOVE;
        }
        if (own || body instanceof SeaFighter fighter && fighter.leaderNow() == player) {
            return Awe.Who.CREW;
        }
        return !(body instanceof SeaFighter fighter) ? Awe.Who.FOLK : fighter.faction() == Faction.MARINE ? Awe.Who.MARINE : Awe.Who.PIRATE;
    }

    static SeaTalk.Temper temper(LivingEntity body) {
        return body instanceof Child child ? SeaTalk.Temper.of(SeaTalk.Speaker.CHILD, child.seed()) : RomanceActs.temper(body);
    }

    /** What {@code body} feels of it moves it this tick. */
    public static boolean drives(PathfinderMob body, ServerLevel level, long now) {
        Feel feel = FEELS.isEmpty() ? null : FEELS.get(body.m_19879_());
        if (feel == null) {
            return false;
        }
        ServerPlayer player = feel.of.player;
        Awe.Stage was = feel.awe.stage();
        Fear fear = Minds.fear(body);
        if (player.m_213877_() || !player.m_6084_() || player.m_9236_() != level || now - feel.of.at > MOST || body.m_20280_(player) > GONE * GONE
            || fear != null && fear.stirred() || was == Awe.Stage.WAIT && !feel.awe.felled() && !HakiFalls.down(body) && !open(body, now)) {
            ends(body, now);
            return false;
        }
        Awe.Stage stage = feel.awe.step(now, HakiFalls.down(body));
        feel.of.fell |= feel.awe.felled();
        if (stage == Awe.Stage.WAIT) {
            return false;
        }
        if (stage != was) {
            enters(body, feel, was, stage, now);
        }
        if (stage == Awe.Stage.RUN || stage == Awe.Stage.OVER) {
            ends(body, now);
            if (stage == Awe.Stage.RUN) {
                runs(body, player, now);
            }
            return false;
        }
        speaks(body, feel, now);
        body.m_21573_().m_26573_();
        turn(body, player);
        body.m_21563_().m_24960_(player, 30.0F, 30.0F);
        if (stage == Awe.Stage.BACK) {
            body.m_21566_().m_24988_(-0.55F, 0.0F);
        }
        return true;
    }

    private static void enters(PathfinderMob body, Feel feel, Awe.Stage was, Awe.Stage stage, long now) {
        Gesture gesture = stage == Awe.Stage.PROUD ? Awe.proud(feel.awe.who(), temper(body), body.m_20148_().hashCode()) : stage.gesture;
        if (gesture != null) {
            ((Acts) body).act(gesture, now);
        }
        // words come once it has sunk in: past its reach as they find their feet, felled as they are up again
        if (stage == Awe.Stage.PROUD || was == Awe.Stage.STAGGER || was == Awe.Stage.BRACE || was == Awe.Stage.DAZED) {
            feel.wants = now + (stage == Awe.Stage.RUN ? 0 : PATIENCE);
            speaks(body, feel, now);
        }
    }

    /** Its word, if it still has one to say and nobody else is speaking. */
    private static void speaks(PathfinderMob body, Feel feel, long now) {
        if (now > feel.wants) {
            return;
        }
        Release of = feel.of;
        boolean own = feel.awe.who().own();
        if ((own ? of.own : of.words) <= 0) {
            feel.wants = -1;
            return;
        }
        if (now < of.next || !Minds.take(MindBudget.Cost.VOICE, now)) {
            return;
        }
        feel.wants = -1;
        of.next = now + APART;
        if (own) {
            of.own--;
        } else {
            of.words--;
        }
        if (body instanceof Child && !own || body.m_217043_().m_188503_(5) == 0) {
            NpcBarks.event(body, "haki", 1.0, of.player); // (what anybody would say of it, and the children of others)
            return;
        }
        String called = body instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : of.player.m_36316_().getName();
        String line = ConquerorLines.pick(feel.awe.who(), temper(body).name(), of.will, own ? of.fell : feel.awe.felled(), body.m_217043_().m_188503_(1 << 20), called);
        NpcBarks.quiet(body);
        Bubbles.say(body, line);
    }

    /** Away from there: a townsperson or a child by their own fright, a pirate as pirates do. */
    private static void runs(PathfinderMob body, ServerPlayer player, long now) {
        Fear fear = Minds.fear(body);
        if (fear != null) {
            Minds.dread(body, player, Dread.WARY, now);
            fear.hear(player, Fright.BLOWS, null, false, now);
        } else if (body instanceof SeaFighter fighter) {
            fighter.flee(player, now);
        }
    }

    /** It is over for {@code body}: on its feet again. */
    private static void ends(PathfinderMob body, long now) {
        if (FEELS.remove(body.m_19879_()) != null) {
            Acts acts = (Acts) body;
            if (acts.gesture().awe()) {
                acts.act(Gesture.NONE, now);
            }
        }
    }

    /** Struck, nobody goes on kneeling. */
    @SubscribeEvent
    public static void struckInAwe(LivingHurtEvent event) {
        if (!FEELS.isEmpty() && event.getEntity() instanceof PathfinderMob body && body.m_9236_() instanceof ServerLevel level
            && FEELS.containsKey(body.m_19879_())) {
            ends(body, level.m_46467_());
        }
    }

    /** The body turned to {@code player}, the head with it. */
    private static void turn(PathfinderMob body, ServerPlayer player) {
        float to = (float) Math.toDegrees(Math.atan2(body.m_20185_() - player.m_20185_(), player.m_20189_() - body.m_20189_()));
        float way = (float) Math.IEEEremainder(to - body.f_20883_, 360.0);
        float yaw = body.f_20883_ + Math.max(-18.0F, Math.min(18.0F, way));
        body.m_146922_(yaw);
        body.f_20883_ = yaw;
    }
}
