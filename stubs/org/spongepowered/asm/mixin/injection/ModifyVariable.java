package org.spongepowered.asm.mixin.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Compile-only stub of Mixin 0.8.5's annotation (the elements HexPiece uses). */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ModifyVariable {
    String[] method() default {};

    At at();

    int ordinal() default -1;

    int index() default -1;

    String[] name() default {};

    boolean argsOnly() default false;

    boolean remap() default true;

    int require() default -1;

    int expect() default 1;

    int allow() default -1;
}
