package org.netuno.tritao.db.form.where;

import org.netuno.psamata.Values;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * Relational Operator - Auxiliary object to Where object
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormRelationalOperator",
        introduction = "Definition of the relation configuration for the Conditional object."
)
public class DBFormRelationalOperator {
    private DBFormRelationalOperatorType operatorType;
    private Object value;
    private Values inValues;

    public DBFormRelationalOperator(DBFormRelationalOperatorType operatorType, Object value) {
        this.operatorType = operatorType;
        this.value = value;
    }

    public DBFormRelationalOperator(DBFormRelationalOperatorType operatorType, Values inValues) {
        this.operatorType = operatorType;
        this.inValues = inValues;
    }

    @MethodDoc(
            description = "Returns the type of the relational operator.",
            returnDescription = "The type of the relational operator."
    )
    public DBFormRelationalOperatorType getOperatorType() {
        return operatorType;
    }

    @MethodDoc(
            description = "Defines the type of the relational operator.",
            parameters = @ParameterDoc(name = "operatorType", description = "The type of the relational operator."),
            returnDescription = "Current RelationOperator object."
    )
    public DBFormRelationalOperator setOperatorType(DBFormRelationalOperatorType operatorType) {
        this.operatorType = operatorType;
        return this;
    }

    @MethodDoc(
            description = "Returns the value used in the relationship.",
            returnDescription = "The relationship value."
    )
    public Object getValue() {
        return value;
    }


    @MethodDoc(
            description = "Defines the value used in the relationship.",
            parameters = @ParameterDoc(name = "value", description = "The relationship value."),
            returnDescription = "Current RelationOperator object."
    )
    public DBFormRelationalOperator setValue(Object value) {
        this.value = value;
        return this;
    }

    @MethodDoc(
            description = "Returns the values that will be used in the relationship if the IN relational operator is used.",
            returnDescription = "The relationship values."
    )
    public Values getInValues() {
        return inValues;
    }

    @MethodDoc(
            description = "Defines the values that will be used in the relationship if the IN relational operator is used.",
            parameters = @ParameterDoc(name = "values", description = "The relationship values."),
            returnDescription = "Current RelationOperator object."
    )
    public DBFormRelationalOperator setInValues(Values inValues) {
        this.inValues = inValues;
        return this;
    }
}
