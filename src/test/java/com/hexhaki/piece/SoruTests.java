package com.hexhaki.piece;

import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.soru.SoruSounds;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 5.2.8: the Soru Soru no Mi (the owner's input/soru spec). The soul bar never overflows, underflows or duplicates; the homies' synced
 * state round-trips; they float clear of their owner's head and never over the middle of the view, even breathing fire or held out; the
 * owner's six forms are all there with their attack models told apart; the moves end on time; every sound is Minecraft's own.
 */
public final class SoruTests {
    private SoruTests() {
    }

    public static void main(String[] args) throws Exception {
        souls();
        state();
        places();
        model();
        moves();
        heaven();
        ride();
        blitz();
        files();
        Check.done("SoruTests");
    }

    /** The owner: "Maximum capacity: 7 souls ... Prevent soul duplication, overflow and consumption below zero." */
    static void souls() {
        int s = 0;
        for (int i = 0; i < 20; i++) {
            s = SoruRules.gained(s);
            Check.that(s >= 0 && s <= SoruRules.MOST_SOULS, "souls: never past seven taking one after another");
        }
        Check.that(s == SoruRules.MOST_SOULS, "souls: the bar fills to seven");
        Check.that(SoruRules.gained(SoruRules.MOST_SOULS) == SoruRules.MOST_SOULS, "souls: none taken when full");
        Check.that(SoruRules.spent(1, 2) == 1, "souls: a cost one cannot pay takes nothing");
        Check.that(SoruRules.spent(3, 2) == 1 && SoruRules.spent(3, 3) == 0, "souls: paid exactly");
        Check.that(!SoruRules.affords(1, 2) && SoruRules.affords(2, 2) && SoruRules.affords(0, 0), "souls: affords");
        Check.that(SoruRules.clamp(-5) == 0 && SoruRules.clamp(99) == SoruRules.MOST_SOULS, "souls: a corrupt save is clamped");
        Check.that(SoruRules.gained(-3) >= 0, "souls: never below none");
    }

    static void state() {
        for (int p = 0; p < 2; p++) {
            for (int z = 0; z < 2; z++) {
                for (int shown = 0; shown < 2; shown++) {
                    int packed = SoruRules.pack(p, z, shown == 1);
                    Check.that(SoruRules.prometheus(packed) == p && SoruRules.zeus(packed) == z && SoruRules.shown(packed) == (shown == 1),
                        "state: each homie's own state and whether they show round-trip (" + p + z + shown + ")");
                }
            }
        }
    }

    /** Where they float: clear of the head, at the sides; breathing fire, above the line of sight at every pitch and yaw. */
    static void places() {
        double[] at = new double[3];
        for (int yaw = -180; yaw < 180; yaw += 15) {
            for (int k = 0; k < 2; k++) {
                SoruRules.anchor(10, 64, -5, yaw, k == 0, 0.0, at);
                double side = Math.hypot(at[0] - 10, at[2] + 5);
                Check.that(side >= SoruRules.SIDE - 1.0E-6, "places: a homie floats beside its owner, not over the head");
                Check.that(at[1] - 64 > 1.8 + 0.5, "places: a homie floats above its owner's head");
                // Prometheus on the right: the body's right is the facing crossed with up
                double r = Math.toRadians(yaw);
                double rx = -Math.cos(r);
                double rz = -Math.sin(r);
                double along = (at[0] - 10) * rx + (at[2] + 5) * rz;
                Check.that(k == 0 ? along > 1.0 : along < -1.0, "places: Prometheus right, Zeus left (yaw " + yaw + ")");
            }
            for (int pitch = -80; pitch <= 80; pitch += 20) {
                SoruRules.beamHome(0, 0, 0, yaw, pitch, at);
                double r = Math.toRadians(yaw);
                double p = Math.toRadians(pitch);
                double lx = -Math.sin(r) * Math.cos(p);
                double ly = -Math.sin(p);
                double lz = Math.cos(r) * Math.cos(p);
                double along = at[0] * lx + at[1] * ly + at[2] * lz;
                double off = Math.sqrt(Math.max(0.0, at[0] * at[0] + at[1] * at[1] + at[2] * at[2] - along * along));
                double angle = Math.toDegrees(Math.atan2(off, along));
                Check.that(angle > 45.0, "places: Prometheus breathing is well off the middle of the view (" + yaw + ", " + pitch + "): "
                    + angle);
            }
        }
        Check.that(Math.atan2(SoruRules.FIRST_LEFT, SoruRules.FIRST_AHEAD) > Math.toRadians(45.0),
            "places: Zeus held is at the edge of one's own view");
        Check.near(SoruRules.lungeAt(0), 0.0, 1e-9, "lunge: starts home");
        Check.near(SoruRules.lungeAt(SoruRules.STRIKE_AT), 1.0, 1e-9, "lunge: furthest as it strikes");
        Check.near(SoruRules.lungeAt(SoruRules.STRIKE_LENGTH), 0.0, 1e-9, "lunge: home again when over");
        Check.that(SoruRules.lunge(100) <= SoruRules.LUNGE_MOST, "lunge: never far from its owner");
    }

    /** The owner's six forms: Prometheus and Zeus each a normal and an attack model, Napoleon's hat and blade, mouths to breathe from. */
    static void model() throws Exception {
        HomieModel model;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.hom")) {
            model = HomieModel.read(in);
        }
        for (String name : new String[] {HomieModel.PROMETHEUS_CALM, HomieModel.PROMETHEUS_ENRAGED, HomieModel.ZEUS_CALM, HomieModel.ZEUS_ENRAGED,
            HomieModel.NAPOLEON_HAT, HomieModel.NAPOLEON_SWORD}) {
            HomieModel.Form form = model.form(name);
            Check.that(form != null && form.triangles() > 100, "model: the owner's " + name + " is there");
        }
        for (String name : new String[] {HomieModel.PROMETHEUS_CALM, HomieModel.PROMETHEUS_ENRAGED, HomieModel.ZEUS_CALM,
            HomieModel.ZEUS_ENRAGED}) {
            HomieModel.Form form = model.form(name);
            boolean eyes = false;
            boolean mouth = false;
            for (HomieModel.Part p : form.parts) {
                eyes |= p.motion == HomieModel.EYE;
                mouth |= p.motion == HomieModel.MOUTH || p.motion == HomieModel.JAW || p.motion == HomieModel.CAVITY;
            }
            Check.that(eyes, "model: " + name + " blinks (its eyes are found)");
            Check.that(mouth, "model: " + name + " breathes from its mouth (found)");
            Check.that(form.triangles() != model.form(name.endsWith("calm") ? name.replace("calm", "enraged") : name.replace("enraged", "calm"))
                .triangles(), "model: " + name + "'s attack model is its own, not the normal one recoloured");
        }
        // the faces only blink (the owner: "revert the smile and just make them blink"): shut within a blink, open between
        boolean shut = false;
        boolean open = false;
        for (int t = 0; t < 400; t++) {
            double b = SoruArt.blink(t, 5);
            shut |= b > 0.9;
            open |= b < 0.01;
        }
        Check.that(shut && open, "model: they blink and open their eyes again");
    }

    static void moves() {
        Check.that(SoruRules.BEAM_LEAST < SoruRules.BEAM_MAX && SoruRules.BEAM_DRAIN > 0.0, "moves: the fire drains while held, within its longest");
        int last = SoruRules.BOLT_TICKS[SoruRules.BOLT_TICKS.length - 1];
        Check.that(last < SoruRules.BARRAGE_LENGTH && SoruRules.BOLT_TICKS.length == SoruRules.BARRAGE_MOST, "moves: every bolt before the barrage ends");
        Check.that(SoruRules.POCUS_REACH == 2.0, "Soul Pocus: whoever is within two blocks (the owner's)");
        Check.that(SoruRules.POCUS_GRACE == 20, "Soul Pocus: one second of immortality");
        Check.that(SoruRules.POCUS_BREAK == 15.0, "Soul Pocus: fifteen blocks away and the soul slips back");
        Check.that(SoruRules.pull(true) == 200 && SoruRules.pull(false) == 100, "Soul Pocus: ten seconds from a player, five from anything else");
        Check.that(SoruRules.POCUS_COOL_SNAPPED > SoruRules.POCUS_COOL && SoruRules.POCUS_COOL > SoruRules.POCUS_COOL_MISSED,
            "Soul Pocus: a soul slipped back cools longer");
        Check.near(SoruRules.STRIKE_CHANCE, 0.1, 1e-9, "companions: one chance in ten");
        Check.that(SoruRules.STRIKE_EVERY == 100, "companions: every five seconds");
        Check.that(com.hexhaki.piece.server.SoruKit.MOVES.size() == 7,
            "kit: fire, barrage, Soul Pocus, Heavenly Fire, Thundercloud Rider, Heavenly Feuer Blitz and the companions");
    }

    /**
     * 5.2.9, V Heavenly Fire: Prometheus swells over the head (clear of it, his flames too), is thrown and flies there in time, lands
     * where aimed, blows up and burns, and comes home; his clip ends with the move and the ground fires stay in their disc.
     */
    static void heaven() {
        double[] at = new double[3];
        for (int yaw = -180; yaw < 180; yaw += 30) {
            SoruRules.heavenHome(4, 70, -2, yaw, at);
            Check.that(at[1] - 70 == SoruRules.HEAVEN_UP, "Heavenly Fire: he hangs high over the head");
        }
        Check.near(SoruRules.heavenSwell(0), SoruRules.ENRAGED_GROWTH, 1e-9, "Heavenly Fire: he starts at his attack size");
        double most = 0.0;
        for (double t = 0.0; t <= SoruRules.HEAVEN_THROW; t += 0.25) {
            double sw = SoruRules.heavenSwell(t);
            most = Math.max(most, sw);
            Check.that(sw >= SoruRules.ENRAGED_GROWTH - 1e-9, "Heavenly Fire: never smaller than his attack size while swelling");
        }
        Check.that(most > SoruRules.HEAVEN_GROWTH && most < SoruRules.HEAVEN_GROWTH * 1.2, "Heavenly Fire: a throb past full size, not a jump");
        // the swollen sun's lowest flame (client/soru/SoruFx: his body SUN_BODY 1.9 times his scale; SoruArt.sunAura's licks out to
        // 1.85 of it) stays over the head: eyes at 0, the head's top 0.2 above them
        double radius = SoruRules.PROMETHEUS_SCALE * most * 1.9;
        Check.that(SoruRules.HEAVEN_UP - radius * 1.85 > 0.2 + 1.0, "Heavenly Fire: the sun and its flames clear the head by a block");
        Check.that(SoruRules.HEAVEN_RISE < SoruRules.HEAVEN_THROW, "Heavenly Fire: swollen before he is thrown");
        Check.that(SoruRules.heavenFlight(0) == SoruRules.HEAVEN_FLIGHT_LEAST && SoruRules.heavenFlight(10_000) == SoruRules.HEAVEN_FLIGHT_MOST,
            "Heavenly Fire: his flight clamped");
        Check.that(SoruRules.heavenFlight(SoruRules.HEAVEN_RANGE) <= SoruRules.HEAVEN_FLIGHT_MOST, "Heavenly Fire: the longest throw in time");
        Check.near(SoruRules.heavenAlong(0), 0.0, 1e-9, "Heavenly Fire: thrown from where he hung");
        Check.near(SoruRules.heavenAlong(1), 1.0, 1e-9, "Heavenly Fire: lands where aimed");
        Check.near(SoruRules.heavenAlong(2), 1.0, 1e-9, "Heavenly Fire: never past the end");
        double prev = 0.0;
        for (double u = 0.05; u <= 1.0; u += 0.05) {
            double a = SoruRules.heavenAlong(u);
            Check.that(a > prev, "Heavenly Fire: always flying on");
            Check.that(a - prev >= SoruRules.heavenAlong(u - 0.05) - SoruRules.heavenAlong(Math.max(0, u - 0.1)) - 1e-9,
                "Heavenly Fire: gathering speed");
            prev = a;
        }
        Check.near(SoruRules.heavenBow(0, 40), 0.0, 1e-9, "Heavenly Fire: the bow starts on the line");
        Check.near(SoruRules.heavenBow(1, 40), 0.0, 1e-9, "Heavenly Fire: and lands on it");
        Check.that(SoruRules.heavenBow(0.5, 1000) <= 3.0, "Heavenly Fire: a bow, never a lob");
        Check.near(SoruRules.heavenHomeAt(0), 0.0, 1e-9, "Heavenly Fire: home from the blast");
        Check.near(SoruRules.heavenHomeAt(SoruRules.HEAVEN_HOME), 1.0, 1e-9, "Heavenly Fire: at the shoulder when home");
        Check.that(SoruRules.heavenFlight(SoruRules.HEAVEN_RANGE) + SoruRules.HEAVEN_THROW <= 60,
            "Heavenly Fire: the clip (60 ticks) outlasts the move, and is cleared when it ends");
        Check.that(SoruRules.HEAVEN_BURN <= com.hexhaki.piece.dragon.UoFire.BOMB_LIFE, "Heavenly Fire: the ground burns as long as the fire is drawn");
        Check.that(SoruRules.HEAVEN_BURN_RADIUS < SoruRules.HEAVEN_RADIUS + 0.01, "Heavenly Fire: the burning ground within the blast");
        double[] spot = new double[2];
        for (int i = 0; i < SoruArt.GROUND_FLAMES; i++) {
            SoruArt.groundFlame(i, 77, SoruRules.HEAVEN_BURN_RADIUS, spot);
            Check.that(Math.hypot(spot[0], spot[1]) <= SoruRules.HEAVEN_BURN_RADIUS + 1e-9, "Heavenly Fire: every ground fire within the burn");
        }
        Check.that(SoruRules.HEAVEN_COOL >= 200, "Heavenly Fire: a long cooldown for the big one");
    }

    /**
     * 5.3.0, B Thundercloud Rider: the riding bit round-trips beside the rest; Zeus swells smoothly under the feet, the rider on his top
     * and his foot clear of the ground at the hover height; the hover lifts softly below it and never pulls down; he leans, banks and
     * squashes within bounds; a full bar carries the rider a good while.
     */
    static void ride() throws Exception {
        for (int r = 0; r < 2; r++) {
            for (int shown = 0; shown < 2; shown++) {
                int packed = SoruRules.pack(SoruRules.ENRAGED, SoruRules.CALM, shown == 1, r == 1);
                Check.that(SoruRules.riding(packed) == (r == 1) && SoruRules.shown(packed) == (shown == 1)
                    && SoruRules.prometheus(packed) == SoruRules.ENRAGED && SoruRules.zeus(packed) == SoruRules.CALM,
                    "ride: riding round-trips beside the homies' state (" + r + shown + ")");
            }
        }
        Check.that(!SoruRules.riding(SoruRules.pack(1, 1, true)), "ride: the old packing is never riding");
        Check.near(SoruRules.rideScale(0), 1.0, 1e-9, "ride: his own size before");
        Check.near(SoruRules.rideScale(1), SoruRules.RIDE_GROWTH, 1e-9, "ride: swollen when ridden");
        double prev = 0.0;
        for (double g = 0.0; g <= 1.0001; g += 0.05) {
            double sc = SoruRules.rideScale(g);
            Check.that(sc >= prev - 1e-9, "ride: he swells without a jump back");
            prev = sc;
        }
        HomieModel model;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.hom")) {
            model = HomieModel.read(in);
        }
        HomieModel.Form zeus = model.form(HomieModel.ZEUS_CALM);
        double scale = SoruRules.ZEUS_SCALE * SoruRules.RIDE_GROWTH;
        Check.near(-zeus.lo[1], SoruRules.ZEUS_FOOT, 0.05, "ride: Zeus's foot as the owner's model has it");
        double top = -SoruRules.rideDrop(1) + zeus.hi[1] * scale;
        Check.that(top > 0.0 && top < 0.4, "ride: the rider stands on his top, the feet a little in the fluff: " + top);
        double foot = SoruRules.rideDrop(1) + SoruRules.ZEUS_FOOT * scale * 1.05;
        Check.that(foot <= SoruRules.RIDE_HOVER + 0.05, "ride: hovering, his foot never sinks into the ground (squashed a little too): " + foot);
        Check.that(SoruRules.RIDE_GROWTH * SoruRules.ZEUS_SCALE * (zeus.hi[0] - zeus.lo[0]) > 2.5, "ride: much bigger than his own size");
        // the hover
        Check.near(SoruRules.rideLift(SoruRules.RIDE_HOVER + 1, -0.2), -0.2, 1e-9, "ride: over the hover height, falling as one flies");
        Check.near(SoruRules.rideLift(SoruRules.RIDE_HOVER, 0.0), 0.0, 1e-9, "ride: at the hover height, nothing");
        Check.that(SoruRules.rideLift(SoruRules.RIDE_HOVER - 0.5, -0.3) > 0.0, "ride: below it, lifted");
        Check.that(SoruRules.rideLift(0.0, -1.0) <= 0.42 + 1e-9, "ride: lifted softly, never a jolt");
        Check.that(SoruRules.rideLift(0.5, 0.6) == 0.6, "ride: never slowing a climb");
        for (double a = 0.0; a < SoruRules.RIDE_HOVER; a += 0.1) {
            Check.that(SoruRules.rideLift(a, -0.5) >= SoruRules.rideLift(a + 0.1, -0.5) - 1e-9, "ride: the lower, the firmer");
        }
        // the flight he answers to
        Check.that(SoruRules.rideLean(0.0) == 0.0 && SoruRules.rideLean(5.0) <= 14.0 && SoruRules.rideLean(-5.0) >= -10.0,
            "ride: a lean, never a dive");
        Check.that(Math.abs(SoruRules.rideBank(90)) <= 18.0 && SoruRules.rideBank(0) == 0.0, "ride: a bank, never a roll over");
        Check.that(SoruRules.rideBank(5) < 0 && SoruRules.rideBank(-5) > 0, "ride: into the turn");
        Check.that(Math.abs(SoruRules.rideSquash(9)) <= 0.22 && SoruRules.rideSquash(0.1) > 0 && SoruRules.rideSquash(-0.1) < 0,
            "ride: stretched climbing, squashed dropping, within bounds");
        Check.that(SoruRules.rideSeconds(100.0) >= 30.0, "ride: a full bar carries the rider at least half a minute");
        Check.that(SoruRules.RIDE_SPEED > 0.05F && SoruRules.RIDE_SPEED < 0.12F, "ride: a little faster than creative flight, never wild");
        Check.that(SoruRules.RIDE_SWOOP > 0 && SoruRules.RIDE_SWOOP <= 20, "ride: under the feet within a second");
    }

    /**
     * 5.3.1, N Heavenly Feuer Blitz: two souls; the homies get there before the storm, circle it on opposite sides (Zeus over the
     * funnel's top, Prometheus outside its flames, both clear of the ground); the storm rises, rages and dies within the move; its wind
     * swirls everyone round inside it and nothing outside; burns and bolts come within it; the clip outlasts the move (cleared at its end).
     */
    static void blitz() {
        Check.that(SoruRules.BLITZ_SOULS == 2, "Blitz: two souls (the owner's)");
        Check.that(SoruRules.affords(2, SoruRules.BLITZ_SOULS) && !SoruRules.affords(1, SoruRules.BLITZ_SOULS), "Blitz: paid only with two");
        Check.near(SoruRules.blitzFlight(0), 0.0, 1e-9, "Blitz: off from where they were");
        Check.near(SoruRules.blitzFlight(SoruRules.BLITZ_FLY), 1.0, 1e-9, "Blitz: there as the storm starts");
        Check.that(SoruRules.blitzStrength(0) == 0.0 && SoruRules.blitzStrength(SoruRules.BLITZ_STORM) == 0.0, "Blitz: no storm before or after");
        Check.that(SoruRules.blitzStrength(SoruRules.BLITZ_STORM / 2.0) == 1.0, "Blitz: raging in the middle");
        double prev = 0.0;
        for (int t = 0; t <= 16; t++) {
            double st = SoruRules.blitzStrength(t);
            Check.that(st >= prev - 1e-9, "Blitz: it roars up without a dip");
            prev = st;
        }
        double[] a = new double[3];
        double[] b = new double[3];
        for (double t = 0; t < SoruRules.BLITZ_STORM; t += 3) {
            SoruRules.blitzSeat(0, 64, 0, t, true, a);
            SoruRules.blitzSeat(0, 64, 0, t, false, b);
            Check.that(b[1] > a[1] + 3.0, "Blitz: Zeus over the funnel, Prometheus below in it");
            Check.that(b[1] - 64 > SoruRules.BLITZ_TALL, "Blitz: Zeus over the funnel's top (the fire rises into his cloud)");
            Check.that(a[1] - 64 > 2.0, "Blitz: Prometheus clear of the ground");
            double rp = Math.hypot(a[0], a[2]);
            Check.that(rp > SoruRules.BLITZ_RADIUS * 0.5 && rp < SoruRules.BLITZ_RADIUS, "Blitz: Prometheus round the funnel, inside the storm");
            Check.that(a[0] * b[0] + a[2] * b[2] <= 1e-9, "Blitz: on opposite sides");
        }
        double[] w = new double[3];
        SoruRules.blitzWind(SoruRules.BLITZ_RADIUS + 0.5, 0, 1.0, w);
        Check.that(w[0] == 0 && w[1] == 0 && w[2] == 0, "Blitz: no wind outside the storm");
        SoruRules.blitzWind(4, 0, 1.0, w);
        Check.that(w[2] > 0.2 && w[1] > 0.0, "Blitz: round it and a little up");
        SoruRules.blitzWind(7, 0, 1.0, w);
        Check.that(w[0] < 0.0, "Blitz: drawn in from its edge");
        SoruRules.blitzWind(1, 0, 1.0, w);
        Check.that(w[0] > 0.0, "Blitz: pushed out from its eye to the ring");
        SoruRules.blitzWind(4, 0, 0.0, w);
        Check.that(w[0] == 0 && w[1] == 0 && w[2] == 0, "Blitz: no wind with no storm");
        Check.that(SoruRules.BLITZ_EVERY > 0 && SoruRules.BLITZ_BOLT_EVERY > 0 && SoruRules.BLITZ_STORM / SoruRules.BLITZ_BOLT_EVERY >= 10,
            "Blitz: repeated burns and many bolts");
        Check.that(SoruRules.blitzLength() <= 156, "Blitz: the clip (156 ticks) outlasts the move, and is cleared when it ends");
        Check.that(SoruRules.BLITZ_RANGE >= 30.0 && SoruRules.BLITZ_RADIUS >= 6.0, "Blitz: a large area, cast far");
    }

    static void files() throws Exception {
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String[] event : SoruSounds.EVENTS) {
            Check.that(sounds.contains("\"" + event[0] + "\"") && sounds.contains("\"minecraft:" + event[1] + "\""),
                "sounds: " + event[0] + " is Minecraft's own " + event[1]);
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), "sounds: " + event[0] + " has a subtitle");
        }
        Check.that(lang.contains("\"item.hexhaki.soru_soru_no_mi\""), "lang: the fruit is named");
        for (String clip : new String[] {"soru_beam", "soru_point", "soru_grab", "soru_pull", "soru_heaven", "soru_ride", "soru_blitz"}) {
            String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"));
            Check.that(!json.contains("\"head\"") && !json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\""),
                "animations: " + clip + " keys no head and no leg");
        }
        String ride = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_ride.json"));
        Check.that(ride.contains("\"isLoop\": true"), "animations: soru_ride loops as long as the ride lasts (cleared when it ends)");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/soru_soru_no_mi.png")), "the fruit's icon");
    }
}
