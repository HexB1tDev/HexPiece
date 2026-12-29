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

import com.hexhaki.piece.client.LogbookScreen;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.dance.DanceSong;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Orchard;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.network.S2CDecor;
import com.hexhaki.piece.server.DecorServer;
import com.hexhaki.piece.ui.DecorView;
import com.hexhaki.piece.ui.LogbookView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A ship's decorations in use on this client (fleet/Decor; server/DecorServer says which): each moves ({@link #pose}, asked by Furnishing as
 * it draws it), sounds (fleet/DecorCues) and stirs up a little of what it holds; the music box plays its song; the ring flies out on its
 * line and comes back with whoever it was thrown to; the spyglass is looked through. Under the crosshair, what a right-click would do with
 * the one looked at, or what the last one had to say (ui/DecorView): never in the chat.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DecorFx {
    static final String OVERLAY = "hexpiece_decor";
    /** How far from the one who looks the pieces still move (blocks). */
    static final double SEEN = 48.0;
    /** The spyglass: how much of the usual view it shows, and how far from its cradle one may stray with it (blocks). */
    static final double SCOPE = 0.2;
    static final double STRAY = 6.0;
    /** How much of the mouse's turn is left through it, so that what it is held on can be kept in sight. */
    static final float STEADY = 0.3F;
    private static final String SCOPE_TEXTURE = "minecraft:textures/misc/spyglass_scope.png";

    /** One use of a piece: when (the world's clock), what came with it, the sounds still to fall, and the song's next note. */
    private static final class Use {
        final int ship;
        final String socket;
        final Decor what;
        final int arg;
        final int by;
        final long start;
        final List<DecorCues.Cue> cues;
        int cue;
        int note;

        Use(S2CDecor m, Decor what, long start) {
            this.ship = m.ship();
            this.socket = m.socket();
            this.what = what;
            this.arg = m.arg();
            this.by = m.by();
            this.start = start;
            this.cues = DecorCues.of(what, m.arg());
        }

        /** How long it is worth keeping (ticks). */
        int lasts() {
            return switch (this.what) {
                case MUSIC, PIANO -> this.arg >= 0 ? DanceSong.byOrdinal(this.arg).ticks() + 10 : 20;
                case RING -> DecorServer.THROWN + DecorServer.HAULED + 4;
                case CLOCK -> Math.max(this.what.moves, Decor.stroke(this.arg) + 10);
                default -> Math.max(this.what.moves, 24);
            };
        }
    }

    private static final Map<String, Use> USES = new HashMap<>();
    private static final Decor.Pose POSE = new Decor.Pose();
    private static final double[] SPOT = new double[3];
    private static String said = "";
    private static long saidAt = -1000L;
    /** The prompt's own coming and going: what it says, and how clearly (0 to 1). */
    private static String asked = "";
    private static double askedShown;
    /** The same with the partner: "Tea with Nadia". */
    private static String together = "";
    private static double togetherShown;
    /** The spyglass being looked through (the ship and the place it was taken from), or null. */
    private static Use scope;
    private static String spied = "";
    private static String spiedFar = "";
    private static boolean scopeKey;
    /** Which way one looked when the mouse's turn was last taken in through the spyglass, and whether that is known. */
    private static float scopeYaw;
    private static float scopePitch;
    private static boolean steadied;

    private DecorFx() {
    }

    /** {@code text} under the crosshair for a while: what the last right-click, or the last press, had to say. */
    static void say(String text) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level != null && !text.isEmpty()) {
            said = text;
            saidAt = level.m_46467_();
        }
    }

    static String key(int ship, String socket) {
        return ship + "|" + socket;
    }

    public static void accept(S2CDecor m) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        if (level == null || mc.f_91074_ == null) {
            return;
        }
        say(m.text());
        Decor what = Decor.byOrdinal(m.decor());
        if (what == null) {
            return;
        }
        // (one picked by her people is in their hand already: the branch springs back with none on it)
        boolean hand = what == Decor.ORCHARD && !(level.m_6815_(m.by()) instanceof net.minecraft.world.entity.player.Player);
        Use use = new Use(m, what, level.m_46467_() - (hand ? Orchard.OFF : 0L));
        USES.put(key(m.ship(), m.socket()), use);
        if (m.by() != mc.f_91074_.m_19879_()) {
            return;
        }
        switch (what) {
            case CHART -> open(mc, new LogbookScreen(LogbookView.MAP));
            case DESK -> open(mc, new LogbookScreen(LogbookView.OVERVIEW));
            case MIRROR -> open(mc, new MirrorScreen());
            case SPYGLASS -> {
                scope = use;
                scopeKey = true; // (the click that took it up is still down)
            }
            default -> {
                // seen and heard, nothing to open
            }
        }
    }

    private static void open(Minecraft mc, net.minecraft.client.gui.screens.Screen screen) {
        if (mc.f_91080_ == null) {
            mc.m_91152_(screen);
        }
    }

    // ------------------------------------------------------------------------------------------------------ how it stands

    /**
     * How the parts of her piece {@code id} at {@code socket} stand now, or null where they are at rest (one too far to see, one with no
     * parts); {@code yaw}: how it is turned aboard her.
     */
    static Decor.Pose pose(FleetShip ship, String socket, String id, double yaw) {
        Decor what = Decor.of(id);
        Minecraft mc = Minecraft.m_91087_();
        if (what == null || !what.poses() || mc.f_91073_ == null || mc.f_91074_ == null || ship.m_9236_() != mc.f_91073_) {
            return null;
        }
        Use use = USES.get(key(ship.m_19879_(), socket));
        if (use != null && use.what != what) {
            use = null;
        }
        if (use == null && what != Decor.ORCHARD && mc.f_91063_.m_109153_().m_90583_().m_82557_(ship.m_20182_()) > (SEEN + 24.0) * (SEEN + 24.0)) {
            return null;
        }
        float partial = mc.m_91296_();
        long now = mc.f_91073_.m_46467_();
        long time = mc.f_91073_.m_46468_();
        double since = use == null ? -1.0 : now - use.start + partial;
        POSE.bones.clear();
        what.pose(new Decor.View(now % 1728000L + partial, Orchard.seed(id, socket), since, use == null ? -1 : use.arg, ship.mark(socket), time / 24000L,
            time + (double) partial, yaw + 180.0 - ship.yawDegrees()), POSE);
        return POSE;
    }

    /** How a piece's parts stand as it is set down new (null: at rest): a tree has borne nothing yet. */
    static Decor.Pose fresh(String id) {
        if (Decor.of(id) != Decor.ORCHARD) {
            return null;
        }
        POSE.bones.clear();
        Decor.ORCHARD.pose(new Decor.View(0.0, 0, -1.0, -1, 0, 0L, 0.0, 0.0), POSE);
        return POSE;
    }

    /** Whether her music box or her piano at {@code socket} plays. */
    private static boolean playing(FleetShip ship, String socket) {
        Use use = USES.get(key(ship.m_19879_(), socket));
        return use != null && use.what.plays() && use.arg >= 0;
    }

    // ------------------------------------------------------------------------------------------------------ as it goes on

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        LocalPlayer me = mc.f_91074_;
        if (level == null || me == null) {
            USES.clear();
            scope = null;
            said = "";
            askedShown = 0.0;
            togetherShown = 0.0;
            return;
        }
        long now = level.m_46467_();
        for (Iterator<Use> it = USES.values().iterator(); it.hasNext();) {
            Use use = it.next();
            long since = now - use.start;
            if (since < 0 || since > use.lasts() || !(level.m_6815_(use.ship) instanceof FleetShip ship) || Decor.of(ship.furniture.get(use.socket)) != use.what) {
                it.remove();
                continue;
            }
            double[] at = ship.pieceWorld(use.socket);
            if (at == null) {
                it.remove();
                continue;
            }
            while (use.cue < use.cues.size() && use.cues.get(use.cue).tick() <= since) {
                DecorCues.Cue cue = use.cues.get(use.cue++);
                play(level, at, cue.sound(), SoundSource.BLOCKS, cue.loud(), cue.pitch());
            }
            if (use.what.plays() && use.arg >= 0) {
                song(level, use, at, since);
            }
            stir(level, use, at, (int) since);
        }
        prompt(mc, me);
        look(mc, level, me);
    }

    static void play(ClientLevel level, double[] at, String name, SoundSource source, float loud, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft", name));
        if (sound != null) {
            level.m_7785_(at[0], at[1], at[2], sound, source, loud, pitch, false);
        }
    }

    /** The song of a music box, every voice of it on its little comb, or of a piano (the slow dances' own: dance/DanceSong). */
    private static void song(ClientLevel level, Use use, double[] at, long since) {
        DanceSong song = DanceSong.byOrdinal(use.arg);
        boolean rang = false;
        while (use.note < song.notes.size() && song.notes.get(use.note).tick() + 14 <= since) {
            DanceSong.Note note = song.notes.get(use.note++);
            if (since - note.tick() - 14 > 4) {
                continue;
            }
            play(level, at, use.what == Decor.PIANO ? "block.note_block.harp" : note.loud() > 0.5F ? "block.note_block.chime" : "block.note_block.bell", SoundSource.RECORDS,
                note.loud() * (use.what == Decor.PIANO ? 0.9F : 0.7F), note.pitch());
            rang |= note.loud() > 0.5F;
        }
        if (rang && since % 3 == 0) {
            puff(level, ParticleTypes.f_123758_, at, 0.12, 0.3, use.note % 24 / 24.0, 0.0);
        }
    }

    private static void puff(ClientLevel level, ParticleOptions what, double[] at, double spread, double up, double vx, double vy) {
        var r = level.m_213780_();
        level.m_7106_(what, at[0] + (r.m_188500_() - 0.5) * 2.0 * spread, at[1] + up, at[2] + (r.m_188500_() - 0.5) * 2.0 * spread, vx, vy, 0.0);
    }

    /** What it stirs up: steam off the tea, water on the fern, crumbs, a sparkle where something was given. */
    private static void stir(ClientLevel level, Use use, double[] at, int t) {
        switch (use.what) {
            case TEA -> {
                if (t > 14 && t % 6 == 0) {
                    puff(level, ParticleTypes.f_123796_, at, 0.06, 0.24, 0.0, 0.012);
                }
            }
            case FERN -> {
                if (t < 20) {
                    puff(level, ParticleTypes.f_123769_, at, 0.16, 0.42, 0.0, 0.0);
                } else if (t == 26) {
                    glad(level, at, use.arg == 1 ? 9 : 4);
                }
            }
            case ORCHARD -> {
                if (t == 6) {
                    glad(level, new double[] {at[0], at[1] + 0.3, at[2]}, 3);
                }
            }
            case BELLOWS -> {
                if (t % 18 == 10) {
                    puff(level, ParticleTypes.f_123796_, at, 0.1, 0.2, 0.0, 0.02);
                }
            }
            case SNACK -> {
                if (t > 4 && t < 26 && t % 6 == 0) {
                    puff(level, ParticleTypes.f_123796_, at, 0.08, 0.3, 0.0, 0.012);
                }
            }
            case HERBS, FLOWERS -> {
                if (t == 2) {
                    glad(level, at, 3);
                }
            }
            case BONSAI -> {
                if (t == 36) {
                    glad(level, at, 5);
                }
            }
            case LETTER -> {
                if (t == 54) {
                    puff(level, ParticleTypes.f_123750_, at, 0.05, 0.3, 0.0, 0.02);
                }
            }
            case LINEN -> {
                if (t == 8) {
                    for (int i = 0; i < 4; i++) {
                        puff(level, ParticleTypes.f_123796_, at, 0.15, 0.3, 0.0, 0.02);
                    }
                }
            }
            default -> {
                // it only moves
            }
        }
    }

    private static void glad(ClientLevel level, double[] at, int many) {
        for (int i = 0; i < many; i++) {
            puff(level, ParticleTypes.f_123748_, at, 0.25, 0.15 + 0.08 * i, 0.0, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the words

    /** Whether what is told has nothing to press for it (a tree with nothing ripe). */
    private static boolean only;

    /** {@code words} but for the numbers in them: a count going up does not make them come anew. */
    private static String plain(String words) {
        return words.replaceAll("[0-9]+", "#");
    }

    private static void prompt(Minecraft mc, LocalPlayer me) {
        FleetShip ship = FurnitureAim.usable();
        String socket = FurnitureAim.lookedAt();
        Decor what = ship == null || ship.natural || me.m_6144_() || scope != null ? null : Decor.of(ship.furniture.get(socket));
        String verb = what == null ? null : what.verb(ship.mark(socket), mc.f_91073_.m_46468_() / 24000L, ship.motion.anchored, playing(ship, socket));
        boolean tells = false;
        if (what == Decor.ORCHARD) {
            long time = mc.f_91073_.m_46468_();
            verb = Orchard.verb(ship.furniture.get(socket), ship.mark(socket), time);
            tells = verb == null;
            verb = tells ? Orchard.waits(ship.mark(socket), time) : verb;
        }
        if (verb != null) {
            if (!plain(verb).equals(plain(asked))) {
                askedShown = Math.min(askedShown, 0.3);
            }
            asked = verb;
            only = tells;
        }
        askedShown = Math.max(0.0, Math.min(1.0, askedShown + (verb != null ? 0.34 : -0.34)));
        String with = ship == null || ship.natural || me.m_6144_() || scope != null ? null : com.hexhaki.piece.duo.Duo.with(ship.furniture.get(socket));
        String name = with == null ? null : com.hexhaki.piece.client.cosy.DuoFx.near();
        if (name != null) {
            together = with + name;
        }
        togetherShown = Math.max(0.0, Math.min(1.0, togetherShown + (name != null ? 0.34 : -0.34)));
    }

    /** The spyglass: put down again with the same click, sneaking, or by walking off; else what it is on, and how far that is. */
    private static void look(Minecraft mc, ClientLevel level, LocalPlayer me) {
        if (scope == null) {
            return;
        }
        boolean down = mc.f_91066_.f_92095_.m_90857_();
        boolean click = down && !scopeKey;
        scopeKey = down;
        double[] at = level.m_6815_(scope.ship) instanceof FleetShip ship && Decor.of(ship.furniture.get(scope.socket)) == Decor.SPYGLASS ? ship.pieceWorld(scope.socket) : null;
        if (click || at == null || me.m_6144_() || mc.f_91080_ != null || !me.m_6084_() || me.m_20159_() || me.f_20916_ > 0
            || me.m_20275_(at[0], at[1], at[2]) > STRAY * STRAY) {
            play(level, new double[] {me.m_20185_(), me.m_20188_(), me.m_20189_()}, "item.spyglass.stop_using", SoundSource.PLAYERS, 0.9F, 1.0F);
            scope = null;
            return;
        }
        spied = "";
        spiedFar = "";
        Vec3 eye = me.m_146892_();
        Vec3 look = me.m_20154_();
        double best = 0.06;
        FleetShip mine = Decks.aboard(me);
        for (FleetShip ship : Decks.ships(level)) {
            if (ship == mine || !ship.m_6084_()) {
                continue;
            }
            double dx = ship.m_20185_() - eye.f_82479_;
            double dy = ship.m_20186_() + 3.0 - eye.f_82480_;
            double dz = ship.m_20189_() - eye.f_82481_;
            double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double off = Math.acos(Math.max(-1.0, Math.min(1.0, (dx * look.f_82479_ + dy * look.f_82480_ + dz * look.f_82481_) / Math.max(1.0, far))))
                - Math.atan2(ship.type.maxZ, Math.max(1.0, far));
            if (off < best) {
                best = off;
                spied = ship.shownName();
                spiedFar = far(far);
            }
        }
        if (!spied.isEmpty() || Math.abs(look.f_82480_) > 0.35) {
            return;
        }
        double near = Double.MAX_VALUE;
        for (Isle isle : Chart.isles()) {
            double dx = isle.x() - eye.f_82479_;
            double dz = isle.z() - eye.f_82481_;
            double far = Math.sqrt(dx * dx + dz * dz);
            double turn = Math.atan2(dx * look.f_82481_ - dz * look.f_82479_, dx * look.f_82479_ + dz * look.f_82481_);
            if (far > isle.radius() && far < near && Math.abs(turn) < Math.max(0.05, Math.atan2(isle.radius(), far))) {
                near = far;
                spied = isle.name();
                spiedFar = far(far - isle.radius());
            }
        }
    }

    private static String far(double blocks) {
        return String.format(Locale.ROOT, "%,d blocks", Math.max(1L, Math.round(blocks)));
    }

    /** Whether the spyglass is at one's eye (first person only; from outside, the view stays as it is). */
    static boolean scoped() {
        return scope != null && Minecraft.m_91087_().f_91066_.m_92176_().m_90612_();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void scopeFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov() && scoped()) {
            event.setFOV(event.getFOV() * SCOPE);
        }
    }

    /** Nobody's own hands are before the spyglass. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void scopeHand(RenderHandEvent event) {
        if (scoped()) {
            event.setCanceled(true);
        }
    }

    /**
     * The mouse turns the view as much less as the spyglass brings things nearer. It is taken in before each frame and before each tick, and
     * how one looks is noted anew after the tick, so that her own turn under one's feet stays whole.
     */
    @SubscribeEvent
    public static void steadyFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            steady(true);
        }
    }

    @SubscribeEvent
    public static void steadyTick(TickEvent.ClientTickEvent event) {
        steady(event.phase == TickEvent.Phase.START);
    }

    private static void steady(boolean takeIn) {
        LocalPlayer me = Minecraft.m_91087_().f_91074_;
        if (me == null || !scoped()) {
            steadied = false;
            return;
        }
        if (steadied && takeIn) {
            float yaw = (me.m_146908_() - scopeYaw) * (1.0F - STEADY);
            float pitch = (me.m_146909_() - scopePitch) * (1.0F - STEADY);
            me.m_146922_(me.m_146908_() - yaw);
            me.m_146926_(me.m_146909_() - pitch);
            me.f_19859_ -= yaw;
            me.f_19860_ -= pitch;
        }
        scopeYaw = me.m_146908_();
        scopePitch = me.m_146909_();
        steadied = true;
    }

    /** Through the spyglass there is only what it shows. */
    @SubscribeEvent
    public static void hideCrosshair(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type() && scoped()) {
            event.setCanceled(true);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerDecorOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || mc.f_91074_ == null || mc.f_91080_ != null) {
            return;
        }
        GuiCanvas canvas = new GuiCanvas(graphics, mc.f_91062_, null);
        if (scoped()) {
            int size = Math.min(width, height);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend(); // (its round is clear)
            canvas.texture(SCOPE_TEXTURE, (width - size) / 2, (height - size) / 2, size, size, 0, 0, 256, 256, 256, 256);
            DecorView.spyglass(canvas, width, height, size, spied, spiedFar);
            return;
        }
        double since = mc.f_91073_.m_46467_() - saidAt + partial;
        double shown = said.isEmpty() ? 0.0 : DecorView.shown(since, DecorView.ticks(said));
        if (shown > 0.0) {
            DecorView.words(canvas, width / 2, height / 2, said, shown);
        } else if (GunHand.words() != null) {
            FurnitureAim.Words w = GunHand.words();
            DecorView.placing(canvas, width / 2, height / 2, w.key(), w.text(), w.fits(), w.how(), GunHand.shown());
        } else if (FurnitureAim.words() != null) {
            FurnitureAim.Words w = FurnitureAim.words();
            DecorView.placing(canvas, width / 2, height / 2, w.key(), w.text(), w.fits(), w.how(), FurnitureAim.shown());
        } else {
            String key = com.hexhaki.piece.client.AbilityHud.name(mc.f_91066_.f_92095_);
            DecorView.prompt(canvas, width / 2, height / 2, only ? "" : key, asked, askedShown);
            DecorView.together(canvas, width / 2, height / 2, key, together, togetherShown, FurnitureAim.held(partial), askedShown > 0.05);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ring

    /** The rings thrown: each out on its line to the swimmer, and round them all the way back. */
    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || USES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        if (level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = null;
        for (Use use : USES.values()) {
            if (use.what != Decor.RING || use.arg < 0 || !(level.m_6815_(use.ship) instanceof FleetShip ship)) {
                continue;
            }
            double t = level.m_46467_() - use.start + event.getPartialTick();
            Entity to = level.m_6815_(use.arg);
            double[] from = ship.pieceWorld(use.socket);
            if (to == null || from == null || t > DecorServer.THROWN + DecorServer.HAULED + 2) {
                continue;
            }
            Vec3 on = to.m_20318_(event.getPartialTick());
            double way = Math.min(1.0, t / DecorServer.THROWN);
            SPOT[0] = from[0] + (on.f_82479_ - from[0]) * way;
            SPOT[1] = from[1] + (on.f_82480_ + to.m_20206_() * 0.55 - from[1]) * way + 2.2 * Math.sin(Math.PI * way);
            SPOT[2] = from[2] + (on.f_82481_ - from[2]) * way;
            if (buffers == null) {
                buffers = mc.m_91269_().m_110104_();
            }
            Vec3 eye = event.getCamera().m_90583_();
            PoseStack pose = event.getPoseStack();
            int light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(SPOT[0], SPOT[1] + 0.3, SPOT[2]));
            pose.m_85836_();
            pose.m_85837_(SPOT[0] - eye.f_82479_, SPOT[1] - eye.f_82480_, SPOT[2] - eye.f_82481_);
            Entity thrower = level.m_6815_(use.by);
            if (thrower != null) {
                double[] hand = CrateHookRenderer.hand(thrower, event.getPartialTick());
                CrateHookRenderer.rope(buffers.m_6299_(RenderType.m_269058_()), pose.m_85850_().m_252922_(), new double[] {0.0, 0.0, 0.0},
                    new double[] {hand[0] - SPOT[0], hand[1] - SPOT[1], hand[2] - SPOT[2]}, true, light);
            }
            pose.m_252781_(Axis.f_252436_.m_252977_((float) (t * 26.0 * (1.0 - way))));
            pose.m_252781_(Axis.f_252529_.m_252977_((float) (90.0 * way))); // flat round them as it lands
            pose.m_85841_(1.35F, 1.35F, 1.35F);
            Furnishing.alone(pose, buffers, Dockyard.piece("life_ring"), light);
            pose.m_85849_();
        }
        if (buffers != null) {
            buffers.m_109911_();
        }
    }
}
