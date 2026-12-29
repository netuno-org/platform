package org.netuno.tritao.db.form.where;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * Conditional Operator - Auxiliary object to Where object
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormConditionalOperator",
        introduction = "Definition of the Condition object configuration for building conditions with the Where object"
)
public class DBFormConditionalOperator {

    private String column;
    private DBFormConditionalOperatorType operator;
    private DBFormRelationalOperator relationOperator;
    private DBFormWhere subCondition;

    public DBFormConditionalOperator(String column, DBFormConditionalOperatorType operator, DBFormRelationalOperator relationOperator) {
        this.column = column;
        this.relationOperator = relationOperator;
        this.operator = operator;
    }

    public DBFormConditionalOperator(String column, DBFormRelationalOperator relationOperator) {
        this.column = column;
        this.relationOperator = relationOperator;
    }

    public DBFormConditionalOperator(DBFormWhere where, DBFormConditionalOperatorType operator) {
        this.operator = operator;
        this.subCondition = where;
    }

    @MethodDoc(
            description = "Returns the name of the column to which the condition will be applied.",
            returnDescription = "The name of the column to which the condition will be applied."
    )
    public String getColumn() {
        return column;
    }

    @MethodDoc(
            description = "Defines the name of the column to which the condition will be applied.",
            parameters = @ParameterDoc(
                    name = "column",
                    description = "The name of the column to which the condition will be applied."
            ),
            returnDescription = "Current Condition object."
    )
    public DBFormConditionalOperator setColumn(String column) {
        this.column = column;
        return this;
    }

    @MethodDoc(
            description = "Returns the condition operator.",
            returnDescription = "The condition operator."
    )
    public DBFormConditionalOperatorType getOperator() {
        return operator;
    }

    @MethodDoc(
            description = "Defines the condition operator.",
            parameters = @ParameterDoc(name = "column", description = "The condition operator."),
            returnDescription = "Current Condition object."
    )
    public DBFormConditionalOperator setOperator(DBFormConditionalOperatorType operator) {
        this.operator = operator;
        return this;
    }

    @MethodDoc(
            description = "Returns the relationship settings.",
            returnDescription = "The relationship settings."
    )
    public DBFormRelationalOperator getRelationOperator() {
        return relationOperator;
    }

    @MethodDoc(
            description = "Defines the relationship settings.",
            parameters = @ParameterDoc(name = "relationOperator", description = "The relationship settings."),
            returnDescription = "Current Condition object."
    )
    public DBFormConditionalOperator setRelationOperator(DBFormRelationalOperator relationOperator) {
        this.relationOperator = relationOperator;
        return this;
    }

    @MethodDoc(
            description = "Returns the next level of conditions within the current condition.",
            returnDescription = "The next level of conditions within the current condition."
    )
    public DBFormWhere getSubCondition() {
        return subCondition;
    }

    @MethodDoc(
            description = "Defines the next level of conditions within the current condition.",
            parameters = @ParameterDoc(
                    name = "subcondition",
                    description = "The next level of conditions within the current condition."
            ),
            returnDescription = "Current Condition object."
    )
    public DBFormConditionalOperator setSubCondition(DBFormWhere subCondition) {
        this.subCondition = subCondition;
        return this;
    }

    @MethodDoc(
            description = "Returns whether the current object has subconditions or not.",
            returnDescription = "Whether it has subconditions or not."
    )
    public boolean hasSubCondition() {
        return this.subCondition != null;
    }
}
