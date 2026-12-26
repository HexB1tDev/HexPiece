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
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.ushi.KakuRig;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** The Kaku hybrid drawn into a preview: its baked cubes with their own texture, on the bones ushi/KakuRig lays them on in the game. */
final class KakuBody {
    /** One cube's face: its bone, its four corners (model space, blocks) and where they lie on the texture (0 to 1). */
    record Face(int bone, double[][] corners, double[][] uv) {
    }

    private static List<Face> faces;
    private static BufferedImage skin;

    private KakuBody() {
    }

    @SuppressWarnings("unchecked")
    private static void load() throws java.io.IOException {
        try (InputStream in = KakuBody.class.getResourceAsStream("/assets/hexhaki/textures/entity/ushi/kaku.png")) {
            skin = ImageIO.read(in);
        }
        Map<String, Object> root;
        try (InputStream in = KakuBody.class.getResourceAsStream(KakuRig.GEO)) {
            root = (Map<String, Object>) MiniJson.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        Map<String, Object> geo = (Map<String, Object>) ((List<Object>) root.get("minecraft:geometry")).get(0);
        List<Face> out = new ArrayList<>();
        List<Object> bones = (List<Object>) geo.get("bones");
        for (int b = 0; b < bones.size(); b++) {
            Object cubes = ((Map<String, Object>) bones.get(b)).get("cubes");
            if (cubes == null) {
                continue;
            }
            for (Object o : (List<Object>) cubes) {
                Map<String, Object> cube = (Map<String, Object>) o;
                double[] at = vec(cube.get("origin"));
                double[] size = vec(cube.get("size"));
                double[] pivot = vec(cube.get("pivot"));
                double[] turn = vec(cube.get("rotation"));
                double x0 = -(at[0] + size[0]);
                double[] lo = {x0, at[1], at[2]};
                double[] hi = {x0 + size[0], at[1] + size[1], at[2] + size[2]};
                Map<String, Object> uv = (Map<String, Object>) cube.get("uv");
                for (Map.Entry<String, Object> e : uv.entrySet()) {
                    double[][] c = switch (e.getKey()) {
                        case "north" -> new double[][] {{hi[0], hi[1], lo[2]}, {lo[0], hi[1], lo[2]}, {lo[0], lo[1], lo[2]}, {hi[0], lo[1], lo[2]}};
                        case "south" -> new double[][] {{lo[0], hi[1], hi[2]}, {hi[0], hi[1], hi[2]}, {hi[0], lo[1], hi[2]}, {lo[0], lo[1], hi[2]}};
                        case "east" -> new double[][] {{hi[0], hi[1], hi[2]}, {hi[0], hi[1], lo[2]}, {hi[0], lo[1], lo[2]}, {hi[0], lo[1], hi[2]}};
                        case "west" -> new double[][] {{lo[0], hi[1], lo[2]}, {lo[0], hi[1], hi[2]}, {lo[0], lo[1], hi[2]}, {lo[0], lo[1], lo[2]}};
                        case "up" -> new double[][] {{lo[0], hi[1], lo[2]}, {hi[0], hi[1], lo[2]}, {hi[0], hi[1], hi[2]}, {lo[0], hi[1], hi[2]}};
                        default -> new double[][] {{lo[0], lo[1], hi[2]}, {hi[0], lo[1], hi[2]}, {hi[0], lo[1], lo[2]}, {lo[0], lo[1], lo[2]}};
                    };
                    for (double[] p : c) {
                        turned(p, pivot, turn);
                    }
                    Map<String, Object> f = (Map<String, Object>) e.getValue();
                    double[] a = pair(f.get("uv"));
                    double[] s = pair(f.get("uv_size"));
                    double u0 = a[0] / skin.getWidth();
                    double v0 = a[1] / skin.getHeight();
                    double u1 = (a[0] + s[0]) / skin.getWidth();
                    double v1 = (a[1] + s[1]) / skin.getHeight();
                    out.add(new Face(b, c, new double[][] {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}}));
                }
            }
        }
        faces = out;
    }

    private static double[] pair(Object o) {
        List<Object> l = (List<Object>) o;
        return new double[] {((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue()};
    }

    private static double[] vec(Object o) {
        if (!(o instanceof List<?> l)) {
            return new double[3];
        }
        return new double[] {((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue(), ((Number) l.get(2)).doubleValue()};
    }

    /** A cube's corner turned about its own pivot (as the geo stores them, X mirrored), into blocks. */
    private static void turned(double[] p, double[] pivot, double[] turn) {
        double x = p[0] + pivot[0];
        double y = p[1] - pivot[1];
        double z = p[2] - pivot[2];
        double[][] angles = {{Math.toRadians(-turn[0]), 0}, {Math.toRadians(-turn[1]), 1}, {Math.toRadians(turn[2]), 2}};
        for (double[] a : angles) {
            double c = Math.cos(a[0]);
            double s = Math.sin(a[0]);
            double nx = x;
            double ny = y;
            double nz = z;
            if (a[1] == 0) {
                ny = y * c - z * s;
                nz = y * s + z * c;
            } else if (a[1] == 1) {
                nx = x * c + z * s;
                nz = -x * s + z * c;
            } else {
                nx = x * c - y * s;
                ny = x * s + y * c;
            }
            x = nx;
            y = ny;
            z = nz;
        }
        p[0] = (x - pivot[0]) / 16.0;
        p[1] = (y + pivot[1]) / 16.0;
        p[2] = (z + pivot[2]) / 16.0;
    }

    /** The hybrid at ({@code x}, {@code y}, {@code z}) facing {@code yaw}, {@code scale} its size, as {@code state} poses it. */
    static void draw(People.Canvas to, KakuRig.State state, double x, double y, double z, double yaw, double scale) {
        try {
            if (faces == null) {
                load();
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        KakuRig rig = KakuRig.get();
        double[][] m = rig.matrices(rig.pose(state));
        for (Face f : faces) {
            double[] k = m[f.bone()];
            double[][] q = new double[4][];
            for (int i = 0; i < 4; i++) {
                double[] c = f.corners()[i];
                double[] p = KakuRig.place(new double[] {k[0] * c[0] + k[1] * c[1] + k[2] * c[2] + k[3], k[4] * c[0] + k[5] * c[1] + k[6] * c[2] + k[7],
                    k[8] * c[0] + k[9] * c[1] + k[10] * c[2] + k[11]}, yaw, scale);
                q[i] = new double[] {x + p[0], y + p[1], z + p[2]};
            }
            to.quad(q, f.uv(), skin, 0xFFFFFF, true);
        }
    }
}
