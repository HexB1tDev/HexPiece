package com.hexhaki.piece.server;

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 5.4.8 (the owner: "if the player disconnects on the ship and leaves the server, when he comes back, even if the ship was moved, that the
 * ship does not disappear or the player spawns on it"): where every player's ship last was (her level, origin and heading), kept in the
 * world's saved data (the overworld's, as the fruit ledger is) and noted every two seconds while she is afloat. A player who logged out
 * aboard and comes back where she no longer is (sailed off by a crewmate, the server restarted since) is brought to her: her place on deck
 * worked out from where she is now (fleet/FleetServer.loggedIn), the client then sets them on it (client/fleet/FleetClient.place). A ship
 * that sinks is struck off.
 */
public final class ShipBerths {
    static final String DATA = "hexpiece_ship_berths";
    /** Ticks between two notes of a ship's place, and how far she must have moved for a new one (blocks). */
    public static final int NOTE_EVERY = 40;
    static final double MOVED = 2.0;

    private ShipBerths() {
    }

    /** One ship's last place. */
    public record Berth(String level, double x, double y, double z, double yaw) {
    }

    static final class Saved extends SavedData {
        final Map<UUID, Berth> berths = new HashMap<>();

        /** Kept as "n" berths, "b0", "b1"...: each its ship's id, level, origin and heading. */
        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("n");
            for (int i = 0; i < n; i++) {
                CompoundTag b = tag.m_128469_("b" + i);
                if (b.m_128403_("id")) {
                    saved.berths.put(b.m_128342_("id"), new Berth(b.m_128461_("level"), b.m_128459_("x"), b.m_128459_("y"),
                        b.m_128459_("z"), b.m_128459_("yaw")));
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<UUID, Berth> e : this.berths.entrySet()) {
                CompoundTag b = new CompoundTag();
                Berth berth = e.getValue();
                b.m_128362_("id", e.getKey());
                b.m_128359_("level", berth.level());
                b.m_128347_("x", berth.x());
                b.m_128347_("y", berth.y());
                b.m_128347_("z", berth.z());
                b.m_128347_("yaw", berth.yaw());
                tag.m_128365_("b" + i++, b);
            }
            tag.m_128405_("n", i);
            return tag;
        }
    }

    static Saved saved(ServerLevel any) {
        ServerLevel overworld = any.m_7654_().m_129783_();
        return overworld.m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** A player's ship afloat (her server tick, every {@link #NOTE_EVERY}): her place noted if she moved. */
    public static void note(FleetShip ship, ServerLevel level) {
        if (ship.owner == null || !ship.solid()) {
            return;
        }
        Saved saved = saved(level);
        String dimension = level.m_46472_().m_135782_().toString();
        Berth was = saved.berths.get(ship.m_20148_());
        Frame f = ship.frame;
        if (was != null && was.level().equals(dimension) && Math.abs(was.x() - f.x) < MOVED && Math.abs(was.y() - f.y) < MOVED
            && Math.abs(was.z() - f.z) < MOVED && Math.abs(was.yaw() - f.yaw) < 0.05) {
            return;
        }
        saved.berths.put(ship.m_20148_(), new Berth(dimension, f.x, f.y, f.z, f.yaw));
        saved.m_77762_();
    }

    /** A ship gone down (or broken up): struck off. */
    public static void forget(FleetShip ship, ServerLevel level) {
        Saved saved = saved(level);
        if (saved.berths.remove(ship.m_20148_()) != null) {
            saved.m_77762_();
        }
    }

    /** Where the ship {@code id} last was, if it was in {@code level}; null if unknown or elsewhere. */
    public static Berth where(ServerLevel level, UUID id) {
        Berth berth = saved(level).berths.get(id);
        return berth != null && berth.level().equals(level.m_46472_().m_135782_().toString()) ? berth : null;
    }
}
