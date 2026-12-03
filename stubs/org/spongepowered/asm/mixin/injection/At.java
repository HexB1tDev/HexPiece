package org.spongepowered.asm.mixin.injection;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Compile-only stub of Mixin 0.8.5's annotation (the elements HexPiece uses, named and typed as its source has them). */
@Target({})
@Retention(RetentionPolicy.RUNTIME)
public @interface At {
    enum Shift {
        NONE,
        BEFORE,
        AFTER,
        BY
    }

    String id() default "";

    String value();

    String slice() default "";

    Shift shift() default Shift.NONE;

    int by() default 0;

    String[] args() default {};

    String target() default "";

    int ordinal() default -1;

    int opcode() default -1;

    boolean remap() default true;
}
