package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.Sailing;
import java.util.HashMap;
import java.util.Map;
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
 * she goes. One a ship, started when she moves (FleetClient's tick), ended when she has been still and silent a moment, gone or sunk.
 */
public final class SailingSound extends AbstractTickableSoundInstance {
    private static final Map<Integer, SailingSound> PLAYING = new HashMap<>();
    /** Its volume as it starts: not nought (else never played), too quiet to hear. */
    static final float START = 0.002F;
    private final FleetShip ship;
    private final double[] local = new double[3];
    private final double[] world = new double[3];
    private double level;
    private boolean done;

    private SailingSound(SoundEvent event, FleetShip ship) {
        super(event, SoundSource.NEUTRAL, SoundInstance.m_235150_());
        this.ship = ship;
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

    /** Every ship of this client's level, once a tick: a sound started for one under way that has none. */
    static void tick(java.util.List<FleetShip> ships) {
        PLAYING.values().removeIf(s -> s.done);
        for (FleetShip ship : ships) {
            if (PLAYING.containsKey(ship.m_19879_()) || Sailing.target(ship.speedShown, ship.sinkTicks > 0) <= 0.0) {
                continue;
            }
            SoundEvent event = PieceSounds.event(FleetSounds.SAILING);
            if (event == null) {
                return;
            }
            SailingSound sound = new SailingSound(event, ship);
            PLAYING.put(ship.m_19879_(), sound);
            Minecraft.m_91087_().m_91106_().m_120367_(sound);
        }
    }

    /** A level left: none of its ships' sounds kept. */
    static void clear() {
        PLAYING.clear();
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
        boolean gone = !this.ship.m_6084_() || this.ship.m_213877_() || this.ship.m_9236_() != Minecraft.m_91087_().f_91073_;
        double target = gone ? 0.0 : Sailing.target(this.ship.speedShown, this.ship.sinkTicks > 0);
        this.level = Sailing.step(this.level, target);
        if (this.level <= 0.0 && target <= 0.0) {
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
