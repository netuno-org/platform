package org.netuno.tritao.db.form;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * DBFormField - Object to manager fields of the db operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormField",
        introduction = "Definition of the Field object to manage the fields (column, alias and value) used in database operations with Query."
)
public class DBFormField {
    private String column;
    private String alias;
    private Object value;

    public DBFormField(String column, String alias) {
        this.column = column;
        this.alias = alias;
    }

    public DBFormField(String column, Object value) {
        this.column = column;
        this.value = value;
    }

    public DBFormField(String column) {
        this.column = column;
    }

    @MethodDoc(
            description = "Returns the column associated with the field.",
            returnDescription = "The name of the column."
    )
    public String getColumn() {
        return column;
    }

    @MethodDoc(
            description = "Defines the column associated with the field.",
            parameters = @ParameterDoc(name = "column", description = "The name of the column."),
            returnDescription = "Current Field object."
    )
    public DBFormField setColumn(String column) {
        this.column = column;
        return this;
    }

    @MethodDoc(
            description = "Returns the alias (alternative name) of the field.",
            returnDescription = "The alias of the field."
    )
    public String getAlias() {
        return alias;
    }

    @MethodDoc(
            description = "Defines the alias (alternative name) of the field.",
            parameters = @ParameterDoc(name = "alias", description = "The alias of the field."),
            returnDescription = "Current Field object."
    )
    public DBFormField setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
            description = "Returns the value associated with the field.",
            returnDescription = "The value of the field."
    )
    public Object getValue() {
        return value;
    }

    @MethodDoc(
            description = "Defines the value associated with the field.",
            parameters = @ParameterDoc(name = "value", description = "The value of the field."),
            returnDescription = "Current Field object."
    )
    public DBFormField setValue(Object value) {
        this.value = value;
        return this;
    }
}
