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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.world.Strongholds;
import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * The warlords (npc/Warlord, server/WarlordServer), pure: who holds which stronghold, the blade each guards and drops, how strong he is,
 * and how he fights. A fight is a string of acts. An act is one to four {@link Stroke}s, each a clip of the sword's own (the keyframes
 * players play: client/npc/StylePoser) from one of its ticks to another at a speed of its own; what it does to those before him is the
 * stroke's {@link Blow}s, placed on the clip's ticks, so that a blow lands when the blade is seen to land. Every heavy act gathers itself
 * first where it can be seen, and has a rest of its own after it.
 */
public final class WarlordRules {
    /** What a blow does. Sizes are blocks, before the warlord's own size but for flights and fields; powers are of his plain cut's damage. */
    public enum Hit {
        /** The blade itself, from {@code at} to {@code to}. */
        BLADE,
        /** A step at his foe, {@code size} blocks at most. */
        STEP,
        /** A cut sent flying, {@code size} blocks high. */
        SLASH,
        /** A rush of {@code size} blocks through his foe. */
        DASH,
        /** The weapon brought down before him: a shock {@code size} blocks round. */
        SLAM,
        /** Everyone within {@code size} blocks cut as he turns, and thrown out. */
        WHIRL,
        /** A jump onto his foe, landing at {@code to}. */
        LEAP,
        /** A wall of force before him, {@code size} blocks long. */
        GUST,
        /** A field {@code size} blocks round, laid where his foe stands: it presses down on everyone in it. */
        PRESS,
        /** {@code size} meteors called down on those who fight him. */
        METEORS,
        /** The Conqueror's Haki let go: lightning, and everyone within {@code size} blocks thrown back. */
        HAKI,
        /** Behind his blade: blows glance off, and the first of them is answered ({@link Act#answer}). */
        GUARD
    }

    public record Blow(Hit hit, double at, double to, double power, double size) {
    }

    /** {@code clip} from its tick {@code from} to {@code to}, {@code speed} times as fast as a player swings. */
    public record Stroke(String clip, double from, double to, double speed, List<Blow> blows) {
        public double ticks() {
            return (this.to - this.from) / this.speed;
        }

        /** The clip's tick {@code t} ticks into the stroke. */
        public double clip(double t) {
            return this.from + t * this.speed;
        }

        /** The tick of the stroke at which the clip comes to {@code clip}. */
        public double when(double clip) {
            return (clip - this.from) / this.speed;
        }
    }

    /**
     * One thing he does: what he shouts (null: nothing), how near and how far his foe may be, how likely he is to choose it, the ticks
     * before he does it again, and from which part of the fight on (1 or 2).
     */
    public record Act(String shout, double least, double most, int weight, int rest, int phase, List<Stroke> strokes) {
        public double ticks() {
            double sum = 0.0;
            for (Stroke s : this.strokes) {
                sum += s.ticks();
            }
            return sum;
        }

        /** Never chosen: the answer to a blow that met his guard, or the opening of the second part. */
        public boolean answer() {
            return this.weight == 0;
        }

        /** The stroke {@code t} ticks into the act, and through {@code start} the tick it began; the last one once it is over. */
        public Stroke at(double t, double[] start) {
            double before = 0.0;
            for (int i = 0; i < this.strokes.size(); i++) {
                Stroke s = this.strokes.get(i);
                if (t < before + s.ticks() || i == this.strokes.size() - 1) {
                    start[0] = before;
                    return s;
                }
                before += s.ticks();
            }
            throw new IllegalStateException("an act without strokes");
        }
    }

    /** The colours of what flies from their blades: its glow. */
    static final int GHOST_FIRE = 0x3FA8FF;
    static final int STAR = 0xFFD76A;
    static final int STORM = 0xB4ECFF;
    static final int EMBER = 0xFF6A1E;
    static final int BLOOD_MOON = 0xF0264F;

