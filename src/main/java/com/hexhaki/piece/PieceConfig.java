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
package com.hexhaki.piece;

import com.hexhaki.piece.sword.SwordRules;
import java.util.function.Supplier;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * 2.1.4: HexPiece's server config ({@code serverconfig/hexpiece-server.toml} in each world): the Swordsman's numbers (defaults in
 * {@link SwordRules}). Read through {@link #get}, which falls back to the default before the world's config is loaded.
 */
public final class PieceConfig {
    public static final ForgeConfigSpec SPEC;
    public static final Supplier<Double> CHARGE_MAX;
    public static final Supplier<Double> CUT_DAMAGE_MIN;
    public static final Supplier<Double> CUT_DAMAGE_MAX;
    public static final Supplier<Double> CUT_REACH_MIN;
    public static final Supplier<Double> CUT_REACH_MAX;
    public static final Supplier<Double> CUT_COOLDOWN;
    public static final Supplier<Double> SLASH_HEIGHT_MIN;
    public static final Supplier<Double> SLASH_HEIGHT_MAX;
    public static final Supplier<Double> SLASH_RANGE_MIN;
    public static final Supplier<Double> SLASH_RANGE_MAX;
    public static final Supplier<Double> SLASH_DAMAGE_MIN;
    public static final Supplier<Double> SLASH_DAMAGE_MAX;
    public static final Supplier<Double> SLASH_COST_MIN;
    public static final Supplier<Double> SLASH_COST_MAX;
    public static final Supplier<Double> SLASH_COOLDOWN;
    public static final Supplier<Double> CUT_BREAKS;
    public static final Supplier<Double> SHEATHE_DELAY;
    public static final Supplier<Boolean> TERRAIN;
    /** 2.2.5: the Conqueror's full-power release tears self-repairing fissures in the ground. */
    public static final Supplier<Boolean> FISSURES;
    /**
     * 5.1.2: the standing (0 to 5: a pirate's bounty band, a marine's honor band) the shipwright asks before commissioning a second-tier
     * hull (a brig) and a third-tier one (a flagship); fleet/Shipyard.
     */
    public static final Supplier<Double> SHIPYARD_BRIG;
    public static final Supplier<Double> SHIPYARD_FLAGSHIP;
    /** The Will of Battle: the PvP damage layer's curves (pvp/PvpRules.Curves; server/PvpDamage). PvE never reads them. */
    public static final Supplier<Boolean> PVP_LAYER;
    public static final Supplier<Double> PVP_ARMAMENT;
    public static final Supplier<Double> PVP_RYOU;
    public static final Supplier<Double> PVP_CONQUEROR;
    public static final Supplier<Double> PVP_HAKI_FLOOR;
    public static final Supplier<Double> PVP_HAKI_FULL;
    public static final Supplier<Double> PVP_OFFENSE_TOP;
    public static final Supplier<Double> PVP_DEFENSE_TOP;
    public static final Supplier<Double> PVP_BEND;
    public static final Supplier<Double> PVP_HEALTH_EXPONENT;
    public static final Supplier<Double> PVP_ARMOR_FLOOR;
    public static final Supplier<Double> PVP_SCALE;
    public static final Supplier<Double> PVP_DOT_WINDOW;
    public static final Supplier<Double> PVP_BURST_SOFT;
    public static final Supplier<Double> PVP_BURST_HARD;
    public static final Supplier<Double> PVP_BURST_FLOOR;
    public static final Supplier<Double> PVP_BURST_TICKS;
    /** The Will of Battle: the shared hard-control resistance (pvp/CrowdRules.Config; server/CrowdControl). */
    public static final Supplier<Boolean> CC_ON;
    public static final Supplier<Double> CC_SECOND;
    public static final Supplier<Double> CC_THIRD;
    public static final Supplier<Double> CC_FOURTH;
    public static final Supplier<Double> CC_RECOVER;
    public static final Supplier<Double> CC_IMMUNITY;
    public static final Supplier<Double> CC_LONGEST;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("swordsman");
        CHARGE_MAX = b.comment("Ticks of holding the right button that make a full charge (20 = 1 second).")
            .defineInRange("chargeMaxTicks", SwordRules.CHARGE_MAX, 10, 200);
        CUT_DAMAGE_MIN = b.comment("The charged cut without Haki: damage at the least charge.").defineInRange("cutDamageMin",
            SwordRules.CUT_DAMAGE_MIN, 0, 200);
        CUT_DAMAGE_MAX = b.comment("... and at the full charge.").defineInRange("cutDamageMax", SwordRules.CUT_DAMAGE_MAX, 0, 200);
        CUT_REACH_MIN = b.comment("How far past the blade's tip the charged cut reaches (blocks), least charge.")
            .defineInRange("cutReachMin", SwordRules.CUT_REACH_MIN, 0, 8);
        CUT_REACH_MAX = b.comment("... full charge.").defineInRange("cutReachMax", SwordRules.CUT_REACH_MAX, 0, 8);
        CUT_COOLDOWN = b.comment("Ticks before the next charged cut.").defineInRange("cutCooldown", SwordRules.CUT_COOLDOWN, 0, 1200);
        // 2.2.0: the slash's size and damage under new keys, so a world's saved 2.1.x values (a 6-block slash) give way to the new defaults
        SLASH_HEIGHT_MIN = b.comment("The Haki slash: its height (blocks) at the least charge.").defineInRange("slashHeightLeast",
            SwordRules.SLASH_HEIGHT_MIN, 0.5, 256);
        SLASH_HEIGHT_MAX = b.comment("... at the full charge.").defineInRange("slashHeightFull", SwordRules.SLASH_HEIGHT_MAX, 0.5, 256);
        SLASH_RANGE_MIN = b.comment("How far it travels (blocks), least charge.").defineInRange("slashRangeLeast", SwordRules.SLASH_RANGE_MIN,
            2, 1024);
        SLASH_RANGE_MAX = b.comment("... full charge.").defineInRange("slashRangeFull", SwordRules.SLASH_RANGE_MAX, 2, 1024);
        SLASH_DAMAGE_MIN = b.comment("Its damage, least charge.").defineInRange("slashDamageLeast", SwordRules.SLASH_DAMAGE_MIN, 0, 400);
        SLASH_DAMAGE_MAX = b.comment("... full charge.").defineInRange("slashDamageFull", SwordRules.SLASH_DAMAGE_MAX, 0, 400);
        SLASH_COST_MIN = b.comment("The Haki energy it costs, least charge.").defineInRange("slashCostMin", SwordRules.SLASH_COST_MIN, 0,
            1000);
        SLASH_COST_MAX = b.comment("... full charge.").defineInRange("slashCostMax", SwordRules.SLASH_COST_MAX, 0, 1000);
        // 2.5.4: under a new key, so a world's saved 3 seconds gives way to the new 30 (the owner: "vastly increase the cooldown")
        SLASH_COOLDOWN = b.comment("Ticks before the next Haki slash (20 a second).").defineInRange("slashCooldownTicks",
            SwordRules.SLASH_COOLDOWN, 0, 12000);
        CUT_BREAKS = b.comment("Blocks one slash may cut a tick (each looks at ten times as many).").defineInRange("cutBlocksATick",
            SwordRules.CUT_BREAKS_PER_TICK, 0, 4096);
        SHEATHE_DELAY = b.comment("Ticks without a cut before the sword is sheathed.").defineInRange("sheatheDelay",
            SwordRules.SHEATHE_DELAY, 2, 200);
        TERRAIN = b.comment("Whether the Haki slash cuts terrain at all (pirates also follow the mobGriefing rule).")
            .define("slashCutsTerrain", true);
        b.pop();
        b.push("conqueror");
        FISSURES = b.comment("Whether the Conqueror's full-charge release tears fissures in the ground where its lightning strikes (they"
            + " grow back on their own 15 to 25 seconds later; nothing is dropped, nothing with a block entity is touched).")
            .define("fullChargeFissures", true);
        b.pop();
        b.push("shipyard");
        SHIPYARD_BRIG = b.comment("The standing (0 to 5: 1 is a Dangerous pirate's 20,000,000 bounty or a Lieutenant's honor) a brig asks.")
            .defineInRange("brigStanding", com.hexhaki.piece.fleet.Shipyard.BRIG_STANDING, 0, 5);
        SHIPYARD_FLAGSHIP = b.comment("The standing a flagship asks (2 is a Super-Nova's 100,000,000 bounty or a Captain's honor).")
            .defineInRange("flagshipStanding", com.hexhaki.piece.fleet.Shipyard.FLAGSHIP_STANDING, 0, 5);
        b.pop();
        b.push("pvp");
        com.hexhaki.piece.pvp.PvpRules.Curves pc = com.hexhaki.piece.pvp.PvpRules.Curves.DEFAULT;
        PVP_LAYER = b.comment("Whether damage one player deals another goes through the PvP layer (Haki as one multiplier, progression with"
            + " diminishing returns). Damage to mobs, bosses, NPCs and wildlife is never changed by it.").define("layer", true);
        PVP_ARMAMENT = b.comment("A hit's damage with Armament Haki on, at full Armament mastery (1.2 = 120%).")
            .defineInRange("armament", pc.armament(), 1, 5);
        PVP_RYOU = b.comment("... with Ryou on.").defineInRange("ryou", pc.ryou(), 1, 5);
        PVP_CONQUEROR = b.comment("... with Ryou and the Conqueror's infusion (Conqueror's points opened), at full Conqueror's mastery.")
            .defineInRange("conquerorInfusion", pc.conqueror(), 1, 5);
        PVP_HAKI_FLOOR = b.comment("The share of a Haki's bonus at no mastery (it grows to all of it at full mastery).")
            .defineInRange("hakiAtNoMastery", pc.hakiFloor(), 0, 1);
        PVP_HAKI_FULL = b.comment("The attribute points of full Haki mastery.").defineInRange("hakiFullPoints", (double) pc.hakiFull(), 1, 5000);
        PVP_OFFENSE_TOP = b.comment("The most offensive progression (Combat or Fruit points) adds to a PvP hit (1.5: at most 2.5 times).")
            .defineInRange("offenseTop", pc.offenseTop(), 0, 50);
        PVP_DEFENSE_TOP = b.comment("The most the progression defenses (Vitality's toughness, Endurance, Armament's guard together) divide a"
            + " PvP hit by, minus one (1.5: at most 2.5 times).").defineInRange("defenseTop", pc.defenseTop(), 0, 50);
        PVP_BEND = b.comment("How early the progression returns diminish (0: a straight line; 3: half the points give about 80%).")
            .defineInRange("returnsBend", pc.bend(), 0, 20);
        PVP_HEALTH_EXPONENT = b.comment("How much health past 20 is discounted in PvP (0: all of it counts, 1: none of it).")
            .defineInRange("healthDiscount", pc.healthExponent(), 0, 1);
        PVP_ARMOR_FLOOR = b.comment("The least share of a PvP hit armour lets through.").defineInRange("armorFloor", pc.armorFloor(), 0, 1);
        PVP_SCALE = b.comment("Every PvP hit's damage multiplied by this.").defineInRange("scale", pc.scale(), 0.05, 10);
        PVP_DOT_WINDOW = b.comment("Ticks after a player's hit during which a burn or chill on the target is still that player's.")
            .defineInRange("burnWindowTicks", 160.0, 0, 1200);
        com.hexhaki.piece.pvp.PvpRules.Burst pb = com.hexhaki.piece.pvp.PvpRules.Burst.DEFAULT;
        PVP_BURST_SOFT = b.comment("The burst limit: what one player deals another in a short time counts in full up to this share of the"
            + " target's maximum health ...").defineInRange("burstSoft", pb.soft(), 0, 10);
        PVP_BURST_HARD = b.comment("... less and less from there to this share ...").defineInRange("burstHard", pb.hard(), 0, 10);
        PVP_BURST_FLOOR = b.comment("... and only this share of it past that.").defineInRange("burstFloor", pb.floor(), 0, 1);
        PVP_BURST_TICKS = b.comment("Ticks for the burst pool to drain to about a third (0: no burst limit).")
            .defineInRange("burstDrainTicks", pb.tau(), 0, 2400);
        b.pop();
        b.push("crowdControl");
        com.hexhaki.piece.pvp.CrowdRules.Config cc = com.hexhaki.piece.pvp.CrowdRules.Config.DEFAULT;
        CC_ON = b.comment("Whether repeated hard control (stuns, freezes, grabs, knock-downs) from players diminishes on a player.")
            .define("diminishing", true);
        CC_SECOND = b.comment("The second hard control in a chain lasts this share.").defineInRange("second", cc.ladder()[1], 0, 1);
        CC_THIRD = b.comment("... the third.").defineInRange("third", cc.ladder()[2], 0, 1);
        CC_FOURTH = b.comment("... the fourth (the fifth starts an immunity).").defineInRange("fourth", cc.ladder()[3], 0, 1);
        CC_RECOVER = b.comment("Ticks free of hard control after which the chain starts over (20 a second).")
            .defineInRange("recoverTicks", (double) cc.recover(), 20, 1200);
        CC_IMMUNITY = b.comment("Ticks of immunity after the fourth.").defineInRange("immunityTicks", (double) cc.immunity(), 0, 1200);
        CC_LONGEST = b.comment("The longest a single hard control from a player lasts on a player (ticks; 0: no limit).")
            .defineInRange("longestTicks", (double) cc.longest(), 0, 1200);
        b.pop();
        SPEC = b.build();
    }

    private PieceConfig() {
    }

    static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "hexpiece-server.toml");
    }

    /** A config value, or its default before the world's config is loaded. */
    public static double get(Supplier<Double> value, double fallback) {
        try {
            Double v = value.get();
            return v == null ? fallback : v;
        } catch (RuntimeException notLoaded) {
            return fallback;
        }
    }

    public static boolean get(Supplier<Boolean> value, boolean fallback) {
        try {
            Boolean v = value.get();
            return v == null ? fallback : v;
        } catch (RuntimeException notLoaded) {
            return fallback;
        }
    }

    public static int chargeMax() {
        return (int) Math.round(get(CHARGE_MAX, SwordRules.CHARGE_MAX));
    }
}
