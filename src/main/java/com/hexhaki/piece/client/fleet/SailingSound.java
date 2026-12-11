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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.Sailing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * 5.0.2 (the owner: "when it starts to travel, the sound gently appears, not just pops out of nowhere. I added two of them so you can
 * mix them together ... It has to be really smooth"): a ship's way through the sea, on this client. The owner's two sailing recordings,
 * one crossfaded into the other and round (tools/owner_sounds.py: one seamless loop), swelling in as she gathers way and dying away as
 * she loses it (fleet/Sailing's easing, never a jump); heard from the nearest point of her keel line, a little higher-pitched the faster
 * she goes.
 *
 * <p>5.1.5 (the owner: "don't you dare do the same shit as you did with the Conqueror's Haki ... there's multiple sounds playing at once
 * ... if a sound is playing, none other will play until this one finishes"): ONE of it on a client, however many ships sail about: it
 * follows the ship heard ({@link Sailing#pick}: the one this player is aboard, else the one it already follows, else the loudest), and
 * goes over to another only by dying away from the first and swelling in on the next, never two at once and never a jump. Ended when
 * no ship under way is heard and it has died away.
 */
public final class SailingSound extends AbstractTickableSoundInstance {
    /** The one playing on this client, or null. */
    private static SailingSound playing;
    /** Its volume as it starts: not nought (else never played), too quiet to hear. */
    static final float START = 0.002F;
    /** The ship it follows, and the one it is to follow (null: none heard: it dies away and ends). */
    private FleetShip ship;
    private FleetShip next;
    private final double[] local = new double[3];
    private final double[] world = new double[3];
    private double level;
    private boolean done;

    private SailingSound(SoundEvent event, FleetShip ship) {
        super(event, SoundSource.NEUTRAL, SoundInstance.m_235150_());
        this.ship = ship;
        this.next = ship;
        // 5.1.4 (the owner: "When moving, the ship also has to play the sounds that I sent you ... It's not playing"): Minecraft's sound
        // engine skips a sound whose volume is nought when it starts (SoundEngine.play: "volume was zero"); this one starts at a whisper
        // and swells in from there (m_7788_)
        this.f_119573_ = START;
        this.f_119574_ = Sailing.pitch(ship.speedShown);
        this.f_119578_ = true;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.LINEAR;
        this.place();
    }

    /** Every ship of this client's level, once a tick: the ship to be heard chosen, and the one sound started for her if none plays. */
    static void tick(java.util.List<FleetShip> ships) {
        if (playing != null && playing.done) {
            playing = null;
        }
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        double[] heard = new double[ships.size()];
        int aboard = -1;
        int current = -1;
        FleetShip on = p == null ? null : Decks.aboard(p);
        double[] l = new double[3];
        double[] at = new double[3];
        double[] w = new double[3];
        for (int i = 0; i < ships.size(); i++) {
            FleetShip ship = ships.get(i);
            double target = Sailing.target(ship.speedShown, ship.sinkTicks > 0);
            if (p != null && target > 0.0 && ship.m_6084_()) {
                ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
                Sailing.source(ship.type, l[0], l[2], at);
                ship.frame.toWorld(at[0], at[1], at[2], w);
                double dx = w[0] - p.m_20185_();
                double dy = w[1] - p.m_20186_();
                double dz = w[2] - p.m_20189_();
                heard[i] = Sailing.heard(target, Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            if (ship == on || p != null && p.m_20202_() == ship) {
                aboard = i;
            }
            if (playing != null && ship == playing.ship) {
                current = i;
            }
        }
        int pick = Sailing.pick(heard, aboard, current);
        FleetShip chosen = pick < 0 ? null : ships.get(pick);
        if (playing != null) {
            playing.next = chosen;
            return;
        }
        if (chosen == null) {
            return;
        }
        SoundEvent event = PieceSounds.event(FleetSounds.SAILING);
        if (event == null) {
            return;
        }
        playing = new SailingSound(event, chosen);
        Minecraft.m_91087_().m_91106_().m_120367_(playing);
    }

    /** A level left: none of its ships' sounds kept. */
    static void clear() {
        playing = null;
    }

    static boolean gone(FleetShip ship) {
        return ship == null || !ship.m_6084_() || ship.m_213877_() || ship.m_9236_() != Minecraft.m_91087_().f_91073_;
    }

    void place() {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        double lx = 0.0;
        double lz = 0.0;
        if (p != null) {
            this.ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), this.local);
            lx = this.local[0];
            lz = this.local[2];
        }
        Sailing.source(this.ship.type, lx, lz, this.local);
        this.ship.frame.toWorld(this.local[0], this.local[1], this.local[2], this.world);
        this.f_119575_ = this.world[0];
        this.f_119576_ = this.world[1];
        this.f_119577_ = this.world[2];
    }

    @Override
    public void m_7788_() {
        boolean gone = gone(this.ship);
        boolean leaving = gone || this.next != this.ship;
        double target = leaving ? 0.0 : Sailing.target(this.ship.speedShown, this.ship.sinkTicks > 0);
        this.level = Sailing.step(this.level, target);
        if (this.level <= 0.0 && target <= 0.0) {
            if (this.next != null && this.next != this.ship && !gone(this.next)) {
                // died away from one ship: the same sound goes on, a whisper, at the next one, and swells in there
                this.ship = this.next;
                this.f_119573_ = START;
                this.place();
                return;
            }
            this.f_119573_ = 0.0F;
            this.done = true;
            this.m_119609_();
            return;
        }
        this.f_119573_ = (float) Math.max(START, Sailing.VOLUME * this.level);
        this.f_119574_ = Sailing.pitch(this.ship.speedShown);
        if (!gone) {
            this.place();
        }
    }
}
