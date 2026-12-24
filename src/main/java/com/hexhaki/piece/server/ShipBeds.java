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

import com.hexhaki.piece.fleet.Beds;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipType;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What makes a ship's bed a bed of Minecraft's, beside the lying in it (fleet/FleetServer.sleep): whoever lay down in it wakes there after a
 * death, on the floor beside it, wherever the ship is by then; a fall onto it hurts half as much, and it throws them up again
 * (fleet/Decks.afterMove). As with Minecraft's own, the bed lain in last is the one that counts, on land or aboard, and one that is gone
 * (the ship sunk, the bed taken out of her) counts no more. A bed is lain in only while the ship lies still at anchor
 * ({@link FleetServer#moored}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipBeds {
    /** Their bed aboard, kept with the rest of what a player keeps through a death. */
    static final String HOME = "ShipBed";
    /** How far from a bed the floor beside it is looked for (blocks). */
    static final double FLOOR = 3.0;

    private ShipBeds() {
    }

    /** Why nobody lies down aboard now: a word to {@code player}. */
    public static void tell(ServerPlayer player, String why) {
        Say.hint(player, Say.SEA, why);
    }

    /** {@code player} lay down in bed {@code bed} of {@code ship}: they wake beside it after a death from now on. */
    public static void home(ServerPlayer player, FleetShip ship, int bed) {
        if (ship.owner == null || !(ship.m_9236_() instanceof ServerLevel level) || bed < 0 || bed >= ship.type.beds().size()) {
            return; // (no berth is kept of a ship that is nobody's: she could not be found again)
        }
        ShipType.Point point = ship.type.beds().get(bed);
        CompoundTag root = ProfileServer.root(player);
        CompoundTag was = root.m_128469_(HOME);
        boolean fresh = player.m_8961_() != null || !was.m_128403_("Ship") || !was.m_128342_("Ship").equals(ship.m_20148_())
            || !was.m_128461_("Bed").equals(point.name());
        if (player.m_8961_() != null) {
            player.m_9158_(Level.f_46428_, null, 0.0F, false, false); // the bed on land counted till now
        }
        double[] floor = floor(ship.type, point);
        CompoundTag tag = new CompoundTag();
        tag.m_128362_("Ship", ship.m_20148_());
        tag.m_128359_("Bed", point.name());
        tag.m_128347_("X", floor[0]);
        tag.m_128347_("Y", floor[1]);
        tag.m_128347_("Z", floor[2]);
        root.m_128365_(HOME, tag);
        ShipBerths.note(ship, level);
        if (fresh) {
            Say.to(player, Say.SEA, "", "Respawn point set");
        }
    }

    /** The floor beside a bed (her frame): her walking graph's nearest, else the bed's own top. */
    static double[] floor(ShipType type, ShipType.Point bed) {
        DeckNav nav = DeckNav.of(type);
        int node = nav == null ? -1 : nav.nearest(bed.x(), bed.y() - 1.0, bed.z(), FLOOR);
        return node < 0 ? new double[] {bed.x(), bed.y(), bed.z()} : new double[] {nav.nx[node], nav.ny[node] + 0.001, nav.nz[node]};
    }

    /** Back from a death: Minecraft's own bed first, if theirs is there; else to the ship's, if the ship is still afloat with it. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.m_8961_() != null) {
            return;
        }
        CompoundTag root = ProfileServer.root(player);
        CompoundTag tag = root.m_128469_(HOME);
        if (!tag.m_128403_("Ship")) {
            return;
        }
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID was = tag.m_128342_("Ship");
        UUID now = ShipBerths.now(server, was);
        // (traded up for her next hull since: beside the helm of the new one)
        double[] spot = now.equals(was) ? new double[] {tag.m_128459_("X"), tag.m_128459_("Y"), tag.m_128459_("Z")} : null;
        if (!stands(server, now, now.equals(was) ? tag.m_128461_("Bed") : null) || !ShipBoard.wakes(player, now, spot)) {
            root.m_128473_(HOME);
            Say.to(player, Say.SEA, "", "The bed aboard is gone, and the respawn point with it");
        }
    }

    /** Whether ship {@code id} is afloat, with the bed called {@code bed} in her as far as can be told (null: any). */
    private static boolean stands(MinecraftServer server, UUID id, String bed) {
        for (ServerLevel level : server.m_129785_()) {
            if (level.m_8791_(id) instanceof FleetShip ship) {
                return !ship.ready() || ship.solid() && (bed == null || named(ship.type.beds(), bed));
            }
        }
        ShipBerths.Berth berth = ShipBerths.where(server, id);
        return berth != null && ShipBerths.level(server, berth.level()) != null;
    }

    static boolean named(List<ShipType.Point> beds, String name) {
        for (ShipType.Point bed : beds) {
            if (bed.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /** A fall that ends in a ship's bed: half as hard, as in any other. */
    @SubscribeEvent
    public static void fell(LivingFallEvent event) {
        if (Decks.onBed(event.getEntity())) {
            event.setDistance(event.getDistance() * Beds.SOFT);
        }
    }
}
