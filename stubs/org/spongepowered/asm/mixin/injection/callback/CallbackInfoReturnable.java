package org.spongepowered.asm.mixin.injection.callback;

/** Compile-only stub of Mixin 0.8.5's callback handle (the original jar's mixins call setReturnValue and getReturnValue already). */
public class CallbackInfoReturnable<R> extends CallbackInfo {
    public CallbackInfoReturnable(String name, boolean cancellable) {
        super(name, cancellable);
    }

    public void setReturnValue(R returnValue) {
    }

    public R getReturnValue() {
        return null;
    }
}
