package org.netuno.tritao.db.form;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.psamata.Values;
import org.netuno.tritao.db.form.join.DBFormJoin;
import org.netuno.tritao.db.form.join.JoinType;
import org.netuno.tritao.db.form.join.DBFormRelationship;
import org.netuno.tritao.db.form.link.DBFormLink;
import org.netuno.tritao.db.form.link.LinkEngine;
import org.netuno.tritao.db.form.link.DBFormRelationshipLink;
import org.netuno.tritao.db.form.pagination.DBFormPagination;
import org.netuno.tritao.db.form.suboperation.Suboperation;
import org.netuno.tritao.db.form.suboperation.SuboperationEngine;
import org.netuno.tritao.db.form.where.DBFormWhere;

import java.util.*;

/**
 * DBFormOperation - Object main for the all db form operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormOperation",
        introduction = "Definition of the Operation object configuration for database operations."
)
public class DBFormOperation {
    private String formName;
    private List<DBFormField> fieldsToGet = new ArrayList<>();
    private List<DBFormField> fieldsToSet = new ArrayList<>();
    private List<DBFormWhere> where = new ArrayList<>();
    private Map<String, DBFormJoin> join = new HashMap<>();
    private DBFormOrder order;
    private DBFormGroup group;
    private boolean distinct;
    private DBFormPagination pagination;
    private boolean debug = false;
    private int limit = 1000;
    private List<Suboperation> suboperations = new ArrayList<>();
    private final OperationEngine operationalEngine;
    private final LinkEngine linkEngine;
    private final SuboperationEngine suboperationEngine;

    public DBFormOperation(String formName, OperationEngine operationalEngine, LinkEngine linkEngine, SuboperationEngine suboperationEngine) {
        this.formName = formName;
        this.operationalEngine = operationalEngine;
        this.linkEngine = linkEngine;
        this.suboperationEngine = suboperationEngine;
    }

    public DBFormOperation(String formName, DBFormWhere where, OperationEngine operationalEngine, LinkEngine linkEngine, SuboperationEngine suboperationEngine) {
        this.formName = formName;
        where.setTable(formName);
        this.where.add(where);
        this.operationalEngine = operationalEngine;
        this.linkEngine = linkEngine;
        this.suboperationEngine = suboperationEngine;
    }

    @MethodDoc(
            description = "Returns the name of the query's main table.",
            returnDescription = "The name of the query's main table."
    )
    public String getFormName() {
        return formName;
    }

    public List<Suboperation> getSuboperations() {
        return suboperations;
    }

    public DBFormOperation setSuboperations(List<Suboperation> suboperations) {
        this.suboperations = suboperations;
        return this;
    }

    @MethodDoc(
            description = "Defines the name of the query's main table.",
            parameters = @ParameterDoc(name = "tableName", description = "The name of the query's main table."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setFormName(String formName) {
        this.formName = formName;
        return this;
    }

    @MethodDoc(
            description = "Returns the fields that will be obtained in the query",
            returnDescription = "The fields that will be obtained in the query"
    )
    public List<DBFormField> getFieldsToGet() {
        return fieldsToGet;
    }

    @MethodDoc(
            description = "Defines the fields that will be obtained in the query",
            parameters = @ParameterDoc(name = "fields", description = "The fields that will be obtained in the query."),
            returnDescription = "Current Query object."
    )

    public DBFormOperation setFieldsToGet(List<DBFormField> fieldsToGet) {
        this.fieldsToGet = fieldsToGet;
        return this;
    }

    public List<DBFormField> getFieldsToSet() {
        return fieldsToSet;
    }

    public DBFormOperation setFieldsToSet(List<DBFormField> fieldsToSet) {
        this.fieldsToSet = fieldsToSet;
        return this;
    }

    public DBFormOperation set(String column, Object value) {
        this.fieldsToSet.add(new DBFormField(column, value));
        return this;
    }

    @MethodDoc(
            description = "Returns the Where object referring to the main table of the query.",
            returnDescription = "Where object of the query's main table."
    )
    public List<DBFormWhere> getWhere() {
        return where;
    }

    @MethodDoc(
            description = "Defines the Where object referring to the main table of the query.",
            parameters = @ParameterDoc(name = "where", description = "Where object of the query's main table."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setWhere(List<DBFormWhere> where) {
        this.where = where;
        return this;
    }

    @MethodDoc(
            description = "Returns the Join objects (related tables) referring to the main table of the query.",
            returnDescription = "The Join objects (related tables) referring to the main table of the query."
    )
    public Map<String, DBFormJoin> getJoin() {
        return join;
    }

    @MethodDoc(
            description = "Defines the Join objects (related tables) referring to the main table of the query.",
            parameters = @ParameterDoc(
                    name = "join",
                    description = "The Join objects (related tables) referring to the main table of the query."
            ),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setJoin(Map<String, DBFormJoin> join) {
        this.join = join;
        return this;
    }

    @MethodDoc(
            description = "Returns the query ordering object.",
            returnDescription = "The query ordering object."
    )
    public DBFormOrder getOrder() {
        return order;
    }

    @MethodDoc(
            description = "Defines the query ordering object.",
            parameters = @ParameterDoc(name = "order", description = "The query ordering object."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setOrder(DBFormOrder order) {
        this.order = order;
        return this;
    }

    @MethodDoc(
            description = "Returns the query grouping object.",
            returnDescription = "The query grouping object."
    )
    public DBFormGroup getGroup() {
        return group;
    }

    @MethodDoc(
            description = "Defines the query grouping object.",
            parameters = @ParameterDoc(name = "order", description = "The query grouping object."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setGroup(DBFormGroup group) {
        this.group = group;
        return this;
    }

    @MethodDoc(
            description = "Returns whether the DISTINCT command will be applied to the query.",
            returnDescription = "Whether it will be applied or not."
    )
    public boolean isDistinct() {
        return distinct;
    }

    @MethodDoc(
            description = "Defines whether the DISTINCT command will be applied to the query.",
            parameters = @ParameterDoc(name = "enabled", description = "Whether it will be applied or not."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setDistinct(boolean distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
            description = "Returns the pagination configuration object (if any) of the query.",
            returnDescription = "The pagination configuration object (if any) of the query."
    )
    public DBFormPagination getPagination() {
        return pagination;
    }

    @MethodDoc(
            description = "Defines the pagination configuration object (if any) of the query.",
            parameters = @ParameterDoc(
                    name = "pagination",
                    description = "the pagination configuration object of the query."
            ),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setPagination(DBFormPagination pagination) {
        this.pagination = pagination;
        return this;
    }


    @MethodDoc(
            description = "Returns whether debug is active or not in the query.",
            returnDescription = "Whether debug is active or not in the query."
    )
    public boolean isDebug() {
        return debug;
    }

    @MethodDoc(
            description = "Defines whether debug is active or not in the query.",
            parameters = @ParameterDoc(name = "enabled", description = "Whether the debug is active or not."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation setDebug(boolean debug) {
        this.debug = debug;
        return this;
    }

    @MethodDoc(
            description = "Enables or disables the debug of the query.",
            parameters = @ParameterDoc(name = "enabled", description = "Whether the debug should be active or not."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation debug(boolean enabled) {
        this.debug = enabled;
        return this;
    }

    public int getLimit() {
        return limit;
    }

    public DBFormOperation setLimit(int limit) {
        this.limit = limit > 1000 ? 1000 : limit;
        return this;
    }

    @MethodDoc(
            description = "Defines the maximum number of records returned by the query (maximum of 1000).",
            parameters = @ParameterDoc(
                    name = "limit",
                    description = "Maximum number of records to return, values above 1000 are capped at 1000."
            ),
            returnDescription = "Current Query object."
    )
    public DBFormOperation limit(int limit) {
        return setLimit(limit);
    }

    @MethodDoc(
            description = "Defines an INNER JOIN relationship with a table.",
            parameters = @ParameterDoc(name = "relation", description = "INNER JOIN type relationship."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation join(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

     @MethodDoc(
             description = "Defines a LEFT JOIN relationship with a table.",
             parameters = @ParameterDoc(name = "relation", description = "LEFT JOIN type relationship."),
             returnDescription = "Current Query object."
     )
    public DBFormOperation leftJoin(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setJoinType(JoinType.LEFT_JOIN);
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

     @MethodDoc(
             description = "Defines a RIGHT JOIN relationship with a table.",
             parameters = @ParameterDoc(name = "relation", description = "RIGHT JOIN type relationship."),
             returnDescription = "Current Query object."
     )
    public DBFormOperation rightJoin(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setJoinType(JoinType.RIGHT_JOIN);
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

    @MethodDoc(
            description = "Defines a form to be related to the main table of the query using the Link criteria.",
            parameters = @ParameterDoc(name = "formLink", description = "Form to be related."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation link(String formLink) {
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink));
        this.join.put(formLink, linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
            description = "Defines a form to be related to the main table of the query using the Link criteria.",
            parameters = {
                    @ParameterDoc(name = "formLink", description = "Form to be related."),
                    @ParameterDoc(
                            name = "where",
                            description = "Where object with the conditions referring to the form you want to relate."
                    )
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation link(String formLink, DBFormWhere where) {
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink));
        DBFormJoin join = linkEngine.buildJoin(link);
        join.getWhere().add(where.setTable(formLink));
        this.join.put(formLink, join);
        return this;
    }

    @MethodDoc(
            description = "Defines a form to be related to the main table of the query using the Link criteria.",
            parameters = {
                    @ParameterDoc(name = "formLink", description = "Form to be related."),
                    @ParameterDoc(name = "link", description = "Link object with a subrelation.")
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation link(String formLink, DBFormLink relationLink) {
        relationLink.setForm(formLink);
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink, relationLink));
        this.join.put(formLink, linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
            description = "Defines a form to be related to the main table of the query using the Link criteria.",
            parameters = {
                    @ParameterDoc(name = "formLink", description = "Form to be related."),
                    @ParameterDoc(
                            name = "where",
                            description = "Where object with the conditions referring to the form you want to relate."
                    ),
                    @ParameterDoc(name = "link", description = "Link object with a subrelation.")
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation link(String formLink, DBFormWhere where, DBFormLink relationLink) {
        relationLink.setForm(formLink);
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink, relationLink));
        DBFormJoin join = linkEngine.buildJoin(link);
        join.getWhere().add(where.setTable(formLink));
        this.join.put(formLink, join);
        return this;
    }

    public DBFormOperation link(DBFormLink link) {
        link.setForm(this.formName);
        this.join.put(link.getRelationLink().getFormLink(), linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
            description = "Adds a column to be returned by the query.",
            parameters = @ParameterDoc(name = "column", description = "Name of the column to be returned."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation get(String column) {
        this.fieldsToGet.add(new DBFormField(column));
        return this;
    }

    @MethodDoc(
            description = "Adds a column to be returned by the query with an alias.",
            parameters = {
                    @ParameterDoc(name = "column", description = "Name of the column to be returned."),
                    @ParameterDoc(name = "alias", description = "Alias of the column in the query result.")
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation get(String column, String alias) {
        this.fieldsToGet.add(new DBFormField(column, alias));
        return this;
    }

    @MethodDoc(
            description = "Defines the ordering of the query.",
            parameters = {
                    @ParameterDoc(name = "column", description = "Column for sorting."),
                    @ParameterDoc(name = "order", description = "Meaning of ordering.")
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation order(String column, String order) {
        this.order = new DBFormOrder(column, order);
        return this;
    }

    @MethodDoc(
            description = "Defines the grouping (GROUP BY) of the query by a column.",
            parameters = @ParameterDoc(name = "column", description = "Column for grouping."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation group(String column) {
        this.group = new DBFormGroup(List.of(column));
        return this;
    }

    @MethodDoc(
            description = "Defines the grouping (GROUP BY) of the query by one or more columns.",
            parameters = @ParameterDoc(name = "columns", description = "Columns for grouping."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation group(String ...columns) {
        this.group = new DBFormGroup(Arrays.stream(columns).toList());
        return this;
    }

    public DBFormOperation distinct(boolean distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
            description = "Returns all records resulting from query execution, if none, returns an empty list.",
            returnDescription = "List of records."
    )
    public List<Values> all() {
        return operationalEngine.all(this);
    }

    @MethodDoc(
            description = "Returns the first record resulting from the query execution, if none, returns null.",
            returnDescription = "First record of the result."
    )
    public Values first() {
        return operationalEngine.first(this);
    }

    @MethodDoc(
            description = "Returns Page with the items resulting from executing the query in a paged form and other pagination data.",
            parameters = @ParameterDoc(name = "pagination", description = "Pagination object with pagination settings."),
            returnDescription = "Page with items and other pagination data."
    )
    public Values page(DBFormPagination pagination) {
        return operationalEngine.page(this.setPagination(pagination)).toValues();
    }

    @MethodDoc(
            description = "Returns Page with the items resulting from executing the query in a paged form and other pagination data.",
            parameters = {
                    @ParameterDoc(name = "page", description = "Records page number."),
                    @ParameterDoc(name = "size", description = "Number of records per page.")
            },
            returnDescription = "Page with items and other pagination data."
    )
    public Values page(int page, int pageSize) {
        return operationalEngine.page(
            this.setPagination(new DBFormPagination(page, pageSize))
        ).toValues();
    }

    @MethodDoc(
            description = "Adds a Where condition to the query, applied only if the Where is valid.",
            parameters = @ParameterDoc(name = "where", description = "Where object with the query conditions."),
            returnDescription = "Current Query object."
    )
    public DBFormOperation where(DBFormWhere where) {
        if (where.isValid()) {
            where.setTable(this.formName);
            this.where.add(where);
        }
        return this;
    }

    @MethodDoc(
            description = "Applies the Where condition only if the given condition is true, otherwise the condition is ignored when building the query.",
            parameters = {
                    @ParameterDoc(
                            name = "condition",
                            description = "Condition that defines whether the Where will be applied."
                    ),
                    @ParameterDoc(name = "where", description = "Where object to be conditionally applied.")
            },
            returnDescription = "Current Query object."
    )
    public DBFormOperation whereIf(boolean condition, DBFormWhere where) {
        if (condition) {
            where.setTable(this.formName);
            this.where.add(where);
        }
        return this;
    }

    public DBFormOperation form(DBFormOperation suboperation) {
        this.suboperations.add(this.suboperationEngine.buildSuboperation(this.getFormName(), suboperation));
        return this;
    }

    public DBFormOperation form(DBFormOperation formToLink, String alias) {
        this.suboperations.add(
                this.suboperationEngine.buildSuboperation(this.getFormName(), formToLink)
                        .setAlias(alias)
        );
        return this;
    }

    @MethodDoc(
            description = "Inserts a new record with the values set in the query.",
            returnDescription = "Object with the ID of the inserted record."
    )
    public Values insert() {
        final var data = linkEngine.fieldToValues(this.fieldsToSet);
        if (data.values().stream().anyMatch(object -> object instanceof Values)) {
            Values insertLinks = linkEngine.buildInsertLinks(this.formName, data);
            return operationalEngine.cascadeInsert(insertLinks, data, this);
        }
        linkEngine.checkForm(this.formName);
        return operationalEngine.insert(linkEngine.fieldToValues(this.fieldsToSet), this);
    }

    @MethodDoc(
            description = "Inserts a new record with the values set in the query and returns the inserted record.",
            returnDescription = "The inserted record."
    )
    public Values insertAndReturn() {
        linkEngine.checkForm(this.formName);
        return operationalEngine.insertAndReturn(linkEngine.fieldToValues(this.fieldsToSet), this);
    }

    @MethodDoc(
            description = "Updates the records matching the query conditions with the values set.",
            returnDescription = "Object with the number of affected records by form."
    )
    public Values update() {
        final var data = linkEngine.fieldToValues(this.fieldsToSet);
        if (data.values().stream().anyMatch(object -> object instanceof Values)) {
            Values updateLinks = linkEngine.buildUpdateLinks(this.formName, data);
            return operationalEngine.updateCascade(data, updateLinks, this);
        }
        linkEngine.checkForm(this.formName);
        return operationalEngine.updateAll(data, this);
    }

    public Values delete() {
        return operationalEngine.deleteAll(this);
    }

    public Values delete(String... forms) {
        Values deleteLinks = linkEngine.buildDeleteLinks(this.formName, Arrays.stream(forms).toList());
        return operationalEngine.cascadeDelete(deleteLinks, this);
    }

    @MethodDoc(
            description = "Returns the number of records matching the query conditions.",
            returnDescription = "Number of records."
    )
    public long count() {
        return operationalEngine.count(this);
    }
}
