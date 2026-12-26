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
import com.hexhaki.piece.family.ChildPose;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Stature;
import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

/** One of a player's children as client/npc/ChildRenderer and ChildModel draw it, on a {@link People.Canvas}. */
final class Kid {
    enum Does {STANDS, SITS, HELD, LIES}

    final int look;
    final double days;
    final boolean girl;
    final float size;
    final float limbs;
    double yaw;
    float swing;
    float amount;
    com.hexhaki.piece.npc.Gesture gesture;

    Kid(int look, double days) {
        this.look = look;
        this.days = days;
        this.girl = look < 6;
        this.size = ChildRules.size(days) * Stature.height(this.girl);
        this.limbs = ChildRules.limbs(days);
    }

    double tall() {
        return ChildRules.height(days) * Stature.height(this.girl);
    }

    /** Into {@code to}, {@code f} where the entity is (blocks); {@code eyes}: its standing eye height, lying ({@code head}: the way its bed's head is). */
    void draw(People.Canvas to, People.Frame f, Does does, double t, double mood, double[] head, double eyes) throws ReflectiveOperationException {
        PlayerModel<?> model = new PlayerModel<>(null, false);
        ModelPart[] parts = new ModelPart[12];
        for (int i = 0; i < 12; i++) {
            parts[i] = new ModelPart();
        }
        model.f_102808_ = parts[0];
        model.f_102810_ = parts[1];
        model.f_102811_ = parts[2];
        model.f_102812_ = parts[3];
        model.f_102813_ = parts[4];
        model.f_102814_ = parts[5];
        model.f_102809_ = parts[6];
        model.f_103378_ = parts[7];
        model.f_103375_ = parts[8];
        model.f_103374_ = parts[9];
        model.f_103377_ = parts[10];
        model.f_103376_ = parts[11];
        People.pivot(parts[2], -5.0F, 2.0F);
        People.pivot(parts[3], 5.0F, 2.0F);
        People.pivot(parts[4], -1.9F, 12.0F);
        People.pivot(parts[5], 1.9F, 12.0F);
        float stride = 1.0F / Math.max(0.2F, this.limbs * this.size);
        float s = this.swing * stride * 0.6662F;
        parts[2].f_104203_ = (float) Math.cos(s + Math.PI) * this.amount;
        parts[3].f_104203_ = (float) Math.cos(s) * this.amount;
        parts[4].f_104203_ = (float) Math.cos(s) * 1.4F * this.amount;
        parts[5].f_104203_ = (float) Math.cos(s + Math.PI) * 1.4F * this.amount;
        parts[2].f_104205_ = 0.05F;
        parts[3].f_104205_ = -0.05F;
        float[][] g = this.gesture == null ? null : com.hexhaki.piece.npc.GesturePose.pose(this.gesture, (float) t);
        if (g != null) {
            for (int i = 0; i < 5; i++) {
                ModelPart part = parts[i == 0 ? 0 : i + 1];
                float w = g[i + 1][7];
                part.f_104203_ += (float) ((Math.toRadians(g[i + 1][3]) - part.f_104203_) * w);
                part.f_104204_ += (float) ((Math.toRadians(g[i + 1][4]) - part.f_104204_) * w);
                part.f_104205_ += (float) ((Math.toRadians(g[i + 1][5]) - part.f_104205_) * w);
            }
        }
        float[] p = new float[ChildPose.PARTS * ChildPose.CHANNELS];
        int seed = this.look * 37 + 5;
        double roll = 0.0;
        switch (does) {
            case SITS -> ChildPose.sits(t, seed, mood, p);
            case HELD -> ChildPose.held(t, seed, mood, p);
            case LIES -> ChildPose.lies(t, seed, this.limbs, p);
            default -> roll = ChildPose.waddles(this.swing * stride, this.amount, ChildPose.little(this.limbs), p);
        }
        Class<?> kid = Class.forName("com.hexhaki.piece.client.npc.ChildModel");
        Method pose = kid.getDeclaredMethod("pose", PlayerModel.class, float[].class);
        Method lay = kid.getDeclaredMethod("lay", PlayerModel.class, float.class);
        pose.setAccessible(true);
        lay.setAccessible(true);
        pose.invoke(null, model, p);
        lay.invoke(null, model, this.limbs);
        f = f.copy();
        if (does == Does.LIES) {
            double by = this.tall() - 0.40 - (eyes - 0.1) * this.size;
            f.move(-head[0] * by, -ChildPose.sinks(this.limbs) * this.size, -head[1] * by);
        } else if (does == Does.STANDS && this.limbs < 1.0F) {
            f.turnDeg(1, -this.yaw).turnDeg(2, Math.toDegrees(roll)).turnDeg(1, this.yaw);
        }
        if (does == Does.SITS || does == Does.HELD) {
            f.move(0.0, -ChildPose.seat(this.limbs) * this.size, 0.0);
        }
        f.size(this.size, this.size, this.size);
        if (g != null) {
            float w = g[0][7];
            f.turnDeg(1, -this.yaw).move(0.0, g[0][1] * w * (g[0][1] < 0.0F ? this.limbs : 1.0F), 0.0).move(0.0, 0.7, 0.0).turnDeg(2, -g[0][5] * w)
                .turnDeg(0, -g[0][3] * w).move(0.0, -0.7, 0.0).turnDeg(1, this.yaw);
        }
        if (does == Does.LIES) {
            f.move(-head[0] * (eyes - 0.1), 0.0, -head[1] * (eyes - 0.1));
            double turn = head[0] < -0.5 ? 0.0 : head[0] > 0.5 ? 180.0 : head[1] > 0.5 ? 90.0 : 270.0;
            f.turnDeg(1, turn).turnDeg(2, 90.0).turnDeg(1, 270.0);
        } else {
            f.turnDeg(1, 180.0 - this.yaw);
        }
        f.size(-1, -1, 1).move(0, -1.501, 0);
        People.Frame[] at = new People.Frame[6];
        for (int i = 0; i < 6; i++) {
            at[i] = f.copy().move(parts[i].f_104200_ / 16.0, parts[i].f_104201_ / 16.0, parts[i].f_104202_ / 16.0)
                .turn(2, parts[i].f_104205_).turn(1, parts[i].f_104204_).turn(0, parts[i].f_104203_);
            double k = i == 0 ? 1.0 : this.limbs;
            at[i].size(k, k, k);
        }
        String file = People.SKINS + "child_" + this.look;
        BufferedImage skin = People.image(file + ".png");
        this.layer(to, at, skin);
        if (does == Does.LIES || Blinks.shut(this.look * 31 + 11, (float) t)) {
            this.head(to, at, People.image(file + "_closed.png"));
        }
    }

