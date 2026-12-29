package org.netuno.tritao.db.form.where;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;


import org.netuno.library.doc.*;

/**
 * Where - Object to use in db form operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormWhere",
        introduction = "Definition of the Where object configuration for building conditions in queries using the _db.form() resource.",
        hasEquals = true
)
public class DBFormWhere {
    private String table;
    private List<DBFormConditionalOperator> conditions = new ArrayList<DBFormConditionalOperator>();
    private boolean isValid = true;

    public DBFormWhere(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        this.conditions.add(new DBFormConditionalOperator(column, relationalOperator));
    }

    public DBFormWhere(){}

    @MethodDoc(
            description = "Returns the name of the table to which the condition will be applied.",
            returnDescription = "The name of the table to which the condition will be applied."
    )
    public String getTable() {
        return table;
    }

    @MethodDoc(
            description = "Defines the name of the table to which the condition will be applied.",
            parameters = @ParameterDoc(
                    name = "tableName",
                    description = "The name of the table to which the condition will be applied."
            ),
            returnDescription = "Current Where object."
    )
    public DBFormWhere setTable(String table) {
        this.table = table;
        return this;
    }

    @MethodDoc(
            description = "Returns the other nested conditions of the object.",
            returnDescription = "The other nested conditions of the object."
    )
    public List<DBFormConditionalOperator> getConditions() {
        return conditions;
    }

    @MethodDoc(
            description = "Defines the other nested conditions of the object.",
            parameters = @ParameterDoc(name = "conditions", description = "The other nested conditions of the object."),
            returnDescription = "Current Where object."
    )
    public DBFormWhere setConditions(List<DBFormConditionalOperator> conditions) {
        this.conditions = conditions;
        return this;
    }

    public boolean isValid() {
        return isValid;
    }

    public DBFormWhere setValid(boolean valid) {
        isValid = valid;
        return this;
    }

    @MethodDoc(
            description = "Defines second-level conditions with the conditional AND operator on the Where object.",
            parameters = @ParameterDoc(name = "where", description = "Where object of the next level."),
            returnDescription = "Current Where object."
    )
    public DBFormWhere and(DBFormWhere where) {
        conditions.add(new DBFormConditionalOperator(where, DBFormConditionalOperatorType.AND));
        return this;
    }

    @MethodDoc(
            description = "Defines second-level conditions with the conditional OR operator on the Where object.",
            parameters = @ParameterDoc(name = "where", description = "Where object of the next level."),
            returnDescription = "Current Where object."
    )
    public DBFormWhere or(DBFormWhere where) {
        conditions.add(new DBFormConditionalOperator(where, DBFormConditionalOperatorType.OR));
        return this;
    }

    @MethodDoc(
            description = "Defines a condition with the conditional AND operator on the Where object.",
            parameters = {
                    @ParameterDoc(
                            name = "column",
                            description = "Column to which the condition will be applied."
                    ),
                    @ParameterDoc(name = "relationOperator", description = "Condition relation operator.")
            },
            returnDescription = "Current Where object."
    )
    public DBFormWhere and(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        conditions.add(new DBFormConditionalOperator(column, DBFormConditionalOperatorType.AND, relationalOperator));
        return this;
    }


    @MethodDoc(
            description = "Defines a condition with the conditional OR operator on the Where object.",
            parameters = {
                    @ParameterDoc(
                            name = "column",
                            description = "Column to which the condition will be applied."
                    ),
                    @ParameterDoc(name = "relationOperator", description = "Condition relation operator.")
            },
            returnDescription = "Current Where object."
    )
    public DBFormWhere or(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        conditions.add(new DBFormConditionalOperator(column, DBFormConditionalOperatorType.OR, relationalOperator));
        return this;
    }

    @IgnoreDoc
    private DBFormWhere addConditionalOperator(Object value, DBFormRelationalOperatorType operatorType) {
        DBFormRelationalOperator currentRelationalOperator = this.conditions.getLast().getRelationOperator();
        if (currentRelationalOperator.getOperatorType() == null) {
            this.conditions.getLast().getRelationOperator().setOperatorType(operatorType);
        }
        this.conditions.getLast().getRelationOperator().setValue(value);
        return this;
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exact to the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equal(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Equals);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "value", description = "Text to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(String value) {
        return this.equal(value);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "value", description = "Number to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(Number value) {
        return this.equal(value);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "value", description = "Boolean to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(Boolean value) {
        return this.equal(value);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "uid", description = "UUID to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(UUID uid) {
        return this.equal(uid);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "timestamp", description = "Date and time (Timestamp) to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(Timestamp timestamp) {
        return this.equal(timestamp);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "time", description = "Time to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(Time time) {
        return this.equal(time);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "date", description = "Date to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(Date date) {
        return this.equal(date);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(
                    name = "localDateTime",
                    description = "Local date and time (LocalDateTime) to be compared."
            ),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(LocalDateTime localDateTime) {
        return this.equal(localDateTime);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "localDate", description = "Local date (LocalDate) to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(LocalDate localDate) {
        return this.equal(localDate);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
            parameters = @ParameterDoc(name = "localTime", description = "Local time (LocalTime) to be compared."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere equals(LocalTime localTime) {
        return this.equal(localTime);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is different from the given value.",
            parameters = @ParameterDoc(name = "value", description = "Condition value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notEquals(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEquals);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is different from the given value.",
            parameters = @ParameterDoc(name = "value", description = "Condition value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notEqual(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEquals);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that starts with the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere startsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.StartsWith);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that does not start with the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Condition value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notStartsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotStartsWith);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that ends with the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere endsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.EndsWith);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that does not end with the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Condition value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notEndsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEndsWith);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that includes the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere contains(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Contains);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that does not contain the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Condition value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notContains(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotContains);
    }
    
    @MethodDoc(
            description = "Relational operator that filters any occurrence that is equal to any of the given patterns.",
            parameters = @ParameterDoc(name = "values", description = "Conditional values."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere in(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.In);
    }

    public DBFormWhere in(Object ...value) {
        return this.addConditionalOperator(Arrays.stream(value).toList(), DBFormRelationalOperatorType.In);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is different from any of the given patterns.",
            parameters = @ParameterDoc(name = "values", description = "Conditional values."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere notIn(Object ...value) {
        return this.addConditionalOperator(Arrays.stream(value).toList(), DBFormRelationalOperatorType.NotIn);
    }

    public DBFormWhere notIn(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotIn);
    }
    
    @MethodDoc(
            description = "Relational operator that filters any occurrence that is less than the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere lessThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.LessThan);
    }

     @MethodDoc(
             description = "Relational operator that filters any occurrence that is greater than the given pattern.",
             parameters = @ParameterDoc(name = "value", description = "Conditional value."),
             returnDescription = "Relational operator."
     )
    public DBFormWhere greaterThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.GreaterThan);
    }

    @MethodDoc(
            description = "Relational operator that filters any occurrence that is greater than or equal to the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere greaterOrEqualsThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.GreaterOrEqualsThan);
    }
    
    @MethodDoc(
            description = "Relational operator that filters any occurrence that is less than or equal to the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere lessOrEqualsThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.LessOrEqualsThan);
    }
    
    @MethodDoc(
            description = "Relational operator that filters any occurrence that differs from the given pattern.",
            parameters = @ParameterDoc(name = "value", description = "Conditional value."),
            returnDescription = "Relational operator."
    )
    public DBFormWhere different(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Different);
    }

    public DBFormWhere inRaw(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.InRaw);
    }

}
