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
package com.hexhaki.piece.npc;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;

/**
 * The glances of one of the sea's people with nothing better to look at: at a player near, or about them. Never while they lie or sit in the
 * sun or in bed ({@link Gesture#down}): what laid them there holds their head, and a glance taking turns with it every tick shakes it.
 */
public final class Glances {
    private Glances() {
    }

    private static boolean free(Mob mob) {
        return !(mob instanceof Acts acts) || !acts.gesture().down() && !acts.gesture().fright() && !(mob instanceof Civilian c && c.running())
            && !(mob instanceof Child child && child.running()); // (nor while they run or hide: their eyes are on what they fear)
    }

    /** At a player within eight blocks. */
    public static final class AtPlayer extends LookAtPlayerGoal {
        private final Mob mob;

        public AtPlayer(Mob mob) {
            super(mob, Player.class, 8.0F);
            this.mob = mob;
        }

        @Override
        public boolean m_8036_() {
            return free(this.mob) && super.m_8036_();
        }

        @Override
        public boolean m_8045_() {
            return free(this.mob) && super.m_8045_();
        }
    }

    /** Somewhere, for a moment. */
    public static final class About extends RandomLookAroundGoal {
        private final Mob mob;

        public About(Mob mob) {
            super(mob);
            this.mob = mob;
        }

        @Override
        public boolean m_8036_() {
            return free(this.mob) && super.m_8036_();
        }

        @Override
        public boolean m_8045_() {
            return free(this.mob) && super.m_8045_();
        }
    }
}
