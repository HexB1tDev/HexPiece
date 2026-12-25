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
package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.family.FamilyClient;
import com.hexhaki.piece.client.fleet.FleetRenderer;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.cosy.CosyArt;
import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyBlanket;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyCovers;
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.family.Rest;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.C2SCosy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCosy;
import com.hexhaki.piece.network.S2CCosyWord;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.server.FamilyServer;
import com.hexhaki.piece.ui.CosyHudView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Two in bed as every client sees them (server/CosyServer tells how they lie and what the player does: S2CCosy). The game's own drawing of
 * both is put aside and the whole scene drawn instead: the pillows, both bodies with both their arms, the blanket over them, the hearts
 * (cosy/, the same the previews draw), in the bed's own frame, aboard rocking with the ship. On the player's own screen: the view out of
 * their own eyes, their look their own; or, the camera switched, the two of them from beside the bed, turned with the look. The ability
 * keys are the scene's meanwhile, the bars give way to its own ({@link CosyHudView}); a touch shows the moment its key goes down, without
 * waiting for the server's word of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class CosyFx {
    static final double SEEN = 64.0;
    /** Never darker than a candle by the bed. */
    static final int CANDLE = 10;
    /** Ticks a key's own doing stands before the server's word replaces it. */
    static final int GUESS = 16;
    /** Ticks without a word of a scene after which it is over. */
    static final int LOST = 70;
    /** The get-up key is held so long (ticks). */
    static final int RISES = 14;
    /** The eyes open into the scene over so many ticks. */
    static final double OPENS = 26.0;
    /** How far the look goes to either side, up and down (degrees). */
    static final float ROUND = 80.0F;
    static final float NOD = 52.0F;
    /** The quilt spread on the ground under the stars. */
    static final int SPREAD = 0x4B5F9E;

    private static final ResourceLocation PILLOW = ResourceLocation.m_214293_("hexhaki", "textures/piece/cosy/pillow.png");
    private static final ResourceLocation BLANKET = ResourceLocation.m_214293_("hexhaki", "textures/piece/cosy/blanket.png");
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final String OVERLAY = "hexpiece_cosy";

    /** One scene. */
    static final class Run {
        final int player;
        final int npc;
        final long born;
        S2CCosy last;
        long heard;
        Posture before;
        Posture lying;
        int since;
        Act act = Act.NONE;
        int age;
        int gone = -1;
        double warmth;
        double warmBefore;
        CosyGame.Want want;
        int waited;
        long guess = -1;
        long slept = -1;
        /** Ticks since a baby was wished for (cosy/CosyCovers); -1: it was not. */
        int covers = -1;
        /** The moment as last worked out, where the bed was then (the middle between the pillows; r, u, h). */
        final double[] c = new double[CosyScene.CHANNELS];
        final double[] at = new double[3];
        final double[] axes = new double[9];

        Run(S2CCosy m, long now) {
            this.player = m.player();
            this.npc = m.npc();
            this.born = now;
            this.warmth = m.warmth();
            this.warmBefore = this.warmth;
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static long clock;
    private static long over = -1000;

    // one's own: the look in the scene, the keys, what is said
    private static float yaw;
    private static float pitch;
    private static float lookYaw;
    private static float lookPitch;
    private static Run mine;
    private static final CosyHudView.State HUD = new CosyHudView.State();
    private static long turned = -1000;
    private static long saidAt = -1000;
    private static long popAt = -1000;
    private static int held = -1;
    private static int rising;

    private CosyFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one's own body is in the scene. */
    public static boolean holds() {
        return own() != null;
    }

    /** Whether one lies there awake, day or night (or has just got up): no sleeper's screen, no dimming of the view (client/RestClient). */
    public static boolean awake() {
        Run own = own();
        return own != null ? own.last.phase() == S2CCosy.AWAKE : clock - over < 12;
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CCosy m) {
        Run run = RUNS.get(m.player());
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        boolean me = self != null && self.m_19879_() == m.player();
        if (m.phase() == S2CCosy.OVER) {
            RUNS.remove(m.player());
            if (me && run != null) {
                over = clock;
            }
            return;
        }
        if (run == null || run.npc != m.npc()) {
            run = new Run(m, clock);
            RUNS.put(run.player, run);
            if (me) {
                // cleared here and not as the evening begins on the clock: the first word of it comes along with this
                HUD.said = "";
                HUD.pop = "";
                saidAt = popAt = clock - 1000;
            }
        }
        if (m.phase() == S2CCosy.ASLEEP && run.slept < 0) {
            run.slept = clock;
        }
        run.last = m;
        run.heard = clock;
        run.want = m.want();
        if (m.covers() < 0 || run.covers < 0 || Math.abs(run.covers - m.covers()) > 6) {
            if (me && m.covers() >= 0 && run.covers < 0) {
                hush(run);
            }
            run.covers = m.covers();
        }
        run.waited = m.waited();
        if (me && clock < run.guess) {
            return; // the key's own doing, its word on the way
        }
        if (run.lying != m.lying() || Math.abs(run.since - m.since()) > 6) {
            run.before = m.before();
            run.lying = m.lying();
            run.since = m.since();
        }
        boolean same = run.act == m.act() && run.gone < 0 == m.gone() < 0 && Math.abs(run.age - m.age()) <= 6;
        if (!same) {
            run.act = m.act();
            run.age = m.age();
            run.gone = m.gone();
        }
    }

    public static void accept(S2CCosyWord m) {
        if (!holds()) {
            return;
        }
        if (!m.said().isEmpty()) {
            HUD.said = m.said();
            saidAt = clock;
        }
        CosyGame.Event what = m.what();
        String pop = what == null ? "" : switch (what) {
            case SWEET -> "Just right!";
            case GRANTED -> "Wish granted!";
            case HEART -> "Closer than ever";
            case FULL -> "An evening to remember";
            default -> "";
        };
        if (!pop.isEmpty()) {
            HUD.pop = pop;
            popAt = clock;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level != null && minecraft.m_91104_()) {
            return;
        }
        clock++;
        if (level == null) {
            RUNS.clear();
        }
        if (RUNS.isEmpty()) {
            mine = null;
            return;
        }
        RUNS.values().removeIf(run -> clock - run.heard > LOST || level.m_6815_(run.player) == null);
        for (Run run : RUNS.values()) {
            run.since++;
            run.waited++;
            if (run.since == 5 && run.lying != run.before) {
                LoveFx.play(level, run.at[0], run.at[1], run.at[2], new DecorCues.Cue(5, LoveSounds.COVERS, 0.4F, 1.0F)); // (they turn over)
            }
            if (run.covers >= 0) {
                run.covers++;
                rustle(minecraft, level, run);
            }
            run.warmBefore = run.warmth;
            run.warmth += (run.last.warmth() - run.warmth) * 0.15;
            if (run.act != Act.NONE) {
                run.age++;
                if (run.gone >= 0) {
                    run.gone++;
                }
                heard(level, run);
                if (CosyScene.over(run.act, run.age, run.gone)) {
                    run.act = Act.NONE;
                    run.gone = -1;
                }
            }
        }
        Run own = own();
        if (own != mine) {
            mine = own;
            if (own != null) {
                begins(minecraft, own);
            }
        }
        if (own != null) {
            StarFx.tick(own);
        }
        if (own != null && rising > 0 && ++rising > RISES) {
            rising = 0;
            PieceNetwork.toServer(new C2SCosy(C2SCosy.UP, 0));
        }
    }

    /** What is heard this tick of what they do. */
    private static void heard(ClientLevel level, Run run) {
        DecorCues.Cue cue = run.gone < 0 ? LoveSounds.abed(run.act, run.age) : run.gone == 1 ? LoveSounds.let(run.act, run.age) : null;
        if (cue != null) {
            LoveFx.play(level, run.at[0], run.at[1], run.at[2],
                LoveSounds.voiced(cue, level.m_6815_(run.npc) instanceof LivingEntity npc && com.hexhaki.piece.server.FamilyServer.female(npc)));
        }
    }

    /** The blanket's own sound, as something moves under it. */
    private static void rustle(Minecraft minecraft, ClientLevel level, Run run) {
        if (!CosyCovers.rustles(run.covers, run.last.seed()) || minecraft.f_91074_ == null || level.m_6815_(run.player) == null
            || level.m_6815_(run.player).m_20280_(minecraft.f_91074_) > 100.0) {
            return;
        }
        SoundEvent sound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", "block.wool.step"));
        if (sound != null) {
            level.m_7785_(run.at[0], run.at[1], run.at[2], sound, SoundSource.PLAYERS, 0.35F, 0.85F + run.covers % 5 * 0.06F, false);
        }
    }

    /** One's own keys are nobody's while they are under the blanket; the look starts afresh beside the bed. */
    private static void hush(Run own) {
        held = -1;
        own.guess = -1;
        lookYaw = 0.0F;
        lookPitch = 0.0F;
        row(CosyHudView.Row.TOUCH);
    }

    /** Whether {@code own} is seen out of one's own eyes now. */
    static boolean inside(Run own) {
        return Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON && !(own != null && CosyCovers.outside(own.covers));
    }

    /** One's own evening begins: every key let go, the look straight at the spouse. */
    private static void begins(Minecraft minecraft, Run own) {
        lookYaw = 0.0F;
        lookPitch = 0.0F;
        yaw = minecraft.f_91074_.m_146908_();
        pitch = minecraft.f_91074_.m_146909_();
        held = -1;
        rising = 0;
        StarFx.begins(own.last.sky());
        HUD.row = home(own);
        turned = clock - 1000;
        LivingEntity npc = minecraft.f_91073_.m_6815_(own.npc) instanceof LivingEntity body ? body : null;
        HUD.name = npc == null ? "" : SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc));
    }

    /** The mouse turns the look about the scene's own; the body lies as it lies. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mine == null || !holds()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        boolean inside = inside(mine);
        float right = (float) Math.IEEEremainder(self.m_146908_() - yaw, 360.0);
        float down = self.m_146909_() - pitch;
        if (inside && StarFx.up(mine)) {
            StarFx.looks(mine, right, down);
        } else {
            lookYaw += right;
            lookPitch += down;
        }
        lookYaw = inside ? Math.max(-ROUND, Math.min(ROUND, lookYaw)) : (float) Math.IEEEremainder(lookYaw, 360.0);
        lookPitch = Math.max(-NOD, Math.min(inside ? NOD : 40.0F, lookPitch));
        pitch = 0.0F; // (kept off the ends of the look, where the mouse would stop)
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.m_146926_(pitch);
        self.f_19860_ = pitch;
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    private static KeyMapping[] keys() {
        return new KeyMapping[] {PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B, PieceKeys.FRUIT_N, PieceKeys.FRUIT_M};
    }

    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        Run own = own();
        if (own == null || own.last.phase() != S2CCosy.AWAKE || event.getAction() > 1) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            if (!keys[i].m_90832_(event.getKey(), event.getScanCode())) {
                continue;
            }
            if (event.getAction() == 0) {
                up(own, i);
            } else if (own.covers >= 0 && i != 6) {
                return; // (only getting up is heard from under the blanket)
            } else if (Minecraft.m_91087_().f_91080_ == null) {
                down(own, i);
            }
            return;
        }
    }

    /** The keys one's own scene has when nothing else is chosen: the touches, or under the open sky, looking up, the stars'. */
    private static CosyHudView.Row home(Run own) {
        return own.last.sky() && StarFx.skyward() ? CosyHudView.Row.STARS : CosyHudView.Row.TOUCH;
    }

    private static void row(CosyHudView.Row next) {
        if (HUD.row != next) {
            HUD.row = next;
            turned = clock;
        }
        HUD.hint = false;
    }

    private static void down(Run own, int key) {
        boolean back = HUD.row == CosyHudView.Row.LYING && key == 5 || HUD.row == CosyHudView.Row.WORDS && key == 6;
        if (back) {
            row(home(own));
            return;
        }
        if (key == 6) {
            rising = 1;
            return;
        }
        switch (HUD.row) {
            case TOUCH -> {
                Act act = CosyHudView.act(key);
                if (act == null) {
                    let(own);
                    if (own.last.sky()) {
                        StarFx.turns(true);
                        row(CosyHudView.Row.STARS);
                    } else {
                        row(CosyHudView.Row.LYING);
                    }
                } else {
                    touch(own, key, act);
                }
            }
            case STARS -> {
                switch (key) {
                    case 0 -> StarFx.draw(own);
                    case 1 -> lie(own, own.lying == Posture.CHEST ? Posture.BACK : Posture.CHEST);
                    case 2 -> touch(own, key, Act.KISS);
                    case 3 -> touch(own, key, Act.HANDS);
                    case 4 -> StarFx.wish();
                    default -> {
                        let(own);
                        StarFx.turns(false);
                        row(CosyHudView.Row.TOUCH);
                    }
                }
                HUD.hint = false;
            }
            case LYING -> {
                Posture next = CosyHudView.lying(key);
                lie(own, next);
                row(home(own));
            }
            default -> {
                CosyGame.Word word = key == CosyHudView.BABY_KEY && own.last.baby() ? CosyGame.Word.BABY : CosyGame.Word.byOrdinal(key);
                if (word == CosyGame.Word.SLEEP && !HUD.night) {
                    return;
                }
                PieceNetwork.toServer(new C2SCosy(C2SCosy.SAY, word.ordinal()));
                row(home(own));
            }
        }
    }

    /** A touch begins with {@code key}, and lasts as long as it is held. */
    private static void touch(Run own, int key, Act act) {
        if (own.since < CosyScene.TURNS) {
            return;
        }
        let(own);
        held = key;
        own.act = act;
        own.age = 0;
        own.gone = -1;
        own.guess = clock + GUESS;
        PieceNetwork.toServer(new C2SCosy(C2SCosy.HOLD, act.ordinal()));
    }

    /** The two of them turn to lie as {@code next}. */
    private static void lie(Run own, Posture next) {
        if (next == null || next == own.lying || own.since < CosyScene.TURNS) {
            return;
        }
        own.before = own.lying;
        own.lying = next;
        own.since = 0;
        own.act = Act.NONE;
        own.gone = -1;
        own.guess = clock + GUESS;
        PieceNetwork.toServer(new C2SCosy(C2SCosy.LIE, next.ordinal()));
    }

    private static void up(Run own, int key) {
        if (key == 6) {
            rising = 0;
        }
        if (key == 0) {
            StarFx.let();
        }
        if (key == held) {
            let(own);
        }
    }

    private static void let(Run own) {
        if (held < 0) {
            return;
        }
        held = -1;
        if (own.act != Act.NONE && own.gone < 0) {
            own.gone = 0;
            own.guess = clock + GUESS;
        }
        PieceNetwork.toServer(new C2SCosy(C2SCosy.LET, 0));
    }

    /** A click of the use button: to what there is to say, and back (client/BodyLock, before it uses the click up). */
    public static void clicked() {
        Run own = own();
        if (own != null && own.last.phase() == S2CCosy.AWAKE && own.covers < 0 && Minecraft.m_91087_().f_91080_ == null) {
            let(own);
            StarFx.let();
            row(HUD.row == CosyHudView.Row.WORDS ? home(own) : CosyHudView.Row.WORDS);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the moment

    /** Works out {@code run}'s moment and where the bed is now; false if the bed or the spouse is not here to be drawn. */
    static boolean moment(Run run, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || run.last == null || !(level.m_6815_(run.npc) instanceof LivingEntity npc)) {
            return false;
        }
        CosyBed bed = run.last.bed();
        double[] axes = bed.axes();
        if (run.last.ship() < 0) {
            run.at[0] = bed.x();
            run.at[1] = bed.y();
            run.at[2] = bed.z();
            System.arraycopy(axes, 0, run.axes, 0, 9);
        } else {
            FleetShip ship = Decks.ship(level, run.last.ship());
            if (ship == null || !ship.solid()) {
                return false;
            }
            Matrix4f deck = FleetRenderer.deck(ship, partial);
            Vec3 hull = ship.m_20318_(partial);
            Vector3f o = deck.transformPosition(new Vector3f((float) bed.x(), (float) bed.y(), (float) bed.z()));
            run.at[0] = hull.f_82479_ + o.x;
            run.at[1] = hull.f_82480_ + o.y;
            run.at[2] = hull.f_82481_ + o.z;
            for (int i = 0; i < 3; i++) {
                Vector3f p = deck.transformPosition(new Vector3f((float) (bed.x() + axes[i * 3]), (float) (bed.y() + axes[i * 3 + 1]), (float) (bed.z() + axes[i * 3 + 2])));
                run.axes[i * 3] = p.x - o.x;
                run.axes[i * 3 + 1] = p.y - o.y;
                run.axes[i * 3 + 2] = p.z - o.z;
            }
        }
        Build build = CosyLook.build(npc);
        double warm = run.warmBefore + (run.warmth - run.warmBefore) * partial;
        CosyScene.at(run.before, run.lying, run.since + partial, run.act, run.age + partial, run.gone < 0 ? -1.0 : run.gone + partial, clock - run.born + partial, warm,
            run.last.seed(), build.easedWidth(1.0F), build.eased(1.0F), run.c);
        CosyCovers.lie(run.c, run.covers < 0 ? -1.0 : run.covers + partial);
        return true;
    }

    /** A place of the scene in the world. */
    static Vec3 place(Run run, double r, double u, double h) {
        double[] a = run.axes;
        return new Vec3(run.at[0] + r * a[0] + u * a[3] + h * a[6], run.at[1] + r * a[1] + u * a[4] + h * a[7], run.at[2] + r * a[2] + u * a[5] + h * a[8]);
    }

    /** One's own camera now: its place, and yaw, pitch and roll (degrees); null when the view is not the scene's. */
    private static Object[] view(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.player || !moment(own, partial)) {
            return null;
        }
        double[] c = own.c;
        double head = Math.toDegrees(Math.atan2(-own.axes[6], own.axes[8]));
        if (inside(own)) {
            double[] a = CosyView.angles(CosyScene.sight(c, lookYaw, lookPitch));
            double about = a[0];
            double nod = a[1];
            double roll = a[2];
            double sky = own.last.sky() ? StarFx.sky(partial) : 0.0;
            if (sky > 0.0) {
                about += Math.IEEEremainder(180.0 + StarFx.yaw() - about, 360.0) * sky;
                nod += (StarFx.pitch() - nod) * sky;
                roll *= 1.0 - sky;
            }
            return new Object[] {place(own, c[CosyScene.EYE], c[CosyScene.EYE + 1], c[CosyScene.EYE + 2]), new double[] {about + head, nod, roll}};
        }
        // from beside the bed; the look turns it about the two of them
        CameraType chosen = Minecraft.m_91087_().f_91066_.m_92176_();
        double k = chosen == CameraType.FIRST_PERSON ? 1.0 : CosyCovers.up(own.covers < 0 ? -1.0 : own.covers + partial);
        double[] o = CosyView.beside(chosen == CameraType.THIRD_PERSON_FRONT, lookYaw, lookPitch, new double[3]);
        double[] whole = CosyView.over(lookYaw, lookPitch, new double[3]);
        double[] middle = new double[3];
        for (int i = 0; i < 3; i++) {
            o[i] += (whole[i] - o[i]) * k;
            middle[i] = CosyView.MIDDLE[i] + (CosyView.BED[i] - CosyView.MIDDLE[i]) * k;
        }
        Vec3 aim = place(own, middle[0], middle[1], middle[2]);
        Vec3 cam = place(own, o[0], o[1], o[2]);
        Vec3 to = DragonCamera.shot(entity, aim, cam);
        Vec3 way = aim.m_82546_(to);
        return new Object[] {to, new double[] {Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_)),
            Math.toDegrees(Math.atan2(-way.f_82480_, Math.hypot(way.f_82479_, way.f_82481_))), 0.0}};
    }

    /** client/dragon/DragonCamera: one's own camera through the scene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Object[] v = view(entity, partial);
        return v == null ? null : (Vec3) v[0];
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Object[] v = view(Minecraft.m_91087_().f_91074_, (float) event.getPartialTick());
        if (v != null) {
            double[] a = (double[]) v[1];
            event.setYaw((float) a[0]);
            event.setPitch((float) a[1]);
            event.setRoll((float) a[2]);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov() && holds()) {
            event.setFOV(inside(own()) ? CosyView.WITHIN : CosyView.BESIDE); // framed for it
        }
    }

    // ------------------------------------------------------------------------------------------------------ what gives way to it

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way; the chat and the scene's own stay. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals(OVERLAY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void player(RenderPlayerEvent.Pre event) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(event.getEntity().m_19879_());
        if (run != null && moment(run, 1.0F)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void spouse(RenderLivingEvent.Pre<?, ?> event) {
        if (RUNS.isEmpty()) {
            return;
        }
        for (Run run : RUNS.values()) {
            if (run.npc == event.getEntity().m_19879_() && moment(run, 1.0F)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the scene

    private static final SceneInk SINK = new SceneInk();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        boolean bodies = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        Minecraft minecraft = Minecraft.m_91087_();
        if (RUNS.isEmpty() || !bodies && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || minecraft.f_91073_ == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        PoseStack.Pose pose = event.getPoseStack().m_85850_();
        try {
            for (Run run : RUNS.values()) {
                if (!moment(run, partial)) {
                    continue;
                }
                double x = run.at[0] - cam.f_82479_;
                double y = run.at[1] - cam.f_82480_;
                double z = run.at[2] - cam.f_82481_;
                if (x * x + y * y + z * z > SEEN * SEEN) {
                    continue;
                }
                SINK.axes = run.axes;
                SINK.matrix = pose.m_252922_();
                SINK.normal = pose.m_252943_();
                SINK.x = x;
                SINK.y = y;
                SINK.z = z;
                double[] a = run.axes;
                for (int i = 0; i < 3; i++) {
                    SINK.eye[i] = -(x * a[i * 3] + y * a[i * 3 + 1] + z * a[i * 3 + 2]);
                }
                if (bodies) {
                    bodies(minecraft, run, buffers, partial);
                } else {
                    RenderType type = RenderType.m_269166_();
                    SINK.buffer = buffers.m_6299_(type);
                    FireMesh.quality = Math.max(0.35, PieceFx.density());
                    CosyArt.draw(SINK, run.c, run.act, run.age + partial, run.gone < 0 ? -1.0 : run.gone + partial, SINK.eye[0], SINK.eye[1], SINK.eye[2], run.last.seed());
                    if (run.covers >= 0) {
                        CosyCovers.draw(SINK, run.covers + partial, SINK.eye, run.last.seed());
                    }
                    buffers.m_109912_(type);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: two in bed could not be drawn", failure);
            RUNS.clear();
        }
        SINK.buffer = null;
        SINK.axes = null;
    }

    private static void bodies(Minecraft minecraft, Run run, MultiBufferSource.BufferSource buffers, float partial) {
        ClientLevel level = minecraft.f_91073_;
        LivingEntity npc = (LivingEntity) level.m_6815_(run.npc);
        double[] c = run.c;
        CosyBed bed = run.last.bed();
        boolean asleep = run.last.phase() == S2CCosy.ASLEEP;
        int here = LevelRenderer.m_109541_(level, BlockPos.m_274561_(run.at[0], run.at[1] + 0.6, run.at[2]));
        SINK.light = Math.max(CANDLE, here >> 4 & 15) << 4 | here & 0xF00000;
        float time = clock - run.born + partial;

        RenderType type;
        if (run.last.sky()) {
            type = RenderType.m_110458_(BLANKET);
            SINK.on(buffers, type, SPREAD).hem = true;
            CosyBlanket.quilt(SINK);
            buffers.m_109912_(type);
        }
        type = RenderType.m_110458_(PILLOW);
        CosyBlanket.pillow(bed.pillow(), 0.06, bed.pillowHalf(), c[CosyScene.HEAD], SINK.on(buffers, type, 0xFFFFFF));
        CosyBlanket.pillow(-bed.pillow(), 0.06, bed.pillowHalf(), c[CosyScene.ME], SINK);
        buffers.m_109912_(type);

        Build build = CosyLook.build(npc);
        ResourceLocation skin = CosyLook.skin(npc);
        boolean hidden = CosyCovers.hidden(run.covers);
        if (skin != null && !hidden) {
            type = RenderType.m_110458_(skin);
            CosyBody.draw(c, CosyScene.HEAD, new CosyBody.Figure(build.shoulders(), build.hips(), build.chest(), FamilyClient.swell(npc.m_20148_()), true),
                SINK.on(buffers, type, 0xFFFFFF));
            CosyBody.head(c, CosyScene.HEAD, SINK);
            buffers.m_109912_(type);
            if (asleep || c[CosyScene.SHUT] > 0.5 || Blinks.shut(run.last.seed(), time)) {
                type = RenderType.m_110458_(CosyLook.shut(npc));
                CosyBody.head(c, CosyScene.HEAD, SINK.on(buffers, type, 0xFFFFFF));
                buffers.m_109912_(type);
            }
        }
        if (!hidden && level.m_6815_(run.player) instanceof AbstractClientPlayer player) {
            boolean woman = PieceClient.gender(player.m_19879_()).female();
            boolean inside = player == minecraft.f_91074_ && inside(run);
            type = RenderType.m_110458_(player.m_108560_());
            CosyBody.Figure figure = new CosyBody.Figure(1.0, woman ? 1.08 : 1.0, woman ? 1.0 : 0.0, woman ? FamilyClient.swell(player.m_20148_()) : 0.0,
                woman || player.m_108564_().equals("slim"));
            SINK.on(buffers, type, 0xFFFFFF);
            if (inside) {
                CosyBody.mine(c, figure, SINK); // (the arms the others see; the rest of their own body is never in their own way)
            } else {
                CosyBody.draw(c, CosyScene.ME, figure, SINK);
                CosyBody.head(c, CosyScene.ME, SINK);
            }
            buffers.m_109912_(type);
        }
        type = RenderType.m_110458_(BLANKET);
        SINK.on(buffers, type, bed.quilt()).hem = true;
        CosyBlanket.draw(c, bed.half(), build.chest(), run.covers < 0 ? -1.0 : run.covers + partial, run.last.seed(),
            run.player == minecraft.f_91074_.m_19879_() && inside(run), SINK);
        buffers.m_109912_(type);
        if (!hidden && c[CosyScene.BLUSH] > 0.02) {
            type = RenderType.m_110473_(WHITE);
            SINK.on(buffers, type, 0xFF5A6E).alpha = 0.42 * c[CosyScene.BLUSH];
            SINK.lit = false;
            CosyBody.blush(c, CosyScene.HEAD, CosyLook.cheeks(npc), SINK);
            buffers.m_109912_(type);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerCosyOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Run own = own();
        if (own == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        double time = clock - own.born + partial;
        boolean asleep = own.last.phase() == S2CCosy.ASLEEP;
        boolean inside = inside(own);
        double shut = Math.max(inside ? own.c[CosyScene.LIDS] : 0.0, 1.0 - CosyScene.smooth(time / OPENS));
        if (asleep) {
            shut = Math.max(shut, CosyScene.smooth((clock - own.slept + partial) / 50.0));
        }
        if (own.covers >= 0 && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            shut = Math.max(shut, CosyCovers.lids(own.covers + partial));
        }
        lids(graphics, width, height, shut);
        if (asleep) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        HUD.turned = Math.min(1.0, (clock - turned + partial) / 9.0);
        HUD.lying = own.lying;
        HUD.act = own.act;
        HUD.age = own.age + partial;
        HUD.held = own.act != Act.NONE && own.gone < 0;
        HUD.warmth = own.warmBefore + (own.warmth - own.warmBefore) * partial;
        HUD.want = own.want;
        HUD.left = Math.max(0.0, 1.0 - (own.waited + partial) / CosyGame.WAITS);
        HUD.saidFor = HUD.said.isEmpty() ? -1.0 : clock - saidAt + partial;
        HUD.popFor = HUD.pop.isEmpty() ? -1.0 : clock - popAt + partial;
        HUD.rising = rising == 0 ? 0.0 : Math.min(1.0, (rising + partial) / RISES);
        StarFx.hud(HUD, inside, partial);
        HUD.night = !own.last.sky() && !Rest.byDay(minecraft.f_91073_.m_46468_(), minecraft.f_91073_.m_46471_(), minecraft.f_91073_.m_46470_());
        HUD.time = time;
        HUD.baby = own.last.baby();
        HUD.under = own.covers >= 0;
        HUD.shown = Math.max(0.0, Math.min(1.0, (time - 16.0) / 14.0));
        CosyHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
    }

    /** The two eyelids, {@code k} shut, soft at their edges. */
    static void lids(GuiGraphics graphics, int width, int height, double k) {
        if (k < 0.01) {
            return;
        }
        int soft = Math.max(4, height / 10);
        int step = Math.max(2, width / 160);
        for (int x = 0; x < width; x += step) {
            double[] at = CosyView.lids((x + step * 0.5) / width, k);
            int to = Math.min(width, x + step);
            int top = (int) Math.round(at[0] * height) - soft / 2;
            int low = (int) Math.round(at[1] * height) + soft / 2;
            if (top > 0) {
                graphics.m_280509_(x, 0, to, top, 0xFF1C0D10);
            }
            if (top + soft > 0) {
                graphics.m_280024_(x, top, to, top + soft, 0xFF1C0D10, 0x001C0D10);
            }
            if (low < height) {
                graphics.m_280509_(x, low, to, height, 0xFF1C0D10);
            }
            if (low - soft < height) {
                graphics.m_280024_(x, low - soft, to, low, 0x001C0D10, 0xFF1C0D10);
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        mine = null;
        over = -1000;
    }
}
