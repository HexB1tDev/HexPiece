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

import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.RomanceRules;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRomance;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.7.3 (the owner: "I also never told you to get rid of the romance tab ... You can no longer kiss NPCs or anything like that"; "It's just
 * copying the Romance tab from Hex Ghoul"): a kiss or a hug asked for on the talk's romance page (npc/SeaTalk), done HexGhoul's way
 * (its EtoBrain walkUp, kiss and endKiss; the rules are npc/RomanceRules): the partner walks up to the player; a hug is given at once, with
 * hearts and a line in its bubble; for a kiss it leans in and waits for the player's sneak (a tap: a peck; held: it blushes and holds the
 * kiss until it comes up), hearts between their faces and its line after; left hanging, it folds its arms and says so. A pirate or a
 * Marine drops it the moment it has a foe, a townsperson when it runs.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RomanceActs {
    enum Stage {
        WALK, WAIT, BLUSH, PLAY
    }

    static final class Act {
        final UUID player;
        final boolean kiss;
        final long began;
        Stage stage = Stage.WALK;
        long since;
        int held;
        Gesture playing = Gesture.NONE;

        Act(UUID player, boolean kiss, long began) {
            this.player = player;
            this.kiss = kiss;
            this.began = began;
        }
    }

    static final Map<Integer, Act> ACTS = WorldMemory.of(new HashMap<>());

    private RomanceActs() {
    }

    /** {@code npc} comes to {@code player} for a kiss ({@code kiss}) or a hug. */
    public static void start(ServerPlayer player, LivingEntity npc, boolean kiss) {
        ACTS.put(npc.m_19879_(), new Act(player.m_20148_(), kiss, npc.m_9236_().m_46467_()));
    }

    /** Each tick of its brain: true while a kiss or a hug drives it (it walks, stands, waits, plays it out). */
    public static boolean tick(LivingEntity npc, ServerLevel level, long now) {
        Act act = ACTS.get(npc.m_19879_());
        if (act == null) {
            return false;
        }
        try {
            ServerPlayer player = ShanksHaki.find(level, act.player);
            if (player == null || !player.m_6084_() || now - act.began > RomanceRules.MOST
                || npc instanceof SeaFighter fighter && fighter.fighting()) {
                end(npc, now);
                return false;
            }
            Mob mob = (Mob) npc;
            double distance = Math.sqrt(npc.m_20280_(player));
            mob.m_21563_().m_24960_(player, 30.0F, 30.0F);
            switch (act.stage) {
                case WALK -> {
                    if (distance > RomanceRules.GIVE_UP) {
                        end(npc, now);
                        return false;
                    }
                    if (distance > RomanceRules.NEAR) {
                        if (now % 5 == 0) {
                            Vec3 to = player.m_20182_();
                            mob.m_21573_().m_26519_(to.f_82479_, to.f_82480_, to.f_82481_, 0.9);
                        }
                        return true;
                    }
                    mob.m_21573_().m_26573_();
                    if (!act.kiss) {
                        play(npc, act, Gesture.HUG, now);
                        hearts(level, npc, player, 6);
                        Bubbles.say(npc, SeaRomance.hugged(temper(npc), (int) (now ^ npc.m_19879_())));
                        return true;
                    }
                    act.stage = Stage.WAIT;
                    act.since = now;
                    act.held = 0;
                    gesture(npc, Gesture.KISS, now);
                    return true;
                }
                case WAIT, BLUSH -> {
                    mob.m_21573_().m_26573_();
                    boolean shift = player.m_6047_();
                    int released = !shift && act.held > 0 ? act.held : 0;
                    act.held = shift ? act.held + 1 : 0;
                    RomanceRules.Kiss before = act.stage == Stage.WAIT ? RomanceRules.Kiss.WAIT : RomanceRules.Kiss.BLUSH;
                    RomanceRules.Kiss after = RomanceRules.kiss(before, now - act.since, shift, act.held, released, distance);
                    if (after == before) {
                        if (before == RomanceRules.Kiss.BLUSH && now % 15 == 0) {
                            hearts(level, npc, player, 1);
                        }
                        return true;
                    }
                    switch (after) {
                        case BLUSH -> {
                            act.stage = Stage.BLUSH;
                            act.since = now;
                            gesture(npc, Gesture.BLUSH, now);
                            hearts(level, npc, player, 3);
                        }
                        case KISSED -> {
                            play(npc, act, Gesture.KISSED, now);
                            hearts(level, npc, player, 8);
                            Bubbles.say(npc, ShipFamily.kissed(npc, player, SeaRomance.kissed(temper(npc), (int) (now ^ npc.m_19879_()))));
                        }
                        default -> {
                            // left hanging: arms folded, chin away
                            play(npc, act, Gesture.CROSS, now);
                            Bubbles.say(npc, RomanceRules.hanging((int) (now ^ npc.m_19879_())));
                        }
                    }
                    return true;
                }
                default -> {
                    mob.m_21573_().m_26573_();
                    if (now - act.since < act.playing.ticks) {
                        return true;
                    }
                    end(npc, now);
                    return false;
                }
            }
        } catch (RuntimeException failure) {
            ACTS.remove(npc.m_19879_()); // a kiss never stops the game
            return false;
        }
    }

    /** The player {@code npc} is on its way to for a kiss or a hug, or null (aboard a ship her own graph walks it there: fleet/DeckHome). */
    public static LivingEntity comesTo(LivingEntity npc) {
        Act act = ACTS.get(npc.m_19879_());
        return act != null && act.stage == Stage.WALK && npc.m_9236_() instanceof ServerLevel level ? ShanksHaki.find(level, act.player) : null;
    }

    /** Whether it stands with a player for a kiss or a hug now. */
    public static boolean holds(LivingEntity npc) {
        return ACTS.containsKey(npc.m_19879_());
    }

    /** It plays {@code gesture} out, then the act is over. */
    static void play(LivingEntity npc, Act act, Gesture gesture, long now) {
        act.stage = Stage.PLAY;
        act.since = now;
        act.playing = gesture;
        gesture(npc, gesture, now);
    }

    /** The act over: any gesture of it dropped. */
    static void end(LivingEntity npc, long now) {
        Act act = ACTS.remove(npc.m_19879_());
        if (act != null) {
            gesture(npc, Gesture.NONE, now);
        }
    }

    static void gesture(LivingEntity npc, Gesture gesture, long now) {
        if (npc instanceof SeaFighter fighter) {
            fighter.act(gesture, now);
        } else if (npc instanceof Civilian civilian) {
            civilian.act(gesture, now);
        }
    }

    /** Its temper, as npc/SeaTalk takes it (its uuid's hash). */
    static SeaTalk.Temper temper(LivingEntity npc) {
        SeaTalk.Speaker who = npc instanceof SeaFighter fighter
            ? fighter.faction() == com.hexhaki.piece.Faction.MARINE ? SeaTalk.Speaker.MARINE : SeaTalk.Speaker.PIRATE
            : SeaTalk.Speaker.CIVILIAN;
        return SeaTalk.Temper.of(who, npc.m_20148_().hashCode());
    }

    /** HexGhoul's hearts between their faces. */
    static void hearts(ServerLevel level, LivingEntity npc, LivingEntity other, int count) {
        Vec3 a = npc.m_20182_();
        Vec3 b = other.m_20182_();
        level.m_8767_(ParticleTypes.f_123750_, (a.f_82479_ + b.f_82479_) * 0.5, a.f_82480_ + 1.75, (a.f_82481_ + b.f_82481_) * 0.5, count, 0.3,
            0.25, 0.3, 0.02);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        ACTS.clear();
    }
}
