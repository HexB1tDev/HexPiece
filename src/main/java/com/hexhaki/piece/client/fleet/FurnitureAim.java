package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.FurnitureItem;
import com.hexhaki.piece.fleet.Prism;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.C2SFurniture;
import com.hexhaki.piece.network.PieceNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.1.6 (the owner: "We also need the item to be like furnaces to be placeable"; the pack's prompt: "Draw a thin green outline and
 * translucent preview on the closest compatible, empty, visible socket within reach ... Give occupied, incompatible and locked locations
 * distinct feedback and a reason ... Never broadcast one player's placement overlay"): a ship's furniture aimed at by this player alone.
 * Holding a piece of the cabin collection: the place it is pointed at ({@link Dockyard#aimPlace}, her frame) drawn as the piece would
 * stand there, green where it fits, amber where another piece stands, red where it cannot go, with the reason over the hotbar; a
 * right-click sets it. Not holding one: the placed piece looked at ({@link Dockyard#aimPiece}) named with what a right-click does; a
 * right-click uses it (its menu, its bed, its water), sneaking with an empty hand takes it up; 5.1.9: sneaking with what a stores crate
 * takes to climb in hand climbs it. The server checks everything again (server/FurnitureServer).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FurnitureAim {
    static final int FITS = 0;
    static final int TAKEN = 1;
    static final int WRONG = 2;
    /** Ticks the prompt keeps quiet after a click, so the server's answer is read. */
    static final int QUIET = 40;

    /** What is aimed at now: ship entity id (-1: none), the place's index in her rooms, its state, the piece drawn. */
    private static int ship = -1;
    private static int socket = -1;
    private static int state;
    private static String piece;
    private static String said;
    private static long clock;
    private static long quietUntil;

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

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        int was = ship * 4096 + socket;
        ship = -1;
        socket = -1;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (p == null || level == null || p.m_20159_() || mc.f_91080_ != null || p.m_5833_() || KitAim.held(p) != null) {
            said = null;
            return;
        }
        FurnitureItem item = held(p);
        double[] eye = new double[3];
        double[] look = new double[3];
        double[] end = new double[3];
        Vec3 e = p.m_146892_();
        Vec3 l = p.m_20154_();
        double best = Double.MAX_VALUE;
        for (FleetShip s : Decks.ships(level)) {
            if (!s.solid() || !s.near(p.m_20191_(), Dockyard.REACH)) {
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
            Dockyard.Aim aim = item != null ? Dockyard.aimPlace(s.type, rooms, s.furniture, item.piece, eye, look)
                : Dockyard.aimPiece(s.type, rooms, s.furniture, eye, look);
            if (aim == null || aim.distance() >= best) {
                continue;
            }
            best = aim.distance();
            ship = s.m_19879_();
            socket = rooms.index(aim.socket().socket());
            String placed = s.furniture.get(aim.socket().socket());
            if (item == null) {
                state = TAKEN;
                piece = placed;
            } else if (Dockyard.refused(rooms, s.furniture, aim.socket(), item.piece) == null) {
                state = FITS;
                piece = item.piece;
            } else {
                state = placed != null ? TAKEN : WRONG;
                piece = placed != null ? placed : item.piece;
            }
        }
        if (ship < 0) {
            said = null;
            return;
        }
        if (clock < quietUntil) {
            return;
        }
        String text = prompt(level, p, item);
        // held: kept up every few ticks (it follows the aim); a hint: said once a place, and again before it fades
        boolean changed = was != ship * 4096 + socket || text == null || !text.equals(said);
        if (text != null && (item != null ? clock % 5 == 0 || changed : changed || clock % 50 == 0)) {
            p.m_5661_(Component.m_237113_(text), true);
        }
        said = text;
    }

    /** The words over the hotbar for what is aimed at now, or null for none. */
    static String prompt(ClientLevel level, LocalPlayer p, FurnitureItem item) {
        FleetShip s = target(level);
        if (s == null) {
            return null;
        }
        Dockyard.Rooms rooms = s.rooms();
        Dockyard.Socket at = rooms.sockets().get(socket);
        String room = Shipwright.slotName(at.room());
        if (item != null) {
            if (state == FITS) {
                return "[Right-click] Set the " + Dockyard.name(item.piece) + " (" + room + ")";
            }
            String why = Dockyard.refused(rooms, s.furniture, at, item.piece);
            Dockyard.Piece there = Dockyard.piece(s.furniture.get(at.socket()));
            boolean dark = s.dark.contains(at.socket()); // 5.2.0: a lamp put out is lit, one alight put out
            if (there != null && Dockyard.verb(there, dark) != null && !p.m_6144_()) {
                return why + "  ·  [Right-click] " + Dockyard.verb(there, dark);
            }
            return why;
        }
        Dockyard.Piece there = Dockyard.piece(piece);
        if (there == null) {
            return null;
        }
        String verb = Dockyard.verb(there, s.dark.contains(at.socket()));
        // 5.1.9: a stores crate climbs to the next one up, sneaking with what it takes in hand
        String climb = there.upgradeTo() == null ? null : "Upgrade to the " + Dockyard.name(there.upgradeTo()) + " ("
            + Dockyard.piece(there.upgradeTo()).rows() * 9 + " slots): " + costs(there.id());
        if (p.m_6144_()) {
            if (climb != null && pays(p, there.id())) {
                return "[Right-click] " + climb;
            }
            return p.m_21205_().m_41619_() ? "[Right-click] Take up the " + Dockyard.name(piece) : climb;
        }
        if (verb != null && climb != null) {
            return "[Right-click] " + verb + "  ·  [Sneak + right-click holding " + costs(there.id()) + "] Upgrade";
        }
        if (verb != null) {
            return "[Right-click] " + verb + "  ·  [Sneak, empty hand] Take it up";
        }
        return p.m_21205_().m_41619_() ? Dockyard.name(piece) + "  ·  [Sneak + right-click] Take it up" : null;
    }

    /** 5.1.9: what climbing the piece takes, in words ("8 iron ingots", "4 gold ingots, 4 copper ingots"). */
    static String costs(String id) {
        StringBuilder out = new StringBuilder();
        for (com.hexhaki.piece.fleet.Shipwright.Part part : Dockyard.upgrade(id)) {
            out.append(out.length() == 0 ? "" : ", ").append(Shipwright.materialName(part.material(), part.count()));
        }
        return out.toString();
    }

    /** 5.1.9: whether the item in one's main hand is one of what climbing the piece takes (a sneaking right-click climbs it then). */
    static boolean pays(LocalPlayer p, String id) {
        net.minecraft.world.item.ItemStack held = p.m_21205_();
        for (com.hexhaki.piece.fleet.Shipwright.Part part : Dockyard.upgrade(id)) {
            if (com.hexhaki.piece.server.ShipyardServer.matches(held, part.material())) {
                return true;
            }
        }
        return false;
    }

    static FleetShip target(ClientLevel level) {
        if (ship < 0 || socket < 0) {
            return null;
        }
        if (level.m_6815_(ship) instanceof FleetShip s && s.rooms() != null && socket < s.rooms().sockets().size()) {
            return s;
        }
        return null;
    }

    /**
     * A right-click at her furniture: a piece set where it fits, a placed piece used (not sneaking) or taken up (sneaking, an empty
     * hand). True: the click is taken. Called by FleetClient.interact after KitAim, before her stations.
     */
    static boolean use(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (!event.isUseItem() || mc.f_91073_ == null || p == null || p.m_20159_()) {
            return false;
        }
        FleetShip s = target(mc.f_91073_);
        if (s == null) {
            return false;
        }
        if (p.m_21205_().m_41720_() instanceof com.hexhaki.piece.fleet.ShipwrightHammerItem) {
            return false; // the shipwright's hammer opens her menu, whatever it points at
        }
        Dockyard.Piece there = Dockyard.piece(s.furniture.get(s.rooms().sockets().get(socket).socket()));
        boolean holding = held(p) != null;
        int action = -1;
        if (holding && state == FITS) {
            action = C2SFurniture.PLACE;
        } else if (there != null && p.m_6144_() && p.m_21205_().m_41619_()) {
            action = C2SFurniture.TAKE;
        } else if (there != null && p.m_6144_() && there.upgradeTo() != null && pays(p, there.id())) {
            action = C2SFurniture.UPGRADE; // 5.1.9
        } else if (there != null && !p.m_6144_() && there.used()) {
            action = C2SFurniture.USE;
        } else if (!holding && there != null && p.m_6144_()) {
            return false; // sneaking with something in hand: the item's own use, as on a block
        }
        if (action >= 0) {
            PieceNetwork.toServer(new C2SFurniture(s.m_19879_(), action, socket));
            event.setSwingHand(true);
            quietUntil = clock + QUIET;
        } else {
            event.setSwingHand(false);
        }
        event.setCanceled(true);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------ the ghost

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ship < 0) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        LocalPlayer p = mc.f_91074_;
        FleetShip s = level == null ? null : target(level);
        if (s == null || p == null || held(p) == null) {
            return; // the ghost is the held piece's alone; a placed piece looked at is told over the hotbar
        }
        Dockyard.Socket at = s.rooms().sockets().get(socket);
        Dockyard.Piece shown = Dockyard.piece(piece);
        if (shown == null) {
            return;
        }
        Prism g = Dockyard.ghost(at, shown);
        float partial = event.getPartialTick();
        Frame f = new Frame();
        f.set(s.before.x + (s.frame.x - s.before.x) * partial, s.before.y + (s.frame.y - s.before.y) * partial,
            s.before.z + (s.frame.z - s.before.z) * partial, s.before.yaw + (s.frame.yaw - s.before.yaw) * partial);
        Vec3 cam = event.getCamera().m_90583_();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        KitAim.SINK.matrix = pose.m_85850_().m_252922_();
        int rgb = state == FITS ? 0x40FF60 : state == TAKEN ? 0xFFB030 : 0xFF4040;
        double pulse = 0.5 + 0.5 * Math.sin((clock + partial) * 0.25);
        try {
            KitAim.SINK.buffer = buffers.m_6299_(type);
            KitAim.box(f, cam, g.cx, g.cz, g.ux, g.uz, g.a, g.b, g.minY, g.maxY, rgb, pulse);
        } catch (RuntimeException failure) {
            ship = -1;
        }
        if (KitAim.SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        KitAim.SINK.buffer = null;
    }
}
