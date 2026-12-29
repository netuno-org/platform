package org.netuno.tritao.db.form.join;

import org.netuno.tritao.db.form.where.DBFormWhere;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * DBFormRelationship - Auxiliary object of Join object
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormRelationship",
        introduction = "Definition of the configuration for the Relation object to configure relationships between tables with Join."
)
public class DBFormRelationship {
    private String tableName;
    private String alias;
    private String column;
    private RelationshipType type = RelationshipType.ManyToOne;
    private Map<String, DBFormJoin> subRelations = new HashMap<>();
    private DBFormWhere where;

    public DBFormRelationship() {}

    public DBFormRelationship(String tableName, String column, DBFormWhere where, RelationshipType type) {
        this.tableName = tableName;
        this.column = column;
        this.where = where;
        this.where.setTable(tableName);
        this.type = type;
    }

    public DBFormRelationship(String tableName, String column, RelationshipType type) {
        this.tableName = tableName;
        this.column = column;
        this.type = type;
    }

    public DBFormRelationship(String tableName, String alias, String column, RelationshipType type) {
        this.tableName = tableName;
        this.alias = alias;
        this.column = column;
        this.type = type;
    }

    @MethodDoc(
            description = "Returns the name of the table to be related.",
            returnDescription = "The name of the table."
    )
    public String getTableName() {
        return tableName;
    }

    @MethodDoc(
            description = "Defines the name of the table to be related.",
            parameters = @ParameterDoc(name = "tableName", description = "The name of the table"),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship setTableName(String tableName) {
        this.tableName = tableName;
        return this;
    }

    public String getAlias() {
        return alias;
    }

    public DBFormRelationship setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
            description = "Returns the name of the column that will be used in the relationship.",
            returnDescription = "The name of the column."
    )
    public String getColumn() {
        return this.column;
    }

    @MethodDoc(
            description = "Defines the name of the column that will be used in the relationship.",
            parameters = @ParameterDoc(name = "column", description = "The name of the column"),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship setColumn(String column) {
        this.column = column;
        return this;
    }

    @MethodDoc(
            description = "Returns the type of the relationship.",
            returnDescription = "The type of the relationship."
    )
    public RelationshipType getType() {
        return type;
    }

    @MethodDoc(
            description = "Defines the type of the relationship.",
            parameters = @ParameterDoc(name = "type", description = "The type of the relationship."),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship setType(RelationshipType type) {
        this.type = type;
        return this;
    }

    @MethodDoc(
            description = "Returns the sub relationships of the current object.",
            returnDescription = "The sub relationships"
    )
    public Map<String, DBFormJoin> getSubRelations() {
        return subRelations;
    }

    @MethodDoc(
            description = "Defines the sub relationships of the current object.",
            parameters = @ParameterDoc(name = "subRelations", description = "The sub relationships."),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship setSubRelations(Map<String, DBFormJoin> subRelations) {
        this.subRelations = subRelations;
        return this;
    }


    @MethodDoc(
            description = "Returns the filter settings.",
            returnDescription = "The filter settings."
    )
    public DBFormWhere getWhere() {
        return where;
    }

    @MethodDoc(
            description = "Defines the filter settings.",
            parameters = @ParameterDoc(name = "where", description = "The filter settings."),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship setWhere(DBFormWhere where) {
        this.where = where;
        return this;
    }


    @MethodDoc(
            description = "Defines a second level of INNER JOIN relationship on the current object.",
            parameters = @ParameterDoc(name = "relation", description = "Second level INNER JOIN relationship."),
            returnDescription = "Current Relation object."
    )
    public DBFormRelationship join(DBFormRelationship relation) {
        DBFormJoin join  = new DBFormJoin();
        join.setTable(this.getTableName());
        join.setRelation(relation);
        if (relation.getWhere() != null) {
            join.getWhere().add(relation.getWhere());
        }
        this.subRelations.put(new Random().toString(), join);
        return this;
    }

     @MethodDoc(
             description = "Defines a second level of LEFT JOIN relationship on the current object.",
             parameters = @ParameterDoc(name = "relation", description = "Second level LEFT JOIN relationship."),
             returnDescription = "Current Relation object."
     )
    public DBFormRelationship leftJoin(DBFormRelationship relation) {
        DBFormJoin join  = new DBFormJoin();
        join.setJoinType(JoinType.LEFT_JOIN);
        join.setTable(this.getTableName());
        join.setRelation(relation);
        if (relation.getWhere() != null) {
            join.getWhere().add(relation.getWhere());
        }
        this.subRelations.put(new Random().toString(), join);
        return this;
    }

     @MethodDoc(
             description = "Defines a second level of RIGHT JOIN relationship on the current object.",
             parameters = @ParameterDoc(name = "relation", description = "Second level RIGHT JOIN relationship."),
             returnDescription = "Current Relation object."
     )
    public DBFormRelationship rightJoin(DBFormRelationship relation) {
        DBFormJoin join  = new DBFormJoin();
        join.setJoinType(JoinType.RIGHT_JOIN);
        join.setTable(this.getTableName());
        join.setRelation(relation);
        if (relation.getWhere() != null) {
            join.getWhere().add(relation.getWhere());
        }
        this.subRelations.put(new Random().toString(), join);
        return this;
    }

    public DBFormRelationship where(DBFormWhere where) {
        if (where.isValid()) {
            where.setTable(this.getTableName());
            this.setWhere(where);
        }
        return this;
    }

    public DBFormRelationship whereIf(boolean condition, DBFormWhere where) {
        if (condition) {
            where.setTable(this.getTableName());
            this.setWhere(where);
        }
        return this;
    }
}
