// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.material;

/**
 * 5.2.1: MapColor (joined.tsrg dxi C_283734_): what a block shows on a map; a ship's chart reads its id. Its fields are set in a
 * constructor here, never a constant: javac would copy a constant into the caller instead of reading the field.
 */
public final class MapColor {
    /** GOLD (2.1.5) */ public static final MapColor f_283757_ = null;
    /** col */ public final int f_283871_;
    /** id */ public final int f_283805_;

    private MapColor(int id, int col) {
        this.f_283805_ = id;
        this.f_283871_ = col;
    }
}
