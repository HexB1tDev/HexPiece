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

import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.client.gun.GunSight;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.gun.BulletItem;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunLoot;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.gun.Shot;
import com.hexhaki.piece.gun.ShotArt;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.ui.ScopeView;
import java.io.File;

/**
 * The guns: one bullet at a time out of the pack, loaded again by themselves; under Armament Haki the ball flies pure black, far faster and
 * through blocks. The rules, the clips' names and their files, the timings the server and the clips share, the first person's holds.
 */
public final class GunTests {
    private GunTests() {
    }

    public static void main(String[] args) throws Exception {
        rules();
        anims();
        clips();
        aim();
        sight();
        rifle();
        raised();
        named();
        wounds();
        lens();
        bullets();
        Check.done("GunTests");
    }

    /** A gun held up is on the look as everybody sees it: its clips, the blend between them, who says so and who draws it. */
    static void raised() throws Exception {
        Check.that(GunAnims.aimed(GunAnims.RAISED) && !GunAnims.firing(GunAnims.RAISED) && !GunAnims.aimed(GunAnims.HOLD)
            && !GunAnims.aimed(GunAnims.RELOAD) && !GunAnims.aimed(GunAnims.NONE), "held up is on the look, and no shot");
        for (int b = 0; b < GunAnims.BUCKETS; b++) {
            Check.that(GunAnims.firing(GunAnims.SHOT + b) && GunAnims.aimed(GunAnims.SHOT + b) && GunAnims.aimed(GunAnims.FIRE + b), "a shot out of it is a shot");
            Check.that(GunAnims.SHOT + b <= Byte.MAX_VALUE && GunAnims.SHOT + b >= GunAnims.FIRE + GunAnims.BUCKETS, "its own codes");
            Check.near(GunAnims.along(GunAnims.pitchOf(b)), b, 1.0E-6, "each clip's own pitch is that clip's alone");
            for (int act : new int[] {GunAnims.RAISED, GunAnims.SHOT, GunAnims.FIRE}) {
                for (Gun gun : Gun.values()) {
                    File clip = new File("src/main/resources/assets/hexhaki/player_animation/" + GunAnims.look(gun, act) + b + ".json");
                    Check.that(clip.isFile(), "the clip " + clip.getName());
                    if (act != GunAnims.RAISED) {
                        Check.that(length(clip) == gun.spec().fireTicks(), "the shot as long as it takes: " + clip.getName());
                    }
                }
            }
        }
        Check.that(GunAnims.along(-90.0F) == 0.0F && GunAnims.along(90.0F) == GunAnims.BUCKETS - 1.0F, "no look past the clips");
        for (float pitch = -90.0F; pitch < 90.0F; pitch += 0.5F) {
            Check.that(Math.abs(GunAnims.along(pitch + 0.5F) - GunAnims.along(pitch)) <= 0.5F / GunAnims.STEP + 1.0E-5F, "and no jump on the way");
        }
        Check.that(GunAnims.look(Gun.FLINTLOCK, GunAnims.HOLD) == null && GunAnims.look(Gun.LONGARM, GunAnims.RELOAD) == null, "lowered and loading are single clips");
        String server = source("server/GunServer.java");
        Check.that(server.contains("HoldupServer.aims(player) ? GunAnims.RAISED : GunAnims.HOLD")
            && server.contains("hold.anim == GunAnims.RAISED ? GunAnims.SHOT : GunAnims.FIRE"), "the server says when it is up, and the shot starts from there");
        String client = source("client/gun/GunClient.java");
        Check.that(client.contains("LookPose.of(player, look)") && client.contains("GunAnims.aimed(anim(id))"), "everybody sees it follow the look, the body with it");
        String marine = source("client/npc/SeaGuns.java");
        Check.that(marine.contains("Stances.pose(two") && marine.contains("Stances.barrel(two"), "a Marine holds a gun as anybody taught does");
    }

    private static String source(String path) throws java.io.IOException {
        return java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/" + path));
    }

