package org.netuno.library.doc;

public @interface SourceCodeDoc {
    SourceCodeTypeDoc type() default SourceCodeTypeDoc.JavaScript;
    String code();
}
