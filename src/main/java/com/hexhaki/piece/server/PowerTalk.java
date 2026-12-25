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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PowerLines;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A Devil Fruit used in front of people is seen: those about its user, their own family first, say something of it (npc/PowerLines) and
 * their bodies answer (they start back, point, cheer, laugh). A move is met by one or two voices now and then ({@link #used}); a great one,
 * and a Zoan's change, by everyone in sight ({@link #great}). While Gear 5 lasts its drums reach whoever is near: they dance and go on
 * talking of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PowerTalk {
    /** How near a move is seen, and a great one (blocks); how near the drums are danced to. */
    static final double REACH = 20.0;
    static final double FAR = 44.0;
    static final double DRUMS = 18.0;
    /** The fewest ticks between two moves remarked on; the same one says the same thing of the same power again after this long. */
    static final long GAP = 900;
    static final long AGAIN = 12_000;
    /** One voice after another (ticks). */
    static final int ECHO = 44;
    static final int EVERY = 10;

    /** A voice still to come. */
    record Echo(LivingEntity who, String power, long at) {
    }

    /** What the people about one player have seen of them. */
    static final class Seen {
        long spokeAt = Long.MIN_VALUE / 4;
        String form = "";
        long wordAt;
        long danceAt;
        final List<Echo> echoes = new ArrayList<>();
        final Map<String, Long> said = new HashMap<>();
    }

    private static final Map<UUID, Seen> SEEN = WorldMemory.of(new HashMap<>());

    private PowerTalk() {
    }

    /** {@code player} used a move of {@code power} that takes {@code cost} of the fruit's energy: the greater, the likelier it is remarked on. */
    public static void used(ServerPlayer player, String power, int cost) {
        if (cost <= 0 || !(player.m_9236_() instanceof ServerLevel level) || player.m_5833_()) {
            return;
        }
        Seen seen = SEEN.computeIfAbsent(player.m_20148_(), id -> new Seen());
        long now = level.m_46467_();
        Minds.power(player, now); // whoever may have to face them knows of it from now on
        if (now - seen.spokeAt < GAP || player.m_217043_().m_188500_() > 0.2 + cost / 80.0) {
            return;
        }
        react(level, player, seen, power, cost >= 50 ? 3 : 1 + player.m_217043_().m_188503_(2), cost >= 50 ? FAR : REACH, false, now);
    }

    /** One of the great ones, or a change of form: everyone in sight sees it, and up to {@code voices} speak of it. */
    public static void great(ServerPlayer player, String power, int voices) {
        if (player.m_9236_() instanceof ServerLevel level && !player.m_5833_()) {
            react(level, player, SEEN.computeIfAbsent(player.m_20148_(), id -> new Seen()), power, voices, FAR, true, level.m_46467_());
        }
    }

    static void react(ServerLevel level, ServerPlayer player, Seen seen, String power, int voices, double reach, boolean all, long now) {
        try {
            List<LivingEntity> own = new ArrayList<>();
            List<LivingEntity> others = new ArrayList<>();
            for (LivingEntity body : watching(level, player, reach)) {
                (Kin.of(player, body) ? own : others).add(body);
            }
            Collections.shuffle(own);
            Collections.shuffle(others);
            own.addAll(others);
            int spoken = 0;
            for (LivingEntity body : own) {
                String key = body.m_19879_() + power;
                Long last = seen.said.get(key);
                if (spoken < voices && (all || last == null || now - last > AGAIN)) {
                    seen.said.put(key, now);
                    if (spoken == 0) {
                        say(body, player, power);
                    } else {
                        seen.echoes.add(new Echo(body, power, now + (long) spoken * ECHO));
                    }
                    spoken++;
                    seen.spokeAt = now;
                    move(body, player, power, now);
                } else if (all) {
                    move(body, player, power, now);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "PowerTalk.react");
            // words never stop the game
        }
    }

    /** Whoever is about {@code player} and sees them: awake, on their feet or their seat, not running, not talking, not in a kiss. */
    static List<LivingEntity> watching(ServerLevel level, ServerPlayer player, double reach) {
        long now = level.m_46467_();
        return level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(reach), e -> e instanceof Mob mob && ShipFamily.kind(mob)
            && e.m_6084_() && !e.m_5803_() && !Wreck.wrecked(e) && !RomanceActs.holds(e) && !ShipFamily.talking(mob, now)
            && !(e instanceof Civilian civilian && civilian.running()) && !(e instanceof Child child && child.running())
            && e.m_20280_(player) <= reach * reach && (e.m_20280_(player) < 36.0 || e.m_142582_(player)));
    }

    /** Who {@code body} is to {@code player}, as talk/powers.txt has it. */
    static String who(ServerPlayer player, LivingEntity body) {
        if (Kin.of(player, body)) {
            return ShipFamily.who(body);
        }
        return body instanceof SeaFighter fighter ? fighter.faction() == Faction.MARINE ? "marine" : "pirate" : body instanceof Child ? "kid" : "civilian";
    }

    static void say(LivingEntity body, ServerPlayer player, String power) {
        String called = body instanceof Child child && Kin.of(player, body) ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
        String line = PowerLines.get().pick(who(player, body), power, NpcBarks.temper(body, NpcBarks.speaker(body)),
            body.m_217043_().m_188503_(1 << 20), called);
        NpcBarks.quiet(body);
        Bubbles.say(body, line);
    }

    /** Its body answers, unless it is fighting, sitting, or in the middle of something. */
    static void move(LivingEntity body, ServerPlayer player, String power, long now) {
        act(body, player, PowerLines.gesture(who(player, body), power, body.m_217043_().m_188500_()), now);
    }

    static void act(LivingEntity body, ServerPlayer player, Gesture gesture, long now) {
        if (body.m_20159_()) {
            return;
        }
        if (body instanceof SeaFighter fighter) {
            if (!fighter.busy() && !fighter.gesture().together() && !fighter.gesture().down()) {
                fighter.greet(player, gesture);
            }
        } else if (body instanceof Civilian civilian) {
            civilian.marvel(player, gesture, now);
        } else if (body instanceof Child child) {
            child.marvel(player, gesture, now);
        }
    }

    /** The great form {@code player} is in now ("" none). */
    static String form(ServerPlayer player) {
        if (GearData.hasFruit(player) && GearData.flag(player, "gear5")) {
            return GiantRules.giant(player) ? "giant" : "gear5";
        }
        return DragonServer.phase(player) != DragonForm.HUMAN ? "dragon" : PhoenixServer.out(player) ? "phoenix" : UshiServer.hybrid(player) ? "ushi"
            : LucciServer.out(player) ? "lucci" : AlloServer.out(player) ? "allo" : "";
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % EVERY != 0
            || !(player.m_9236_() instanceof ServerLevel level) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        String form = form(player);
        Seen seen = SEEN.get(player.m_20148_());
        if (seen == null) {
            if (form.isEmpty()) {
                return;
            }
            seen = SEEN.computeIfAbsent(player.m_20148_(), id -> new Seen());
        }
        for (Echo echo : List.copyOf(seen.echoes)) {
            if (now >= echo.at) {
                seen.echoes.remove(echo);
                if (echo.who.m_6084_() && !echo.who.m_5803_() && echo.who.m_9236_() == level) {
                    say(echo.who, player, echo.power);
                }
            }
        }
        if (!form.equals(seen.form)) {
            String was = seen.form;
            seen.form = form;
            seen.wordAt = now + 200;
            if (!form.isEmpty() && !form.equals("gear5")) {
                great(player, form, 2);
            } else if (form.equals("gear5") && was.isEmpty() && now - seen.spokeAt > 400) {
                great(player, "gear5", 2); // its awakening has its own words (server/NikaAwakening)
            }
        }
        if (form.equals("gear5")) {
            drums(level, player, seen, now);
        }
        if (now % 1200 < EVERY) {
            seen.said.values().removeIf(at -> now - at > AGAIN);
        }
    }

    /** Gear 5's drums: whoever is near dances, a few at a time, and now and then one of them speaks. */
    static void drums(ServerLevel level, ServerPlayer player, Seen seen, long now) {
        if (now >= seen.danceAt) {
            seen.danceAt = now + 60;
            for (LivingEntity body : watching(level, player, DRUMS)) {
                String who = who(player, body);
                boolean still = body instanceof Civilian civilian ? civilian.gesture() == Gesture.NONE : body instanceof Child child
                    ? child.gesture() == Gesture.NONE : body instanceof SeaFighter fighter && fighter.gesture() == Gesture.NONE;
                if (still && !who.equals("marine") && body.m_217043_().m_188503_(3) != 0) {
                    act(body, player, Gesture.DANCE, now);
                }
            }
        }
        if (now >= seen.wordAt) {
            seen.wordAt = now + 220 + player.m_217043_().m_188503_(200);
            react(level, player, seen, "gear5", 1 + player.m_217043_().m_188503_(2), REACH, false, now);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SEEN.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        SEEN.clear();
    }
}