    /** The six named guns: two of each rank, equal in strength, seldom found, one plate to a name, a shot of its own each. */
    static void named() throws Exception {
        java.util.Set<Shot> shots = new java.util.HashSet<>();
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (Gun gun : Gun.values()) {
            String id = "hexhaki:gun_" + gun.key();
            GunRules.Spec spec = gun.spec();
            Check.that(lang.contains("\"item.hexhaki.gun_" + gun.key() + "\": \"" + gun.title() + "\""), "its name in the language file: " + gun);
            Check.that(!gun.description().toLowerCase(java.util.Locale.ROOT).contains("laugh"), "no last island in its story");
            if (gun.rank() < 0) {
                Check.that(gun.shot() == Shot.LEAD && RankTag.rank(id) == null, "a common gun has lead and no plate");
                continue;
            }
            Check.that(shots.add(gun.shot()) && gun.shot().says != null, "a shot of its own: " + gun);
            Check.that(RankTag.rank(id) == FruitRanks.Rank.values()[gun.rank()] && RankTag.behind(gun.title(), RankTag.rank(id)).length() == 1, "one plate behind its name");
            GunRules.Spec plain = GunRules.of(gun.twoHanded() ? Gun.LONGARM : Gun.FLINTLOCK);
            Check.that(spec.damage() >= 1.4F * plain.damage() && spec.hakiDamage() >= 1.29F * plain.hakiDamage() && spec.hakiDamage() > spec.damage(), "it hits far harder: " + gun);
            float after = com.hexhaki.piece.server.Wounds.TAKES + (gun.shot() == Shot.FIRE ? Shot.BURNS : 0);
            Check.that(spec.damage() + after < 20.0F && spec.hakiDamage() + after < 20.0F, "and no one ball takes a whole life, the wound and the fire counted: " + gun);
            Check.that(spec.aim() == plain.aim() && spec.reload() == plain.reload() && spec.clips().equals(plain.clips()), "as slow to load, the same clips");
            double times = gun.scoped() ? 3.0 : 1.0;
            Check.that(Math.abs(spec.speed() - times * plain.speed()) < 1.0E-9 && Math.abs(spec.hakiSpeed() - times * plain.hakiSpeed()) < 1.0E-9 && spec.hakiSpeed() > spec.speed(),
                "the scoped rifle's ball three times as fast as a rifle's, and faster still with Haki");
            for (boolean haki : new boolean[] {false, true}) {
                Check.that(GunRules.life(gun, haki) * GunRules.speed(gun, haki) >= spec.range() && GunRules.life(gun, haki) >= 2, "it flies its whole range");
            }
            for (Gun other : Gun.values()) {
                Check.that(other.rank() < 0 || other.twoHanded() != gun.twoHanded() || other.spec().damage() == spec.damage() && other.spec().hakiDamage() == spec.hakiDamage(),
                    "no named gun is the stronger one");
            }
            java.awt.image.BufferedImage icon = javax.imageio.ImageIO.read(new File("src/main/resources/assets/hexhaki/textures/item/gun/" + gun.key() + "_icon.png"));
            Check.that(icon.getWidth() == icon.getHeight() && icon.getWidth() >= 32, "its icon");
        }
        for (int rank = ChestArt.RARE; rank <= ChestArt.MYTHICAL; rank++) {
            Check.that(GunLoot.of(rank).size() == 2, "two guns of each rank");
        }
        java.util.Random random = new java.util.Random(7L);
        int draws = 400_000;
        double[] share = new double[ChestArt.MYTHICAL + 1];
        for (int chest = ChestArt.COMMON; chest <= ChestArt.MYTHICAL; chest++) {
            java.util.Map<Gun, Integer> found = new java.util.EnumMap<>(Gun.class);
            for (int i = 0; i < draws; i++) {
                Gun gun = GunLoot.found(chest, random::nextInt);
                if (gun != null) {
                    Check.that(gun.rank() >= ChestArt.RARE && gun.rank() <= chest, "nothing finer than its chest");
                    found.merge(gun, 1, Integer::sum);
                    share[chest] += 1.0 / draws;
                }
            }
            for (int rank = ChestArt.RARE; rank <= ChestArt.MYTHICAL; rank++) {
                int a = found.getOrDefault(GunLoot.of(rank).get(0), 0);
                int b = found.getOrDefault(GunLoot.of(rank).get(1), 0);
                Check.that(Math.abs(a - b) <= 6.0 * Math.sqrt(a + b + 1.0), "both of a rank as likely");
                Check.that(rank != ChestArt.MYTHICAL || a + b <= 0.02 * draws, "a mythical gun is very rare");
            }
        }
        Check.that(share[ChestArt.COMMON] == 0.0 && share[ChestArt.UNCOMMON] == 0.0 && share[ChestArt.RARE] > 0.0 && share[ChestArt.RARE] < 0.012
            && share[ChestArt.LEGENDARY] > share[ChestArt.RARE] && share[ChestArt.MYTHICAL] > share[ChestArt.LEGENDARY] && share[ChestArt.MYTHICAL] < 0.1, "the finer the chest, the likelier, and seldom");
        Check.that(source("fleet/CrateLoot.java").split("GunLoot.into\\(", -1).length == 3 && source("server/VaultServer.java").contains("GunLoot.found(")
            && source("treasure/BuriedChest.java").contains("GunLoot.found("), "in ships' chests, beasts', vaults' and buried ones");
        String market = source("market/Goods.java");
        Check.that(!market.contains("gun_"), "nobody buys or sells one");
        String server = source("server/GunShots.java");
        Check.that(server.contains("boolean firm = com.hexhaki.piece.boss.BossGuard.immovable(other);") && server.contains("|| safe > 10"), "no boss is thrown; no cut opens the way for another's blow");
        // what is drawn: something from every shot, never too much, nothing left after its time, and the shooter's own sight clear
        for (Shot shot : Shot.values()) {
            for (double speed : new double[] {GunRules.FLINTLOCK.speed(), GunRules.LONGARM.hakiSpeed(), GunRules.SCOPED_RIFLE.hakiSpeed()}) {
                int most = 0;
                for (double t = 0.5; t < 40.0; t += 1.5) {
                    int[] quads = {0};
                    double[] widest = {0.0};
                    double end = 24.0 / speed;
                    FireMesh.Sink sink = (xyz, argb) -> {
                        quads[0]++;
                        for (double v : xyz) {
                            Check.that(Double.isFinite(v), "a corner that is somewhere");
                        }
                        widest[0] = Math.max(widest[0], Math.hypot(xyz[0], xyz[1]) / Math.max(0.5, xyz[2]));
                    };
                    ShotArt.along(0.0, 0.0, 1.0);
                    ShotArt.Path side = (ticks, out) -> {
                        out[0] = 5.0;
                        out[1] = -0.5;
                        out[2] = ticks * speed - 8.0;
                    };
                    ShotArt.trail(sink, shot, side, speed, t, end, 1.0, t, 3);
                    if (t >= end) {
                        ShotArt.burst(sink, shot, 5.0, -0.5, 16.0, 0.0, 0.0, 1.0, true, 1.0, t - end, t, 3);
                    }
                    most = Math.max(most, quads[0]);
                    Check.that(t < end + shot.after() + 1.0 || quads[0] == 0, "gone in its time: " + shot);
                    widest[0] = 0.0;
                    ShotArt.trail(sink, shot, (ticks, out) -> {
                        out[0] = 0.02;
                        out[1] = -0.03;
                        out[2] = ticks * speed;
                    }, speed, t, 1.0E9, 1.0, t, 3);
                    Check.that(widest[0] < 0.11, "down the barrel it stays thin: " + shot + " " + widest[0]);
                }
                Check.that(shot == Shot.LEAD ? most == 0 : most > 60 && most < 16_000, "what a shot draws: " + shot + " " + most);
            }
        }
    }

