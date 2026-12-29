package org.netuno.tritao.db.form.join;

import org.netuno.tritao.db.form.where.DBFormWhere;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

import java.util.ArrayList;
import java.util.List;

/**
 * DBFormJoin - Main object to construct database columns join operations manually
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormJoin",
        introduction = "Definition of the Join object configuration for simplified queries."
)
public class DBFormJoin {
    private String table;
    private String alias;
    private JoinType joinType = JoinType.INNER_JOIN;
    private DBFormRelationship relation;
    private List<DBFormWhere> where = new ArrayList<>();

    
    @MethodDoc(
            description = "Returns the name of the relationship's main table.",
            returnDescription = "The name of the relationship's main table."
    )
    public String getTable() {
        return table;
    }

    @MethodDoc(
            description = "Defines the name of the relationship's main table.",
            parameters = @ParameterDoc(name = "tableName", description = "The name of the main table."),
            returnDescription = "Current Join object."
    )
    public DBFormJoin setTable(String table) {
        this.table = table;
        return this;
    }

    public String getAlias() {
        return alias;
    }

    public DBFormJoin setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
            description = "Returns the join type of the relationship.",
            returnDescription = "The type of the join."
    )
    public JoinType getJoinType() {
        return joinType;
    }

      @MethodDoc(
              description = "Defines the join type of the relationship.",
              parameters = @ParameterDoc(name = "joinType", description = "The type of the join."),
              returnDescription = "Current Join object."
      )
    public DBFormJoin setJoinType(JoinType joinType) {
        this.joinType = joinType;
        return this;
    }

    @MethodDoc(
            description = "Returns the object with the relationship configuration.",
            returnDescription = "The object with the relationship configuration."
    )
    public DBFormRelationship getRelation() {
        return relation;
    }

    @MethodDoc(
            description = "Defines the object with the relationship configuration.",
            parameters = @ParameterDoc(name = "ralation", description = "The object with the relationship configuration."),
            returnDescription = "Current Join object."
    )
    public DBFormJoin setRelation(DBFormRelationship relation) {
        this.relation = relation;
        return this;
    }

    @MethodDoc(
            description = "Returns the Where object with the configuration of conditions for the table to be related.",
            returnDescription = "The Where object with the configuration of conditions"
    )
    public List<DBFormWhere> getWhere() {
        return where;
    }

    @MethodDoc(
            description = "Defines the Where object with the configuration of conditions for the table to be related.",
            parameters = @ParameterDoc(
                    name = "where",
                    description = "The Where object with the configuration of conditions"
            ),
            returnDescription = "Current Join object."
    )
    public DBFormJoin setWhere(List<DBFormWhere> where) {
        this.where = where;
        return this;
    }
}