    /** The warlords, from the weakest. */
    public enum Who {
        SOJIN("sojin", "Sojin", "THE ASHEN RONIN", Strongholds.Keep.DOJO, Katana.DRAGONBONE, Faction.PIRATE, 1.0, 1_500.0, 24.0F, 0.33, 14, GHOST_FIRE,
            "sword_guard", null, "sword_draw", "Ashwalker", "The Ashen Ronin", 6_000, 1.0) {
            @Override
            List<Act> make() {
                return List.of(
                    act(null, 0.0, 4.2, 6, 0, 1,
                        stroke("sword_kesa", 0, 11, 1.0, step(1, 2.4), blade(4, 7, 1.0)),
                        stroke("sword_gyaku_kesa", 0, 11, 1.05, step(1, 2.0), blade(4, 7, 1.0)),
                        stroke("sword_kiriage", 0, 14, 1.0, step(1, 2.0), blade(4, 7, 1.3))),
                    act(null, 0.0, 3.4, 3, 60, 1, stroke("sword_pivot_cut", 0, 15, 1.0, whirl(5, 10, 1.3, 3.2))),
                    act("Ember Step!", 4.0, 15.0, 6, 110, 1,
                        stroke("sword_iai_drawn", 0, 24, 1.2),
                        stroke("sword_quick_cut", 0, 16, 1.0, dash(2, 7, 2.2, 12))),
                    act("Pyre Crane!", 6.0, 40.0, 5, 100, 1,
                        stroke("sword_makko", 0, 7, 0.55),
                        stroke("sword_makko", 7, 17, 1.0, slash(7.5, 1.6, 5))),
                    act(null, 0.0, 0.0, 0, 0, 2,
                        stroke("sword_charge", 0, 26, 1.0),
                        stroke("sword_pivot_cut", 0, 15, 1.0, whirl(5, 10, 1.0, 6), haki(5, 0.5, 11))),
                    act("Pyre Crane!", 5.0, 40.0, 5, 90, 2,
                        stroke("sword_kesa", 0, 11, 1.0, slash(5, 1.1, 4)),
                        stroke("sword_gyaku_kesa", 0, 11, 1.0, slash(5, 1.1, 4)),
                        stroke("sword_makko", 0, 17, 1.0, slash(7.5, 1.6, 6))),
                    act("Ember Step!", 3.0, 16.0, 5, 120, 2,
                        stroke("sword_iai_drawn", 0, 20, 1.3),
                        stroke("sword_quick_cut", 0, 12, 1.0, dash(2, 7, 2.0, 12)),
                        stroke("sword_iai_drawn", 6, 18, 1.4),
                        stroke("sword_quick_cut", 0, 16, 1.0, dash(2, 7, 2.0, 12))));
            }
        },
        SERAPHINE("seraphine", "Admiral Seraphine Voss", "THE FALLING STAR", Strongholds.Keep.BASTION, Katana.YAKUZA_KASEN, Faction.MARINE, 1.12, 5_000.0, 75.0F, 0.28, 18, STAR,
            "sword_guard", null, "sword_draw", "Starbreaker", "The Falling Star", 16_000, 2.0) {
            @Override
            List<Act> make() {
                return List.of(
                    act(null, 0.0, 5.0, 5, 0, 1,
                        stroke("sword_kesa", 0, 12, 0.9, step(1, 2.2), blade(4, 7, 1.0)),
                        stroke("sword_gyaku_kesa", 0, 14, 0.9, step(1, 2.0), blade(4, 7, 1.1))),
                    act(null, 4.0, 13.0, 4, 120, 1,
                        stroke("sword_iai_drawn", 0, 26, 1.1),
                        stroke("sword_quick_cut", 0, 16, 0.95, dash(2, 7, 1.8, 9))),
                    act("Undertow!", 3.0, 18.0, 5, 110, 1,
                        stroke("sword_charge", 0, 20, 0.95),
                        stroke("sword_tsuki", 3, 14, 0.9, gust(5, 1.5, 20))),
                    act("Kneel.", 0.0, 24.0, 5, 220, 1,
                        stroke("sword_plunge", 0, 6, 0.5),
                        stroke("sword_plunge", 6, 14, 0.2, press(6.5, 14, 0.22, 7.5)),
                        stroke("sword_plunge", 14, 17, 0.8)),
                    act("Come down!", 0.0, 44.0, 4, 280, 1,
                        stroke("sword_draw_cut", 6, 13, 0.4, meteors(8, 2.0, 2)),
                        stroke("sword_charge", 0, 26, 1.2)),
                    act(null, 0.0, 0.0, 0, 0, 2,
                        stroke("sword_plunge", 0, 6, 0.45),
                        stroke("sword_plunge", 6, 17, 0.5, gust(7, 0.4, 14), haki(7, 0.4, 14))),
                    act("Fall, all of you!", 0.0, 44.0, 6, 340, 2,
                        stroke("sword_draw_cut", 6, 13, 0.4, meteors(8, 1.8, 7)),
                        stroke("sword_charge", 0, 26, 1.0)));
            }
        },
        HALVARD("halvard", "Halvard", "THE STORM JARL", Strongholds.Keep.HALL, Katana.MURAKUMOGIRI, Faction.PIRATE, 2.05, 9_000.0,
            110.0F, 0.27, 20, STORM, "sword_guard_naginata", "sword_idle_naginata", "sword_kiriage_naginata", "Stormbreaker", "The Storm Jarl", 28_000, 3.0) {
            @Override
            List<Act> make() {
                return List.of(
                    act(null, 0.0, 7.5, 6, 0, 1,
                        stroke("sword_kesa_naginata", 0, 11, 0.75, step(1, 2.0), blade(3.5, 8, 1.0)),
                        stroke("sword_gyaku_kesa_naginata", 0, 14, 0.75, step(1, 2.0), blade(4, 9, 1.1))),
                    act(null, 0.0, 7.0, 4, 90, 1, stroke("sword_pivot_cut_naginata", 0, 15, 0.7, whirl(4, 10, 1.4, 4.0))),
                    act(null, 0.0, 9.0, 5, 70, 1,
                        stroke("sword_makko_naginata", 0, 6, 0.4),
                        stroke("sword_makko_naginata", 6, 17, 0.75, slam(9, 1.8, 3.2))),
                    act("North wind!", 7.0, 40.0, 5, 130, 1,
                        stroke("sword_charge_naginata", 0, 20, 0.8),
                        stroke("sword_release_naginata", 0, 15, 0.7, slash(2, 1.6, 9))),
                    act(null, 9.0, 34.0, 5, 160, 1,
                        stroke("sword_plunge_naginata", 0, 7.5, 0.4, leap(2, 7.5)),
                        stroke("sword_plunge_naginata", 7.5, 17, 0.7, slam(7.6, 2.1, 4.2))),
                    act("The storm is my hall!", 0.0, 0.0, 0, 0, 2,
                        stroke("sword_charge_naginata", 0, 26, 0.9),
                        stroke("sword_plunge_naginata", 6, 17, 0.6, haki(8, 0.8, 16))),
                    act("North wind!", 5.0, 44.0, 5, 150, 2,
                        stroke("sword_kesa_naginata", 0, 11, 0.7, slash(5.5, 1.2, 8)),
                        stroke("sword_gyaku_kesa_naginata", 0, 12, 0.7, slash(6, 1.2, 8)),
                        stroke("sword_makko_naginata", 0, 17, 0.7, slam(9, 2.0, 5.0))));
            }
        },
        RASHOMARU("rashomaru", "Rashomaru", "THE OGRE OF THE BURNING GATE", Strongholds.Keep.ONI, Katana.IRON_MACE, Faction.PIRATE, 2.2, 14_000.0, 190.0F, 0.29, 18, EMBER,
            "sword_guard_mace", "sword_idle_mace", "sword_makko_mace", "Ogrebane", "The Burning Gate", 50_000, 4.0) {
            @Override
            List<Act> make() {
                return List.of(
                    act(null, 0.0, 7.5, 6, 0, 1,
                        stroke("sword_kesa_mace", 0, 24, 1.4, step(2, 2.2), blade(8, 14, 1.0)),
                        stroke("sword_gyaku_kesa_mace", 0, 28, 1.4, step(2, 2.0), blade(8, 14, 1.1))),
                    act(null, 0.0, 8.0, 5, 70, 1,
                        stroke("sword_makko_mace", 0, 12, 0.8),
                        stroke("sword_makko_mace", 12, 34, 1.4, slam(16.6, 1.8, 3.6))),
                    act(null, 0.0, 7.0, 3, 90, 1, stroke("sword_pivot_cut_mace", 0, 30, 1.4, whirl(10, 20, 1.4, 3.8))),
                    act("Gatecrash!", 4.0, 26.0, 6, 170, 1,
                        stroke("sword_charge_mace_haki", 0, 30, 1.0),
                        stroke("sword_release_mace_haki", 1, 18, 0.85, dash(3, 7, 3.0, 20))),
                    act("Burning moon!", 9.0, 36.0, 5, 190, 1,
                        stroke("sword_aerial_wheel_mace", 0, 18, 0.76, leap(2, 18)),
                        stroke("sword_aerial_wheel_mace", 18, 30, 1.0, slam(18.2, 2.4, 4.6))),
                    act("Now I am awake!", 0.0, 0.0, 0, 0, 2,
                        stroke("sword_charge_mace_haki", 0, 24, 0.9),
                        stroke("sword_makko_mace", 12, 34, 1.2, haki(16.6, 0.8, 18))),
                    act("Gatecrash!", 4.0, 26.0, 6, 210, 2,
                        stroke("sword_charge_mace_haki", 0, 20, 1.2),
                        stroke("sword_release_mace_haki", 1, 14, 0.9, dash(3, 7, 2.6, 20)),
                        stroke("sword_charge_mace_haki", 0, 12, 1.2),
                        stroke("sword_release_mace_haki", 1, 18, 0.85, dash(3, 7, 2.6, 20))));
            }
        },
        VALERIA("valeria", "Valeria Noctis", "THE NIGHT QUEEN", Strongholds.Keep.GOTHIC, Katana.YORU, Faction.PIRATE, 1.08, 16_000.0, 175.0F, 0.35, 12,
            BLOOD_MOON, "sword_guard", null, "sword_draw_yoru", "Nightfall", "The Night Queen", 60_000, 4.5) {
            @Override
            List<Act> make() {
                return List.of(
                    act(null, 0.0, 5.0, 6, 0, 1,
                        stroke("sword_kesa", 0, 10, 1.1, step(1, 2.6), blade(4, 7, 1.0)),
                        stroke("sword_gyaku_yoko", 0, 10, 1.1, step(1, 2.2), blade(4, 7, 1.0)),
                        stroke("sword_makko", 2, 17, 1.1, step(4, 2.2), blade(6.5, 9, 1.5))),
                    act(null, 0.0, 4.0, 3, 70, 1, stroke("sword_pivot_cut", 0, 15, 1.1, whirl(5, 10, 1.3, 4.2))),
                    act(null, 5.0, 44.0, 5, 40, 1, stroke("sword_yoko", 0, 13, 0.9, slash(5, 1.3, 5))),
                    act(null, 6.0, 44.0, 5, 150, 1,
                        stroke("sword_kesa", 0, 10, 1.1, slash(5, 1.0, 5)),
                        stroke("sword_gyaku_kesa", 0, 10, 1.1, slash(5, 1.0, 5)),
                        stroke("sword_yoko", 0, 13, 1.1, slash(5, 1.1, 6))),
                    act(null, 4.0, 18.0, 5, 110, 1,
                        stroke("sword_iai_drawn", 0, 18, 1.3),
                        stroke("sword_quick_cut", 0, 16, 1.1, dash(2, 7, 2.0, 15))),
                    act(null, 0.0, 10.0, 4, 160, 1, stroke("sword_guard", 0, 36, 1.0, guard(3, 36))),
                    act(null, 0.0, 0.0, 0, 0, 1, stroke("sword_quick_cut", 1, 16, 1.2, dash(2.5, 6.5, 1.6, 9))),
                    act("Then see the night itself.", 0.0, 0.0, 0, 0, 2,
                        stroke("sword_charge", 0, 26, 0.8),
                        stroke("sword_release", 0, 15, 0.9, slash(1.5, 2.2, 18), haki(1.5, 0.5, 16))),
                    act("Midnight.", 6.0, 48.0, 5, 320, 2,
                        stroke("sword_charge", 0, 26, 0.7),
                        stroke("sword_release", 0, 15, 0.9, slash(1.5, 3.4, 22))),
                    act(null, 5.0, 44.0, 5, 170, 2,
                        stroke("sword_kesa", 0, 9, 1.3, slash(5, 1.0, 6)),
                        stroke("sword_gyaku_kesa", 0, 9, 1.3, slash(5, 1.0, 6)),
                        stroke("sword_yoko", 0, 9, 1.3, slash(5, 1.0, 6)),
                        stroke("sword_makko", 2, 17, 1.2, slash(7.3, 1.6, 10))));
            }
        };

