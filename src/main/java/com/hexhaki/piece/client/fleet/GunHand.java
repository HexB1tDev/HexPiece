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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FittingKitItem;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.GunPlaces;
import com.hexhaki.piece.fleet.KitPick;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.C2SShipGun;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 1.8.8: a ship's guns aimed at by this player alone, as her furniture is (client/fleet/FurnitureAim).
 *
 * <p>Holding a gun's kit aboard: the gun itself stands on the deck looked at (fleet/GunPlaces.aim, drawn by client/fleet/FleetRenderer), clear
 * and pale green where it may be set, red where it may not, with the reason under the crosshair. It faces the way its captain looks until
 * Shift and the wheel turn it; near an empty mount of hers it stands in it. A right-click sets it.
 *
 * <p>Sneaking with an empty hand at a gun: a right-click takes it up, Shift and the wheel turn it where it stands.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GunHand {
    /** Ticks between two turns of a gun that stands (the server answers each). */
    static final long ANSWERS = 3L;
    /** ... and how long the words keep quiet after a click. */
    static final long QUIET = 8L;

    private static int ship = -1;
    private static GunPlaces.Aim aim;
    /** The gun looked at to take up or turn, or null. */
    private static String gun;
    private static String kind = "";
    private static int turned = -1;
    private static long clock;
    private static long turnedAt;
    private static long quietUntil;
    private static FurnitureAim.Words words;
    private static double shown;

    private GunHand() {
    }

    /** The kit of a gun in either hand, or null. */
    private static FittingKitItem held(LocalPlayer p) {
        FittingKitItem kit = KitAim.held(p);
        return kit != null && GunPlaces.gunKind(kit.kind) ? kit : null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        ship = -1;
        aim = null;
        gun = null;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (p == null || level == null || p.m_20159_() || p.m_5803_() || p.m_5833_() || mc.f_91080_ != null) {
            kind = "";
            words = null;
            shown = 0.0;
            return;
        }
        FittingKitItem kit = held(p);
        if (!(kit == null ? "" : kit.kind).equals(kind)) {
            kind = kit == null ? "" : kit.kind;
            turned = -1;
        }
        if (kit != null || empty(p)) {
            look(p, level, kit);
        }
        FurnitureAim.Words now = clock < quietUntil ? null : told(mc);
        shown = Math.max(0.0, Math.min(1.0, shown + (now != null ? 0.34 : -0.34)));
        words = now != null ? now : shown > 0.0 ? words : null;
    }

    /** Whether they sneak with both hands free and nothing of her furniture looked at. */
    private static boolean empty(LocalPlayer p) {
        return p.m_6144_() && p.m_21205_().m_41619_() && p.m_21206_().m_41619_() && !FurnitureAim.aiming();
    }

    private static void look(LocalPlayer p, ClientLevel level, FittingKitItem kit) {
        double[] eye = new double[3];
        double[] look = new double[3];
        double[] end = new double[3];
        Vec3 e = p.m_146892_();
        Vec3 l = p.m_20154_();
        FleetShip on = Decks.aboard(p);
        for (FleetShip s : Decks.ships(level)) {
            if (!s.solid() || s.natural || !s.near(p.m_20191_(), KitPick.REACH) || ship >= 0 && s != on) {
                continue;
            }
            s.frame.toLocal(e.f_82479_, e.f_82480_, e.f_82481_, eye);
            s.frame.toLocal(e.f_82479_ + l.f_82479_, e.f_82480_ + l.f_82480_, e.f_82481_ + l.f_82481_, end);
            look[0] = end[0] - eye[0];
            look[1] = end[1] - eye[1];
            look[2] = end[2] - eye[2];
            GunPlaces.Aim at = kit == null ? null : GunPlaces.aim(s.type, kit.kind, turned, eye, look);
            String stands = kit == null ? GunPlaces.looked(s.type, eye, look) : null;
            if (at != null || stands != null) {
                ship = s.m_19879_();
                aim = at;
                gun = stands;
            }
        }
    }

    private static FurnitureAim.Words told(Minecraft mc) {
        if (ship < 0) {
            return null;
        }
        String key = com.hexhaki.piece.client.AbilityHud.name(mc.f_91066_.f_92095_);
        if (aim != null) {
            return aim.why() == null
                ? new FurnitureAim.Words(key, "Set the " + name(kind) + ", facing " + GunPlaces.side(aim.heading()), true, FurnitureAim.TURNS)
                : new FurnitureAim.Words(key, aim.why(), false, aim.socket().isEmpty() ? "" : FurnitureAim.TURNS);
        }
        FleetShip s = target();
        com.hexhaki.piece.fleet.ShipType.Slot slot = s == null ? null : s.type.bare.slot(gun);
        return slot == null ? null : new FurnitureAim.Words(key, "Take up the " + name(slot.kind()), true, FurnitureAim.TURNS);
    }

    private static String name(String kind) {
        return Shipwright.kindName(kind).toLowerCase(java.util.Locale.ROOT);
    }

    static FurnitureAim.Words words() {
        return words;
    }

    static double shown() {
        return shown;
    }

    private static FleetShip target() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return ship >= 0 && level != null && level.m_6815_(ship) instanceof FleetShip s ? s : null;
    }

    /** Where the gun in hand would stand aboard {@code on}, for its likeness there; null: none. */
    static GunPlaces.Aim ghost(FleetShip on) {
        return aim != null && !aim.socket().isEmpty() && on.m_19879_() == ship ? aim : null;
    }

    /** Shift and the wheel: the gun in hand, or the one looked at, turned either way. */
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || mc.f_91080_ != null || !p.m_6144_() || ship < 0 || event.getScrollDelta() == 0.0 || event.isCanceled()) {
            return;
        }
        int way = event.getScrollDelta() > 0.0 ? 1 : -1;
        if (aim != null) {
            turned = GunPlaces.more(aim.heading(), way);
            event.setCanceled(true);
        } else if (gun != null) {
            if (clock - turnedAt >= ANSWERS) {
                turnedAt = clock;
                PieceNetwork.toServer(new C2SShipGun(ship, way > 0 ? C2SShipGun.TURN : C2SShipGun.BACK, gun, ""));
            }
            event.setCanceled(true);
        }
    }

    /** A right-click with a gun's kit at her deck, or sneaking at a gun with an empty hand. True: the click is taken. */
    static boolean use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || ship < 0 || clock < quietUntil && gun != null) {
            return false;
        }
        if (aim != null) {
            if (aim.why() == null) {
                PieceNetwork.toServer(new C2SShipGun(ship, C2SShipGun.PLACE, aim.socket(), aim.place() == null ? "" : aim.place().toString()));
                quietUntil = clock + QUIET;
                event.setSwingHand(true);
            } else {
                event.setSwingHand(false);
            }
        } else if (gun != null) {
            PieceNetwork.toServer(new C2SShipGun(ship, C2SShipGun.TAKE, gun, ""));
            quietUntil = clock + QUIET;
            event.setSwingHand(true);
        } else {
            return false;
        }
        event.setCanceled(true);
        return true;
    }
}
