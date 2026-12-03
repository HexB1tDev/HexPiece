package org.spongepowered.asm.mixin;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Compile-only stub of Mixin 0.8.5's annotation (Forge 47 bundles it): element names, types and retention as its source has them. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface Mixin {
    Class<?>[] value() default {};

    String[] targets() default {};

    int priority() default 1000;

    boolean remap() default true;
}
