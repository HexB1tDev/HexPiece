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

import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiRank;
import com.hexhaki.data.HakiType;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.pvp.PvpRules;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The PvP damage layer (pvp/PvpRules' math), server-side, applied once per damage instance. The damage pipeline of a hit on a living body,
 * in Forge's order:
 * <ol>
 *   <li>LivingAttackEvent: dodges and immunities cancel the hit (Observation, Paper Art, logia bodies, crewmates, frozen attackers).</li>
 *   <li>LivingHurtEvent HIGHEST, the original's HakiEvents.hurt: a coated attacker adds a flat Armament bonus to ANY damage it causes, a
 *       coated player target takes off its Armament guard.</li>
 *   <li>LivingHurtEvent HIGH, {@link #strike}: a PvP hit (a player, or what a player owns or left burning, hurting another player) has
 *       the original's two Armament terms taken back out and is resolved through the base, offensive progression, ONE Haki multiplier and
 *       the PvP scale.</li>
 *   <li>LivingHurtEvent NORMAL: the fruits' and styles' own defenses (Iron Body, logia and rubber bodies, Sube's glance, ...).</li>
 *   <li>LivingHurtEvent LOW, ProgressServer.hurt: PvE multiplies by Fruit or Combat (and Armament) points and divides by Vitality's
 *       toughness, Endurance and Armament's guard; a PvP hit takes {@link #defend} instead (one diminishing divisor and health's
 *       diminishing returns).</li>
 *   <li>LivingHurtEvent LOWEST, {@link #reachedArmour}: what reaches armour is noted.</li>
 *   <li>Armour, enchantments and absorption (the game's).</li>
 *   <li>LivingDamageEvent HIGH, {@link #armour}: a PvP hit keeps at least PvpRules.Curves.armorFloor of what reached armour; then the
 *       original's rubber body.</li>
 * </ol>
 * Damage dealt to a mob, a boss, an NPC or wildlife (or by one) never enters the layer. A hit is resolved once: it is noted by its event
 * ({@link #RESOLVING}) and a second pass on the same event changes nothing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PvpDamage {
    /** What a PvP hit was resolved as (its attacker and kind), from {@link #strike} to {@link #reachedArmour}. */
    record Resolved(ServerPlayer attacker, PvpRules.Kind kind) {
    }

    /** A PvP hit on its way to armour: its source, its attacker, what reached armour, the absorption the target had. */
    record Pending(DamageSource source, ServerPlayer attacker, float reached, float absorption) {
    }

    /** One attacker's burst pool on one target: how full it was (health points) and when. */
    record Pool(double damage, long at) {
    }

    /** The hurt events being resolved now (an event is resolved once). */
    private static final Map<LivingHurtEvent, Resolved> RESOLVING = WorldMemory.of(new IdentityHashMap<>());
    /** The PvP hits between their hurt and their damage, by target id (let go each tick). */
    private static final Map<Integer, Pending> PENDING = WorldMemory.of(new HashMap<>());
    /** The damage sources of fighting styles, swords and weapons, and the mastery factor already in their damage. */
    private static final Map<DamageSource, Float> STYLE = new WeakHashMap<>();
    /** A move's own Armament bonus this tick, by its user: {the tick, the factor} (taken back out of a PvP hit, see {@link #ownHaki}). */
    private static final Map<UUID, float[]> OWN_HAKI = WorldMemory.of(new HashMap<>());

    /**
     * A move's own bonus for its user's Haki ({@code factor} when {@code on}): what it deals, the bonus noted for this tick, so a PvP hit
     * from it has the bonus taken back out and counts Haki once, as the PvP layer's one multiplier (PvE keeps the bonus whole).
     */
    public static float ownHaki(ServerPlayer player, float damage, float factor, boolean on) {
        if (!on || player == null) {
            return damage;
        }
        OWN_HAKI.put(player.m_20148_(), new float[] {(float) player.m_9236_().m_46467_(), factor});
        return damage * factor;
    }

    /** A move's own 25 percent for Armament Haki (the Ito, Mochi and Soru fruits'), as {@link #ownHaki}. */
    public static float ownCoat(ServerPlayer player, float damage) {
        return ownHaki(player, damage, 1.25F, ItoMoves.coated(player));
    }

    /** The burst pools (pvp/PvpRules.burst), by attacker and target. */
    private static final Map<UUID, Map<UUID, Pool>> POOLS = WorldMemory.of(new HashMap<>());
    /** Each player's last PvP hit taken: by whom and when (a burn or chill after it is that player's). */
    private static final Map<UUID, Object[]> LAST = WorldMemory.of(new HashMap<>());

    private PvpDamage() {
    }

    // ------------------------------------------------------------------------------------------------------ the curves

    static PvpRules.Curves curves() {
        PvpRules.Curves d = PvpRules.Curves.DEFAULT;
        return new PvpRules.Curves(PieceConfig.get(PieceConfig.PVP_ARMAMENT, d.armament()), PieceConfig.get(PieceConfig.PVP_RYOU, d.ryou()),
            PieceConfig.get(PieceConfig.PVP_CONQUEROR, d.conqueror()), PieceConfig.get(PieceConfig.PVP_HAKI_FLOOR, d.hakiFloor()),
            (int) Math.round(PieceConfig.get(PieceConfig.PVP_HAKI_FULL, d.hakiFull())),
            PieceConfig.get(PieceConfig.PVP_OFFENSE_TOP, d.offenseTop()), PieceConfig.get(PieceConfig.PVP_DEFENSE_TOP, d.defenseTop()),
            PieceConfig.get(PieceConfig.PVP_BEND, d.bend()), PieceConfig.get(PieceConfig.PVP_HEALTH_EXPONENT, d.healthExponent()),
            d.baseHealth(), PieceConfig.get(PieceConfig.PVP_ARMOR_FLOOR, d.armorFloor()), PieceConfig.get(PieceConfig.PVP_SCALE, d.scale()));
    }

    static boolean on() {
        return PieceConfig.get(PieceConfig.PVP_LAYER, true);
    }

    // ------------------------------------------------------------------------------------------------------ the entry points

    /**
     * A fighting style's, a sword's or a weapon's damage source (its hits count Combat points in PvP, not Fruit points), with the style
     * mastery factor already in its damage ({@code mastery}: taken back out in PvP, where Combat points count once). Returns the source.
     */
    public static DamageSource style(DamageSource source, float mastery) {
        STYLE.put(source, Math.max(1.0F, mastery));
        return source;
    }

    /** Whether {@code event} is a PvP hit the layer resolved (ProgressServer.hurt leaves its PvE multipliers out of it). */
    public static boolean resolved(LivingHurtEvent event) {
        return RESOLVING.containsKey(event);
    }

    /**
     * The player a hit on {@code target} is attributed to, or null: the player who struck, shot or blew it up; the owner of the summon
     * or construct that did (a String Knight, a Block Homie, an Astral Body, a ship's cannonball); the player whose hit left the target
     * burning or chilled, within the configured window.
     */
    public static ServerPlayer attacker(DamageSource source, LivingEntity target) {
        Object[] kind = new Object[1];
        return attribute(source, target, kind);
    }

    static ServerPlayer attribute(DamageSource source, LivingEntity target, Object[] kind) {
        Entity by = source.m_7639_();
        Entity direct = source.m_7640_();
        if (by instanceof ServerPlayer player) {
            kind[0] = STYLE.containsKey(source) ? PvpRules.Kind.STYLE : fruitOrStyle(player);
            return player;
        }
        ServerPlayer owner = owner(by);
        if (owner == null) {
            owner = owner(direct);
        }
        if (owner != null) {
            kind[0] = PvpRules.Kind.SUMMON;
            return owner;
        }
        if (by == null && direct == null && target instanceof ServerPlayer && lingering(source)) {
            Object[] last = LAST.get(target.m_20148_());
            if (last != null && target.m_9236_() instanceof ServerLevel level
                && level.m_46467_() - (Long) last[1] <= PieceConfig.get(PieceConfig.PVP_DOT_WINDOW, 160.0)) {
                if (level.m_46003_((UUID) last[0]) instanceof ServerPlayer burner) {
                    kind[0] = PvpRules.Kind.DOT;
                    return burner;
                }
            }
        }
        return null;
    }

    /** A hit with no style mark: the fruit's when its powers are on outside the Style preset, else the style's (a plain punch, a weapon). */
    static PvpRules.Kind fruitOrStyle(ServerPlayer player) {
        return com.hexhaki.fruit.FruitData.active(player) && !StyleServer.inCombat(player) ? PvpRules.Kind.FRUIT : PvpRules.Kind.STYLE;
    }

    /** The player owning a summon or construct that struck (or null). */
    static ServerPlayer owner(Entity e) {
        if (e == null) {
            return null;
        }
        if (e instanceof com.hexhaki.piece.ito.StringKnight knight) {
            return knight.weaver();
        }
        if (e instanceof com.hexhaki.piece.horo.AstralBody body) {
            return body.owner();
        }
        if (e instanceof com.hexhaki.piece.soru.BlockHomie homie && homie.owner() != null && e.m_9236_() instanceof ServerLevel level) {
            return level.m_46003_(homie.owner()) instanceof ServerPlayer p ? p : null;
        }
        if (e instanceof com.hexhaki.piece.fleet.FleetShot shot && shot.gunner() != null && e.m_9236_() instanceof ServerLevel level) {
            return level.m_46003_(shot.gunner()) instanceof ServerPlayer p ? p : null;
        }
        return null;
    }

    /** A burn or a chill (the damage over time a fruit or a burning leg leaves on a body). */
    static boolean lingering(DamageSource source) {
        return source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268745_) || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268419_);
    }

    // ------------------------------------------------------------------------------------------------------ the hurt stage

    /** Steps 1 to 4 (after the original's Haki handler, before the fruits' and styles' own defenses). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void strike(LivingHurtEvent event) {
        if (!on() || !(event.getEntity() instanceof ServerPlayer target) || RESOLVING.containsKey(event)) {
            return;
        }
        DamageSource source = event.getSource();
        Object[] kind = new Object[1];
        ServerPlayer attacker = attribute(source, target, kind);
        if (attacker == null || attacker == target) {
            return;
        }
        PvpRules.Kind k = (PvpRules.Kind) kind[0];
        PvpRules.Curves c = curves();
        float amount = event.getAmount();
        // 1. the base: the original's flat Armament add (its attacker the hit's cause) and the target's Armament guard taken back out
        float flat = source.m_7639_() == attacker ? originalAdd(attacker) : 0.0F;
        float base = PvpRules.undoOriginal(amount, flat, originalGuard(target));
        Float mastery = STYLE.get(source);
        if (mastery != null) {
            base /= mastery; // the style's mastery factor is the Combat attribute again: it counts once, below
        }
        float[] own = OWN_HAKI.get(attacker.m_20148_());
        if (own != null && (long) own[0] == attacker.m_9236_().m_46467_() && (k == PvpRules.Kind.STYLE || k == PvpRules.Kind.FRUIT)) {
            base /= own[1]; // the move's own Armament bonus taken back out: in PvP, Haki is the one multiplier below
        }
        // 2. offensive progression, 3. Haki (struck or shot by the player itself), 4. the scale
        int[] spent = ProgressServer.spent(attacker);
        double offense = switch (k) {
            case STYLE -> Rage.times(attacker) * PvpRules.offense(c, spent[Attribute.COMBAT.ordinal()], ProgressConfig.get().cap(Attribute.COMBAT));
            case FRUIT, SUMMON -> PvpRules.offense(c, spent[Attribute.FRUIT.ordinal()], ProgressConfig.get().cap(Attribute.FRUIT));
            default -> 1.0;
        };
        double haki = k == PvpRules.Kind.STYLE || k == PvpRules.Kind.FRUIT
            ? PvpRules.haki(c, tier(attacker), spent[Attribute.ARMAMENT.ordinal()], spent[Attribute.CONQUEROR.ordinal()]) : 1.0;
        event.setAmount((float) PvpRules.strike(c, base, offense, haki));
        RESOLVING.put(event, new Resolved(attacker, k));
        if (k != PvpRules.Kind.DOT && target.m_9236_() instanceof ServerLevel level) {
            LAST.put(target.m_20148_(), new Object[] {attacker.m_20148_(), level.m_46467_()});
        }
    }

    /** The original's flat Armament add for a hit {@code attacker} causes (HakiEvents.hurt), 0 when its coat is off. */
    static float originalAdd(ServerPlayer attacker) {
        if (!HakiData.enabled(attacker) || !HakiData.flag(attacker, "armamentOn")) {
            return 0.0F;
        }
        int mastery = HakiData.mastery(attacker, HakiType.ARMAMENT);
        float add = HakiRank.of(mastery).armamentDamage() + mastery / 240.0F;
        if (HakiData.flag(attacker, "acocOn")) {
            add += 3.0F + HakiData.mastery(attacker, HakiType.CONQUEROR) / 180.0F;
        }
        return add;
    }

    /** The original's Armament guard on a coated player target (HakiEvents.hurt), 0 when its coat is off. */
    static float originalGuard(Player target) {
        if (!HakiData.enabled(target) || !HakiData.flag(target, "armamentOn")) {
            return 0.0F;
        }
        return HakiRank.of(HakiData.mastery(target, HakiType.ARMAMENT)).armamentReduction();
    }

    /**
     * The one Haki multiplier {@code player}'s hits carry in PvP now (1.0 with no coat; pvp/PvpRules.haki): for a system that weighs an
     * attack (a clash's strength) and must count Haki exactly once, never again on top of the damage that already carries it.
     */
    public static double haki(ServerPlayer player) {
        int[] spent = ProgressServer.spent(player);
        return PvpRules.haki(curves(), tier(player), spent[Attribute.ARMAMENT.ordinal()], spent[Attribute.CONQUEROR.ordinal()]);
    }

    /** Whether {@code player}'s hits now carry the Conqueror's infusion (the highest Haki tier; the clashes' strength counts it once). */
    public static boolean conquerorInfused(ServerPlayer player) {
        return tier(player) == PvpRules.Haki.CONQUEROR;
    }

    /** The highest offensive Haki {@code player} has on. */
    static PvpRules.Haki tier(ServerPlayer player) {
        boolean armament = HakiData.enabled(player) && HakiData.flag(player, "armamentOn");
        return PvpRules.tier(armament, armament && ConquerorAura.ryou(player), ProgressServer.spent(player)[Attribute.CONQUEROR.ordinal()]);
    }

    /**
     * Step 5 for a PvP hit (ProgressServer.hurt, in place of its PvE multipliers): the target's progression defenses as one diminishing
     * divisor, its health counted with diminishing returns. Returns the new amount.
     */
    static float defend(LivingHurtEvent event, ServerPlayer target, float amount) {
        PvpRules.Curves c = curves();
        int[] s = ProgressServer.spent(target);
        boolean coated = HakiData.flag(target, "armamentOn");
        double raw = raw(s[Attribute.VITALITY.ordinal()], s[Attribute.ENDURANCE.ordinal()], coated ? s[Attribute.ARMAMENT.ordinal()] : 0);
        double top = raw(ProgressConfig.get().cap(Attribute.VITALITY), ProgressConfig.get().cap(Attribute.ENDURANCE),
            ProgressConfig.get().cap(Attribute.ARMAMENT));
        return (float) (PvpRules.defend(amount, PvpRules.defense(c, raw, top), PvpRules.health(c, target.m_21233_())) / Rage.times(target));
    }

    /** What Vitality's toughness, Endurance and Armament's guard divide a hit by in PvE (ProgressServer.hurt), together. */
    static double raw(int vitality, int endurance, int armament) {
        double guard = 1.0 - ProgressRules.guard(armament);
        double kept = 1.0 - ProgressRules.reduction(endurance);
        return ProgressRules.toughness(vitality) / Math.max(0.05, kept) / Math.max(0.05, guard);
    }

    /** What reaches armour, noted for the armour floor; the hit's resolution is over. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void reachedArmour(LivingHurtEvent event) {
        Resolved r = RESOLVING.remove(event);
        if (r == null || event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }
        LivingEntity target = event.getEntity();
        PENDING.put(target.m_19879_(), new Pending(event.getSource(), r.attacker(), event.getAmount(), target.m_6103_()));
    }

    /** Armour's share capped for a PvP hit (before the original's rubber body). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void armour(LivingDamageEvent event) {
        if (PENDING.isEmpty()) {
            return;
        }
        LivingEntity target = event.getEntity();
        Pending p = PENDING.remove(target.m_19879_());
        if (p == null || p.source() != event.getSource()) {
            return;
        }
        float absorbed = Math.max(0.0F, p.absorption() - target.m_6103_());
        float through = event.getAmount() + absorbed;
        float least = PvpRules.armorFloor(curves(), p.reached(), through);
        if (least > through) {
            event.setAmount(event.getAmount() + (least - through));
        }
        event.setAmount(burst(p.attacker(), target, event.getAmount()));
    }

    static PvpRules.Burst burstCurve() {
        PvpRules.Burst d = PvpRules.Burst.DEFAULT;
        return new PvpRules.Burst(PieceConfig.get(PieceConfig.PVP_BURST_SOFT, d.soft()), PieceConfig.get(PieceConfig.PVP_BURST_HARD, d.hard()),
            PieceConfig.get(PieceConfig.PVP_BURST_FLOOR, d.floor()), PieceConfig.get(PieceConfig.PVP_BURST_TICKS, d.tau()));
    }

    /**
     * The burst limit on a PvP hit's final damage {@code amount} (pvp/PvpRules.burst): counted into {@code attacker}'s pool on
     * {@code target}, drained by the time since its last hit. Returns what is dealt.
     */
    static float burst(ServerPlayer attacker, LivingEntity target, float amount) {
        PvpRules.Burst b = burstCurve();
        if (attacker == null || amount <= 0.0F || b.tau() <= 0.0) {
            return amount;
        }
        long now = target.m_9236_().m_46467_();
        Map<UUID, Pool> mine = POOLS.computeIfAbsent(attacker.m_20148_(), k -> new HashMap<>());
        Pool was = mine.get(target.m_20148_());
        double pool = was == null ? 0.0 : PvpRules.drain(b, was.damage(), now - was.at());
        double[] r = PvpRules.burst(b, pool, amount, target.m_21233_());
        double keep = Math.max(200.0, b.tau() * 8.0);
        mine.values().removeIf(old -> now - old.at() > keep); // a pool untouched for many drain times is empty
        mine.put(target.m_20148_(), new Pool(r[1], now));
        return (float) r[0];
    }

    /** A hit cancelled after it was resolved, or one that never reached its damage: nothing kept past the tick. */
    @SubscribeEvent
    public static void pvpTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            RESOLVING.clear();
            PENDING.clear();
            OWN_HAKI.clear();
        }
    }

    @SubscribeEvent
    public static void pvpLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().m_20148_();
        LAST.remove(id);
        POOLS.remove(id);
        for (Map<UUID, Pool> mine : POOLS.values()) {
            mine.remove(id);
        }
    }
}
