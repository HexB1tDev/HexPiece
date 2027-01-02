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
package com.hexhaki.piece.boss;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;

/**
 * The bosses' guard (6.1.2): no move moves, holds, freezes, grabs, slows to a standstill or stuns a boss, the Kraken (npc/Kraken) and
 * its tentacles (npc/KrakenTentacle), Pyrrhax (npc/RedDragon) and the sea beasts (npc/SeaBeast and the boxes of its body,
 * npc/SeaBeastPart). Every move still hurts them. It works in two halves:
 * <ul>
 *   <li><b>On the bodies.</b> LegendBoss, SeaBeast and SeaBeastPart override every method a move moves a body through ({@link
 *       #MOTION}: its motion, its place, a teleport (through moveTo), a mount, its gravity, its AI) and ignore the call when {@link
 *       #refused} says it came from code other than its own; they take no knockback and refuse every effect that slows, blinds or
 *       stuns ({@link #stuns}). A move, old or new, pushes or holds a body only through these methods, so none can get past it.</li>
 *   <li><b>At the holds.</b> A move that keeps a body in a state of its own (frozen in ice, swallowed, held in a fist, tied by strings,
 *       knocked down, under a finisher, in a clash) asks {@link #immovable} before it takes one, so nothing is drawn or kept on a
 *       boss either. BossTests.guard walks every source file that holds, freezes, grabs, locks or stuns a body and checks it asks.</li>
 * </ul>
 */
public final class BossGuard {
    /** The methods (SRG ids) a boss guards: setDeltaMovement (push, addDeltaMovement and setDeltaMovement(x, y, z) call it), setPos,
     *  moveTo (teleportTo calls it), startRiding, setNoGravity, setNoAi. */
    public static final List<String> MOTION = List.of("m_20256_", "m_6034_", "m_7678_", "m_7998_", "m_20242_", "m_21557_");
    /** The code allowed to move a boss: its own classes and servers (they swim, fly, rise, place their parts and tentacles), and the
     *  ships' deck physics (a body against or on a hull is kept out of her planks). A name ending in "." is a package; any other matches
     *  that class and the classes nested in it. */
    public static final List<String> OWN = List.of(
        "com.hexhaki.piece.npc.LegendBoss", "com.hexhaki.piece.npc.Kraken", "com.hexhaki.piece.npc.KrakenTentacle",
        "com.hexhaki.piece.npc.RedDragon", "com.hexhaki.piece.npc.Warlord", "com.hexhaki.piece.npc.Guardian", "com.hexhaki.piece.npc.SeaBeast", "com.hexhaki.piece.npc.SeaBeastPart",
        "com.hexhaki.piece.boss.", "com.hexhaki.piece.beast.", "com.hexhaki.piece.server.BossServer",
        "com.hexhaki.piece.server.WarlordServer", "com.hexhaki.piece.server.WarlordMoves", "com.hexhaki.piece.server.WarlordHaki", "com.hexhaki.piece.server.FistClash",
        "com.hexhaki.piece.server.SiegeServer", "com.hexhaki.piece.server.VaultServer", "com.hexhaki.piece.server.SeaBeastServer", "com.hexhaki.piece.fleet.Decks", "com.hexhaki.piece.fleet.FleetShip");
    /** What a frame says: nothing (not the mod's code, or the guard itself), the boss's own code, anyone else's. */
    static final int PASS = 0;
    static final int SELF = 1;
    static final int OTHER = 2;

    private static final StackWalker WALKER = StackWalker.getInstance();

    private BossGuard() {
    }

    /** Whether {@code body} is a boss no move may move, hold or stun (it still takes every blow's damage). */
    public static boolean immovable(Entity body) {
        return com.hexhaki.piece.server.NikaAwakening.on(body) // the Nika fruit's eater as it awakens
            || com.hexhaki.piece.server.Rage.grieving(body) // a player held by the death of one of their own
            || com.hexhaki.piece.server.TremorGuard.on(body) // whoever is in a scene of the stolen tremor
            || com.hexhaki.piece.server.ConquerorClash.busy(body) // a clash is between its two alone: nobody drags either out of it
            || body instanceof com.hexhaki.piece.npc.LegendBoss || body instanceof com.hexhaki.piece.npc.Warlord || body instanceof com.hexhaki.piece.npc.Guardian
            || body instanceof com.hexhaki.piece.npc.SeaBeast
            || body instanceof com.hexhaki.piece.npc.SeaBeastPart
            || com.hexhaki.piece.server.Kin.alone(body); // a player's family while that player is not on the server
    }

