package org.spongepowered.asm.mixin.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Compile-only stub of Mixin 0.8.5's annotation (the elements HexPiece uses). */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Redirect {
    String[] method() default {};

    At at();

    boolean remap() default true;

    int require() default -1;

    int expect() default 1;

    int allow() default -1;
}
