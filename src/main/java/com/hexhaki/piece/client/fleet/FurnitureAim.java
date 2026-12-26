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

import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.fleet.DeckGrid;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.Doors;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.FurnitureItem;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.C2SFurniture;
import com.hexhaki.piece.network.PieceNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A ship's furniture aimed at by this player alone. Her whole floor is laid out in squares, each piece taking as many as its size asks for,
 * set wherever its owner pleases and turned as they please.
 *
 * <p>Holding a piece: the piece itself stands where it would be set (fleet/Dockyard.aimTurned: about the square looked at; a wall's piece on
 * the wall looked at; a small piece on top of the table or crate looked at), clear and pale green where it fits, red where it does not, over
 * its squares among hers; under the crosshair the key that sets it, or why it does not fit. It faces its owner until it is turned, Shift and
 * the wheel either way or Shift + left-click, an eighth at a time; from then on it keeps that turn aboard her, however they walk about with
 * it. A right-click sets it.
 *
 * <p>Not holding one: a right-click uses the placed piece looked at, sneaking with an empty hand takes it up, Shift and the wheel or Shift +
 * left-click turns it in place; sneaking with what a stores crate takes to climb in hand climbs it. What sneaking does there is told under
 * the crosshair too. The server checks everything again (server/FurnitureServer).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FurnitureAim {
    static final int FITS = 0;
    static final int TAKEN = 1;
    static final int WRONG = 2;
    /** What is aimed at: a place for the piece in hand, or a placed piece. */
    static final int PLACE = 0;
    static final int PIECE = 1;
    /** Ticks the prompt keeps quiet after a click, so the server's answer is read. */
    static final int QUIET = 40;
    /** ... and after one is set down, till her floor is as it is with it. */
    static final int SETTLES = 8;
    /** Her squares drawn about the piece's own (squares each side). */
    static final int AROUND = 3;

    /** What is aimed at now: ship entity id (-1: none), the socket, place or piece, its state, the piece drawn. */
    private static int ship = -1;
    private static String socket;
    private static int mode;
    private static int state;
    private static String piece;
    private static String why;
    private static long clock;
    private static long quietUntil;
    /** The piece held, how it is turned aboard her (DeckGrid.degrees; -1: facing its owner still), and how it stands now. */
    private static String holds;
    private static int turned = -1;
    private static int stands;
    /** The words under the crosshair, how clearly they show (0 to 1), and how long the last piece's own turning keeps the next off. */
    private static Words words;
    private static double shown;
    private static long turnedAt;

    /** Under the crosshair: a key and what it does, or why it does nothing ({@code fits} false), and how the piece is turned (empty: it is not). */
    record Words(String key, String text, boolean fits, String how) {
    }

    private FurnitureAim() {
    }

    /** The piece in either hand (null: none). */
    static FurnitureItem held(LocalPlayer p) {
        if (p.m_21205_().m_41720_() instanceof FurnitureItem item) {
            return item;
        }
        return p.m_21206_().m_41720_() instanceof FurnitureItem item ? item : null;
    }

    /** Whether this player aims at a piece or a place of a ship's furniture now (FleetClient's own hints keep quiet then). */
    static boolean aiming() {
        return ship >= 0;
    }

    /** The ship whose placed piece is looked at now, with nothing in hand to set down (null: none); {@link #lookedAt} says which. */
    static FleetShip usable() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return ship < 0 || mode != PIECE || level == null || clock < quietUntil ? null : target(level);
    }

    static String lookedAt() {
        return socket;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        ship = -1;
        socket = null;
        why = null;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (level != null) {
            asks(mc);
        } else {
            asking = false;
        }
        if (p == null || level == null || p.m_20159_() || p.m_5803_() || mc.f_91080_ != null || p.m_5833_() || KitAim.held(p) != null) {
            holds = null;
            words = null;
            shown = 0.0;
            return;
        }
        FurnitureItem item = held(p);
        if (!(item == null ? "" : item.piece).equals(holds)) {
            holds = item == null ? "" : item.piece;
            turned = -1;
        }
        double[] eye = new double[3];
        double[] look = new double[3];
        double[] end = new double[3];
        Vec3 e = p.m_146892_();
        Vec3 l = p.m_20154_();
        FleetShip on = Decks.aboard(p);
        for (FleetShip s : Decks.ships(level)) {
            if (!s.solid() || !s.near(p.m_20191_(), Dockyard.REACH) || ship >= 0 && s != on) {
                continue;
            }
            Dockyard.Rooms rooms = s.rooms();
            if (rooms == null) {
                continue;
            }
            s.frame.toLocal(e.f_82479_, e.f_82480_, e.f_82481_, eye);
            s.frame.toLocal(e.f_82479_ + l.f_82479_, e.f_82480_ + l.f_82480_, e.f_82481_ + l.f_82481_, end);
            look[0] = end[0] - eye[0];
            look[1] = end[1] - eye[1];
            look[2] = end[2] - eye[2];
            int turn = turned < 0 ? Dockyard.facing(look) : turned;
            String at = item == null ? null : Dockyard.aimTurned(s.met(), rooms, s.furniture, item.piece, turn, eye, look);
            if (at != null) {
                ship = s.m_19879_();
                socket = at;
                mode = PLACE;
                piece = item.piece;
                stands = turn;
                why = Dockyard.refused(rooms, s.furniture, at, item.piece);
                if (why == null && com.hexhaki.piece.fleet.GunPlaces.inWay(s.type, rooms, at, item.piece)) {
                    why = "Too near one of her guns";
                }
                state = why == null ? FITS : WRONG;
                continue;
            }
            Dockyard.Aim aim = Dockyard.aimPiece(s.met(), rooms, s.furniture, eye, look);
            if (aim != null) {
                ship = s.m_19879_();
                socket = aim.socket().socket();
                mode = PIECE;
                piece = s.furniture.get(socket);
                state = TAKEN;
            }
        }
        Words now = clock < quietUntil ? null : told(mc, level, p);
        shown = Math.max(0.0, Math.min(1.0, shown + (now != null ? 0.34 : -0.34)));
        words = now != null ? now : shown > 0.0 ? words : null;
    }

    /** What stands under the crosshair for her furniture now (null: nothing), and how clearly. */
    static Words words() {
        return words;
    }

    static double shown() {
        return shown;
    }

    /** The words for what is aimed at: a piece in hand and its place, or, sneaking, what that does to a placed piece. */
    private static Words told(Minecraft mc, ClientLevel level, LocalPlayer p) {
        FleetShip s = target(level);
        Dockyard.Piece hand = s == null && held(p) != null ? Dockyard.piece(held(p).piece) : null;
        if (Doors.is(hand)) {
            FleetShip on = Decks.aboard(p);
            return on == null || on.natural || on.rooms() == null ? null : new Words("", "Aim at one of her door frames", false, "");
        }
        if (s == null || s.natural) {
            return null;
        }
        String key = com.hexhaki.piece.client.AbilityHud.name(mc.f_91066_.f_92095_);
        Dockyard.Piece one = Dockyard.piece(piece);
        if (one == null) {
            return null;
        }
        if (mode == PLACE) {
            return new Words(key, state == FITS ? (Doors.is(one) ? "Hang the " : "Set the ") + Dockyard.name(piece) : why, state == FITS, Dockyard.hangs(one) || Doors.is(one) ? "" : TURNS);
        }
        if (!p.m_6144_()) {
            return null;
        }
        // a stores crate climbs to the next one up, sneaking with what it takes in hand
        if (one.upgradeTo() != null && (pays(p, one.id()) || !p.m_21205_().m_41619_())) {
            return pays(p, one.id()) ? new Words(key, "Make it a " + Dockyard.name(one.upgradeTo()) + ": " + costs(one.id()), true, "") : null;
        }
        return p.m_21205_().m_41619_() ? new Words(key, (Doors.is(one) ? "Take down the " : "Take up the ") + Dockyard.name(piece), true, Doors.is(one) ? "" : TURNS) : null;
    }

    /** How a piece is turned, in words. */
    static final String TURNS = "Shift + wheel turns it";

    /** The piece in hand turned {@code way} (1 or -1) from how it stands now. */
    private static void turn(FurnitureItem item, int way) {
        Dockyard.Piece p = Dockyard.piece(item.piece);
        if (p == null || Dockyard.hangs(p) || Doors.is(p)) {
            return;
        }
        int by = Dockyard.STORES.equals(p.behavior()) && ship >= 0 && Dockyard.kind(socket) == Dockyard.TOP ? 4 : Dockyard.step(p);
        turned = DeckGrid.more(stands, way * by);
        stands = turned;
        quietUntil = 0L;
        clicked();
    }

    /** The placed piece looked at turned {@code way}; not faster than the server answers. */
    private static void turnPlaced(FleetShip s, int way) {
        if (clock - turnedAt < 3L || Doors.is(Dockyard.piece(piece))) {
            return;
        }
        turnedAt = clock;
        PieceNetwork.toServer(new C2SFurniture(s.m_19879_(), way > 0 ? C2SFurniture.ROTATE : C2SFurniture.BACK, socket));
    }

    private static void clicked() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ != null && mc.f_91074_ != null) {
            DecorFx.play(mc.f_91073_, new double[] {mc.f_91074_.m_20185_(), mc.f_91074_.m_20188_(), mc.f_91074_.m_20189_()}, "block.wooden_button.click_on",
                net.minecraft.sounds.SoundSource.BLOCKS, 0.25F, 1.7F);
        }
    }

    /** Shift and the wheel: the piece in hand, or the placed one looked at, turned either way; else the belt's, as ever. */
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || mc.f_91073_ == null || mc.f_91080_ != null || !p.m_6144_() || p.m_20159_() || event.getScrollDelta() == 0.0) {
            return;
        }
        int way = event.getScrollDelta() > 0.0 ? 1 : -1;
        FurnitureItem item = held(p);
        FleetShip s = target(mc.f_91073_);
        if (item != null && ship >= 0 && mode == PLACE) {
            turn(item, way);
            event.setCanceled(true);
        } else if (item == null && s != null && mode == PIECE && p.m_21205_().m_41619_()) {
            turnPlaced(s, way);
            event.setCanceled(true);
        }
    }

    /** What the piece in hand would stand as aboard {@code on} now, for its likeness there (client/fleet/Furnishing): its id and its place, or null. */
    static String ghost(FleetShip on) {
        return ship >= 0 && mode == PLACE && on.m_19879_() == ship ? piece : null;
    }

    static String place() {
        return socket;
    }

    static boolean fits() {
        return state == FITS;
    }

    /** 5.1.9: what climbing the piece takes, in words ("8 iron ingots", "4 gold ingots, 4 copper ingots"). */
    static String costs(String id) {
        StringBuilder out = new StringBuilder();
        for (Shipwright.Part part : Dockyard.upgrade(id)) {
            out.append(out.length() == 0 ? "" : ", ").append(Shipwright.materialName(part.material(), part.count()));
        }
        return out.toString();
    }

    /** 5.1.9: whether the item in one's main hand is one of what climbing the piece takes (a sneaking right-click climbs it then). */
    static boolean pays(LocalPlayer p, String id) {
        net.minecraft.world.item.ItemStack held = p.m_21205_();
        for (Shipwright.Part part : Dockyard.upgrade(id)) {
            if (com.hexhaki.piece.server.ShipyardServer.matches(held, part.material())) {
                return true;
            }
        }
        return false;
    }

    static FleetShip target(ClientLevel level) {
        if (ship < 0 || socket == null) {
            return null;
        }
        if (level.m_6815_(ship) instanceof FleetShip s && s.rooms() != null) {
            return s;
        }
        return null;
    }

    /** The use key went down on a piece for two: whether it still is, and was held long enough to ask; when, and on what. */
    private static boolean asking;
    private static boolean asked;
    private static long askedAt;
    private static int askShip;
    private static String askSocket = "";

    /** The key on such a piece: let go it is used, held for {@link Duo#ASKS} ticks the partner is asked to it. */
    private static void asks(Minecraft mc) {
        if (!asking) {
            return;
        }
        boolean down = mc.f_91066_.f_92095_.m_90857_() && mc.f_91080_ == null;
        if (!asked && (!down || clock - askedAt >= Duo.ASKS)) {
            asked = true;
            quietUntil = clock + QUIET;
            PieceNetwork.toServer(down ? new com.hexhaki.piece.network.C2SDuo(com.hexhaki.piece.network.C2SDuo.ASK, askShip, askSocket)
                : new C2SFurniture(askShip, C2SFurniture.USE, askSocket));
        }
        asking = down;
    }

    /** How far the key is held for it (0 to 1). */
    static double held(float partial) {
        return !asking ? 0.0 : asked ? 1.0 : Math.min(1.0, (clock - askedAt + partial) / Duo.ASKS);
    }

    /**
     * A click at her furniture: a right-click sets the piece in hand where it fits, uses a placed piece (not sneaking) or takes it up
     * (sneaking, an empty hand); Shift + left-click turns the piece in hand, or the placed one looked at. True: the click is taken. Called by FleetClient.interact after KitAim, before her stations.
     */
    static boolean use(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (mc.f_91073_ == null || p == null || p.m_20159_()) {
            return false;
        }
        boolean holding = held(p) != null;
        if (event.isAttack()) {
            if (!p.m_6144_()) {
                return false;
            }
            if (holding && (ship >= 0 || Decks.aboard(p) != null)) {
                turn(held(p), 1);
                event.setSwingHand(false);
                event.setCanceled(true);
                return true;
            }
            FleetShip s = target(mc.f_91073_);
            if (!holding && s != null && mode == PIECE) {
                turnPlaced(s, 1);
                event.setSwingHand(true);
                event.setCanceled(true);
                return true;
            }
            return false;
        }
        if (!event.isUseItem()) {
            return false;
        }
        FleetShip s = target(mc.f_91073_);
        if (s == null) {
            return false;
        }
        if (p.m_21205_().m_41720_() instanceof com.hexhaki.piece.fleet.ShipwrightHammerItem) {
            return false; // the shipwright's hammer opens her menu, whatever it points at
        }
        int action = -1;
        if (mode == PLACE) {
            action = state == FITS ? C2SFurniture.PLACE : -1;
        } else {
            Dockyard.Piece there = Dockyard.piece(s.furniture.get(socket));
            if (there != null && p.m_6144_() && p.m_21205_().m_41619_()) {
                action = C2SFurniture.TAKE;
            } else if (there != null && p.m_6144_() && there.upgradeTo() != null && pays(p, there.id())) {
                action = C2SFurniture.UPGRADE; // 5.1.9
            } else if (there != null && !p.m_6144_() && there.used()) {
                action = C2SFurniture.USE;
            } else if (there != null && p.m_6144_()) {
                return false; // sneaking with something in hand: the item's own use, as on a block
            }
        }
        if (action < 0 && FleetClient.chestHand(p) != null) {
            return false; // a sunk ship's chest in hand opens from the hand (FleetClient.interact)
        }
        if (action == C2SFurniture.USE && (asking || Duo.with(s.furniture.get(socket)) != null && com.hexhaki.piece.client.cosy.DuoFx.near() != null)) {
            // the key let go is the piece's own use, held it is done with the partner ({@link #asks})
            if (!asking) {
                asking = true;
                asked = false;
                askedAt = clock;
                askShip = s.m_19879_();
                askSocket = socket;
                event.setSwingHand(true);
            } else {
                event.setSwingHand(false);
            }
            event.setCanceled(true);
            return true;
        }
        if (action >= 0) {
            PieceNetwork.toServer(new C2SFurniture(s.m_19879_(), action, socket));
            event.setSwingHand(true);
            quietUntil = clock + (action == C2SFurniture.PLACE ? SETTLES : QUIET);
        } else {
            event.setSwingHand(false);
        }
        event.setCanceled(true);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------ her squares

    private static final double[] QUAD = new double[12];
    private static final int[] COLOURS = new int[4];

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ship < 0 || mode != PLACE) {
            return; // the squares and the likeness (client/fleet/Furnishing) are the held piece's alone
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        LocalPlayer p = mc.f_91074_;
        FleetShip s = level == null ? null : target(level);
        if (s == null || p == null || held(p) == null || Dockyard.piece(piece) == null) {
            return;
        }
        Dockyard.Rooms rooms = s.rooms();
        Dockyard.Socket at = rooms.socket(s.furniture, socket, piece);
        if (at == null) {
            return;
        }
        float partial = event.getPartialTick();
        Frame f = new Frame();
        f.set(s.before.x + (s.frame.x - s.before.x) * partial, s.before.y + (s.frame.y - s.before.y) * partial,
            s.before.z + (s.frame.z - s.before.z) * partial, s.before.yaw + (s.frame.yaw - s.before.yaw) * partial);
        Vec3 cam = event.getCamera().m_90583_();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        KitAim.SINK.matrix = pose.m_85850_().m_252922_();
        int rgb = state == FITS ? 0x40FF60 : 0xFF4040;
        double pulse = 0.5 + 0.5 * Math.sin((clock + partial) * 0.25);
        try {
            KitAim.SINK.buffer = buffers.m_6299_(type);
            int[] sq = Dockyard.squares(socket, at);
            DeckGrid.Floor floor = sq == null ? null : rooms.grid.floor(sq[0]);
            if (floor != null) {
                squares(floor, sq, f, s.hullShown, cam, rgb, pulse);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "FurnitureAim.stage");
            ship = -1;
        }
        if (KitAim.SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        KitAim.SINK.buffer = null;
    }

    /**
     * Her floor's squares about the piece's ({@code sq}: floor, min gx, gz, max gx, gz) drawn on her floor: each a faint outline, the
     * piece's own filled green or red with a bright outline, a hair over the floor at each square's middle; rocking with her hull as her
     * floor does ({@code hull}, fleet/ShipPose.swayed).
     */
    static void squares(DeckGrid.Floor floor, int[] sq, Frame f, double[] hull, Vec3 cam, int rgb, double pulse) {
        double g = DeckGrid.CELL;
        int fill = (int) Math.round(70 + 40 * pulse) << 24 | rgb;
        int edge = 0xE0000000 | rgb;
        int faint = 0x70FFFFFF;
        for (int gx = sq[1] - AROUND; gx <= sq[3] + AROUND; gx++) {
            for (int gz = sq[2] - AROUND; gz <= sq[4] + AROUND; gz++) {
                boolean own = gx >= sq[1] && gx <= sq[3] && gz >= sq[2] && gz <= sq[4];
                double top = floor.topAt((gx + 0.5) * g, (gz + 0.5) * g);
                if (Double.isNaN(top)) {
                    if (!own) {
                        continue;
                    }
                    top = floor.y;
                }
                double y = top + (own ? 0.03 : 0.02);
                double[][] c = new double[4][];
                for (int k = 0; k < 4; k++) {
                    double x = (gx + ((k == 1 || k == 2) ? 1 : 0)) * g;
                    double z = (gz + (k >= 2 ? 1 : 0)) * g;
                    double[] w = new double[3];
                    com.hexhaki.piece.fleet.ShipPose.swayed(hull, x, y, z, w);
                    f.toWorld(w[0], w[1], w[2], w);
                    c[k] = new double[] {w[0] - cam.f_82479_, w[1] - cam.f_82480_, w[2] - cam.f_82481_};
                }
                if (own) {
                    for (int k = 0; k < 4; k++) {
                        QUAD[k * 3] = c[k][0];
                        QUAD[k * 3 + 1] = c[k][1];
                        QUAD[k * 3 + 2] = c[k][2];
                        COLOURS[k] = fill;
                    }
                    KitAim.SINK.quad(QUAD, COLOURS);
                    // and from below (the quad is drawn from one side)
                    for (int k = 0; k < 4; k++) {
                        QUAD[k * 3] = c[3 - k][0];
                        QUAD[k * 3 + 1] = c[3 - k][1];
                        QUAD[k * 3 + 2] = c[3 - k][2];
                    }
                    KitAim.SINK.quad(QUAD, COLOURS);
                }
                for (int k = 0; k < 4; k++) {
                    KitAim.line(c[k], c[(k + 1) % 4], own ? edge : faint);
                }
            }
        }
    }
}
