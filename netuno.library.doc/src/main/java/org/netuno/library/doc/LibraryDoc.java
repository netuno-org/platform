package org.netuno.library.doc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface LibraryDoc {
    String title() default "";
    String introduction() default "";
    SourceCodeDoc[] howToUse() default {};
    LibraryTranslationDoc[] translations() default {};
    boolean hasEquals() default false;
}