    /** The Dead Reckoning's glass: closer than any other aim, the mouse slower by as much, the lens round the sight's own middle. */
    static void lens() {
        int glasses = 0;
        for (Gun gun : Gun.values()) {
            glasses += gun.scoped() ? 1 : 0;
            Check.that(gun.scoped() == gun.spec().zoom() > 0.5, "only a glass brings it so close");
        }
        double zoom = Gun.DEAD_RECKONING.spec().zoom();
        Check.that(glasses == 1 && Gun.DEAD_RECKONING.scoped() && 1.0 / (1.0 - zoom) > 3.0, "one gun has it: more than three times");
        Check.that(ScopeView.near(0.0) == 0.0 && ScopeView.near(1.0) == 1.0 && ScopeView.steady(zoom, 0.0) == 1.0 && Math.abs(ScopeView.steady(zoom, 1.0) - (1.0 - zoom)) < 1.0E-9, "up to the eye, and steady");
        for (int[] size : new int[][] {{427, 240}, {320, 240}, {960, 540}, {480, 200}}) {
            int[] seen = {0};
            boolean[][] dark = new boolean[size[0]][size[1]];
            com.hexhaki.piece.ui.UiCanvas canvas = new com.hexhaki.piece.ui.UiCanvas() {
                @Override
                public void fill(int x0, int y0, int x1, int y1, int argb) {
                    seen[0]++;
                    for (int x = Math.max(0, x0); (argb >>> 24) > 250 && x < Math.min(size[0], x1); x++) {
                        for (int y = Math.max(0, y0); y < Math.min(size[1], y1); y++) {
                            dark[x][y] = true;
                        }
                    }
                }

                @Override
                public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
                }

                @Override
                public void text(String text, int x, int y, int argb, boolean shadow) {
                }

                @Override
                public int width(String text) {
                    return 6 * text.length();
                }

                @Override
                public void face(int x, int y, int side) {
                }

                @Override
                public void push() {
                }

                @Override
                public void translate(float x, float y) {
                }

                @Override
                public void scale(float factor) {
                }

                @Override
                public void pop() {
                }
            };
            int cx = GunSight.middle(size[0]);
            int cy = GunSight.middle(size[1]);
            ScopeView.paint(canvas, size[0], size[1], cx, cy, 0.0, 30.0);
            Check.that(seen[0] == 0, "nothing of it with the rifle down");
            ScopeView.paint(canvas, size[0], size[1], cx, cy, 1.0, 30.0);
            Check.that(dark[1][1] && dark[size[0] - 2][1] && dark[1][size[1] - 2] && dark[size[0] - 2][size[1] - 2], "dark to the corners");
            int r = (int) (size[1] * ScopeView.LENS * 0.8);
            for (int x = cx - r / 2; x <= cx + r / 2; x++) {
                for (int y = cy - r / 2; y <= cy + r / 2; y++) {
                    Check.that(!dark[x][y], "clear in the middle");
                }
            }
        }
    }

    /** Every ball and every blade opens a wound: the first two stacks of the five, never deeper, whoever cuts and however often. */
    static void wounds() throws Exception {
        int open = 0;
        for (int cut = 0; cut < 50; cut++) {
            open += com.hexhaki.piece.server.Wounds.adds(open);
        }
        Check.that(open == com.hexhaki.piece.server.Wounds.MOST && open == 2, "a storm of cuts bleeds no more than two stacks");
        for (int deep = 2; deep <= 5; deep++) {
            Check.that(com.hexhaki.piece.server.Wounds.adds(deep) == 0, "and never deepens another's");
        }
        Check.that(com.hexhaki.piece.sword.BladeTrait.BLEED_TICKS > com.hexhaki.piece.server.Wounds.LASTS, "the blades made for it bleed longer");
        for (Katana blade : Katana.values()) {
            Check.that(com.hexhaki.piece.server.Wounds.cuts(blade) == (blade.category() != Katana.Category.MACE), "an edge cuts, a mace does not: " + blade);
        }
        Check.that(com.hexhaki.piece.server.Wounds.cuts(null), "and so does a plain edge");
        Check.that(source("server/GunShots.java").contains("Wounds.open(ball.owner, other)") && source("server/SwordServer.java").contains("Wounds.cut(user, target,")
            && source("server/HakiSlashes.java").contains("Wounds.cut(slash.owner, other,") && source("server/WarlordMoves.java").contains("Wounds.cut(w, e,"),
            "from a ball, a cut, a flying slash and a warlord's blade");
    }

    static void rules() {
        Check.that(GunRules.speed(true) >= 2.5 * GunRules.speed(false), "a Haki ball is much, much faster");
        Check.that(GunRules.drop(true, 30) == 0.0 && GunRules.drop(false, 30) > 0.0, "a Haki ball flies straight, a plain one falls");
        Check.that(GunRules.drop(false, 10) < 0.7, "a plain ball falls little over its first 32 blocks");
        Check.that(GunRules.life(false) * GunRules.SPEED >= GunRules.RANGE && GunRules.life(true) * GunRules.HAKI_SPEED >= GunRules.RANGE,
            "both reach the range");
        Check.that(GunRules.PIERCE == 10, "the owner's 10 blocks at most");
        int through = 0;
        while (GunRules.through(true, through)) {
            through++;
        }
        Check.that(through == 10, "a Haki ball goes through 10 blocks and the 11th stops it");
        Check.that(!GunRules.through(false, 0), "a plain ball goes through none");
        Check.that(GunRules.damage(true) > GunRules.damage(false), "a Haki ball hits harder");
        Check.that(!GunRules.ready(100, GunRules.loadedAt(100)), "one ball at a time: empty once fired");
        Check.that(GunRules.ready(GunRules.loadedAt(100), GunRules.loadedAt(100)), "loaded again when the reload ends");
        Check.that(GunRules.loadedAt(0) == GunAnims.FIRE_TICKS + GunRules.RELOAD, "the fire clip and the reload make up the wait");
        Check.that(Math.abs(GunRules.at(5.0, 2.0, 3.0, false, true) - (11.0 - GunRules.drop(false, 3.0))) < 1e-9, "a ball's height falls");
        Check.that(GunRules.at(5.0, 2.0, 3.0, true, true) == 11.0, "a Haki ball's does not");
        Check.that(!GunRules.spins(GunRules.SPIN_AFTER - 1) && GunRules.spins(GunRules.SPIN_AFTER)
            && GunRules.spins(GunRules.SPIN_AFTER + GunRules.SPIN_EVERY) && !GunRules.spins(GunRules.SPIN_AFTER + 1), "the spin now and then");
    }

    static void anims() {
        Check.that(GunAnims.bucket(-90.0F) == 0 && GunAnims.bucket(90.0F) == GunAnims.BUCKETS - 1, "the look's pitch clamped to the clips");
        for (int b = 0; b < GunAnims.BUCKETS; b++) {
            Check.that(GunAnims.bucket(GunAnims.pitchOf(b)) == b, "each clip's own pitch is its bucket");
            Check.that(GunAnims.bucket(GunAnims.pitchOf(b) + GunAnims.STEP / 2.0F - 0.01F) == b, "half a step on is still the bucket");
        }
        Check.that(GunAnims.bucket(0.0F) == 3, "a level look is the middle clip");
        Check.that(GunAnims.firing(GunAnims.FIRE) && GunAnims.firing(GunAnims.FIRE + GunAnims.BUCKETS - 1)
            && !GunAnims.firing(GunAnims.RELOAD) && !GunAnims.firing(GunAnims.HOLD), "the fire codes");
        Check.that(GunAnims.name(GunAnims.HOLD, false, false, false).equals(GunAnims.IDLE), "still: the idle");
        Check.that(GunAnims.name(GunAnims.HOLD, true, false, false).equals(GunAnims.WALK), "walking");
        Check.that(GunAnims.name(GunAnims.HOLD, true, true, false).equals(GunAnims.RUN), "sprinting");
        Check.that(GunAnims.name(GunAnims.HOLD, false, false, true).equals(GunAnims.SPIN), "the spin");
        Check.that(GunAnims.name(GunAnims.NONE, false, false, false) == null, "no gun, no clip");
        Check.that(GunAnims.ballInHand(GunAnims.RELOAD, GunAnims.BALL_FROM) && !GunAnims.ballInHand(GunAnims.RELOAD, GunAnims.BALL_AT),
            "the ball in the hand until it reaches the muzzle");
        Check.that(GunAnims.ballInMuzzle(GunAnims.RELOAD, GunAnims.BALL_AT) == 0.0F
            && GunAnims.ballInMuzzle(GunAnims.RELOAD, GunAnims.BALL_HOME) < 0.0F, "then into the muzzle, and gone");
        Check.that(GunAnims.BALL_HOME < GunRules.RELOAD, "the ball home before the reload ends");
        for (Gun gun : Gun.values()) {
            Check.that(gun.category() == Katana.Category.GUN && gun.kindLine().startsWith("Gun"), "every gun is a Gun, its tooltip says so");
            Check.that(Gun.byOrdinal(gun.ordinal()) == gun, "by ordinal");
        }
        Check.that(Gun.byOrdinal(-1) == null && Gun.byOrdinal(Gun.values().length) == null, "no gun past the list");
    }

    /** Every clip a gun can play is in the jar's animations (tools/gun_anims.py), with the length the server waits for. */
    static void clips() {
        File folder = new File("src/main/resources/assets/hexhaki/player_animation");
        if (!folder.isDirectory()) {
            return; // run from elsewhere: the names are checked above
        }
        String[] names = {GunAnims.IDLE, GunAnims.WALK, GunAnims.RUN, GunAnims.SPIN, GunAnims.SPIN_DRAW, GunAnims.RELOAD_CLIP};
        for (String name : names) {
            Check.that(new File(folder, name + ".json").isFile(), "the clip " + name);
        }
        for (int b = 0; b < GunAnims.BUCKETS; b++) {
            Check.that(new File(folder, GunAnims.fireClip(b) + ".json").isFile(), "the fire clip " + b);
        }
        Check.that(length(new File(folder, GunAnims.RELOAD_CLIP + ".json")) == GunRules.RELOAD, "the reload clip is the reload's length");
        Check.that(length(new File(folder, GunAnims.fireClip(3) + ".json")) == GunAnims.FIRE_TICKS, "a fire clip is the shot's length");
        Check.that(length(new File(folder, GunAnims.SPIN_DRAW + ".json")) == GunAnims.DRAW_TICKS, "the draw clip is the draw's length");
        Check.that(length(new File(folder, GunAnims.SPIN + ".json")) == GunAnims.SPIN_TICKS, "the spin clip is the spin's length");
    }

    /**
     * 4.2.1: the gun aimed in first person (gun/GunAimView): the barrel on the crosshair's line far ahead, the muzzle just under the
     * crosshair, the kick settled by the reload, the ball in the left fingertips reaching the muzzle's mouth when it goes in, every
     * frame finite, and no arm's cut-off shoulder end ever on the screen (the first-person arm is a bare 12 px box).
     */
    static void aim() {
        for (boolean slim : new boolean[] {false, true}) {
            for (float age = 0; age < 200; age += 7.3F) {
                GunAimView.View v = GunAimView.view(1.0F, GunAnims.HOLD, 0.0F, slim, 0.0F, age);
                double[] m = v.muzzle();
                double[] w = v.way();
                // the barrel's line at the crosshair's distance CONVERGE ahead
                double t = (GunAimView.CONVERGE + m[2]) / -w[2];
                double off = Math.hypot(m[0] + w[0] * t, m[1] + w[1] * t);
                Check.that(Math.toDegrees(Math.atan2(off, GunAimView.CONVERGE)) < 0.5, "the aimed barrel on the crosshair's line, breathing");
                double below = Math.toDegrees(Math.atan2(-m[1], -m[2]));
                double aside = Math.toDegrees(Math.atan2(Math.abs(m[0]), -m[2]));
                Check.that(below > 0.5 && below < 8.5 && aside < 6.0, "the muzzle just under the crosshair (" + below + ", " + aside + ")");
                finite(v, "aimed");
            }
        }
        int fire = GunAnims.FIRE + GunAnims.bucket(0.0F);
        Check.that(GunAimView.kick(fire, GunRules.AIM - 0.01F) == 0.0, "no kick before the shot");
        Check.near(GunAimView.kick(fire, GunRules.AIM + 1.0F), 1.0, 1e-9, "the kick at its height a tick after the shot");
        Check.that(GunAimView.kick(fire, GunAnims.FIRE_TICKS) < 0.035, "the kick settled when the reload takes over");
        double last = 2.0;
        for (float t = GunRules.AIM + 1.0F; t <= GunAnims.FIRE_TICKS; t += 0.25F) {
            double k = GunAimView.kick(fire, t);
            Check.that(k <= last, "the kick only settles");
            last = k;
        }
        for (float t = 0; t <= GunAnims.FIRE_TICKS; t += 0.25F) {
            finite(GunAimView.view(1.0F, fire, t, false, 0.0F, t), "the shot");
        }
        // the reload: the ball reaches the muzzle's mouth as it goes in, the hands come and go
        GunAimView.View in = GunAimView.view(1.0F, GunAnims.RELOAD, GunAnims.BALL_AT - 0.001F, false, 0.0F, 0.0F);
        Check.that(in.ball() != null, "the ball in the fingertips until it goes in");
        double[] tip = {in.ball()[0][1], in.ball()[0][2], in.ball()[0][3]};
        double[] mouth = {in.muzzle()[0] + in.way()[0] * 0.045, in.muzzle()[1] + in.way()[1] * 0.045, in.muzzle()[2] + in.way()[2] * 0.045};
        Check.that(Math.hypot(Math.hypot(tip[0] - mouth[0], tip[1] - mouth[1]), tip[2] - mouth[2]) < 0.005, "the ball at the muzzle's mouth");
        Check.that(GunAimView.view(1.0F, GunAnims.RELOAD, GunAnims.BALL_AT, false, 0.0F, 0.0F).ballIn() == 0.0F, "then in the muzzle");
        Check.that(GunAimView.view(1.0F, GunAnims.RELOAD, 0.0F, false, 0.0F, 0.0F).left() == null
            && GunAimView.view(1.0F, GunAnims.RELOAD, GunRules.RELOAD, false, 0.0F, 0.0F).left() == null, "no left hand outside the reload");
        GunAimView.View end = GunAimView.view(1.0F, GunAnims.RELOAD, GunRules.RELOAD, false, 0.0F, 0.0F);
        GunAimView.View aimed = GunAimView.view(1.0F, GunAnims.HOLD, 0.0F, false, 0.0F, 0.0F);
        Check.that(Math.abs(end.muzzle()[1] - aimed.muzzle()[1]) < 1e-6 && Math.abs(end.muzzle()[2] - aimed.muzzle()[2]) < 1e-6,
            "the reload ends back in the aim");
        // every half tick of the rise, the shot and the reload: finite, and no arm's cut end on the screen
        for (boolean slim : new boolean[] {false, true}) {
            for (float a = 0; a <= 1.0001F; a += 0.05F) {
                screen(GunAimView.view(a, GunAnims.HOLD, 0.0F, slim, 0.0F, 0.0F), slim, "rising " + a);
            }
            for (float t = 0; t <= GunAnims.FIRE_TICKS; t += 0.5F) {
                screen(GunAimView.view(1.0F, fire, t, slim, 0.0F, 0.0F), slim, "the shot at " + t);
                whole(GunAimView.view(1.0F, fire, t, slim, 0.0F, 0.0F), slim, "the shot at " + t);
            }
            for (float t = 0; t <= GunRules.RELOAD; t += 0.5F) {
                GunAimView.View v = GunAimView.view(1.0F, GunAnims.RELOAD, t, slim, 0.0F, 0.0F);
                finite(v, "the reload");
                screen(v, slim, "the reload at " + t);
                for (float low : new float[] {0.0F, 0.3F, 0.7F}) {
                    screen(GunAimView.view(low, GunAnims.RELOAD, t, slim, 0.0F, 0.0F), slim, "the relaxed reload at " + t);
                }
            }
        }
        // held relaxed, neither gun leaves the view nor lies over the crosshair
        for (Gun gun : Gun.values()) {
            held(gun);
            for (float age = 0; age < 200; age += 9.1F) {
                double[] m = GunAimView.view(gun, 0.0F, GunAnims.HOLD, 0.0F, false, 0.0F, age).muzzle();
                double down = Math.toDegrees(Math.atan2(-m[1], -m[2]));
                Check.that(down > 5.0 && down < 28.0 && Math.toDegrees(Math.atan2(Math.abs(m[0]), -m[2])) < 30.0, gun.key() + " in view, its muzzle low: " + down);
            }
        }
        // the hand's field of view onto the world's: the same where they match, smaller where the world's is narrower
        Check.near(GunAimView.fovScale(70.0, 70.0), 1.0, 1e-12, "no zoom, the same place");
        Check.that(GunAimView.fovScale(70.0 * 0.78, 70.0) < 0.8, "zoomed in, the world's point nearer the middle");
    }

    /** The bullets: made of iron and powder, one a shot out of the pack, a click without any, and some beside every gun that is found. */
    static void bullets() throws Exception {
        String res = "src/main/resources/";
        String recipe = java.nio.file.Files.readString(java.nio.file.Path.of(res + "data/hexhaki/recipes/bullet.json"));
        Check.that(recipe.contains("minecraft:iron_ingot") && recipe.contains("minecraft:gunpowder") && recipe.contains("\"hexhaki:bullet\"")
            && recipe.contains("\"count\": " + BulletItem.MADE), "the recipe makes as many as the item says");
        for (String file : new String[] {"assets/hexhaki/models/item/bullet.json", "assets/hexhaki/textures/item/gun/bullet_icon.png",
            "data/hexhaki/advancements/recipes/combat/bullet.json"}) {
            Check.that(java.nio.file.Files.exists(java.nio.file.Path.of(res + file)), "there: " + file);
        }
        Check.that(java.nio.file.Files.readString(java.nio.file.Path.of(res + "assets/hexhaki/lang/en_us.json")).contains("\"item.hexhaki.bullet\": \"Bullet\""),
            "named");
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/GunServer.java"));
        int spent = server.indexOf("if (free(player) || BulletItem.spend(player)) {");
        Check.that(spent > 0 && server.indexOf("shoot(player, gun, hold.aim);") > spent && server.split("shoot\\(player, gun, hold.aim\\)", -1).length == 2,
            "no ball leaves a gun but for a bullet spent");
        String fire = server.substring(server.indexOf("public static void fire("));
        Check.that(fire.indexOf("if (!armed(player)) {") > 0 && fire.indexOf("if (!armed(player)) {") < fire.indexOf("set(player, hold,"), "without one it is never raised to fire");
        Check.that(server.split("GunAnims.RELOAD, now", -1).length == 2 && server.split("armed\\(player\\) \\? GunAnims.RELOAD", -1).length == 3,
            "nothing is loaded with no bullets left");
        java.util.Random random = new java.util.Random(246);
        int guns = 0;
        for (int rank = 0; rank <= 4; rank++) {
            for (int n = 0; n < 4000; n++) {
                java.util.List<String[]> chest = com.hexhaki.piece.fleet.CrateLoot.stores(rank, n % 2 == 0 ? "pirate" : "marine", random::nextInt);
                int shots = 0;
                int lists = 0;
                boolean gun = false;
                for (String[] one : chest) {
                    gun |= one[0].startsWith("hexhaki:gun_");
                    if (one[0].equals(BulletItem.ITEM)) {
                        lists++;
                        shots += Integer.parseInt(one[1]);
                    }
                }
                guns += gun ? 1 : 0;
                Check.that(lists <= 1 && shots <= 64 && (!gun || shots >= 6), "a chest with a gun has bullets for it, once: " + lists + ", " + shots);
            }
        }
        Check.that(guns > 200, "guns were found (" + guns + ")");
        for (int n = 0; n < 500; n++) {
            int left = GunLoot.fallen(random::nextInt);
            Check.that(left >= 2 && left <= 6, "a fallen gunner's bullets");
        }
    }

    /** The right hand is closed round {@code gun}'s grip and in view, relaxed and aimed, and its trigger is over the fist's front, not out of the hand. */
    private static void held(Gun gun) {
        double edge = Math.tan(Math.toRadians(35.0));
        for (float up : new float[] {0.0F, 1.0F}) {
            GunAimView.View v = GunAimView.view(gun, up, GunAnims.HOLD, 0.0F, false, 0.0F, 0.0F);
            double[][] arm = mul(mul(apply(v.right()), move(-5.0 / 16.0, 2.0 / 16.0, 0.0)), turnZ(0.1));
            double[] fist = point(arm, -1.0 / 16.0, 8.5 / 16.0, 0.0);
            Check.that(-fist[1] / -fist[2] < edge * 0.95 && Math.abs(fist[0]) / -fist[2] < edge * 1.2, gun.key() + ": the hand in view, aimed " + up);
            double[][] frame = apply(v.gun());
            float[] trigger = gun.trigger();
            double k = Gun.SCALE * GunAimView.larger(gun);
            double[] at = point(frame, trigger[0] * k, trigger[1] * k, trigger[2] * k);
            double far = Math.sqrt(Math.pow(at[0] - fist[0], 2) + Math.pow(at[1] - fist[1], 2) + Math.pow(at[2] - fist[2], 2)) * 16.0;
            Check.that(far > 1.5 && far < 4.5, gun.key() + ": the trigger a finger from the fist (" + far + " px, aimed " + up + ")");
            Check.that(at[1] > fist[1] && at[2] < fist[2], gun.key() + ": the gun over the hand and ahead of it");
            Check.that((v.left() != null) == gun.twoHanded(), gun.key() + ": a long gun in both hands");
        }
        for (float up = 0.0F; up <= 1.001F; up += 0.25F) {
            gripped(gun, GunAimView.view(gun, up, GunAnims.HOLD, 0.0F, false, 0.0F, 0.0F), "aimed " + up);
        }
        if (!gun.twoHanded()) {
            for (float t = 0.0F; t <= gun.spec().reload(); t += 0.5F) {
                GunAimView.View v = GunAimView.view(gun, 1.0F, GunAnims.RELOAD, t, false, 0.0F, 0.0F);
                double[] fist = point(mul(mul(apply(v.right()), move(-5.0 / 16.0, 2.0 / 16.0, 0.0)), turnZ(0.1)), -1.0 / 16.0, 8.5 / 16.0, 0.0);
                Check.that(-fist[1] / -fist[2] < edge * 1.05 && Math.abs(fist[0]) / -fist[2] < edge * 1.4, gun.key() + ": the hand on the grip seen as it loads, at " + t);
            }
        }
    }

    /**
     * How {@code gun} lies in the right hand as the eye has it: the forearm runs back from the grip toward the eye; a pistol's handle is
     * inside the fist, its end hidden behind the hand, never lying on the arm; a long gun's stock is seen over the hand.
     */
    private static void gripped(Gun gun, GunAimView.View v, String what) {
        double[][] arm = mul(mul(apply(v.right()), move(-5.0 / 16.0, 2.0 / 16.0, 0.0)), turnZ(0.1));
        double[] fist = point(arm, -1.0 / 16.0, 8.5 / 16.0, 0.0);
        double[] elbow = point(arm, -1.0 / 16.0, -2.0 / 16.0, 0.0);
        Check.that(elbow[2] - fist[2] > 0.2, gun.key() + ": the forearm comes from behind the hand, " + what + " (" + (elbow[2] - fist[2]) + ")");
        double barrel = Math.toDegrees(Math.atan2(-v.way()[0], -v.way()[2]));
        double forearm = Math.toDegrees(Math.atan2(elbow[0] - fist[0], elbow[2] - fist[2]));
        Check.that(Math.abs(barrel) < 9.0, gun.key() + ": the barrel points ahead, " + what + " (" + barrel + ")");
        Check.that(Math.abs(forearm - barrel) < 17.0, gun.key() + ": the forearm in line with the barrel, " + what + " (" + forearm + ", " + barrel + ")");
        double[][] frame = apply(v.gun());
        double k = Gun.SCALE * GunAimView.larger(gun);
        if (gun.twoHanded()) {
            Check.that(!behind(arm, point(frame, 0.0, 1.0 * k, 0.6 * k)), gun.key() + ": the stock's neck seen over the hand, " + what);
            return;
        }
        double[] middle = within(arm, point(frame, 0.0, -0.7 * k, 0.4 * k));
        Check.that(Math.abs(middle[0] + 1.0) < 2.0 && middle[1] > 5.0 && middle[1] < 10.0 && Math.abs(middle[2]) < 2.0, gun.key() + ": the handle in the fist, " + what);
        Check.that(behind(arm, point(frame, 0.0, -1.6 * k, 1.2 * k)), gun.key() + ": the handle's end behind the hand, not on the arm, " + what);
        Check.that(!behind(arm, point(frame, 0.0, 3.0 * k, -4.0 * k)), gun.key() + ": the lock seen over the hand, " + what);
    }

    /** {@code p} (view space) in the arm's own px. */
    private static double[] within(double[][] arm, double[] p) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                out[i] += arm[j][i] * (p[j] - arm[j][3]) * 16.0;
            }
        }
        return out;
    }

    /** Whether the right arm (its 12 px box) is between the eye and {@code p}. */
    private static boolean behind(double[][] arm, double[] p) {
        for (int i = 1; i < 400; i++) {
            double[] at = within(arm, new double[] {p[0] * i / 400.0, p[1] * i / 400.0, p[2] * i / 400.0});
            if (at[0] > -3.0 && at[0] < 1.0 && at[1] > -2.0 && at[1] < 10.0 && Math.abs(at[2]) < 2.0) {
                return true;
            }
        }
        return false;
    }

    static void finite(GunAimView.View v, String what) {
        for (float[][] steps : new float[][][] {v.gun(), v.right(), v.left(), v.ball()}) {
            if (steps != null) {
                for (float[] s : steps) {
                    for (float x : s) {
                        Check.that(Float.isFinite(x), what + ": every step finite");
                    }
                }
            }
        }
        for (double x : v.muzzle()) {
            Check.that(Double.isFinite(x), what + ": the muzzle finite");
        }
    }

    /** No arm's cut-off end (its box's shoulder face) in a 70 degree view, whatever the screen's shape: under its bottom or behind. */
    static void screen(GunAimView.View v, boolean slim, String what) {
        double edge = Math.tan(Math.toRadians(35.0)) + 0.02;
        for (int side = 0; side < 2; side++) {
            float[][] steps = side == 0 ? v.right() : v.left();
            if (steps == null) {
                continue;
            }
            boolean right = side == 0;
            double[][] m = apply(steps);
            double[] pivot = {right ? -5.0 : 5.0, slim ? 2.5 : 2.0, 0.0};
            m = mul(m, move(pivot[0] / 16.0, pivot[1] / 16.0, pivot[2] / 16.0));
            m = mul(m, turnZ(right ? 0.1 : -0.1));
            double width = slim ? 3.0 : 4.0;
            double x0 = right ? 1.0 - width : -1.0;
            double x1 = right ? 1.0 : width - 1.0;
            for (double x : new double[] {x0, x1}) {
                for (double z : new double[] {-2.0, 2.0}) {
                    double[] p = point(m, x / 16.0, -2.0 / 16.0, z / 16.0);
                    double depth = -p[2];
                    boolean off = depth <= 0.05 || p[1] / depth < -edge;
                    Check.that(off, what + ": the " + (right ? "right" : "left") + " arm's cut end off the screen");
                }
            }
        }
    }

    /** The right hand and its wrist are in front of the eye, never cut open by the view's near plane (0.05). */
    static void whole(GunAimView.View v, boolean slim, String what) {
        double[][] m = mul(apply(v.right()), move(-5.0 / 16.0, (slim ? 2.5 : 2.0) / 16.0, 0.0));
        m = mul(m, turnZ(0.1));
        for (double x : new double[] {slim ? -2.0 : -3.0, 1.0}) {
            for (double y : new double[] {6.0, 10.0}) {
                for (double z : new double[] {-2.0, 2.0}) {
                    double depth = -point(m, x / 16.0, y / 16.0, z / 16.0)[2];
                    Check.that(depth > 0.09, what + ": the hand whole before the eye (" + depth + ")");
                }
            }
        }
    }

    static double[][] apply(float[][] steps) {
        double[][] m = move(0, 0, 0);
        for (float[] s : steps) {
            switch ((int) s[0]) {
                case 0 -> m = mul(m, move(s[1], s[2], s[3]));
                case 3 -> m = mul(m, turnZ(Math.toRadians(s[1])));
                case 4 -> m = mul(m, axisAngle(Math.toRadians(s[1]), s[2], s[3], s[4]));
                default -> throw new AssertionError("a step the aim never takes: " + s[0]);
            }
        }
        return m;
    }

    static double[][] move(double x, double y, double z) {
        return new double[][] {{1, 0, 0, x}, {0, 1, 0, y}, {0, 0, 1, z}, {0, 0, 0, 1}};
    }

    static double[][] turnZ(double a) {
        return axisAngle(a, 0, 0, 1);
    }

    static double[][] axisAngle(double a, double x, double y, double z) {
        double n = Math.sqrt(x * x + y * y + z * z);
        x /= n;
        y /= n;
        z /= n;
        double c = Math.cos(a);
        double s = Math.sin(a);
        double k = 1 - c;
        return new double[][] {{c + x * x * k, x * y * k - z * s, x * z * k + y * s, 0}, {y * x * k + z * s, c + y * y * k, y * z * k - x * s, 0},
            {z * x * k - y * s, z * y * k + x * s, c + z * z * k, 0}, {0, 0, 0, 1}};
    }

    static double[][] mul(double[][] a, double[][] b) {
        double[][] r = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                for (int k = 0; k < 4; k++) {
                    r[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return r;
    }

    static double[] point(double[][] m, double x, double y, double z) {
        return new double[] {m[0][0] * x + m[0][1] * y + m[0][2] * z + m[0][3], m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3],
            m[2][0] * x + m[2][1] * y + m[2][2] * z + m[2][3]};
    }

    /**
     * 4.9.4: the owner's Marine Longarm ("takes longer to load but deals more damage by default without haki projectiles go through 2
     * blocks (MAX) and with haki on, the projectile is insanely fast ... with haki the bullet goes through 20 blocks and deals more damage
     * as well (more than the pistol with haki on) right click also goes to first person like the pistol"): its numbers against the
     * pistol's, its clips (named, in the jar, as long as the server waits), its first-person aim (on the crosshair's line, both hands,
     * no arm's cut end on the screen in any frame of the rise, the shot or the reload).
     */
    static void rifle() {
        Gun rifle = Gun.LONGARM;
        Gun pistol = Gun.FLINTLOCK;
        GunRules.Spec r = rifle.spec();
        GunRules.Spec p = pistol.spec();
        Check.that(rifle.twoHanded() && !pistol.twoHanded(), "the rifle in both hands, the pistol in one");
        Check.that(r.reload() > p.reload() && GunRules.loadedAt(rifle, 0) > GunRules.loadedAt(pistol, 0), "the rifle takes longer to load");
        Check.that(r.damage() > p.damage(), "more damage than the pistol without Haki");
        Check.that(r.hakiDamage() > p.hakiDamage() && r.hakiDamage() > r.damage(), "and more than the pistol's with Haki");
        int plain = 0;
        while (GunRules.through(rifle, false, plain)) {
            plain++;
        }
        int haki = 0;
        while (GunRules.through(rifle, true, haki)) {
            haki++;
        }
        Check.that(plain == 2 && haki == 20, "through 2 blocks at most without Haki, 20 with it (" + plain + ", " + haki + ")");
        Check.that(GunRules.pierces(rifle, false) && !GunRules.pierces(pistol, false) && GunRules.pierces(pistol, true),
            "the pistol's plain ball stops at the first block, as before");
        Check.that(GunRules.speed(rifle, true) >= 2.0 * GunRules.speed(pistol, true), "the rifle's Haki ball insanely fast");
        Check.that(GunRules.speed(rifle, false) > GunRules.speed(pistol, false), "its plain ball faster than the pistol's");
        Check.that(GunRules.life(rifle, true) * r.hakiSpeed() >= r.range() && GunRules.life(rifle, false) * r.speed() >= r.range(),
            "both of its balls reach its range");
        Check.that(GunRules.drop(rifle, true, 10) == 0.0 && GunRules.drop(rifle, false, 10) < GunRules.drop(pistol, false, 10),
            "flatter than the pistol's");
        Check.that(GunRules.of(null) == p && GunRules.of(pistol) == p && GunRules.FLINTLOCK.reload() == GunRules.RELOAD
            && GunRules.FLINTLOCK.aim() == GunRules.AIM && GunRules.FLINTLOCK.hakiPierce() == GunRules.PIERCE, "the pistol's numbers unchanged");
        Check.that(r.ballFrom() < r.ballAt() && r.ballAt() < r.ballHome() && r.ballHome() < r.thumpAt() && r.thumpAt() < r.cockAt()
            && r.cockAt() < r.reload(), "the reload's moments in order");
        Check.that(r.zoom() > p.zoom() && r.zoom() < 0.5, "the rifle's aim zooms closer");
        // the clips: its own set, the pistol's untouched
        Check.that(GunAnims.name(rifle, GunAnims.HOLD, false, false, false).equals("rifle_idle")
            && GunAnims.name(rifle, GunAnims.HOLD, false, false, true).equals("rifle_spin")
            && GunAnims.name(rifle, GunAnims.FIRE + 2, false, false, false).equals("rifle_fire_2")
            && GunAnims.name(rifle, GunAnims.RELOAD, false, false, false).equals("rifle_reload")
            && GunAnims.name(rifle, GunAnims.DRAW, false, false, false).equals("rifle_draw")
            && GunAnims.name(rifle, GunAnims.NONE, false, false, false) == null, "the rifle's clips");
        Check.that(GunAnims.name(pistol, GunAnims.HOLD, true, true, false).equals(GunAnims.RUN), "the pistol's own");
        Check.that(GunAnims.ballInHand(rifle, GunAnims.RELOAD, r.ballFrom()) && !GunAnims.ballInHand(rifle, GunAnims.RELOAD, r.ballAt())
            && GunAnims.ballInMuzzle(rifle, GunAnims.RELOAD, r.ballAt()) == 0.0F
            && GunAnims.ballInMuzzle(rifle, GunAnims.RELOAD, r.ballHome()) < 0.0F, "the rifle's ball: in the hand, then the muzzle");
        File folder = new File("src/main/resources/assets/hexhaki/player_animation");
        if (folder.isDirectory()) {
            for (String name : new String[] {"rifle_idle", "rifle_walk", "rifle_run", "rifle_spin", "rifle_draw", "rifle_reload"}) {
                Check.that(new File(folder, name + ".json").isFile(), "the clip " + name);
            }
            for (int b = 0; b < GunAnims.BUCKETS; b++) {
                Check.that(length(new File(folder, "rifle_fire_" + b + ".json")) == r.fireTicks(), "the rifle's fire clip " + b);
            }
            Check.that(length(new File(folder, "rifle_reload.json")) == r.reload(), "the rifle's reload clip is its reload's length");
            Check.that(length(new File(folder, "rifle_draw.json")) == r.drawTicks(), "its draw");
            Check.that(length(new File(folder, "rifle_spin.json")) == r.fidgetTicks(), "its flourish");
        }
        // the model's places: the trigger behind the fore-end, the fore-end behind the muzzle, the butt behind the trigger
        Check.that(rifle.butt()[2] > rifle.trigger()[2] && rifle.trigger()[2] > rifle.fore()[2] && rifle.fore()[2] > rifle.muzzle()[2]
            && rifle.hammer() != null && pistol.fore() == null && pistol.hammer() == null, "the rifle's places in order");
        float[] f = pistol.finger();
        Check.that(Math.abs(f[0]) < 1e-6 && Math.abs(f[1] - 1.96F) < 1e-4 && Math.abs(f[2] - 0.21F) < 1e-4, "the pistol's finger as it was");
        // first person: aimed on the crosshair's line, the muzzle just under it, the left hand always there
        for (boolean slim : new boolean[] {false, true}) {
            for (float age = 0; age < 200; age += 9.1F) {
                GunAimView.View v = GunAimView.view(rifle, 1.0F, GunAnims.HOLD, 0.0F, slim, 0.0F, age);
                double[] m = v.muzzle();
                double[] w = v.way();
                double t = (GunAimView.CONVERGE + m[2]) / -w[2];
                double off = Math.hypot(m[0] + w[0] * t, m[1] + w[1] * t);
                Check.that(Math.toDegrees(Math.atan2(off, GunAimView.CONVERGE)) < 0.6, "the rifle's barrel on the crosshair's line");
                double below = Math.toDegrees(Math.atan2(-m[1], -m[2]));
                double aside = Math.toDegrees(Math.atan2(Math.abs(m[0]), -m[2]));
                Check.that(below > 0.5 && below < 9.0 && aside < 7.0, "the rifle's muzzle just under the crosshair (" + below + ", " + aside + ")");
                Check.that(v.left() != null, "both hands on it");
                finite(v, "the rifle aimed");
            }
            int fire = GunAnims.FIRE + GunAnims.bucket(0.0F);
            for (float a = 0; a <= 1.0001F; a += 0.05F) {
                screen(GunAimView.view(rifle, a, GunAnims.HOLD, 0.0F, slim, 0.0F, 0.0F), slim, "the rifle rising " + a);
            }
            for (float t = 0; t <= r.fireTicks(); t += 0.5F) {
                GunAimView.View v = GunAimView.view(rifle, 1.0F, fire, t, slim, 0.0F, 0.0F);
                finite(v, "the rifle's shot");
                screen(v, slim, "the rifle's shot at " + t);
                whole(v, slim, "the rifle's shot at " + t);
            }
            for (float t = 0; t <= r.reload(); t += 0.5F) {
                GunAimView.View v = GunAimView.view(rifle, 1.0F, GunAnims.RELOAD, t, slim, 0.0F, 0.0F);
                finite(v, "the rifle's reload");
                screen(v, slim, "the rifle's reload at " + t);
                for (float low : new float[] {0.0F, 0.3F, 0.7F}) {
                    screen(GunAimView.view(rifle, low, GunAnims.RELOAD, t, slim, 0.0F, 0.0F), slim, "the rifle's relaxed reload at " + t);
                }
            }
        }
        GunAimView.View in = GunAimView.view(rifle, 1.0F, GunAnims.RELOAD, r.ballAt() - 0.001F, false, 0.0F, 0.0F);
        Check.that(in.ball() != null, "the rifle's ball in the fingertips until it goes in");
        double[] tip = {in.ball()[0][1], in.ball()[0][2], in.ball()[0][3]};
        double[] mouth = {in.muzzle()[0] + in.way()[0] * 0.045, in.muzzle()[1] + in.way()[1] * 0.045, in.muzzle()[2] + in.way()[2] * 0.045};
        Check.that(Math.hypot(Math.hypot(tip[0] - mouth[0], tip[1] - mouth[1]), tip[2] - mouth[2]) < 0.005, "at the rifle's mouth");
        GunAimView.View end = GunAimView.view(rifle, 1.0F, GunAnims.RELOAD, r.reload(), false, 0.0F, 0.0F);
        GunAimView.View aimed = GunAimView.view(rifle, 1.0F, GunAnims.HOLD, 0.0F, false, 0.0F, 0.0F);
        Check.that(Math.abs(end.muzzle()[1] - aimed.muzzle()[1]) < 1e-6 && Math.abs(end.muzzle()[2] - aimed.muzzle()[2]) < 1e-6,
            "the rifle's reload ends back in the aim");
        Check.that(GunAimView.view(pistol, 1.0F, GunAnims.HOLD, 0.0F, false, 0.0F, 0.0F).left() == null, "the pistol's aim one-handed");
    }

    /** 4.2.1 (the owner: "the crosshair needs to be fixed its a little broken"): the gun's sight symmetric about the middle pixel. */
    static void sight() {
        for (int size = 200; size < 1200; size += 7) {
            Check.that(GunSight.middle(size) == (size - 15) / 2 + 7, "the game's own middle pixel");
        }
        for (int gap : new int[] {2, 4}) {
            int cx = 100;
            int cy = 60;
            for (int grow = 0; grow < 2; grow++) {
                int[][] r = GunSight.sight(cx, cy, gap, 4, grow);
                // the dot: one pixel (grown, its outline) centred on the middle pixel
                Check.that(r[0][0] + r[0][2] == 2 * cx + 1 && r[0][1] + r[0][3] == 2 * cy + 1, "the dot centred");
                // left and right ticks mirror each other about the middle pixel, as do the upper and lower ones
                Check.that(r[1][0] + r[2][2] == 2 * cx + 1 && r[1][2] + r[2][0] == 2 * cx + 1 && r[1][1] == r[2][1] && r[1][3] == r[2][3],
                    "the side ticks mirrored");
                Check.that(r[3][1] + r[4][3] == 2 * cy + 1 && r[3][3] + r[4][1] == 2 * cy + 1 && r[3][0] == r[4][0] && r[3][2] == r[4][2],
                    "the upper and lower ticks mirrored");
                Check.that(r[1][2] - r[1][0] == 4 + 2 * grow && r[3][3] - r[3][1] == 4 + 2 * grow, "every tick the same length");
                Check.that(r[1][3] - r[1][1] == 1 + 2 * grow && r[3][2] - r[3][0] == 1 + 2 * grow, "every tick one pixel thick");
                Check.that(cx - r[1][2] + (grow == 0 ? 0 : 1) == gap && cy - r[3][3] + (grow == 0 ? 0 : 1) == gap, "the gap");
            }
            // the outlines never overlap (an overlap would draw a darker spot)
            int[][] o = GunSight.sight(cx, cy, gap, 4, 1);
            for (int i = 0; i < o.length; i++) {
                for (int j = i + 1; j < o.length; j++) {
                    boolean overlap = o[i][0] < o[j][2] && o[j][0] < o[i][2] && o[i][1] < o[j][3] && o[j][1] < o[i][3];
                    Check.that(!overlap, "outlines " + i + " and " + j + " apart");
                }
            }
        }
    }

    static int length(File file) {
        try {
            String text = new String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"endTick\":\\s*(\\d+)").matcher(text);
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (java.io.IOException failure) {
            return -1;
        }
    }
}
