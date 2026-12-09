package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.Boarding;
import com.hexhaki.piece.fleet.BoardingHook;
import com.hexhaki.piece.fleet.FleetShip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.4.9: this client's player drawn in on their boarding hook's rope (fleet/BoardingHook biting into a ship): each tick, before they move,
 * their way is set by fleet/Boarding.pull toward over her rail where it bit, then across over her deck to above their landing and down
 * onto it, all as she lies now
 * on this client's view of her (so a ship under way is followed). Drawn here, on their own client, the pull is as smooth as walking and
 * goes through the same collision as walking (her solids stop them as they stop anyone). It ends on her deck, when they stop getting
 * nearer (something in the way: they are let go, as from a rope that snagged), or after Boarding.PULL_TICKS.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BoardingClient {
    /** Ticks without getting nearer before a pull is given up. */
    static final int STALLED = 15;

    static int hookId = -1;
    static int phase = Boarding.THERE;
    static int ticks;
    static int stall;
    static double best;

    private BoardingClient() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (p == null || level == null) {
            hookId = -1;
            return;
        }
        BoardingHook hook = null;
        for (BoardingHook h : level.m_6443_(BoardingHook.class, p.m_20191_().m_82400_(Boarding.LINE + 8.0),
            h -> h.owner() == p.m_19879_() && h.state() == BoardingHook.HOOKED)) {
            hook = h;
        }
        if (hook == null) {
            hookId = -1;
            return;
        }
        FleetShip ship = hook.ship();
        if (ship == null || !ship.ready()) {
            return;
        }
        if (hook.m_19879_() != hookId) {
            hookId = hook.m_19879_();
            phase = Boarding.RISING;
            ticks = 0;
            stall = 0;
            best = Double.MAX_VALUE;
        }
        if (phase == Boarding.THERE || ticks++ > Boarding.PULL_TICKS || p.m_20159_()) {
            return;
        }
        double[] over = new double[3];
        double[] land = new double[3];
        double[] bit = hook.bit();
        double[] l = hook.land();
        double[] o = Boarding.over(ship.type, bit, l);
        ship.frame.toWorld(o[0], o[1], o[2], over);
        ship.frame.toWorld(l[0], l[1], l[2], land);
        double[] at = {p.m_20185_(), p.m_20186_(), p.m_20189_()};
        double[] v = new double[3];
        int was = phase;
        phase = Boarding.pull(at, over, land, phase, v);
        if (phase == Boarding.THERE) {
            return;
        }
        double[] to = Boarding.waypoint(at, over, land, phase);
        double d = Math.sqrt((to[0] - at[0]) * (to[0] - at[0]) + (to[1] - at[1]) * (to[1] - at[1]) + (to[2] - at[2]) * (to[2] - at[2]));
        if (phase != was) {
            best = Double.MAX_VALUE;
            stall = 0;
        }
        if (d < best - 0.05) {
            best = d;
            stall = 0;
        } else if (++stall > STALLED) {
            phase = Boarding.THERE; // caught on something: let go, as a rope that snagged
            return;
        }
        p.m_20334_(v[0], v[1], v[2]);
        p.f_19789_ = 0.0F;
    }
}
