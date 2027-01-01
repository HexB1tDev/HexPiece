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
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashHooks;
import com.hexhaki.piece.clash.ClashLedger;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.clash.ClashStrength;
import com.hexhaki.piece.clash.ClashSweep;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CClash;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.progress.Attribute;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 2.3.6, reworked in 6.2.6 (THE WILL OF BATTLE, stage 5): blows meeting in the world, on one set of rules for every source.
 *
 * <p>The moment a blow lands (a style move's hit, a cut's window, the charged cut, the quick draw's run, a fruit's blow on the
 * {@link ClashBoard}; a player's or a sea fighter's), {@link #landing} looks for a foe whose own blow is coming back at it in its strike
 * ({@link ClashRules#onItsWay}) and resolves the meeting once:
 * <ul>
 *   <li>both are described as {@link Attack}s (what strikes, its role, the user's mastery and attribute, the Haki truly in it, its
 *       3D direction);</li>
 *   <li>they meet only where their strike lines actually come together in 3D ({@link ClashSweep#strikes}: both facing each other along
 *       their full look, pitch kept, so aerial fights clash as ground ones do), and only when no wall stands between either fighter and
 *       that point;</li>
 *   <li>a bare fist or kick meets a blade only with Armament on ({@link ClashRules#clashable}); without it the blade comes through;</li>
 *   <li>an attack that has landed is spent and never clashes afterwards, so a clash never cancels damage already dealt; an attack in a
 *       clash is spent too, so the third fighter of three finds nothing to meet ({@link ClashLedger});</li>
 *   <li>the two {@link ClashStrength}s decide an equal, dominant or overwhelming outcome ({@link ClashOutcome}): recoil along the line
 *       they met on, recovery, bounded non-lethal residual damage through {@link ClashHooks}, the overwhelmed launched and briefly
 *       protected from its winner; everyone near hears and sees it at the true meeting point ({@code client/fx/ClashFx}).</li>
 * </ul>
 * Projectiles and beams meet in {@link ClashFlights}, on the same rules.
 */
public final class Clashes {
    /** Who is recovering from a clash, by entity id: until which game tick (no new blow meanwhile). */
    private static final Map<Integer, Long> STAGGERED = WorldMemory.of(new HashMap<>());
    /** Every attack that has landed or clashed, every pair that met: each interaction resolved once. */
    static final ClashLedger LEDGER = new ClashLedger();
    /** How far past the blow's own reach others are looked for (the longest blow one could be throwing back). */
    static final double LOOK = 4.5;
    /** Ticks an attack stays spent, a pair resolved (past any blow's window). */
    static final long REMEMBER = 40L;
    private static int next;

    private Clashes() {
    }

    /** True while {@code body} recovers from a clash, lies stunned, or, no player, has its hands in irons: no blow, no new move. */
    public static boolean staggered(LivingEntity body, long now) {
        if (HakiFalls.down(body)) {
            return true;
        }
        if (!(body instanceof net.minecraft.world.entity.player.Player) && com.hexhaki.piece.FruitSea.bound(body)) {
            return true;
        }
        Long until = STAGGERED.get(body.m_19879_());
        return until != null && now < until;
    }

    /** A clash's number for the clients (a viewer sent it twice plays it once). */
    static int nextId() {
        return ++next;
    }

    /**
     * {@code user}'s blow lands {@code now} (its hit, or its cut sweeping this tick); {@code foe} is who it may hurt. True if it met a
     * foe's blow coming back at it instead (the clash played: the caller lands nothing). A bare blow without Armament meeting a blade
     * coming at it is lost: true too, the bare move cut off. A blade meeting such a bare blow cuts that move off and lands (false).
     */
    public static boolean landing(LivingEntity user, long now, Predicate<LivingEntity> foe) {
        if (!(user.m_9236_() instanceof ServerLevel level) || !user.m_6084_()) {
            return false;
        }
        ClashRules.Blow mine = blowOf(user, now);
        if (mine == null || !ClashRules.onItsWay(mine, now)) {
            return false;
        }
        long myKey = ClashLedger.key(user.m_19879_(), mine.lands());
        if (LEDGER.spent(myKey, now)) {
            return false; // already landed (or met): it lands as it is
        }
        double[] chest = chest(user);
        double[] look = look(user);
        LivingEntity met = null;
        ClashRules.Blow theirs = null;
        ClashSweep.Contact contact = null;
        double nearest = Double.MAX_VALUE;
        for (LivingEntity other : level.m_6443_(LivingEntity.class, user.m_20191_().m_82400_(mine.reach() + LOOK + ClashRules.SLACK),
            e -> e != user && e.m_6084_() && !e.m_5833_() && foe.test(e))) {
            ClashRules.Blow blow = blowOf(other, now);
            if (blow == null || !ClashRules.onItsWay(blow, now) || LEDGER.spent(ClashLedger.key(other.m_19879_(), blow.lands()), now)) {
                continue;
            }
            double[] theirChest = chest(other);
            ClashSweep.Contact at = ClashSweep.strikes(chest, look, mine.reach(), radius(mine), theirChest, look(other), blow.reach(),
                radius(blow));
            if (at == null) {
                continue;
            }
            double distance = dist(chest, at.point());
            if (distance >= nearest || walled(level, user, chest, at) || walled(level, other, theirChest, at)) {
                continue;
            }
            if (Footing.outmatched(user, other)) {
                stop(other, now, false); // a lesser fighter's blow is lost against a player's, whose own goes on
                LEDGER.spend(ClashLedger.key(other.m_19879_(), blow.lands()), now, now + REMEMBER);
                continue;
            }
            if (Footing.outmatched(other, user)) {
                stop(user, now, false);
                LEDGER.spend(myKey, now, now + REMEMBER);
                return true;
            }
            if (ClashRules.bladeWins(mine, blow)) {
                // without Armament a blade cannot be clashed, and with its reach it comes up on top
                if (mine.blade()) {
                    stop(other, now, false);
                    LEDGER.spend(ClashLedger.key(other.m_19879_(), blow.lands()), now, now + REMEMBER);
                    continue;
                }
                stop(user, now, false);
                LEDGER.spend(myKey, now, now + REMEMBER);
                return true;
            }
            met = other;
            theirs = blow;
            contact = at;
            nearest = distance;
        }
        if (met == null) {
            LEDGER.spend(myKey, now, now + REMEMBER); // it lands now: never clashed afterwards
            return false;
        }
        collide(level, user, mine, met, theirs, contact, now);
        return true;
    }

    /** What {@code body} is throwing now (a player's style move or sword, a fruit's blow on the board, a sea fighter's), or null. */
    static ClashRules.Blow blowOf(LivingEntity body, long now) {
        if (body instanceof ServerPlayer player) {
            ClashRules.Blow blow = StyleServer.blow(player, now);
            blow = blow != null ? blow : SwordServer.blow(player, now);
            return blow != null ? blow : ClashBoard.blow(player, now);
        }
        return body instanceof SeaFighter fighter ? fighter.blow(now) : null;
    }

    /** {@code body}'s blow as an {@link Attack}: its role, the user's mastery and attribute, the Haki in it, its 3D direction. */
    static Attack attackOf(LivingEntity body, ClashRules.Blow blow, long now) {
        double[] dir = look(body);
        Attack.Weight weight = null;
        double charge = 0.0;
        Attack.Look look = null;
        double mastery = 0.0;
        int attribute = 0;
        boolean infused = false;
        try {
            if (body instanceof ServerPlayer player) {
                boolean board = StyleServer.blow(player, now) == null && SwordServer.blow(player, now) == null;
                ClashBoard.Meta meta = board ? ClashBoard.meta(player) : null;
                if (meta != null) {
                    weight = meta.weight();
                    charge = meta.charge();
                    look = meta.look();
                }
                int discipline;
                if (blow.blade() && !board) {
                    discipline = SwordServer.mastery(player);
                } else if (board) {
                    discipline = Math.max(com.hexhaki.fruit.FruitData.mastery(player), ProfileServer.of(player).mastery(ProfileServer.of(player).style()));
                } else {
                    discipline = ProfileServer.of(player).mastery(ProfileServer.of(player).style());
                }
                mastery = discipline / 1000.0;
                attribute = ProgressServer.points(player, Attribute.STRENGTH);
                infused = ClashHooks.conquerorInfused(player);
            } else if (body instanceof SeaFighter fighter) {
                int rank = Math.max(0, Math.min(com.hexhaki.piece.npc.SeaRules.MASTERY.length - 1, fighter.rank()));
                mastery = com.hexhaki.piece.npc.SeaRules.MASTERY[rank] / 1000.0;
                attribute = Math.min(100, 12 * (rank + 1));
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Clashes.attackOf");
            mastery = 0.0; // a fighter whose numbers cannot be read clashes as a fresh one
        }
        return Attack.melee(blow, weight, charge, mastery, attribute, Attack.Haki.of(blow.armed(), blow.ryou() != 0, infused), look, dir[0],
            dir[1], dir[2]);
    }

    /** {@code body}'s move cut off where it is; {@code recoil}: knocked back in a clash (its recoil plays), else simply dropped. */
    static void stop(LivingEntity body, long now, boolean recoil) {
        ClashBoard.stop(body);
        if (body instanceof ServerPlayer player) {
            StyleServer.clashed(player, recoil);
            SwordServer.clashed(player, now, recoil);
        } else if (body instanceof SeaFighter fighter) {
            fighter.clashed(now, recoil);
        }
    }

    /**
     * {@code a} and {@code b} meet at {@code contact}: both attacks resolved by the clash (both moves stopped, both spent), each side
     * recoiling and recovering by the outcome, the loser of a dominant or overwhelming one taking its residual damage, the overwhelmed
     * launched and protected; heard and seen where they met.
     */
    static void collide(ServerLevel level, LivingEntity a, ClashRules.Blow blowA, LivingEntity b, ClashRules.Blow blowB,
                        ClashSweep.Contact contact, long now) {
        Attack attackA = attackOf(a, blowA, now);
        Attack attackB = attackOf(b, blowB, now);
        double strengthA = ClashStrength.of(attackA, now);
        double strengthB = ClashStrength.of(attackB, now);
        double ratio = ClashOutcome.ratio(strengthA, strengthB);
        ClashOutcome.Kind kind = ClashOutcome.classify(ratio);
        int winner = ClashOutcome.winner(strengthA, strengthB);
        LEDGER.spend(ClashLedger.key(a.m_19879_(), blowA.lands()), now, now + REMEMBER);
        LEDGER.spend(ClashLedger.key(b.m_19879_(), blowB.lands()), now, now + REMEMBER);
        LEDGER.resolve(a.m_19879_(), b.m_19879_(), now, now + 1);
        Vec3 at = new Vec3(contact.x(), contact.y(), contact.z());
        double[] ca = chest(a);
        double[] cb = chest(b);
        double[] line = unit(cb[0] - ca[0], cb[1] - ca[1], cb[2] - ca[2], look(a));
        float power = ClashOutcome.power(attackA.hit(), attackB.hit(), kind);
        float might = ClashMight.of(attackA, legendary(a, attackA), attackB, legendary(b, attackB));
        stop(a, now, true);
        stop(b, now, true);
        apply(level, b, a, attackB, kind, winner >= 0, power, might, -line[0], -line[1], -line[2], now);
        apply(level, a, b, attackA, kind, winner <= 0, power, might, line[0], line[1], line[2], now);
        if (winner != 0) {
            LivingEntity won = winner > 0 ? a : b;
            LivingEntity lost = winner > 0 ? b : a;
            Attack wonWith = winner > 0 ? attackA : attackB;
            ClashHooks.residual(won, lost, (float) ClashOutcome.residualDamage(wonWith, ratio));
        }
        quake(level, new Vec3(at.f_82479_, Math.min(a.m_20186_(), b.m_20186_()), at.f_82481_), power, might, kind);
        heard(a, at, power, might, blowA.blade() || blowB.blade(), attackA.armed() && attackB.armed(), kind);
        int flags = S2CClash.CLASH | (blowA.blade() ? S2CClash.BLADE_A : 0) | (blowB.blade() ? S2CClash.BLADE_B : 0)
            | (attackA.armed() ? S2CClash.ARMED_A : 0) | (attackB.armed() ? S2CClash.ARMED_B : 0)
            | (kind == ClashOutcome.Kind.OVERWHELMING ? S2CClash.OVERWHELMED : 0)
            | (winner > 0 ? S2CClash.A_WINS : winner < 0 ? S2CClash.B_WINS : 0);
        S2CClash message = new S2CClash(nextId(), at.f_82479_, at.f_82480_, at.f_82481_, (float) line[0], (float) line[2], power,
            attackA.ryou(), attackB.ryou(), a.m_19879_(), b.m_19879_(), flags, (float) line[1], kind.ordinal(), attackA.look().ordinal(),
            attackB.look().ordinal(), might);
        PieceNetwork.around(a, message);
        PieceNetwork.around(b, message); // a viewer seeing both is sent it twice: the client plays one clash per id
    }

    /** What {@code body}'s Legend ranks bring a clash of {@code attack}: Armament's, or the Conqueror's when its infusion is in it and is more. */
    static double legendary(LivingEntity body, Attack attack) {
        if (!(body instanceof ServerPlayer player) || !attack.armed()) {
            return 0.0;
        }
        double armament = com.hexhaki.piece.progress.ProgressRules.legendary(Attribute.ARMAMENT, ProgressServer.points(player, Attribute.ARMAMENT));
        return attack.haki() != Attack.Haki.CONQUEROR ? armament : Math.max(armament,
            com.hexhaki.piece.progress.ProgressRules.legendary(Attribute.CONQUEROR, ProgressServer.points(player, Attribute.CONQUEROR)));
    }

    /** The ground shaking under a clash: a hard one that was not even, as ever, and any between two who are great enough. */
    static void quake(ServerLevel level, Vec3 ground, float power, float might, ClashOutcome.Kind kind) {
        if (ClashRules.quakes(power) && kind != ClashOutcome.Kind.EQUAL || ClashMight.shakes(might)) {
            Impact.quake(level, ground, ClashMight.shakeReach(power, might), ClashMight.shakeStrength(power, might), ClashMight.shakeTicks(might));
        }
    }

    /**
     * One side's share of a clash of {@code kind}: {@code who} ({@code stronger}: the winner, or either of an equal one) recoils along
     * ({@code x}, {@code y}, {@code z}) away from the meeting, recovers, and, overwhelmed, is launched, knocked down and protected; both go
     * a little further the mightier the clash ({@link ClashMight#further}).
     */
    static void apply(ServerLevel level, LivingEntity by, LivingEntity who, Attack attack, ClashOutcome.Kind kind, boolean stronger,
                      float power, float might, double x, double y, double z, long now) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(who)) {
            return; // a boss is never pushed, launched or staggered by a clash: only its blow is stopped
        }
        stagger(who, now, ClashOutcome.recovery(kind, stronger));
        int hold = ClashRules.frameTicks(power) + 2;
        double flat = Math.max(1.0E-4, Math.hypot(x, z));
        if (!ClashOutcome.launched(kind, stronger)) {
            double push = ClashOutcome.push(kind, stronger) * ClashMight.further(might);
            Impact.hit(by, who, spec(power, hold, x * push, Math.max(0.0, y * push) + ClashOutcome.lift(kind, stronger), z * push));
            return;
        }
        int down = ClashHooks.control(by, who, ClashOutcome.DOWN);
        Impact.hit(by, who, spec(power, 2, 0.0, 0.0, 0.0));
        if (down > 0) {
            double speed = ClashOutcome.LAUNCH_SPEED * ClashMight.further(might);
            ConquerorClash.launch(level, who, x / flat * speed, z / flat * speed,
                ClashOutcome.LAUNCH_TICKS, down);
            ConquerorClash.spare(who, ConquerorClash.SPARE_AFTER);
            ClashHooks.protect(who, by, ClashOutcome.LAUNCH_TICKS + down + ClashOutcome.PROTECT);
        }
        PieceSounds.playAt(who, who.m_20185_(), who.m_20186_() + 1.0, who.m_20189_(), "piece.iron.boom", 1.1F, 0.9F);
    }

    /**
     * A clash heard at {@code at}: the blows meeting (louder and deeper the harder), the blades' deep clash when a blade is in it, and two
     * Armament-coated attacks a deeper collision under it; further, deeper and with a blast under it the mightier the clash.
     */
    static void heard(LivingEntity near, Vec3 at, float power, float might, boolean steel, boolean armament, ClashOutcome.Kind kind) {
        float pitch = ClashRules.pitch(power) * (armament ? 0.8F : 1.0F) * (1.0F - 0.12F * might);
        PieceSounds.playAt(near, at.f_82479_, at.f_82480_, at.f_82481_, ClashRules.SOUND, ClashRules.volume(power) * (1.0F + 0.5F * might), pitch);
        if (might >= ClashMight.HEAVES) {
            PieceSounds.playAt(near, at.f_82479_, at.f_82480_, at.f_82481_, "piece.iron.boom", 0.8F + 0.7F * might, 1.05F - 0.2F * might);
        }
        if (steel) {
            PieceSounds.playAt(near, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.sword.SwordSounds.CLASH, 0.9F + 0.2F * power,
                armament ? 0.75F : 0.95F);
        }
        if (armament || kind == ClashOutcome.Kind.OVERWHELMING) {
            PieceSounds.playAt(near, at.f_82479_, at.f_82480_, at.f_82481_, ClashRules.SOUND, ClashRules.volume(power) * 0.8F, 0.6F);
        }
    }

    /** The impact a clash gives one of the two: held {@code hold} ticks, then thrown by ({@code x}, {@code y}, {@code z}). */
    static Impact.Spec spec(float power, int hold, double x, double y, double z) {
        return new Impact.Spec(hold, 0.55F + 0.25F * power, 0.5F + 0.15F * power, Impact.FLASH_NONE, 0.06F + 0.03F * power, new Vec3(x, y, z));
    }

    /** {@code body} recovering for {@code ticks}: no blow meanwhile, its legs slowed. */
    static void stagger(LivingEntity body, long now, int ticks) {
        if (ticks <= 0 || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss is never staggered
        }
        if (STAGGERED.size() > 128) {
            STAGGERED.values().removeIf(until -> until < now);
        }
        STAGGERED.merge(body.m_19879_(), now + ticks, Math::max);
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 2, false, false, false));
    }

    // ------------------------------------------------------------------------------------------------------------------- geometry

    /** A body's chest (world). */
    static double[] chest(LivingEntity body) {
        return new double[] {body.m_20185_(), body.m_20186_() + body.m_20206_() * 0.6, body.m_20189_()};
    }

    /** A body's full 3D look (pitch kept). */
    static double[] look(LivingEntity body) {
        Vec3 v = body.m_20154_();
        return new double[] {v.f_82479_, v.f_82480_, v.f_82481_};
    }

    static double radius(ClashRules.Blow blow) {
        return blow.blade() ? Attack.BLADE_RADIUS : Attack.FIST_RADIUS;
    }

    /** Whether a wall stands between {@code body}'s {@code chest} and the meeting point. */
    static boolean walled(ServerLevel level, LivingEntity body, double[] chest, ClashSweep.Contact at) {
        Vec3 from = new Vec3(chest[0], chest[1], chest[2]);
        Vec3 to = new Vec3(at.x(), at.y(), at.z());
        if (from.m_82557_(to) < 0.04) {
            return false;
        }
        BlockHitResult hit = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
        return hit != null && hit.m_6662_() == HitResult.Type.BLOCK;
    }

    static double dist(double[] a, double[] b) {
        double dx = a[0] - b[0];
        double dy = a[1] - b[1];
        double dz = a[2] - b[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** ({@code x}, {@code y}, {@code z}) made unit, or {@code fallback} when it has no length. */
    static double[] unit(double x, double y, double z, double[] fallback) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return l < 1.0E-6 ? fallback : new double[] {x / l, y / l, z / l};
    }
}
