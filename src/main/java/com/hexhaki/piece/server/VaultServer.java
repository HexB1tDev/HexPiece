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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CVault;
import com.hexhaki.piece.npc.Guardian;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.VaultIsles;
import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.ruin.VaultPlan.Trial;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.treasure.Shares;
import com.hexhaki.piece.treasure.TreasureBlades;
import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.vault.Colossus;
import com.hexhaki.piece.vault.Held;
import com.hexhaki.piece.vault.Hints;
import com.hexhaki.piece.vault.Nook;
import com.hexhaki.piece.vault.Relic;
import com.hexhaki.piece.vault.Renewal;
import com.hexhaki.piece.vault.RelicItem;
import com.hexhaki.piece.vault.Scene;
import com.hexhaki.piece.vault.Show;
import com.hexhaki.piece.vault.Trials;
import com.hexhaki.piece.vault.VaultPiece;
import com.hexhaki.piece.vault.VaultRules;
import com.hexhaki.piece.vault.VaultSounds;
import com.hexhaki.piece.vault.VaultState;
import com.hexhaki.piece.world.Seas;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The vaults of the old world at work (vault/VaultState: how far each has been opened; vault/Scene: what is to be seen of it), and the
 * relics on their stones in the other finds. A vault wakes as a player comes near and sleeps once they have gone; the world is set to what
 * it was left at a few blocks a tick. Its walls hold, and nobody is ever deeper in it than it has been opened.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class VaultServer {
    static final String DATA = "hexhaki_vaults";
    /** How near a player wakes a vault or a relic's stone, and how far off everyone must be before it sleeps (blocks). */
    static final double NEAR = 104.0;
    static final double LEFT = 136.0;
    /** The blocks of a vault set right in a tick, at most. */
    static final int SETTLES = 160;
    /** The ticks between two rings of an eye. */
    static final int RING = 6;
    private static final int QUIET = 2 | 16;
    private static final long TOLD = 6000L;

    /** Something to be done in a vault at a time. */
    private record Due(long at, Runnable what) {
    }

    /** A vault that is awake. */
    private static final class Vault {
        final long island;
        final OldWorld.Site site;
        final VaultState state;
        final int look;
        final Map<String, VaultPiece> pieces = new HashMap<>();
        /** What is not to be seen before a time, and what is to be seen until one though it is over. */
        final Map<String, Long> from = new HashMap<>();
        final Map<String, Long> until = new HashMap<>();
        final List<Due> due = new ArrayList<>();
        final ArrayDeque<Scene.Block> blocks = new ArrayDeque<>();
        final int[] struck = new int[4];
        /** Each player's plate, and how long they have knelt in the light. */
        final Map<UUID, Integer> plate = new HashMap<>();
        final Map<UUID, Integer> knelt = new HashMap<>();
        /** Who has been told what a chamber asks. */
        final Set<String> told = new HashSet<>();
        Guardian guardian;
        /** Until when the drum plays, the plates are shown or a king turns. */
        long busy;
        boolean attended;
        /** How near the trial that is on has been to its end, since when nobody has got any nearer, and how often somebody has had a hint to give. */
        int nearest = Integer.MAX_VALUE;
        long stuck;
        int hints;
        int hinted = -1;
        final Held held = new Held();
        /** When its lights go out, the last trial over; when it seals itself again (0: not told yet), and what is put back then. */
        long dims;
        long closes;
        CompletableFuture<List<Scene.Block>> mends;
        /** Its puzzles are being done by an operator's word (/hp op solve), one after another. */
        boolean solving;

        Vault(RuinServer.Standing of, VaultState state) {
            this.island = of.island();
            this.site = of.site();
            this.state = state;
            this.look = of.site().find.look();
        }

        void later(long at, Runnable what) {
            this.due.add(new Due(at, what));
        }
    }

    /** A relic's stone in a find that stands near a player. */
    private static final class Stone {
        final OldWorld.Site site;
        final Relic relic;
        CompletableFuture<List<int[]>> places;
        VaultPiece piece;

        Stone(RuinServer.Standing of) {
            this.site = of.site();
            this.relic = of.relic();
        }
    }

    static final class Saved extends WorldData {
        final Map<Long, VaultState> vaults = new HashMap<>();
        /** Where each find's relic lies. */
        final Map<Long, BlockPos> stones = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "Vaults");
            for (int i = 0; i < n; i++) {
                long seed = tag.m_128454_("Seed" + i);
                saved.vaults.put(seed, VaultState.read(seed, tag.m_128461_("State" + i)));
            }
            int k = many(tag, "Stones");
            for (int i = 0; i < k; i++) {
                saved.stones.put(tag.m_128454_("Stone" + i), new BlockPos(tag.m_128451_("X" + i), tag.m_128451_("Y" + i), tag.m_128451_("Z" + i)));
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, VaultState> one : this.vaults.entrySet()) {
                tag.m_128356_("Seed" + i, one.getKey());
                tag.m_128359_("State" + i, one.getValue().text());
                i++;
            }
            tag.m_128405_("Vaults", i);
            int k = 0;
            for (Map.Entry<Long, BlockPos> one : this.stones.entrySet()) {
                tag.m_128356_("Stone" + k, one.getKey());
                tag.m_128405_("X" + k, one.getValue().m_123341_());
                tag.m_128405_("Y" + k, one.getValue().m_123342_());
                tag.m_128405_("Z" + k, one.getValue().m_123343_());
                k++;
            }
            tag.m_128405_("Stones", k);
            return tag;
        }
    }

    private static final List<Vault> AWAKE = WorldMemory.of(new ArrayList<>());
    private static final Map<Long, Stone> STONES = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> WARNED = WorldMemory.of(new HashMap<>());

    private VaultServer() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    // ------------------------------------------------------------------------------------------------------------------ places
    /** Where (x, y, z) of the vault's own place lies in the world; whole numbers are the middles of blocks. */
    private static Vec3 spot(OldWorld.Site s, double x, double y, double z) {
        double[] a = Scene.turn(s.turn, x, z);
        return new Vec3(s.x + 0.5 + a[0], s.y + y, s.z + 0.5 + a[1]);
    }

    private static BlockPos block(OldWorld.Site s, int x, int y, int z) {
        return new BlockPos(s.x + OldWorld.turnX(s.turn, x, z), s.y + y, s.z + OldWorld.turnZ(s.turn, x, z));
    }

    private static double[] own(Vault v, Entity who) {
        return Scene.back(v.site, who.m_20185_(), who.m_20186_(), who.m_20189_());
    }

    private static double[] inRoom(Vault v, int i, Entity who) {
        double[] p = own(v, who);
        return Scene.inRoom(i, p[0], p[1], p[2]);
    }

    /** Whether {@code who} is in chamber {@code i}. */
    private static boolean in(Vault v, int i, Entity who) {
        double[] p = inRoom(v, i, who);
        return Math.abs(p[0]) < VaultPlan.ROOM + 0.6 && p[2] < 0.6 && p[2] > -VaultPlan.DEEP - 0.6 && p[1] > -Trials.Stones.PIT - 2.0 && p[1] < VaultPlan.HIGH;
    }

    // ------------------------------------------------------------------------------------------------------------------ whoever came along
    /** The vault awake round {@code p}, or null. */
    private static Vault about(ServerPlayer p) {
        for (Vault v : AWAKE) {
            if (p.m_9236_().m_46472_() == Level.f_46428_ && v.site.away(p.m_20185_(), p.m_20189_()) < 24.0) {
                return v;
            }
        }
        return null;
    }

    /** Whether {@code p} is inside a vault. */
    static boolean in(ServerPlayer p) {
        Vault v = AWAKE.isEmpty() ? null : about(p);
        double[] at = v == null ? null : own(v, p);
        return at != null && VaultPlan.part(at[0], at[1] + 0.2, at[2]) != VaultPlan.OUTSIDE;
    }

    /** Whether any vault's guardian is awake or to be woken. */
    static boolean fought() {
        for (Vault v : AWAKE) {
            if (v.state.stage == VaultState.GUARDIAN) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code p} is down where a vault's guardian is, and it has not fallen yet. */
    static boolean fights(ServerPlayer p) {
        Vault v = AWAKE.isEmpty() ? null : about(p);
        if (v == null || v.state.stage != VaultState.GUARDIAN) {
            return false;
        }
        double[] at = own(v, p);
        return VaultPlan.part(at[0], at[1] + 0.2, at[2]) == 3;
    }

    /** Where the {@code k}-th of those with {@code p} waits: inside the door of a chamber whose trial is on, out of a guardian's hall; null: nowhere. */
    static Vec3 holds(ServerPlayer p, int k) {
        Vault v = AWAKE.isEmpty() ? null : about(p);
        if (v == null) {
            return null;
        }
        int i = v.state.trial();
        double[] at = i >= 0 && in(v, i, p) ? Scene.waits(i, k) : fights(p) ? Scene.waits(3, k) : null;
        return at == null ? null : spot(v.site, at[0], at[1], at[2]);
    }

    /** Nobody has got any further in the trial that is on for a while: somebody who came along has something to say of it. */
    private static void hint(ServerLevel level, Vault v, int i, ServerPlayer p, long now) {
        int left = Hints.left(v.state.of(i), v.state.roll, v.state.done[i]);
        if (v.hinted != i || left < v.nearest) {
            v.hints = v.hinted != i ? 0 : v.hints;
            v.hinted = i;
            v.nearest = left;
            v.stuck = now;
            return;
        }
        if (now - v.stuck < (v.hints == 0 ? Hints.FIRST : Hints.NEXT) || now < v.busy) {
            return;
        }
        v.stuck = now;
        Hints.Hint hint = Hints.of(v.state.of(i), v.state.roll, v.state.done[i], v.hints > 0);
        if (hint != null) {
            double[] at = hint.at() == null ? null : Scene.room(i, hint.at()[0], 1.0, hint.at()[1]);
            if (Ashore.hints(p, hint.words(), at == null ? null : spot(v.site, at[0], at[1], at[2]))) {
                v.hints++;
            }
        }
    }

    private static float yaw(OldWorld.Site s, double x, double z) {
        double[] a = Scene.turn(s.turn, x, z);
        return (float) Math.toDegrees(Math.atan2(-a[0], a[1]));
    }

    /** Whether all of its ground is loaded. */
    private static boolean loaded(ServerLevel level, OldWorld.Site s) {
        for (int cx = s.x0 >> 4; cx <= s.x1 >> 4; cx++) {
            for (int cz = s.z0 >> 4; cz <= s.z1 >> 4; cz++) {
                if (!RuinServer.ready(level, cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<ServerPlayer> visitors(ServerLevel level, Vault v) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && p.m_6084_() && v.site.away(p.m_20185_(), p.m_20189_()) < 24.0) {
                out.add(p);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------------ awake and asleep
    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % 20L == 9L) {
            look(level, now);
        }
        for (Vault v : List.copyOf(AWAKE)) {
            run(level, v, now);
        }
    }

    private static double nearest(ServerLevel level, OldWorld.Site s) {
        double least = Double.MAX_VALUE;
        for (ServerPlayer p : level.m_6907_()) {
            least = Math.min(least, s.away(p.m_20185_(), p.m_20189_()));
        }
        return least;
    }

    private static void look(ServerLevel level, long now) {
        AWAKE.removeIf(v -> {
            if (v.site.state == OldWorld.STANDS && nearest(level, v.site) < LEFT && loaded(level, v.site)) {
                return false;
            }
            sleep(v);
            return true;
        });
        STONES.values().removeIf(s -> {
            if (s.site.state == OldWorld.STANDS && nearest(level, s.site) < LEFT) {
                return false;
            }
            if (s.piece != null) {
                s.piece.m_146870_();
            }
            return true;
        });
        for (ServerPlayer p : level.m_6907_()) {
            for (RuinServer.Standing one : RuinServer.standing(level, p.m_20185_(), p.m_20189_(), NEAR)) {
                if (one.site().find.vault()) {
                    if (AWAKE.stream().noneMatch(v -> v.site == one.site()) && loaded(level, one.site())) {
                        wake(level, one, now);
                    }
                } else if (one.relic() != null) {
                    STONES.computeIfAbsent(one.site().seed, k -> new Stone(one));
                }
            }
        }
        for (Stone s : STONES.values()) {
            stone(level, s, now);
        }
    }

    private static void wake(ServerLevel level, RuinServer.Standing one, long now) {
        Saved saved = saved(level);
        VaultState state = saved.vaults.computeIfAbsent(one.site().seed, VaultState::new);
        Vault v = new Vault(one, state);
        if (state.mending) {
            OldWorld.Site site = one.site();
            int round = state.round;
            v.mends = RuinServer.aside(() -> Renewal.of(site.find, site.seed, round), "a vault put back");
        } else {
            v.blocks.addAll(Scene.blocks(state, v.look));
        }
        AWAKE.add(v);
    }

    private static void sleep(Vault v) {
        v.pieces.values().forEach(Entity::m_146870_);
        v.pieces.clear();
        if (v.guardian != null) {
            v.guardian.m_146870_();
            v.guardian = null;
        }
    }

    private static void run(ServerLevel level, Vault v, long now) {
        for (Due d : List.copyOf(v.due)) {
            if (now >= d.at) {
                v.due.remove(d);
                d.what.run();
            }
        }
        if (v.state.mending) {
            mend(level, v);
        }
        for (int k = 0; k < SETTLES && !v.blocks.isEmpty(); k++) {
            lay(level, v, v.blocks.poll());
        }
        if (now % 5L == 0L) {
            List<ServerPlayer> here = visitors(level, v);
            if (v.state.runs() && clock(level, v, here, now)) {
                return;
            }
            show(level, v, now);
            for (ServerPlayer p : here) {
                keep(level, v, p);
            }
            attend(level, v, here, now);
            guardian(level, v);
            owed(level, v, here);
            if (v.state.stage == VaultState.OPEN && closes(level, v, here, now)) {
                return;
            }
        }
        if (v.solving) {
            solves(level, v, now);
        }
        int i = v.state.trial();
        if (i >= 0 && v.state.of(i) == Trial.STONES && now % 2L == 0L && v.blocks.isEmpty()) {
            plates(level, v, i, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ sealed again
    /**
     * The time a vault gives whoever has opened it: told to them all along, called out as it runs short, the stone uneasy for its last minute.
     * True once it was up, and the vault has thrown everyone out.
     */
    private static boolean clock(ServerLevel level, Vault v, List<ServerPlayer> here, long now) {
        boolean known = v.state.begun > 0L;
        long left = v.state.left(now);
        if (!known) {
            saved(level).m_77762_();
        }
        if (left <= 0L) {
            v.state.late(now);
            seals(level, v, true);
            return true;
        }
        if (now % 40L == 0L) {
            here.forEach(p -> PieceNetwork.sendTo(p, new S2CVault(S2CVault.CLOCK, v.look, 0, (int) left, List.of(), List.of())));
        }
        for (int minutes : VaultRules.CALLS) {
            if (left <= minutes * 1_200L && left > minutes * 1_200L - 5L) {
                for (ServerPlayer p : here) {
                    if (minutes == 1) {
                        PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, "ONE MINUTE LEFT", v.site.find.label, "Then it throws everyone out and seals itself.", ""));
                    } else {
                        Say.hint(p, Say.Look.TREASURE, minutes + " minutes until the vault seals itself.");
                    }
                }
            }
        }
        if (left <= 1_200L && now % (left <= 200L ? 20L : 100L) == 0L) {
            for (ServerPlayer p : here) {
                double[] at = own(v, p);
                if (VaultPlan.part(at[0], at[1] + 0.2, at[2]) != VaultPlan.OUTSIDE) {
                    shake(level, v, at, left <= 200L ? 1.1 : 0.6, 10, 5.0);
                    dust(level, v, new double[] {at[0], at[1] + 3.0, at[2]}, "minecraft:stone", 10, 1.6, 0.2);
                    sound(level, v, at, VaultSounds.SINKS, 0.7, 0.7);
                }
            }
        }
        return false;
    }

    /** Its halls put back, as fast as the tick has time to spare; its door takes no relic before that is done. */
    private static void mend(ServerLevel level, Vault v) {
        if (v.mends != null) {
            if (!v.mends.isDone()) {
                return;
            }
            List<Scene.Block> all = v.mends.join();
            v.mends = null;
            if (all != null) {
                v.blocks.addAll(all);
            }
        }
        long until = System.nanoTime() + TownJob.spare(2_000_000L, 12_000_000L);
        while (!v.blocks.isEmpty() && System.nanoTime() < until) {
            lay(level, v, v.blocks.poll());
        }
        if (v.blocks.isEmpty()) {
            v.state.mending = false;
            saved(level).m_77762_();
        }
    }

    /** Whether {@code e} is inside it, or in the walls of its halls. */
    private static boolean inside(Vault v, Entity e) {
        double[] at = own(v, e);
        return VaultPlan.part(at[0], at[1] + 0.2, at[2]) != VaultPlan.OUTSIDE;
    }

    /**
     * An emptied vault seals itself again: a minute after whoever is in it has had their share, five after its guardian fell at the latest.
     * Whoever is still in it is told, and carried out. True once it has sealed itself.
     */
    private static boolean closes(ServerLevel level, Vault v, List<ServerPlayer> here, long now) {
        List<ServerPlayer> in = new ArrayList<>(here);
        in.removeIf(p -> !inside(v, p));
        long open = now - v.state.fell;
        if (v.closes == 0L) {
            if (in.isEmpty() && open > VaultState.LAST + VaultState.WARNS) {
                renew(level, v); // left open while nobody was near
                return true;
            }
            boolean waits = in.stream().anyMatch(p -> due(level, v, p.m_20148_()));
            if (open >= 0L && (open < VaultState.LEAST || waits && open < VaultState.LAST)) {
                return false;
            }
            v.closes = now + VaultState.WARNS;
            in.forEach(p -> Say.to(p, Say.Look.TREASURE, v.site.find.label, "seals itself in a minute, and carries everyone out"));
        }
        if (in.isEmpty()) {
            v.closes = Math.min(v.closes, now + 200L);
        }
        long left = v.closes - now;
        if (left > 0L) {
            if (left <= 200L && left > 195L) {
                in.forEach(p -> Say.hint(p, Say.Look.TREASURE, "The vault seals itself in ten seconds."));
            }
            return false;
        }
        renew(level, v);
        return true;
    }

    /** Whether {@code v} has a share for {@code id} that they have not had. */
    private static boolean due(ServerLevel level, Vault v, UUID id) {
        return v.state.helped.contains(id) && !v.state.paid.contains(id) && Payouts.left(level, id, paid(v)) <= 0L;
    }

    /** Whoever had a share to come as it closed on them, handed to them as soon as they are near it again. */
    private static void owed(ServerLevel level, Vault v, List<ServerPlayer> here) {
        for (ServerPlayer p : here) {
            if (v.state.owed.contains(p.m_20148_()) && Payouts.left(level, p.m_20148_(), paid(v)) <= 0L) {
                v.state.owed.remove(p.m_20148_());
                pays(level, v, p);
            }
        }
    }

    /** Everyone out, what is in its chests gone, its door shut, its trials dealt anew; what was opened is put back as it wakes again ({@link #mend}). */
    private static void renew(ServerLevel level, Vault v) {
        for (UUID id : List.copyOf(v.state.helped)) {
            ServerPlayer p = level.m_7654_().m_6846_().m_11259_(id);
            if (p != null && due(level, v, id)) {
                v.state.paid.add(id);
                pays(level, v, p);
            }
        }
        v.state.renew();
        seals(level, v, false);
    }

    /**
     * The vault, its state dealt anew already, shut on whoever is still in it: everyone is set down before its door, or, where its time was up
     * ({@code late}), thrown out of it head over heels. The light takes them all along: players, their crews and families, beasts, and what was
     * dropped.
     */
    private static void seals(ServerLevel level, Vault v, boolean late) {
        AABB all = new AABB(v.site.x0 - 1.0, v.site.y + VaultPlan.BOTTOM, v.site.z0 - 1.0, v.site.x1 + 2.0, v.site.y + 12.0, v.site.z1 + 2.0);
        int k = 0;
        for (Entity e : level.m_45976_(Entity.class, all)) {
            boolean living = e instanceof LivingEntity && !(e instanceof Guardian);
            if (e instanceof VaultPiece || !living && !(e instanceof net.minecraft.world.entity.item.ItemEntity) || !inside(v, e)) {
                continue;
            }
            if (!late && e instanceof net.minecraft.world.entity.monster.Enemy && !e.m_8077_() && e.getClass().getName().startsWith("net.minecraft.")) {
                e.m_146870_(); // what hatched in the dark stays there
                continue;
            }
            boolean flung = late && living && !Kin.shielded((LivingEntity) e);
            Vec3 out = flung ? mouth(level, v, k) : out(level, v, k);
            k++;
            e.m_8127_();
            if (e instanceof ServerPlayer p) {
                p.m_8999_(level, out.f_82479_, out.f_82480_, out.f_82481_, yaw(v.site, 0.0, 1.0), 0.0F);
                PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, late ? "THE TIME IS UP" : "THE VAULT IS SEALED", v.site.find.label,
                    late ? "It has thrown you out. Its door takes no relic for " + Shares.told(VaultState.REST) + "." : "Its trials are dealt anew, and its guardian stands again.", ""));
            } else {
                e.m_6021_(out.f_82479_, out.f_82480_, out.f_82481_);
            }
            e.m_20256_(Vec3.f_82478_);
            e.f_19789_ = 0.0F;
            if (flung) {
                Vec3 way = spot(v.site, 0.0, 0.0, 1.0).m_82546_(spot(v.site, 0.0, 0.0, 0.0));
                double r = level.m_213780_().m_188500_();
                Vec3 launch = new Vec3(way.f_82479_ * (0.8 + 0.3 * r) + way.f_82481_ * (r - 0.5) * 0.3, 0.5, way.f_82481_ * (0.8 + 0.3 * r) - way.f_82479_ * (r - 0.5) * 0.3);
                Knockdowns.knocked((LivingEntity) e, launch);
                e.m_20256_(launch);
                e.f_19864_ = true;
            }
        }
        for (int cx = v.site.x0 >> 4; cx <= v.site.x1 >> 4; cx++) {
            for (int cz = v.site.z0 >> 4; cz <= v.site.z1 >> 4; cz++) {
                RuinChests.wiped(level.m_7726_().m_7131_(cx, cz), v.site.y);
            }
        }
        Vec3 door = spot(v.site, 0.0, 1.0, 1.0);
        PieceSounds.at(level, door.f_82479_, door.f_82480_, door.f_82481_, VaultSounds.SINKS, 2.2F, 0.8F);
        if (late) {
            dust(level, v, new double[] {0, 1.2, 1.4}, "minecraft:stone", 60, 1.9, 1.2);
            shake(level, v, new double[] {0, 1.0, 1.0}, 2.2, 16, 26.0);
            for (ServerPlayer p : visitors(level, v)) {
                PieceNetwork.sendTo(p, new S2CVault(S2CVault.CLOCK, v.look, 0, 0, List.of(), List.of()));
            }
        }
        saved(level).m_77762_();
        sleep(v);
        AWAKE.remove(v);
    }

    /** Where the {@code k}-th of those thrown out leaves its door: right before it, or where they would be carried to if there is no room. */
    private static Vec3 mouth(ServerLevel level, Vault v, int k) {
        for (int i = 0; i < 9; i++) {
            int n = k + i;
            Vec3 at = spot(v.site, (n % 3 - 1) * 1.3, 0.0, 1.8 + n / 3 % 3 * 1.2);
            BlockPos feet = BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_);
            if (stands(level, feet)) {
                return new Vec3(at.f_82479_, feet.m_123342_() + 0.1, at.f_82481_);
            }
        }
        return out(level, v, k);
    }

    /** Where the {@code k}-th of those carried out is set down before the door: on firm ground, with room to stand. */
    private static Vec3 out(ServerLevel level, Vault v, int k) {
        for (int i = 0; i < 24; i++) {
            int n = k + i;
            Vec3 at = spot(v.site, (n % 5 - 2) * 1.5, 0.0, 6.0 + n / 5 % 5 * 1.5);
            for (int up = 0; up <= 8; up = up > 0 ? -up : 1 - up) {
                BlockPos feet = BlockPos.m_274561_(at.f_82479_, at.f_82480_ + up, at.f_82481_);
                if (stands(level, feet)) {
                    return new Vec3(feet.m_123341_() + 0.5, feet.m_123342_(), feet.m_123343_() + 0.5);
                }
                if (up == -8) {
                    break;
                }
            }
        }
        return spot(v.site, 0.0, 0.0, 6.0);
    }

    private static boolean stands(ServerLevel level, BlockPos feet) {
        BlockPos under = feet.m_7495_();
        BlockPos head = new BlockPos(feet.m_123341_(), feet.m_123342_() + 1, feet.m_123343_());
        BlockState floor = level.m_8055_(under);
        return floor.m_60783_(level, under, net.minecraft.core.Direction.UP) && floor.m_60819_().m_76178_() && clear(level, feet) && clear(level, head);
    }

    private static boolean clear(ServerLevel level, BlockPos at) {
        BlockState is = level.m_8055_(at);
        return is.m_60812_(level, at).m_83281_() && is.m_60819_().m_76178_();
    }

    private static void lay(ServerLevel level, Vault v, Scene.Block b) {
        BlockPos at = block(v.site, b.x(), b.y(), b.z());
        BlockState to = b.state().isEmpty() ? Blocks.f_50016_.m_49966_() : RuinServer.state(b.state()).m_60717_(RuinServer.turned(v.site.turn + b.turn() & 3));
        if (level.m_8055_(at) != to) {
            Seals.within(() -> level.m_7731_(at, to, QUIET));
        }
    }

    private static void clear(ServerLevel level, Vault v, List<int[]> all) {
        for (int[] at : all) {
            lay(level, v, new Scene.Block(at[0], at[1], at[2], "", 0));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ its things
    /** Every thing there is to be seen of it in its place, and no other. */
    private static void show(ServerLevel level, Vault v, long now) {
        List<Scene.Thing> all = new ArrayList<>(Scene.things(v.state, v.site.turn, v.struck));
        v.until.values().removeIf(t -> now >= t);
        v.from.values().removeIf(t -> now >= t);
        all.removeIf(t -> v.from.containsKey(t.name()) || now >= v.dims && Scene.dims(t.name(), v.state.stage));
        Set<String> names = new HashSet<>();
        for (Scene.Thing t : all) {
            names.add(t.name());
            VaultPiece p = v.pieces.get(t.name());
            if (p == null || p.m_213877_()) {
                Vec3 at = spot(v.site, t.at()[0], t.at()[1], t.at()[2]);
                p = VaultPiece.of(level, t.kind(), t.which(), v.look, t.quarters(), t.state(), at.f_82479_, at.f_82480_, at.f_82481_);
                if (p == null) {
                    continue;
                }
                p.points(t.points());
                level.m_7967_(p);
                v.pieces.put(t.name(), p);
            } else {
                p.state(t.state());
                p.points(t.points());
            }
        }
        v.pieces.entrySet().removeIf(e -> {
            if (names.contains(e.getKey()) || v.until.containsKey(e.getKey())) {
                return false;
            }
            e.getValue().m_146870_();
            return true;
        });
    }

    /** Whoever is deeper in it than it is open is set back; whoever falls through an open eye falls softly; whoever kneels in the light of an emptied vault is carried out. */
    private static void keep(ServerLevel level, Vault v, ServerPlayer p) {
        double[] at = own(v, p);
        int part = VaultPlan.part(at[0], at[1] + 0.2, at[2]);
        if (part == VaultPlan.OUTSIDE) {
            return;
        }
        int open = VaultPlan.open(v.state.stage);
        if (part > open && !p.m_7500_()) {
            double[] to = VaultPlan.back(v.state.stage);
            Vec3 back = spot(v.site, to[0] - 0.5, to[1], to[2] - 0.5);
            p.m_6021_(back.f_82479_, back.f_82480_, back.f_82481_);
            p.f_19789_ = 0.0F;
            Say.hint(p, Say.Look.NOTE, "The vault is not open that far.");
            return;
        }
        double off = VaultPlan.away(at[0], at[2]);
        if (off < VaultPlan.EYE + 0.4 && at[1] < 4.0 && at[1] > VaultPlan.HALL + 3.0 && !p.m_20096_() && !p.m_7500_()) {
            p.m_7292_(new MobEffectInstance(MobEffects.f_19591_, 14, 0, false, false, false));
        }
        if (v.state.stage == VaultState.OPEN && off < 2.6 && p.m_6144_() && p.m_20096_()) {
            int n = v.knelt.merge(p.m_20148_(), 1, Integer::sum);
            if (n == 1) {
                Say.hint(p, Say.Look.TREASURE, "The light takes hold of you.");
            }
            if (n >= 6) {
                v.knelt.remove(p.m_20148_());
                Vec3 out = spot(v.site, 0.0, 0.0, 6.0);
                p.m_8999_(level, out.f_82479_, out.f_82480_, out.f_82481_, yaw(v.site, 0.0, 1.0), 0.0F);
                PieceSounds.at(level, out.f_82479_, out.f_82480_ + 1.0, out.f_82481_, VaultSounds.DONE, 0.9F, 1.3F);
            }
        } else {
            v.knelt.remove(p.m_20148_());
        }
    }

    /** What the chamber that is on asks, told to whoever comes into it; the drum and the plates begin by themselves. */
    private static void attend(ServerLevel level, Vault v, List<ServerPlayer> here, long now) {
        int i = v.state.trial();
        if (i < 0) {
            return;
        }
        boolean anyone = false;
        for (ServerPlayer p : here) {
            if (!in(v, i, p)) {
                continue;
            }
            if (!anyone) {
                hint(level, v, i, p, now);
            }
            anyone = true;
            if (v.told.add(i + " " + p.m_20148_())) {
                Trial t = v.state.of(i);
                PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, VaultRules.TRIAL[i], t.label, t.task, ""));
                Ashore.event(p, "trial", 90);
            }
        }
        if (anyone && !v.attended && now >= v.busy) {
            if (v.state.of(i) == Trial.BELLS) {
                play(level, v, i, now + 30L);
            } else if (v.state.of(i) == Trial.STONES) {
                path(level, v, i, now + 30L);
            }
        }
        v.attended = anyone;
    }

    private static void sound(ServerLevel level, Vault v, double[] at, String name, double volume, double pitch) {
        Vec3 p = spot(v.site, at[0], at[1], at[2]);
        PieceSounds.at(level, p.f_82479_, p.f_82480_ + 0.5, p.f_82481_, name, (float) volume, (float) pitch);
    }

    private static void dust(ServerLevel level, Vault v, double[] at, String of, int many, double wide, double high) {
        Vec3 p = spot(v.site, at[0], at[1], at[2]);
        level.m_8767_(new BlockParticleOption(ParticleTypes.f_123794_, RuinServer.state(of)), p.f_82479_, p.f_82480_, p.f_82481_, many, wide, high, wide, 0.06);
    }

    // ------------------------------------------------------------------------------------------------------------------ touched
    /** {@code p} has laid a hand on {@code piece}, or struck it. */
    public static void touched(ServerPlayer p, VaultPiece piece) {
        if (!(p.m_9236_() instanceof ServerLevel level) || p.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        for (Stone s : STONES.values()) {
            if (s.piece == piece) {
                take(level, s, p, now);
                return;
            }
        }
        for (Vault v : AWAKE) {
            if (!v.blocks.isEmpty()) {
                continue; // it is still being set right
            }
            for (Map.Entry<String, VaultPiece> one : List.copyOf(v.pieces.entrySet())) {
                if (one.getValue() == piece) {
                    touch(level, v, one.getKey(), piece, p, now);
                    return;
                }
            }
        }
    }

    private static void touch(ServerLevel level, Vault v, String name, VaultPiece piece, ServerPlayer p, long now) {
        if (name.equals("seal")) {
            seal(level, v, p, now);
        } else if (name.equals("crown")) {
            share(level, v, p);
        } else if (name.startsWith("room ") && !v.held.still(p.m_20148_(), name, now) && now >= v.busy) {
            int i = name.charAt(5) - '0';
            if (i == v.state.trial() && !name.endsWith("ray")) {
                trial(level, v, i, piece.which(), p, now);
            }
        }
    }

    /** A hand on the round door: the relic held in it goes in if the door asks for that one; without one, what is written there. */
    private static void seal(ServerLevel level, Vault v, ServerPlayer p, long now) {
        if (v.state.stage != VaultState.SEALED || now < v.busy) {
            return;
        }
        if (v.state.mending || !v.blocks.isEmpty()) {
            Say.hint(p, Say.Look.TREASURE, "The stone is still settling. It takes nothing yet.");
            return;
        }
        long shut = p.m_7500_() ? 0L : v.state.resting(now);
        if (shut > 0L) {
            Say.hint(p, Say.Look.TREASURE, "Its time ran out on whoever was here last. Its door takes no relic for another " + Shares.told(shut) + ".");
            return;
        }
        long rests = Payouts.left(level, p.m_20148_(), paid(v));
        if (rests > 0L) {
            Say.hint(p, Say.Look.TREASURE, "You have had your share of this vault. Its door takes no relic from you for another " + Shares.told(rests) + ".");
            return;
        }
        // only a relic that is held up to it: what lies in the pack stays there, and one the door does not ask for changes nothing
        for (InteractionHand hand : new InteractionHand[] {InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND}) {
            ItemStack stack = p.m_21120_(hand);
            if (!(stack.m_41720_() instanceof RelicItem relic)) {
                continue;
            }
            if (v.state.hollow(relic.relic) < 0) {
                boolean in = List.of(Relic.asked(v.state.seed)).contains(relic.relic);
                Say.hint(p, Say.Look.TREASURE, in ? relic.relic.label + " is in its place already." : "No hollow of this door is made for " + relic.relic.label + ".");
                sound(level, v, new double[] {0, VaultPlan.SEAL_Y, 0}, VaultSounds.SET, 0.6, 0.6);
                return;
            }
            boolean last = v.state.set(relic.relic);
            if (!p.m_7500_()) {
                stack.m_41774_(1);
            }
            v.state.helped.add(p.m_20148_());
            saved(level).m_77762_();
            double[] at = {0, VaultPlan.SEAL_Y, 0};
            sound(level, v, at, VaultSounds.SET, 1.2, 1.0);
            dust(level, v, at, "minecraft:stone", 14, 0.7, 0.7);
            v.busy = now + 12L;
            if (last) {
                v.state.begun = now + 14L + Show.TURNS + Show.SINKS;
                saved(level).m_77762_();
                opens(level, v, now + 14L);
            } else {
                Say.to(p, Say.Look.TREASURE, relic.relic.label, "is in its place, " + VaultRules.left(Relic.ASKED - Integer.bitCount(v.state.relics)));
                show(level, v, now);
            }
            return;
        }
        List<S2CVault.Home> homes = new ArrayList<>();
        Relic[] asked = Relic.asked(v.state.seed);
        for (Relic r : asked) {
            List<RuinServer.Standing> known = RuinServer.homes(p, r);
            known.sort(java.util.Comparator.comparing((RuinServer.Standing s) -> rests(level, p, s.site().seed)).thenComparingDouble(s -> s.site().away(p.m_20185_(), p.m_20189_())));
            for (RuinServer.Standing s : known.subList(0, Math.min(VaultRules.HOMES, known.size()))) {
                homes.add(new S2CVault.Home(r.ordinal(), s.site().find.ordinal(), (int) Math.floor(s.site().midX()), (int) Math.floor(s.site().midZ()), s.island(), !rests(level, p, s.site().seed)));
            }
        }
        PieceNetwork.sendTo(p, new S2CVault(S2CVault.SEAL, v.look, v.state.relics, Show.asks(v.state.seed), List.of(), homes));
    }

    /** The last relic is in: the rings turn against each other, the stone goes down, the blocks behind it with it. */
    private static void opens(ServerLevel level, Vault v, long at) {
        VaultPiece stone = v.pieces.get("seal");
        v.until.put("seal", at + Show.TURNS + Show.SINKS + 4L);
        if (stone != null) {
            stone.state((1 << Relic.ASKED) - 1);
        }
        v.from.put("day 0", at + Show.TURNS + 20L);
        double[] mid = {0, VaultPlan.SEAL_Y, 0};
        v.later(at, () -> {
            if (stone != null) {
                stone.state((1 << Relic.ASKED) - 1 | Show.OPENS);
            }
            sound(level, v, mid, VaultSounds.RINGS, 2.0, 1.0);
        });
        v.later(at + Show.TURNS, () -> {
            sound(level, v, mid, VaultSounds.SINKS, 2.2, 1.0);
            shake(level, v, mid, 1.1, Show.SINKS, 26.0);
        });
        List<List<int[]>> rows = Scene.rows();
        for (int k = 0; k < rows.size(); k++) {
            List<int[]> row = rows.get(k);
            v.later(at + Show.TURNS + 10L + (Show.SINKS - 14L) * k / rows.size(), () -> {
                clear(level, v, row);
                dust(level, v, new double[] {0, 0.1, 0.6}, "minecraft:stone", 26, 1.9, 0.1);
            });
        }
        v.later(at + Show.TURNS + Show.SINKS, () -> {
            shake(level, v, mid, 2.0, 12, 26.0);
            for (ServerPlayer p : visitors(level, v)) {
                PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, "THE DOOR IS OPEN", v.site.find.label, "Three trials lie between you and what sleeps below. It gives you twenty minutes.", ""));
            }
        });
    }

    private static void shake(ServerLevel level, Vault v, double[] at, double strength, int ticks, double reach) {
        Vec3 p = spot(v.site, at[0], at[1], at[2]);
        BossServer.shake(level, p.f_82479_, p.f_82480_, p.f_82481_, strength, ticks, reach);
    }

    // ------------------------------------------------------------------------------------------------------------------ /hp op solve
    /** How near a vault is one of those whose puzzles an operator has done (blocks from its walls). */
    private static final double SOLVED = 48.0;

    /** Every puzzle of the vaults near {@code p} does itself, one after another as each way opens: the sealed door, the trials. How many there are. */
    static int solve(ServerPlayer p) {
        int n = 0;
        for (Vault v : AWAKE) {
            if (p.m_9236_().m_46472_() == Level.f_46428_ && v.site.away(p.m_20185_(), p.m_20189_()) < SOLVED && v.state.puzzles() > 0) {
                v.solving = true;
                v.state.helped.add(p.m_20148_());
                n += v.state.puzzles();
            }
        }
        return n;
    }

    /** The next one, once all that is under way in the vault has come to its end. */
    private static void solves(ServerLevel level, Vault v, long now) {
        if (now < v.busy || !v.blocks.isEmpty() || !v.due.isEmpty()) {
            return;
        }
        int i = v.state.trial();
        boolean door = v.state.stage == VaultState.SEALED;
        if (!v.state.solve()) {
            v.solving = false;
            return;
        }
        saved(level).m_77762_();
        if (door) {
            v.busy = now + 12L;
            sound(level, v, new double[] {0, VaultPlan.SEAL_Y, 0}, VaultSounds.SET, 1.2, 1.0);
            opens(level, v, now + 14L);
            return;
        }
        if (v.state.of(i) == Trial.FIRES) {
            Scene.fires(i, v.state.done[i][0]).forEach(b -> lay(level, v, b));
        } else if (v.state.of(i) == Trial.STONES) {
            for (int plate : Trials.Stones.path(v.state.roll)) {
                lay(level, v, Scene.plate(i, v.look, plate, true).get(0));
            }
        }
        done(level, v, i, now + 24L);
        show(level, v, now);
    }

    // ------------------------------------------------------------------------------------------------------------------ the trials
    private static void trial(ServerLevel level, Vault v, int i, int what, ServerPlayer p, long now) {
        Trial of = v.state.of(i);
        Trials.Did did = v.state.touch(i, what);
        if (did == Trials.Did.NOTHING) {
            return;
        }
        v.state.helped.add(p.m_20148_());
        saved(level).m_77762_();
        switch (of) {
            case KINGS -> {
                v.busy = now + 10L;
                sound(level, v, Scene.room(i, Trials.Kings.AT[what][0], 1, Trials.Kings.AT[what][1]), VaultSounds.KING, 1.0, 1.0);
            }
            case BELLS -> {
                v.struck[what]++;
                sound(level, v, Scene.room(i, Trials.Bells.AT[what][0], 3, Trials.Bells.AT[what][1]), VaultSounds.BELL, 1.4, Trials.Bells.PITCH[what]);
            }
            case FIRES -> {
                Scene.fires(i, v.state.done[i][0]).forEach(b -> lay(level, v, b));
                double[] at = Scene.room(i, Trials.Fires.at(what)[0], 1, Trials.Fires.at(what)[1]);
                sound(level, v, at, VaultSounds.FIRE, 0.9, 1.0);
            }
            case MIRRORS -> {
                v.busy = now + 5L;
                int[] node = Trials.Mirrors.of(v.state.roll).mirrors;
                int[] at = Trials.Mirrors.at(node[what] % Trials.Mirrors.N, node[what] / Trials.Mirrors.N);
                sound(level, v, Scene.room(i, at[0], 1, at[1]), VaultSounds.MIRROR, 0.9, 1.0);
            }
            default -> {
                // the plates are walked on, not touched (plates)
            }
        }
        if (did == Trials.Did.DONE) {
            done(level, v, i, now + (of == Trial.KINGS ? 24L : 14L));
        }
        show(level, v, now);
        if (did == Trials.Did.WRONG) {
            sound(level, v, Scene.room(i, 0, 2, -9), VaultSounds.WRONG, 1.2, 1.0);
            play(level, v, i, now + 40L);
        } else if (did == Trials.Did.MORE) {
            sound(level, v, Scene.room(i, 0, 2, -9), VaultSounds.PLATE, 1.2, 1.2);
            play(level, v, i, now + 44L);
        }
    }

    /** The drum plays the round's melody, a bell to each beat. */
    private static void play(ServerLevel level, Vault v, int i, long at) {
        int[] notes = Trials.Bells.melody(v.state.roll, v.state.done[i][0]);
        v.busy = at + notes.length * (long) Trials.Bells.BEAT + 4L;
        for (int k = 0; k < notes.length; k++) {
            int bell = notes[k];
            long when = at + k * (long) Trials.Bells.BEAT;
            v.later(when, () -> {
                v.struck[bell]++;
                sound(level, v, Scene.room(i, Trials.Bells.AT[bell][0], 3, Trials.Bells.AT[bell][1]), VaultSounds.BELL, 1.1, Trials.Bells.PITCH[bell]);
                show(level, v, when);
            });
        }
    }

    /** The way over the plates, each of them alight for a moment, one after another. */
    private static void path(ServerLevel level, Vault v, int i, long at) {
        int[] way = Trials.Stones.path(v.state.roll);
        v.busy = at + way.length * (long) VaultRules.STEP + 14L;
        for (int k = 0; k < way.length; k++) {
            int plate = way[k];
            v.later(at + k * (long) VaultRules.STEP, () -> {
                lay(level, v, Scene.plate(i, v.look, plate, true).get(0));
                sound(level, v, middle(i, plate), VaultSounds.PLATE, 0.8, 1.15);
            });
            v.later(at + k * (long) VaultRules.STEP + 12L, () -> lay(level, v, Scene.plate(i, v.look, plate, Scene.bears(way, v.state.done[i][0], plate)).get(0)));
        }
    }

    private static double[] middle(int i, int plate) {
        double[] m = Scene.middle(plate);
        return Scene.room(i, m[0], m[1], m[2]);
    }

    /** Whoever sets foot on a plate: one of the way bears and glows; any other lets go, and the way is dark again. */
    private static void plates(ServerLevel level, Vault v, int i, long now) {
        for (ServerPlayer p : visitors(level, v)) {
            double[] at = inRoom(v, i, p);
            int plate = p.m_20096_() && at[1] > -0.4 && at[1] < 0.4 && !p.m_7500_() ? Trials.Stones.plate((int) Math.floor(at[0] + 0.5), (int) Math.floor(at[2] + 0.5)) : -1;
            Integer was = v.plate.put(p.m_20148_(), plate);
            if (plate < 0 || was != null && was == plate || i != v.state.trial()) {
                continue;
            }
            int lit = v.state.done[i][0];
            Trials.Did did = v.state.touch(i, plate);
            if (did == Trials.Did.NOTHING) {
                continue;
            }
            saved(level).m_77762_();
            v.state.helped.add(p.m_20148_());
            int[] way = Trials.Stones.path(v.state.roll);
            if (did == Trials.Did.WRONG) {
                for (int k = 0; k < lit; k++) {
                    lay(level, v, Scene.plate(i, v.look, way[k], false).get(0));
                }
                lets(level, v, i, plate, now);
                path(level, v, i, now + 90L);
            } else {
                lay(level, v, Scene.plate(i, v.look, plate, true).get(0));
                sound(level, v, middle(i, plate), VaultSounds.PLATE, 1.1, 0.9 + 0.05 * lit);
                if (did == Trials.Did.DONE) {
                    done(level, v, i, now + 12L);
                }
            }
        }
    }

    /** A plate lets go, whoever stands on it with it; after a while another lies in its place. */
    private static void lets(ServerLevel level, Vault v, int i, int plate, long now) {
        double[] m = middle(i, plate);
        List<Scene.Block> laid = Scene.plate(i, v.look, plate, false);
        for (Scene.Block b : laid) {
            lay(level, v, new Scene.Block(b.x(), b.y(), b.z(), "", 0));
        }
        Vec3 at = spot(v.site, m[0], m[1], m[2]);
        VaultPiece falls = VaultPiece.of(level, Show.Kind.PLATE, (plate % Trials.Stones.COLUMNS + plate / Trials.Stones.COLUMNS) & 1, v.look, v.site.turn + VaultPlan.quarter(i) & 3, 0, at.f_82479_, at.f_82480_, at.f_82481_);
        if (falls != null) {
            level.m_7967_(falls);
        }
        sound(level, v, m, VaultSounds.FALLS, 1.3, 1.0);
        dust(level, v, m, laid.get(1).state(), 30, 1.2, 0.2);
        back(level, v, i, laid, now + 70L);
    }

    private static void back(ServerLevel level, Vault v, int i, List<Scene.Block> laid, long at) {
        v.later(at, () -> {
            // not into anybody
            for (ServerPlayer p : visitors(level, v)) {
                double[] is = inRoom(v, i, p);
                double[] m = Scene.inRoom(i, laid.get(0).x(), laid.get(0).y(), laid.get(0).z());
                if (Math.abs(is[0] - m[0]) < 2.0 && Math.abs(is[2] - m[2]) < 2.0 && is[1] > -3.2 && is[1] < 0.0) {
                    back(level, v, i, laid, at + 20L);
                    return;
                }
            }
            laid.forEach(b -> lay(level, v, b));
        });
    }

    /** Trial {@code i} is over: its crystal wakes, its light goes out to the eye, and the eye opens ring after ring. */
    private static void done(ServerLevel level, Vault v, int i, long at) {
        saved(level).m_77762_();
        long light = at + 14L;
        long eye = light + 34L;
        List<List<int[]>> rings = VaultPlan.opening(i);
        long end = eye + rings.size() * (long) RING;
        v.from.put("crystal " + i, light);
        v.from.put("day " + (i + 1), eye + 22L);
        if (i == 2) {
            v.dims = eye - 6L; // the last way opens in the dark
        }
        double[] window = Scene.room(i, 0, 4, -VaultPlan.DEEP);
        double[] mid = {0, VaultPlan.LEVEL[i], VaultPlan.CZ};
        for (ServerPlayer p : v.solving ? List.<ServerPlayer>of() : visitors(level, v)) {
            Quests.post(p, Deed.TRIAL, v.state.of(i).name().toLowerCase(java.util.Locale.ROOT), 1);
        }
        v.later(at, () -> {
            Scene.window(i, v.look).forEach(b -> lay(level, v, b));
            sound(level, v, window, VaultSounds.DONE, 2.0, 1.0);
        });
        v.later(eye, () -> {
            sound(level, v, mid, VaultSounds.EYE, 2.6, 1.0);
            shake(level, v, mid, 1.2, (int) (end - eye), 34.0);
            for (ServerPlayer p : visitors(level, v)) {
                PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, VaultRules.EYE[i], i < 2 ? "The way goes on down" : "The way to the guardian is open",
                    i < 2 ? "Take the stair, or step into the light: it carries you." : "Take the stair, or step off the edge: the fall is a soft one.", ""));
            }
        });
        for (int k = 0; k < rings.size(); k++) {
            List<int[]> ring = rings.get(k);
            v.later(eye + k * (long) RING, () -> {
                clear(level, v, ring);
                int[] one = ring.get(ring.size() / 2);
                dust(level, v, new double[] {one[0], one[1], one[2]}, "minecraft:stone", 12, 0.8, 0.3);
            });
        }
        if (i == 2) {
            rows(level, v, VaultPlan.gate(), end, new double[] {0, VaultPlan.LEVEL[2] + 1, VaultPlan.CZ - 13});
        }
    }

    /** A door of rows goes up into the wall, the highest row first. */
    private static void rows(ServerLevel level, Vault v, List<List<int[]>> rows, long at, double[] where) {
        v.later(at, () -> sound(level, v, where, VaultSounds.GATE, 1.6, 1.0));
        for (int k = 0; k < rows.size(); k++) {
            List<int[]> row = rows.get(k);
            v.later(at + 8L + 10L * k, () -> clear(level, v, row));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the blocks one touches
    /** The drum, the fires, the table with the words. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void uses(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(p.m_9236_() instanceof ServerLevel level) || AWAKE.isEmpty()) {
            return;
        }
        Vault v = at(level, event.getPos());
        if (v == null || !v.blocks.isEmpty()) {
            return;
        }
        double[] own = Scene.back(v.site, event.getPos().m_123341_() + 0.5, event.getPos().m_123342_(), event.getPos().m_123343_() + 0.5);
        for (int i = 0; i < 3; i++) {
            double[] in = Scene.inRoom(i, own[0], own[1], own[2]);
            int x = (int) Math.round(in[0]);
            int y = (int) Math.round(in[1]);
            int z = (int) Math.round(in[2]);
            if (Math.abs(x) > VaultPlan.ROOM || z > 0 || z < -VaultPlan.DEEP || y < 0 || y > VaultPlan.HIGH) {
                continue;
            }
            boolean mine = switch (v.state.of(i)) {
                case KINGS -> x == 0 && y <= 1 && z == -9;
                case BELLS -> x == Trials.Bells.DRUM[0] && y <= 1 && z == Trials.Bells.DRUM[1];
                case FIRES -> fire(x, z) >= 0 && y <= 1;
                default -> false;
            };
            if (!mine) {
                return;
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getHand() != InteractionHand.MAIN_HAND) {
                return;
            }
            long now = level.m_46467_();
            if (v.state.of(i) == Trial.KINGS) {
                PieceNetwork.sendTo(p, new S2CVault(S2CVault.WORDS, v.look, 0, 0, Trials.Kings.words(v.state.roll, v.site.turn + VaultPlan.quarter(i) & 3), List.of()));
            } else if (i == v.state.trial() && !v.held.still(p.m_20148_(), "room " + i + " " + x + " " + z, now) && now >= v.busy) {
                if (v.state.of(i) == Trial.BELLS) {
                    v.state.done[i][1] = 0; // heard again, it is played from its beginning
                    play(level, v, i, now + 6L);
                } else {
                    trial(level, v, i, fire(x, z), p, now);
                }
            }
            return;
        }
    }

    private static int fire(int x, int z) {
        for (int k = 0; k < 9; k++) {
            int[] at = Trials.Fires.at(k);
            if (at[0] == x && at[1] == z) {
                return k;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------------------------------------------------------ its walls
    /** The vault whose stone (pos) is, if one that is awake holds it. */
    private static Vault at(ServerLevel level, BlockPos pos) {
        if (level.m_46472_() != Level.f_46428_) {
            return null;
        }
        for (Vault v : AWAKE) {
            if (v.site.away(pos.m_123341_() + 0.5, pos.m_123343_() + 0.5) < 2.0) {
                double[] own = Scene.back(v.site, pos.m_123341_() + 0.5, pos.m_123342_(), pos.m_123343_() + 0.5);
                if (VaultPlan.holds((int) Math.round(own[0]), (int) Math.round(own[1]), (int) Math.round(own[2]))) {
                    return v;
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void broken(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && Seals.refuses(level, event.getPos())) {
            event.setCanceled(true);
            told(event.getPlayer(), level.m_46467_());
        }
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        Entity by = event.getEntity();
        if (event.getLevel() instanceof ServerLevel level && Seals.holds(level, event.getPos())) {
            event.setCanceled(true);
            if (by instanceof Player p) {
                told(p, level.m_46467_());
            }
        }
    }

    private static boolean pours(String item) {
        return item.endsWith("_bucket") && !item.endsWith("milk_bucket");
    }

    /** Nothing is poured out in a vault either. */
    @SubscribeEvent
    public static void poured(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer p && p.m_9236_() instanceof ServerLevel level
            && pours(p.m_21120_(event.getHand()).m_41720_().m_5524_()) && Seals.holds(level, p.m_20183_())) {
            event.setCanceled(true);
            told(p, level.m_46467_());
        }
    }

    @SubscribeEvent
    public static void blown(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) {
            event.getAffectedBlocks().removeIf(pos -> Seals.holds(level, pos));
        }
    }

    private static void told(Player by, long now) {
        if (by instanceof ServerPlayer p) {
            Long last = WARNED.get(p.m_20148_());
            if (last == null || now - last > TOLD || now < last) {
                WARNED.put(p.m_20148_(), now);
                Say.to(p, Say.Look.NOTE, "", "The stone of a vault holds: nothing is broken or built here.");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the guardian
    /** On its knee in its hall from when the last trial is on, until it has fallen. */
    private static void guardian(ServerLevel level, Vault v) {
        if (v.guardian != null && v.guardian.m_213877_()) {
            v.guardian = null;
        }
        if (v.guardian != null || v.state.stage < 3 || v.state.stage == VaultState.OPEN || !v.blocks.isEmpty()) {
            return;
        }
        Guardian g = PieceEntities.VAULT_GUARDIAN.get().m_20615_(level);
        if (g == null) {
            return;
        }
        g.setup(v.look, spot(v.site, 0, VaultPlan.HALL, VaultPlan.CZ), yaw(v.site, 0, -1), Seas.worth(Math.hypot(v.site.x, v.site.z)));
        level.m_7967_(g);
        v.guardian = g;
    }

    private static Vault of(Guardian g) {
        for (Vault v : AWAKE) {
            if (v.guardian == g) {
                return v;
            }
        }
        return null;
    }

    /** What is heard of a move as it begins. */
    public static void guardianBegins(Guardian g, Colossus.Move move) {
        String name = switch (move) {
            case WAKES -> VaultSounds.WAKES;
            case SWEEP -> VaultSounds.SWEEP;
            case GAZE -> VaultSounds.GAZE;
            case HURL -> VaultSounds.HURL;
            case BROKEN -> VaultSounds.KNEELS;
            case FALLS -> VaultSounds.ENDS;
            default -> null;
        };
        if (name != null) {
            PieceSounds.at(g.m_9236_(), g.m_20185_(), g.m_20186_() + 4.0, g.m_20189_(), name, 3.0F, 1.0F);
        }
        if (move == Colossus.Move.BROKEN && g.m_9236_() instanceof ServerLevel level) {
            BossServer.shake(level, g.m_20185_(), g.m_20186_(), g.m_20189_(), 1.8, 16, 32.0);
        }
    }

    public static void guardianSteps(Guardian g) {
        PieceSounds.at(g.m_9236_(), g.m_20185_(), g.m_20186_(), g.m_20189_(), VaultSounds.STEP, 1.8F, 0.95F + 0.1F * g.m_217043_().m_188501_());
        if (g.m_9236_() instanceof ServerLevel level) {
            BossServer.shake(level, g.m_20185_(), g.m_20186_(), g.m_20189_(), 0.45, 5, 18.0);
        }
    }

    public static void guardianWakes(Guardian g, ServerLevel level) {
        BossServer.intro(level, g, Guardian.NAME[g.kind()], Guardian.TITLE[g.kind()], Colossus.Move.WAKES.ticks);
        Vault v = of(g);
        if (v != null) {
            visitors(level, v).forEach(p -> Ashore.event(p, "guardian", 30));
        }
    }

    public static void guardianRoars(Guardian g, ServerLevel level) {
        PieceSounds.at(level, g.m_20185_(), g.m_20186_() + 8.0, g.m_20189_(), VaultSounds.ROAR, 4.0F, 1.0F);
        BossServer.shake(level, g.m_20185_(), g.m_20186_(), g.m_20189_(), 2.2, 26, 36.0);
    }

    /** {@code e} struck by it: thrown {@code launch}; {@code weight} 0 to 2, how hard. */
    public static void guardianHits(Guardian g, LivingEntity e, float damage, int weight, Vec3 launch) {
        e.f_19802_ = 0;
        if (e.m_6469_(g.m_269291_().m_269333_(g), damage)) {
            Impact.hit(g, e, StyleCombat.spec(weight == 0 ? Hit.Weight.MEDIUM : Hit.Weight.HEAVY, launch));
        }
    }

    /** A blow of its into the floor at {@code at}. */
    public static void guardianStrikes(Guardian g, ServerLevel level, Vec3 at, double strength) {
        PieceSounds.at(level, at.f_82479_, at.f_82480_, at.f_82481_, g.move() == Colossus.Move.HURL ? VaultSounds.LANDS : VaultSounds.SLAM, 3.2F, g.move() == Colossus.Move.STOMP ? 1.12F : 1.0F);
        BossServer.shake(level, at.f_82479_, at.f_82480_, at.f_82481_, strength, 14, 32.0);
        BlockState floor = level.m_8055_(BlockPos.m_274561_(at.f_82479_, at.f_82480_ - 0.6, at.f_82481_));
        if (!floor.m_60795_()) {
            level.m_8767_(new BlockParticleOption(ParticleTypes.f_123794_, floor), at.f_82479_, at.f_82480_ + 0.2, at.f_82481_, 90, 1.8, 0.4, 1.8, 0.2);
        }
    }

    /** It has fallen: everything is open, and everyone who had a hand in it has a share of what it guarded. */
    public static void guardianFalls(ServerLevel level, Guardian g) {
        Vault v = of(g);
        if (v == null) {
            return;
        }
        long now = level.m_46467_();
        v.state.stage = VaultState.OPEN;
        v.state.fell = now;
        v.state.helped.addAll(g.shares().fought());
        saved(level).m_77762_();
        v.from.put("crown", now + 30L);
        rows(level, v, VaultPlan.hoard(), now + Colossus.Move.FALLS.ticks - 10L, new double[] {0, VaultPlan.HALL + 1, VaultPlan.CZ + VaultPlan.HALF});
        for (UUID id : v.state.helped) {
            ServerPlayer p = level.m_7654_().m_6846_().m_11259_(id);
            if (p != null) {
                Quests.post(p, Deed.VAULT, v.site.find.key(), 1);
                double part = Payouts.left(level, id, paid(v)) > 0L ? Shares.AGAIN : 1.0;
                ProgressServer.award(p, ProgressConfig.get().xp("legend") * VaultRules.WORTH * Seas.worth(Math.hypot(v.site.x, v.site.z)) * part, "a guardian beaten");
            }
        }
        for (ServerPlayer p : visitors(level, v)) {
            Ashore.event(p, "felled", Colossus.Move.FALLS.ticks + 40);
            Say.to(p, Say.Look.BOSS, Guardian.NAME[g.kind()], "is rubble. What it guarded lies open behind it");
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ what it kept
    /** The name {@code v} pays under (server/Payouts). */
    private static String paid(Vault v) {
        return "vault:" + v.site.seed;
    }

    /** A hand on the crown: a share for everyone who had a hand in the vault, once. */
    private static void share(ServerLevel level, Vault v, ServerPlayer p) {
        UUID id = p.m_20148_();
        if (!v.state.helped.contains(id)) {
            Say.hint(p, Say.Look.TREASURE, "It is for those who opened the vault.");
            return;
        }
        long left = Payouts.left(level, id, paid(v));
        if (left > 0L || !v.state.paid.add(id)) {
            Say.hint(p, Say.Look.TREASURE, "You have had your share of this vault. It holds another for you " + (left > 0L ? "in " + Shares.told(left) : "once it has sealed itself") + ".");
            return;
        }
        saved(level).m_77762_();
        pays(level, v, p);
    }

    /** {@code p}'s share of what it guarded. */
    private static void pays(ServerLevel level, Vault v, ServerPlayer p) {
        UUID id = p.m_20148_();
        boolean first = !Payouts.had(level, id, paid(v));
        Payouts.pay(level, id, paid(v));
        double worth = Seas.worth(Math.hypot(v.site.x, v.site.z));
        long hexes = Math.round(VaultRules.HEXES * worth);
        HexServer.hand(p, hexes);
        Katana blade = Shares.blade(first, level.m_213780_()::m_188503_) ? TreasureBlades.beast(level.m_213780_()::m_188503_) : null;
        if (blade != null) {
            give(p, new ItemStack(PieceItems.KATANAS.get(blade).get(), 1));
        }
        give(p, new ItemStack(PieceItems.MAGICAL_ROOT.get(), 1));
        StringBuilder jewels = new StringBuilder();
        for (com.hexhaki.piece.jewel.Jewel jewel : com.hexhaki.piece.jewel.JewelLoot.of(com.hexhaki.piece.fleet.ChestArt.MYTHICAL, level.m_213780_()::m_188503_)) {
            give(p, new ItemStack(PieceItems.JEWELS.get(jewel).get(), 1));
            jewels.append(", ").append(jewel.label);
        }
        com.hexhaki.piece.gun.Gun gun = com.hexhaki.piece.gun.GunLoot.found(com.hexhaki.piece.fleet.ChestArt.MYTHICAL, level.m_213780_()::m_188503_);
        if (gun != null) {
            give(p, new ItemStack(PieceItems.GUNS.get(gun).get(), 1));
            give(p, new ItemStack(PieceItems.BULLET.get(), com.hexhaki.piece.gun.GunLoot.bullets(level.m_213780_()::m_188503_)));
            jewels.append(", ").append(gun.title());
        }
        for (String find : com.hexhaki.piece.find.FindRules.found(com.hexhaki.piece.ancient.AncientGun.Lair.VAULT, level.m_213780_()::m_188503_)) {
            ItemStack one = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(net.minecraft.resources.ResourceLocation.m_214293_("hexhaki", find)), 1);
            jewels.append(", ").append(one.m_41786_().getString());
            give(p, one);
        }
        com.hexhaki.piece.ancient.AncientGun cannon = com.hexhaki.piece.ancient.AncientGun.found(com.hexhaki.piece.ancient.AncientGun.Lair.VAULT, level.m_213780_()::m_188503_);
        if (cannon != null) {
            give(p, new ItemStack(PieceItems.ANCIENTS.get(cannon).get(), 1));
            jewels.append(", ").append(cannon.titled());
        }
        if (com.hexhaki.piece.buster.BusterRules.found(com.hexhaki.piece.ancient.AncientGun.Lair.VAULT, level.m_213780_()::m_188503_)) {
            give(p, new ItemStack(PieceItems.GOLDEN_DEN_DEN.get(), 1));
            jewels.append(", a Golden Den Den Mushi");
        }
        ItemStack trove = TroveServer.seek(level, id, "vault:" + (v.look == 0 ? "sun" : v.look == 1 ? "dragon" : "deep"), 0);
        double[] at = {0, VaultPlan.HALL + 2, VaultPlan.CZ + VaultPlan.HALF + 12};
        sound(level, v, at, VaultSounds.CROWN, 1.6, 1.0);
        PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.LEGEND, "THE VAULT IS YOURS", v.site.find.label, String.format(java.util.Locale.ROOT, "%,d Hexes", hexes) + (blade == null ? "" : ", " + new ItemStack(PieceItems.KATANAS.get(blade).get(), 1).m_41786_().getString()) + jewels + ", a Magical Root",
            "The vault soon seals itself and carries everyone out"));
        if (!trove.m_41619_()) {
            TroveServer.finds(p, trove);
            give(p, trove);
        }
    }

    private static void give(ServerPlayer p, ItemStack stack) {
        if (!p.m_150109_().m_36054_(stack)) {
            p.m_36176_(stack, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the relics
    /** The name the relic of the find of {@code seed} is given under (server/Payouts): each player takes their own. */
    private static String relic(long seed) {
        return "relic:" + seed;
    }

    /** Whether somebody has begun on the vault of {@code seed}, or is owed a share of it. */
    static boolean begun(ServerLevel level, long seed) {
        VaultState state = saved(level).vaults.get(seed);
        return state != null && (state.relics != 0 || state.stage != VaultState.SEALED || state.round > 0 || !state.owed.isEmpty());
    }

    private static boolean rests(ServerLevel level, ServerPlayer p, long seed) {
        return Payouts.left(level, p.m_20148_(), relic(seed)) > 0L;
    }

    /** Those near {@code s} who have had its relic not long ago: for them its stone is bare. */
    private static List<UUID> had(ServerLevel level, Stone s) {
        List<UUID> out = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(p.m_20185_() - s.site.x, p.m_20189_() - s.site.z) < NEAR * 2.0 && rests(level, p, s.site.seed)) {
                out.add(p.m_20148_());
            }
        }
        return out;
    }

    /** A relic's stone set in its place once it is known where, and what lies on it. */
    private static void stone(ServerLevel level, Stone s, long now) {
        Saved saved = saved(level);
        if (s.piece != null && !s.piece.m_213877_()) {
            if (now % 20L == 0L) {
                s.piece.bare(had(level, s));
            }
            return;
        }
        BlockPos at = saved.stones.get(s.site.seed);
        if (at == null) {
            if (s.places == null) {
                OldWorld.Site site = s.site;
                s.places = RuinServer.aside(() -> Nook.of(site.find.carve(site.seed)), "a relic's place looked for");
            }
            if (!s.places.isDone() || !loaded(level, s.site)) {
                return;
            }
            at = place(level, s.site, s.places.join());
            if (at == null) {
                return;
            }
            saved.stones.put(s.site.seed, at);
            saved.m_77762_();
        }
        if (!RuinServer.ready(level, at.m_123341_() >> 4, at.m_123343_() >> 4)) {
            return;
        }
        s.piece = VaultPiece.of(level, Show.Kind.RELIC, s.relic.ordinal(), 0, s.site.turn, 0, at.m_123341_() + 0.5, at.m_123342_(), at.m_123343_() + 0.5);
        if (s.piece != null) {
            s.piece.bare(had(level, s));
            level.m_7967_(s.piece);
        }
    }

    /** The first of {@code places} that is free in the world as it is; else open ground before the find. */
    private static BlockPos place(ServerLevel level, OldWorld.Site s, List<int[]> places) {
        if (places != null) {
            for (int[] p : places) {
                BlockPos at = block(s, p[0], p[1], p[2]);
                for (int dy : new int[] {0, 1, -1}) {
                    if (free(level, at.m_7918_(0, dy, 0))) {
                        return at.m_7918_(0, dy, 0);
                    }
                }
            }
        }
        for (double before = -2.0; before < 12.0; before += 1.0) {
            double[] f = s.front(before);
            int x = (int) Math.floor(f[0]);
            int z = (int) Math.floor(f[1]);
            if (RuinServer.ready(level, x >> 4, z >> 4)) {
                BlockPos at = new BlockPos(x, Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (free(level, at)) {
                    return at;
                }
            }
        }
        return null;
    }

    private static boolean free(ServerLevel level, BlockPos at) {
        for (int k = 0; k < 3; k++) {
            BlockState b = level.m_8055_(at.m_7918_(0, k, 0));
            if (!b.m_60812_(level, at.m_7918_(0, k, 0)).m_83281_() || !b.m_60819_().m_76178_()) {
                return false;
            }
        }
        return level.m_8055_(at.m_7495_()).m_60783_(level, at.m_7495_(), net.minecraft.core.Direction.UP);
    }

    /** {@code relic}, held up by {@code p}: which way the nearest vault lies that asks for it, and how far. */
    public static void points(ServerPlayer p, Relic relic) {
        ServerLevel level = p.m_284548_();
        if (level.m_46472_() != Level.f_46428_) {
            Say.hint(p, Say.Look.TREASURE, relic.label + " lies still in your hand.");
            return;
        }
        List<OldWorld.Site> vaults = RuinServer.settled(level);
        OldWorld.Site to = null;
        for (OldWorld.Site s : vaults) {
            if (List.of(Relic.asked(s.seed)).contains(relic) && (to == null || s.away(p.m_20185_(), p.m_20189_()) < to.away(p.m_20185_(), p.m_20189_()))) {
                to = s;
            }
        }
        if (to == null) {
            Say.hint(p, Say.Look.TREASURE, vaults.size() < VaultIsles.KINDS.size() ? relic.label + " grows warm in your hand. Ask it again in a moment." : "None of the three vaults asks for " + relic.label + ".");
            return;
        }
        Say.to(p, Say.Look.TREASURE, relic.label, "draws " + TreasureRules.way(p.m_20185_(), p.m_20189_(), to.midX(), to.midZ()) + ": " + to.find.label + ", "
            + String.format(java.util.Locale.ROOT, "%,d", (int) to.away(p.m_20185_(), p.m_20189_())) + " blocks away, in the " + Seas.at(to.midX(), to.midZ()).label + ".");
    }

    private static void take(ServerLevel level, Stone s, ServerPlayer p, long now) {
        long left = Payouts.left(level, p.m_20148_(), relic(s.site.seed));
        if (left > 0L || s.piece == null) {
            Say.hint(p, Say.Look.TREASURE, "You have had what lay here. Another will lie on it in " + Shares.told(left) + ".");
            return;
        }
        Payouts.pay(level, p.m_20148_(), relic(s.site.seed));
        s.piece.bare(had(level, s));
        give(p, new ItemStack(PieceItems.RELICS.get(s.relic).get(), 1));
        PieceSounds.at(level, s.piece.m_20185_(), s.piece.m_20186_() + 1.5, s.piece.m_20189_(), VaultSounds.RELIC, 1.2F, 1.0F);
        PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.ISLAND, "A RELIC", s.relic.label, "Hold it up: it draws toward the door that asks for it.", ""));
        Quests.post(p, Deed.RELIC, s.relic.id, 1);
        Ashore.event(p, "relic", 40);
    }
}