        /** The name in commands and quests ("warlord:halvard"), the name on his bar, what the introduction calls him. */
        public final String key;
        public final String label;
        public final String title;
        public final Strongholds.Keep keep;
        public final Katana blade;
        public final Faction side;
        /** How many times a player's size. */
        public final double size;
        public final double health;
        /** His plain cut's damage. */
        public final float damage;
        public final double speed;
        /** The ticks between two acts. */
        public final int pause;
        public final int glow;
        /** His clip between acts, as he waits for someone to come (null: the weapon put away, at his ease), and as he takes them on. */
        public final String guard;
        public final String idle;
        public final String rise;
        /** The title won by beating him; his quest's name; the Hexes beside his blade; what he is worth in legends' experience. */
        public final String honour;
        public final String quest;
        public final int hexes;
        public final double worth;
        private List<Act> acts;

        Who(String key, String label, String title, Strongholds.Keep keep, Katana blade, Faction side, double size, double health, float damage, double speed,
            int pause, int glow, String guard, String idle, String rise, String honour, String quest, int hexes, double worth) {
            this.key = key;
            this.label = label;
            this.title = title;
            this.keep = keep;
            this.blade = blade;
            this.side = side;
            this.size = size;
            this.health = health;
            this.damage = damage;
            this.speed = speed;
            this.pause = pause;
            this.glow = glow;
            this.guard = guard;
            this.idle = idle;
            this.rise = rise;
            this.honour = honour;
            this.quest = quest;
            this.hexes = hexes;
            this.worth = worth;
        }

