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
        Check.that(com.hexhaki.piece.server.SoruKit.MOVES.size() == 4, "kit: fire, barrage, Soul Pocus and the companions");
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
        for (String clip : new String[] {"soru_beam", "soru_point", "soru_grab", "soru_pull"}) {
            String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"));
            Check.that(!json.contains("\"head\"") && !json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\""),
                "animations: " + clip + " keys no head and no leg");
        }
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/soru_soru_no_mi.png")), "the fruit's icon");
    }
}
