// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.eventbus.api;

public class Event {
    /** 2.1.4 */ public boolean isCanceled() { throw new UnsupportedOperationException(); }
    public void setCanceled(boolean cancel) { throw new UnsupportedOperationException(); }
    /** 1.0.5 */ public Result getResult() { throw new UnsupportedOperationException(); }
    /** 4.5.7 */ public void setResult(Result value) { throw new UnsupportedOperationException(); }

    public enum Result { DENY, DEFAULT, ALLOW }
}