        abstract List<Act> make();

        public synchronized List<Act> acts() {
            if (this.acts == null) {
                this.acts = this.make();
            }
            return this.acts;
        }

        /** The place of the act that opens the second part of the fight. */
        public int turning() {
            return this.first(2);
        }

        /** The place of the act that answers a blow on his guard, or -1. */
        public int answer() {
            return this.first(1);
        }

        private int first(int phase) {
            List<Act> all = this.acts();
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).answer() && all.get(i).phase() == phase) {
                    return i;
                }
            }
            return -1;
        }

        public static Who of(String key) {
            for (Who who : values()) {
                if (who.key.equals(key)) {
                    return who;
                }
            }
            return null;
        }

        /** Who guards {@code blade}, or null. */
        public static Who guards(Katana blade) {
            for (Who who : values()) {
                if (who.blade == blade) {
                    return who;
                }
            }
            return null;
        }
    }

    /** How near a player comes before he takes them on, how far from his ground's middle he goes after them, how far they are let go. */
    public static final double WAKES = 13.0;
    public static final double LEASH = 30.0;
    public static final double LOST = 52.0;
    /** Struck from farther off than this he takes nothing: he is fought, not hunted from the next hill. */
    public static final double FAIR = 60.0;
    /** His introduction (ticks), and how long after the last foe is gone he stands healed at his place again. */
    public static final int INTRO = 70;
    public static final int FORGETS = 200;
    /** The share of his health at which the second part of the fight opens, and how much sooner his acts come in it. */
    public static final double TURN = 0.5;
    public static final double HASTE = 0.75;
    /** What gets through his guard. */
    public static final double GLANCE = 0.15;
    /** How long until he is back once beaten (ticks: an hour), and how far everyone must be from his ground for it. */
    public static final long BACK = 72_000L;
    public static final double UNSEEN = 48.0;
    /** A meteor's fall (ticks), the ticks between two, how wide it bursts. */
    public static final int FALL = 34;
    public static final int BETWEEN = 7;
    public static final double CRATER = 4.2;
    /** A field presses this often (ticks). */
    public static final int PRESSES = 5;
    /** How far a cut sent flying goes, and its speed (blocks a tick). */
    public static final double FLIES = 46.0;
    public static final double FLIGHT = 1.7;

    private WarlordRules() {
    }

    static Act act(String shout, double least, double most, int weight, int rest, int phase, Stroke... strokes) {
        return new Act(shout, least, most, weight, rest, phase, List.of(strokes));
    }

    static Stroke stroke(String clip, double from, double to, double speed, Blow... blows) {
        return new Stroke(clip, from, to, speed, List.of(blows));
    }

    static Blow blade(double at, double to, double power) {
        return new Blow(Hit.BLADE, at, to, power, 0.0);
    }

    static Blow step(double at, double size) {
        return new Blow(Hit.STEP, at, at, 0.0, size);
    }

    static Blow slash(double at, double power, double size) {
        return new Blow(Hit.SLASH, at, at, power, size);
    }

    static Blow dash(double at, double to, double power, double size) {
        return new Blow(Hit.DASH, at, to, power, size);
    }

    static Blow slam(double at, double power, double size) {
        return new Blow(Hit.SLAM, at, at, power, size);
    }

    static Blow whirl(double at, double to, double power, double size) {
        return new Blow(Hit.WHIRL, at, to, power, size);
    }

    static Blow leap(double at, double to) {
        return new Blow(Hit.LEAP, at, to, 0.0, 0.0);
    }

    static Blow gust(double at, double power, double size) {
        return new Blow(Hit.GUST, at, at, power, size);
    }

    static Blow press(double at, double to, double power, double size) {
        return new Blow(Hit.PRESS, at, to, power, size);
    }

    static Blow meteors(double at, double power, int count) {
        return new Blow(Hit.METEORS, at, at, power, count);
    }

    static Blow haki(double at, double power, double size) {
        return new Blow(Hit.HAKI, at, at, power, size);
    }

    static Blow guard(double at, double to) {
        return new Blow(Hit.GUARD, at, to, 0.0, 0.0);
    }

    /** Whether {@code blow} is behind his foes' reach at the clip tick {@code clip} (GUARD). */
    public static boolean guarding(Act act, double t) {
        if (act == null || t < 0.0 || t >= act.ticks()) {
            return false;
        }
        double[] start = new double[1];
        Stroke s = act.at(t, start);
        double clip = s.clip(t - start[0]);
        for (Blow b : s.blows()) {
            if (b.hit() == Hit.GUARD && clip >= b.at() && clip <= b.to()) {
                return true;
            }
        }
        return false;
    }

    /**
     * His next act: one of those his foe's distance allows, in this part of the fight, rested ({@code ready} by place), each as likely as
     * its weight, never the one he has just done when there is another; -1 if none will do (he goes nearer).
     */
    public static int choose(Who who, double distance, int phase, boolean[] ready, int last, DoubleSupplier random) {
        List<Act> all = who.acts();
        for (int pass = 0; pass < 2; pass++) {
            int sum = 0;
            for (int i = 0; i < all.size(); i++) {
                sum += open(all.get(i), distance, phase) && ready[i] && (pass == 1 || i != last) ? all.get(i).weight() : 0;
            }
            if (sum == 0) {
                continue;
            }
            double pick = random.getAsDouble() * sum;
            for (int i = 0; i < all.size(); i++) {
                if (open(all.get(i), distance, phase) && ready[i] && (pass == 1 || i != last)) {
                    pick -= all.get(i).weight();
                    if (pick < 0.0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private static boolean open(Act act, double distance, int phase) {
        return act.weight() > 0 && act.phase() <= phase && distance >= act.least() && distance <= act.most();
    }

    /** What he says: as he takes someone on, as one of them falls, as he falls. */
    public static String[] hello(Who who) {
        return switch (who) {
            case SOJIN -> new String[] {"I burned my last banner years ago. Draw.", "The fire here is out. Will you light it again?"};
            case SERAPHINE -> new String[] {"This is a Navy fortress. You have until the count of three.", "Brave of you to walk in by the front gate."};
            case HALVARD -> new String[] {"A guest! Bar the doors, and bring my blade!", "Ha! The storm has blown me something to break!"};
            case RASHOMARU -> new String[] {"Who knocks at my gate?", "Small bones. Loud steps. Come closer."};
            case VALERIA -> new String[] {"You came all this way to kneel? How sweet.", "Mind the carpet, darling. Blood never comes out."};
        };
    }

    public static String[] won(Who who) {
        return switch (who) {
            case SOJIN -> new String[] {"Ash to ash.", "Your blade was heavier than your will."};
            case SERAPHINE -> new String[] {"Take them away.", "Three. I did count."};
            case HALVARD -> new String[] {"Up, up! The feast has only begun!", "Good heart. Poor footing."};
            case RASHOMARU -> new String[] {"Is that all?", "The gate stays shut."};
            case VALERIA -> new String[] {"Come back when you are interesting.", "Good night."};
        };
    }

    public static String fell(Who who) {
        return switch (who) {
            case SOJIN -> "There... that is how it used to feel. Take the blade.";
            case SERAPHINE -> "Enter it in the log, then... that you stood, and I fell.";
            case HALVARD -> "Ha... now that is a story worth a song.";
            case RASHOMARU -> "The gate... is yours.";
            case VALERIA -> "So the night ends after all... keep the blade sharp for me.";
        };
    }
}
