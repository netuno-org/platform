package org.netuno.tritao.db.form;

/**
 * DBFormField - Object to manager fields of the db operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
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

    public String getColumn() {
        return column;
    }

    public DBFormField setColumn(String column) {
        this.column = column;
        return this;
    }

    public String getAlias() {
        return alias;
    }

    public DBFormField setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    public Object getValue() {
        return value;
    }

    public DBFormField setValue(Object value) {
        this.value = value;
        return this;
    }
}
