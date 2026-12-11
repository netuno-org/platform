package org.netuno.tritao.db.form.suboperation;

import org.netuno.tritao.db.form.DBFormField;
import org.netuno.tritao.db.form.DBFormOperation;

import java.util.ArrayList;
import java.util.List;

public class Suboperation {
    private String form;
    private RelationshipSuboperation relationship;
    private List<DBFormField> fields = new ArrayList<>();
    private String alias;
    private DBFormOperation operation;

    public Suboperation() {}

    public Suboperation(String form, RelationshipSuboperation relationship, List<DBFormField> fields, DBFormOperation operation) {
        this.form = form;
        this.relationship = relationship;
        this.fields = fields;
        this.operation = operation;
    }

    public String getForm() {
        return form;
    }

    public Suboperation setForm(String form) {
        this.form = form;
        return this;
    }

    public RelationshipSuboperation getRelationship() {
        return relationship;
    }

    public Suboperation setRelationship(RelationshipSuboperation relationship) {
        this.relationship = relationship;
        return this;
    }

    public List<DBFormField> getFields() {
        return fields;
    }

    public Suboperation setFields(List<DBFormField> fields) {
        this.fields = fields;
        return this;
    }

    public String getAlias() {
        return alias;
    }

    public Suboperation setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    public DBFormOperation getOperation() {
        return operation;
    }

    public Suboperation setOperation(DBFormOperation operation) {
        this.operation = operation;
        return this;
    }
}