    /**
     * Whether a boss's guarded method called right now on the server is someone else's doing, so it is ignored. The nearest of the
     * mod's own frames on the stack decides (Minecraft's frames between it and the call are the game's physics carrying it out): the
     * boss's own code, its servers' or the deck physics', allowed; any other mod code (a move, the original's powers), refused. With
     * none of the mod's code on the stack (the game's own: loading, commands), allowed. A client is never refused: it follows its
     * server.
     */
    public static boolean refused(Entity boss) {
        return boss.m_9236_() != null && !boss.m_9236_().f_46443_ && WALKER.walk(BossGuard::foreign);
    }

    static boolean foreign(Stream<StackWalker.StackFrame> frames) {
        return frames.mapToInt(f -> verdict(f.getClassName(), f.getMethodName())).filter(v -> v != PASS).findFirst().orElse(SELF) == OTHER;
    }

    /** What one frame (its class's binary name, its method's) says. The guarded overrides themselves pass: their caller decides. */
    static int verdict(String className, String method) {
        if (!className.startsWith("com.hexhaki.") || className.equals(BossGuard.class.getName())) {
            return PASS;
        }
        boolean own = own(className);
        if (own && (MOTION.contains(method) || "m_147240_".equals(method) || "m_7301_".equals(method))) {
            return PASS;
        }
        return own ? SELF : OTHER;
    }

    /** Whether a class (its binary name) is the bosses' own code ({@link #OWN}). */
    public static boolean own(String className) {
        for (String o : OWN) {
            if (o.endsWith(".") ? className.startsWith(o) && className.indexOf('.', o.length()) < 0
                : className.equals(o) || className.startsWith(o + "$")) {
                return true;
            }
        }
        return false;
    }

    /** The pure decision over a stack given as {class, method} pairs, nearest first (for the tests). */
    public static boolean refusedBy(List<String[]> frames) {
        return foreign(frames.stream().map(Frame::new));
    }

    /**
     * Whether an effect slows, blinds or stuns a body (a boss refuses it): slowness, weakness, blindness, nausea, slow falling,
     * invisibility (a body taken out of sight), the jump taken away (a hold's jump boost below zero), and the mod's own slows (gloom,
     * broken bones, seastone). Damage over time (poison, wither) and every helpful effect still take.
     */
    public static boolean stuns(MobEffect effect) {
        if (effect == null) {
            return false;
        }
        if (effect == MobEffects.f_19597_ || effect == MobEffects.f_19613_ || effect == MobEffects.f_19610_ || effect == MobEffects.f_19604_
            || effect == MobEffects.f_19591_ || effect == MobEffects.f_19609_ || effect == MobEffects.f_19603_) {
            return true;
        }
        return is(com.hexhaki.piece.PieceEffects.GLOOM, effect) || is(com.hexhaki.piece.PieceEffects.BROKEN_BONES, effect)
            || is(com.hexhaki.piece.PieceEffects.SEASTONE, effect);
    }

    private static boolean is(net.minecraftforge.registries.RegistryObject<MobEffect> registered, MobEffect effect) {
        try {
            return registered.get() == effect;
        } catch (RuntimeException notYet) {
            return false; // not registered yet (it is before any world loads)
        }
    }

    /** A stack frame made from a name pair (the tests' stacks). */
    private record Frame(String[] at) implements StackWalker.StackFrame {
        @Override
        public String getClassName() {
            return this.at[0];
        }

        @Override
        public String getMethodName() {
            return this.at[1];
        }

        @Override
        public Class<?> getDeclaringClass() {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getByteCodeIndex() {
            return -1;
        }

        @Override
        public String getFileName() {
            return null;
        }

        @Override
        public int getLineNumber() {
            return -1;
        }

        @Override
        public boolean isNativeMethod() {
            return false;
        }

        @Override
        public StackTraceElement toStackTraceElement() {
            return new StackTraceElement(this.at[0], this.at[1], null, -1);
        }
    }
}