    private void head(People.Canvas to, People.Frame[] at, BufferedImage skin) {
        People.cube(to, at[0], skin, 0xFFFFFF, 0, 0, -4, -8, -4, 8, 8, 8, 0);
        People.cube(to, at[0], skin, 0xFFFFFF, 32, 0, -4, -8, -4, 8, 8, 8, 0.5);
    }

    private void layer(People.Canvas to, People.Frame[] at, BufferedImage skin) {
        this.head(to, at, skin);
        for (int over = 0; over < 2; over++) {
            double g = over * 0.25;
            People.cube(to, at[1], skin, 0xFFFFFF, 16, 16 + 16 * over, -4, 0, -2, 8, 12, 4, g);
            People.cube(to, at[2], skin, 0xFFFFFF, 40, 16 + 16 * over, -3, -2, -2, 4, 12, 4, g);
            People.cube(to, at[3], skin, 0xFFFFFF, 32 + 16 * over, 48, -1, -2, -2, 4, 12, 4, g);
            People.cube(to, at[4], skin, 0xFFFFFF, 0, 16 + 16 * over, -2, 0, -2, 4, 12, 4, g);
            People.cube(to, at[5], skin, 0xFFFFFF, 16 - 16 * over, 48, -2, 0, -2, 4, 12, 4, g);
        }
    }

    /**
     * A shot of one: {@code child:DOES:t:LOOK:VIEW:days[:mood[:swing[:amount]]]}, LOOK its skin's number (0 to 5 daughters, 6 to 11 sons),
     * somebody grown beside it for its size with {@code :mood:swing:amount:by}.
     */
    static BufferedImage shot(String[] shot, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        Kid kid = new Kid(Integer.parseInt(shot[3]), PeopleShots.arg(shot, 5, 0.0));
        double view = Math.toRadians(PeopleShots.arg(shot, 4, 35.0));
        boolean stands = java.util.Arrays.stream(Does.values()).anyMatch(d -> d.name().equals(shot[1]));
        Does does = stands ? Does.valueOf(shot[1]) : Does.STANDS;
        kid.gesture = stands ? null : com.hexhaki.piece.npc.Gesture.valueOf(shot[1]);
        double t = PeopleShots.arg(shot, 2, 0.0);
        kid.swing = (float) PeopleShots.arg(shot, 7, 0.0);
        kid.amount = (float) PeopleShots.arg(shot, 8, 0.0);
        boolean by = shot.length > 9;
        double off = by ? 4.2 : 2.3;
        double up = by ? 0.9 : 0.42;
        if (does == Does.LIES) {
            // a single bed, its head to the west, its middle under the sleeper's
            to.aim(new double[] {Math.sin(view) * 2.6 + 0.4, 1.9, Math.cos(view) * 2.6}, new double[] {0.4, 0.55, 0}, 40);
            PeopleShots.ground(to, 0xA98A5E, 0x9F8055);
            to.box(new People.Frame(), -0.5, 0.18, -0.5, 1.5, 0.5625, 0.5, null, 0xB0384A);
            to.box(new People.Frame(), -0.48, 0.5625, -0.44, 0.0, 0.60, 0.44, null, 0xF2EEE4);
            double height = ChildRules.Age.values()[ChildRules.age((long) kid.days).ordinal()].height;
            kid.draw(to, new People.Frame().move(0.0, 0.6875, 0.0), does, t, 0.0, new double[] {-1.0, 0.0}, height * 0.85);
            return to.image();
        }
        to.aim(new double[] {Math.sin(view) * off, up + 0.5, Math.cos(view) * off}, new double[] {by ? 0.4 : 0, up, 0}, 38);
        PeopleShots.ground(to, 0x7FA05A, 0x789954);
        kid.draw(to, new People.Frame(), does, t, PeopleShots.arg(shot, 6, 0.0), null, 0.0);
        if (by) {
            People.Body body = PeopleShots.body(shot[9]);
            body.x = 0.95;
            body.draw(to);
        }
        return to.image();
    }
}
