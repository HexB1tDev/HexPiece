package org.spongepowered.asm.mixin.injection.callback;

/** Compile-only stub of Mixin 0.8.5's callback handle (the original jar's mixins call cancel() already). */
public class CallbackInfo {
    public CallbackInfo(String name, boolean cancellable) {
    }

    public final boolean isCancelled() {
        return false;
    }

    public void cancel() {
    }
}
