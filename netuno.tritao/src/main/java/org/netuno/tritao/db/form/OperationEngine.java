package org.netuno.tritao.db.form;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.DB;
import org.netuno.psamata.Values;
import org.netuno.tritao.db.DataItem;
import org.netuno.tritao.db.form.join.DBFormJoin;
import org.netuno.tritao.db.form.join.DBFormRelationship;
import org.netuno.tritao.db.form.join.RelationshipType;
import org.netuno.tritao.db.form.suboperation.Suboperation;
import org.netuno.tritao.db.manager.Data;
import org.netuno.tritao.db.form.pagination.DBFormPage;
import org.netuno.tritao.db.form.where.DBFormConditionalOperator;
import org.netuno.tritao.db.form.where.DBFormRelationalOperator;
import org.netuno.tritao.db.form.where.DBFormWhere;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ResourceException;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Operation Engine - Engine of SQL queries and all db form operations.
 * Responsible for building db commands from the Operation object
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
public class OperationEngine extends Data {

    public OperationEngine(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    private static final Logger logger = LogManager.getLogger(OperationEngine.class);

    private static final DateTimeFormatter MSSQL_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    public String buildQuerySQL(DBFormOperation query) {
        StringBuilder joinSQL = new StringBuilder();
        StringBuilder whereSQL = new StringBuilder();
        if (!query.getWhere().isEmpty()) {
            for (DBFormWhere queryWhere : query.getWhere()) {
                if (queryWhere != null && queryWhere.getConditions() != null && !queryWhere.getConditions().isEmpty()) {
                    final DBFormConditionalOperator firstConditional = queryWhere.getConditions().getFirst();
                    whereSQL.append(firstConditional.getOperator() != null ? "" : " AND")
                            .append(this.buildWhereSQL(queryWhere.setTable(query.getFormName())));
                }
            }
        }
        for(Map.Entry<String, DBFormJoin> entryJoin : query.getJoin().entrySet()) {
            final DBFormJoin join = entryJoin.getValue();
            joinSQL.append("\t").append("\t").append(this.buildJoinSQL(join));
            if (!join.getWhere().isEmpty()) {
                for (DBFormWhere joinWhere : join.getWhere()) {
                    if (joinWhere != null && joinWhere.getConditions() != null && !joinWhere.getConditions().isEmpty()) {
                        final DBFormConditionalOperator firstConditional = joinWhere.getConditions().getFirst();
                        whereSQL.append(firstConditional.getOperator() != null ? "" : " AND")
                                .append(this.buildWhereSQL(joinWhere));
                    }
                }
            }
            for(Map.Entry<String, DBFormJoin> entrySubJoin : join.getRelation().getSubRelations().entrySet()) {
                final DBFormJoin subJoin = entrySubJoin.getValue();
                if (!subJoin.getWhere().isEmpty()) {
                    for (DBFormWhere subjoinWhere : subJoin.getWhere()) {
                        if (subjoinWhere != null && subjoinWhere.getConditions() != null && !subjoinWhere.getConditions().isEmpty()) {
                            final DBFormConditionalOperator firstConditional = subjoinWhere.getConditions().getFirst();
                            whereSQL.append(firstConditional.getOperator() != null ? "" : " AND")
                                    .append(this.buildWhereSQL(subjoinWhere.setTable(query.getFormName())));
                        }
                    }
                }
            }
        }
        String strWhereSQL = whereSQL.toString();
        String finalWhereSQL = "";

        if (strWhereSQL.trim().startsWith("AND")) {
            finalWhereSQL = whereSQL.toString().replaceFirst("AND", "");
        } else if (strWhereSQL.trim().startsWith("OR")) {
            finalWhereSQL = whereSQL.toString().replaceFirst("OR", "");
        }

        return joinSQL + (finalWhereSQL.trim().isEmpty() ? "" : "\nWHERE" + finalWhereSQL);
    }

    public String buildJoinSQL(DBFormJoin join) {
        String joinSQL = switch (join.getJoinType()) {
            case INNER_JOIN -> "INNER JOIN";
            case LEFT_JOIN -> "LEFT JOIN";
            case RIGHT_JOIN -> "RIGHT JOIN";
        };
        final DBFormRelationship relation = join.getRelation();
        joinSQL += this.buildRelation(
                relation,
                join.getAlias() != null && !join.getAlias().isEmpty() && !join.getAlias().isBlank()
                        ? join.getAlias()
                        : join.getTable()
                );
        return "\n\t" + joinSQL;
    }

    public String buildRelation(DBFormRelationship relation, String table) {
        String relationSQL = "";
        relationSQL = (relation.getAlias() != null ? this.escape(relation.getTableName()) + " " + this.escape(relation.getAlias()) : this.escape(relation.getTableName())) + " ON ";
        String finalRelationName = relation.getAlias() != null && !relation.getAlias().isEmpty() && !relation.getAlias().isBlank() ? this.escape(relation.getAlias()) : this.escape(relation.getTableName());
        switch (relation.getType()) {
            case ManyToOne -> relationSQL += this.escape(table)+"."+this.escape(relation.getColumn()) + " = " + finalRelationName+"."+this.escape("id");
            case OneToMany -> relationSQL += finalRelationName+"."+this.escape(relation.getColumn()) + " = " + this.escape(table)+"."+this.escape("id");
        }
        for(Map.Entry<String, DBFormJoin> subRelationEntry : relation.getSubRelations().entrySet()) {
            DBFormJoin join = subRelationEntry.getValue();
            relationSQL += this.buildJoinSQL(join);
        }
        return " " + relationSQL;
    }

    public String buildWhereSQL(DBFormWhere where) {
        StringBuilder whereSQL = new StringBuilder();
        final String table = where.getTable();
        for (DBFormConditionalOperator conditionalOperator : where.getConditions()) {
            whereSQL.append(buildCondition(conditionalOperator, table));
        }
        return whereSQL.toString();
    }

    private String buildCondition(DBFormConditionalOperator condition, String table) {
        String conditionSQL = "";
        if (condition.hasSubCondition()) {
            conditionSQL += " " + condition.getOperator() + " (";
            conditionSQL += this.buildWhereSQL(condition.getSubCondition().setTable(table));
            conditionSQL += ")";
        } else {
            conditionSQL += " " + (condition.getOperator() != null ? condition.getOperator() : "")
                    +  this.buildRelationOperatorSQL(condition.getRelationOperator(), this.escape(table), this.escape(condition.getColumn()));
        }
        return conditionSQL;
    }

    public String objectToValue(Object object) {
        return switch (object) {
            case Boolean bool -> getBuilder().booleanValue(bool);
            case Timestamp timestamp when isOracle() -> "TIMESTAMP '" + timestamp + "'";
            case Date date when isOracle() -> "DATE '" + date + "'";
            case LocalDateTime localDateTime when isOracle() -> "TIMESTAMP '" + Timestamp.valueOf(localDateTime) + "'";
            case LocalDate localDate when isOracle() -> "DATE '" + Date.valueOf(localDate) + "'";
            case Timestamp timestamp when isMSSQL() -> "'" + timestamp.toLocalDateTime().format(MSSQL_DATETIME_FORMAT) + "'";
            case Date date when isMSSQL() -> "'" + date.toLocalDate().format(DateTimeFormatter.BASIC_ISO_DATE) + "'";
            case LocalDateTime localDateTime when isMSSQL() -> "'" + localDateTime.format(MSSQL_DATETIME_FORMAT) + "'";
            case LocalDate localDate when isMSSQL() -> "'" + localDate.format(DateTimeFormatter.BASIC_ISO_DATE) + "'";
            case String string -> "'" + DB.sqlInjection(string) + "'";
            case UUID uuid -> "'" + uuid + "'";
            case Number number -> number.toString();
            case Timestamp timestamp -> "'" + timestamp + "'";
            case Time time -> "'" + time + "'";
            case Date date -> "'" + date + "'";
            case LocalDateTime localDateTime -> "'" + Timestamp.valueOf(localDateTime) + "'";
            case LocalDate localDate -> "'" + Date.valueOf(localDate) + "'";
            case LocalTime localTime -> "'" + Time.valueOf(localTime) + "'";
            default -> object.toString();
        };
    }

    public String buildRelationOperatorSQL(DBFormRelationalOperator relationOperator, String table, String column) {
        return switch (relationOperator.getOperatorType()) {
            case Equals -> " " + table+"."+column + " = " + this.objectToValue(relationOperator.getValue());
            case NotEquals -> " " + table+"."+column + " != " + this.objectToValue(relationOperator.getValue());
            case StartsWith ->
                    " " + this.buildLowerColumnSQL(table, column) + " LIKE " + "LOWER('"+DB.sqlInjection(relationOperator.getValue().toString())+"%')";
            case EndsWith ->
                    " " + this.buildLowerColumnSQL(table, column) + " LIKE " + "LOWER('%"+DB.sqlInjection(relationOperator.getValue().toString())+"')";
            case Contains ->
                    " " + this.buildLowerColumnSQL(table, column) + " LIKE " + "LOWER('%"+DB.sqlInjection(relationOperator.getValue().toString())+"%')";
            case NotContains ->
                    " " + this.buildLowerColumnSQL(table, column) + " NOT LIKE " + "LOWER('%"+DB.sqlInjection(relationOperator.getValue().toString())+"%')";
            case NotStartsWith ->
                    " " + this.buildLowerColumnSQL(table, column) + " NOT LIKE " + "LOWER('"+DB.sqlInjection(relationOperator.getValue().toString())+"%')";
            case NotEndsWith ->
                    " " + this.buildLowerColumnSQL(table, column) + " NOT LIKE " + "LOWER('%"+DB.sqlInjection(relationOperator.getValue().toString())+"')";
            case In -> {
                List<String> values = null;
                if (relationOperator.getValue() instanceof Values) {
                    values = ((Values) relationOperator.getValue()).list().stream().map(
                            this::objectToValue).collect(Collectors.toList());
                } else if (relationOperator.getValue() instanceof List) {
                    values = ((List<Object>)relationOperator.getValue()).stream().map(
                            this::objectToValue).collect(Collectors.toList());
                }
                yield  " " + table+"."+column + " IN " + "("+String.join(",", values)+")";
            }
            case GreaterThan -> " " + table+"."+column + " > " + this.objectToValue(relationOperator.getValue());
            case LessThan -> " " + table+"."+column + " < " + this.objectToValue(relationOperator.getValue());
            case GreaterOrEqualsThan -> " " + table+"."+column + " >= " + this.objectToValue(relationOperator.getValue());
            case LessOrEqualsThan -> " " + table+"."+column + " <= " + this.objectToValue(relationOperator.getValue());
            case Different -> " " + table+"."+column + " <> " + this.objectToValue(relationOperator.getValue());
            case InRaw -> {
                String columnName = " " + table+"."+column;
                yield relationOperator.getValue().toString().replaceAll("\\?", columnName);
            }
            case NotIn -> {
                List<String> values = null;
                if (relationOperator.getValue() instanceof Values) {
                    values = ((Values) relationOperator.getValue()).list().stream().map(
                            this::objectToValue).collect(Collectors.toList());
                } else if (relationOperator.getValue() instanceof List) {
                    values = ((List<Object>)relationOperator.getValue()).stream().map(
                            this::objectToValue).collect(Collectors.toList());
                }
                yield  " " + table+"."+column + " NOT IN " + "("+String.join(",", values)+")";
            }
        };
    }

    private String buildLowerColumnSQL(String table, String column) {
        if (isMSSQL()) {
            return "LOWER(CAST(" + table + "." + column + " AS NVARCHAR(MAX)))";
        }
        return "LOWER(" + table + "." + column + ")";
    }

    public String buildSelectSQL(DBFormOperation query) {
        String select = "SELECT \n\t" + this.escape(query.getFormName()) +".*" + " \nFROM ";
        List <String> fields = query.getFieldsToGet().stream().map(field ->
                field.getAlias() != null ? this.escape(field.getColumn()) + " AS " + this.escape(field.getAlias()) : this.escape(field.getColumn())
        ).collect(Collectors.toList());
        if (!fields.isEmpty()) {
            select = "SELECT \n\t" + String.join(", \n\t", fields) + " \nFROM ";
        }
        if (query.isDistinct()) {
            select = "SELECT DISTINCT\n" + this.escape(query.getFormName())+".*" + " \nFROM ";
            if (!fields.isEmpty()) {
                select = "SELECT DISTINCT\n\t" + String.join(", \n\t", fields) + " \nFROM ";
            }
        }
        return select;
    }

    public String buildBottomSQL(DBFormOperation query) {
        StringBuilder bottomSQL = new StringBuilder();
        if (query.getGroup() != null) {
            bottomSQL.append("\nGROUP BY ").append(query.getGroup().getColumns().stream().map(this::escape).collect(Collectors.joining(", ")));
        }
        if (query.getOrder() != null) {
            bottomSQL.append("\nORDER BY ").append(query.getOrder().getColumn()).append(" ").append(query.getOrder().getOrder());
        }
        if (query.getPagination() != null) {
            bottomSQL.append(this.buildLimitSQL(query.getPagination().getPageSize(), query.getPagination().getOffset(), query.getOrder() != null));
        } else {
            bottomSQL.append(this.buildLimitSQL(query.getLimit(), null, query.getOrder() != null));
        }
        return  bottomSQL.toString();
    }

    public String buildLimitSQL(int limit, Integer offset, boolean hasOrder) {
        if (isMSSQL()) {
            // SQL Server does not support LIMIT, and OFFSET/FETCH requires an ORDER BY clause.
            return (hasOrder ? "" : "\nORDER BY 1")
                    + "\nOFFSET " + (offset != null ? offset : 0) + " ROWS FETCH NEXT " + limit + " ROWS ONLY";
        }
        if (isOracle()) {
            if (offset != null) {
                return "\nOFFSET " + offset + " ROWS FETCH NEXT " + limit + " ROWS ONLY";
            }
            return "\nFETCH FIRST " + limit + " ROWS ONLY";
        }
        return "\nLIMIT " + limit + (offset != null ? " OFFSET " + offset : "");
    }

    public List<Values> execSuboperations(DBFormOperation query, List<Values> items) {
        StringBuilder mainSQl = new StringBuilder();
        query.setFieldsToGet(List.of(new DBFormField(query.getFormName() + ".id")));
        mainSQl.append(this.buildSelectSQL(query)).append(query.getFormName())
                .append(this.buildQuerySQL(query))
                .append(this.buildBottomSQL(query));
        final List<Values> recordsId = getExecutor().query(mainSQl.toString());

        for (Suboperation populate : query.getSuboperations()) {
            StringBuilder populateSelectPartQuerySQL = new StringBuilder();
            populateSelectPartQuerySQL.append("\n").append(this.buildSelectSQL(populate.getOperation()));

            for (int i = 0; i < items.size(); i++) {
                StringBuilder populateFromPartQuerySQL = new StringBuilder();
                switch (populate.getRelationship().getRelationshipType()) {
                    case ManyToOne -> {
                        var subOperation = populate.getOperation();
                        subOperation.join(
                            new DBFormRelationship(
                                populate.getForm(),
                                populate.getRelationship().getColumnLink(),
                                RelationshipType.OneToMany
                            ).where(new DBFormWhere("id").equals(recordsId.get(i).getInt("id"))));
                        final String operationPartQuerySQL = this.buildQuerySQL(subOperation).replaceAll("\t", "");
                        populateFromPartQuerySQL
                            .append(populate.getRelationship().getForm())
                            .append(operationPartQuerySQL);
                        final String finalQuerySQL = populateSelectPartQuerySQL.toString() + populateFromPartQuerySQL;

                        if (populate.getOperation().isDebug()) {
                            logger.warn("Executed subform query [{}]: {}", populate.getRelationship().getForm(), finalQuerySQL);
                        }
                        final Values populateRecord = getExecutor().queryFirst(finalQuerySQL);
                        items.get(i).set(
                                populate.getAlias() != null && !populate.getAlias().isBlank() && !populate.getAlias().isEmpty()
                                    ? populate.getAlias()
                                    : populate.getRelationship().getForm()
                                , populateRecord);
                    }
                    case OneToMany -> {
                        var subOperation = populate.getOperation();
                        subOperation.join(
                            new DBFormRelationship(
                                populate.getForm(),
                                populate.getRelationship().getColumnLink(),
                                RelationshipType.ManyToOne
                            ).where(new DBFormWhere("id").equals(recordsId.get(i).getInt("id")))
                        );
                        final String operationPartQuerySQL = this.buildQuerySQL(subOperation).replaceAll("\t", "");
                        populateFromPartQuerySQL
                            .append(populate.getRelationship().getForm())
                            .append(operationPartQuerySQL);
                        final String finalQuerySQL = populateSelectPartQuerySQL.toString() + populateFromPartQuerySQL;

                        if (populate.getOperation().isDebug()) {
                            logger.warn("Executed subform query [{}]: {}", populate.getRelationship().getForm(), finalQuerySQL);
                        }
                        final List<Values> populateRecords = getExecutor().query(finalQuerySQL);
                        items.get(i).set(
                                populate.getAlias() != null && !populate.getAlias().isBlank() && !populate.getAlias().isEmpty()
                                        ? populate.getAlias()
                                        : populate.getRelationship().getForm()
                                , populateRecords);
                    }
                    case ManyToMany -> {
                        var subOperation = populate.getOperation();
                        subOperation.join(
                            new DBFormRelationship(
                                populate.getRelationship().getFormLink(),
                                populate.getRelationship().getColumnLink(),
                                RelationshipType.OneToMany
                            ).where(new DBFormWhere(populate.getRelationship().getColumnReference()).equals(recordsId.get(i).getInt("id")))
                        );
                        final String operationPartQuerySQL = this.buildQuerySQL(subOperation).replaceAll("\t", "");
                        populateFromPartQuerySQL
                                .append(populate.getRelationship().getForm())
                                .append(operationPartQuerySQL);
                        final String finalQuerySQL = populateSelectPartQuerySQL.toString() + populateFromPartQuerySQL;

                        if (populate.getOperation().isDebug()) {
                            logger.warn("Executed subform query [{}]: {}", populate.getRelationship().getForm(), finalQuerySQL);
                        }
                        final List<Values> populateRecords = getExecutor().query(finalQuerySQL);
                        items.get(i).set(
                                populate.getAlias() != null && !populate.getAlias().isBlank() && !populate.getAlias().isEmpty()
                                        ? populate.getAlias()
                                        : populate.getRelationship().getForm()
                                , populateRecords);
                    }
                }
            }
        }
        return items;
    }

    public List<Values> all(DBFormOperation query) {
        String select = this.buildSelectSQL(query);
        String selectCommandSQL = select + this.escape(query.getFormName()) + this.buildQuerySQL(query);
        if (query.getGroup() != null) {
            selectCommandSQL += "\nGROUP BY " + query.getGroup().getColumns().stream().map(this::escape).collect(Collectors.joining(", "));
        }
        if (query.getOrder() != null) {
            selectCommandSQL += "\nORDER BY " + this.escape(query.getOrder().getColumn()) + " " + query.getOrder().getOrder();
        }
        selectCommandSQL += this.buildLimitSQL(query.getLimit(), null, query.getOrder() != null);
        if (query.isDebug()) {
            logger.warn("SQL Command executed:\n {}", selectCommandSQL);
        }
        List<Values> items = getExecutor().query(selectCommandSQL);
        if (items.isEmpty()) {
            return Collections.EMPTY_LIST;
        }
        return !query.getSuboperations().isEmpty() ? this.execSuboperations(query, items) : items;
    }

    public Values first(DBFormOperation query) {
        String select = this.buildSelectSQL(query);
        String selectCommandSQL = select + this.escape(query.getFormName()) + this.buildQuerySQL(query);
        if (query.getGroup() != null) {
            selectCommandSQL += "\nGROUP BY " + query.getGroup().getColumns().stream().map(this::escape).collect(Collectors.joining(", "));
        }
        if (query.getOrder() != null) {
            selectCommandSQL += "\nORDER BY " + this.escape(query.getOrder().getColumn()) + " " + query.getOrder().getOrder();
        }
        selectCommandSQL += this.buildLimitSQL(1, null, query.getOrder() != null);
        if (query.isDebug()) {
            logger.warn("SQL Command executed:\n {}",selectCommandSQL);
        }
        List<Values> items = getExecutor().query(selectCommandSQL);
        if (items.isEmpty()) {
            return null;
        }
        return !query.getSuboperations().isEmpty() ? this.execSuboperations(query, items).getFirst() : items.getFirst();
    }

    public long count(DBFormOperation query) {
        final var pagination = query.getPagination();
        String select = "SELECT COUNT("+this.escape(query.getFormName())+".id"+") AS total \nFROM ";
        if (pagination != null && pagination.getDistinct() != null && !pagination.getDistinct().isBlank()) {
            select = "SELECT COUNT(DISTINCT " + DB.sqlInjection(pagination.getDistinct()) + ") AS total \nFROM ";
        } else if (query.isDistinct()) {
            select = "SELECT COUNT(DISTINCT " + this.escape(query.getFormName() + ".id") + ") AS total \nFROM ";
        }
        String selectCommandSQL = select + this.escape(query.getFormName()) + this.buildQuerySQL(query);
        if (pagination != null && pagination.isUseGroup() && query.getGroup() != null) {
            selectCommandSQL += "\nGROUP BY " + query.getGroup().getColumns().stream().map(this::escape).collect(Collectors.joining(", "));
        }
        if (query.isDebug()) {
            logger.warn("SQL Command executed:\n {}",selectCommandSQL);
        }
        var dbTotal = getExecutor().query(selectCommandSQL);

        return !dbTotal.isEmpty() ? dbTotal.getFirst().getLong("total") : 0;
    }

    public DBFormPage page(DBFormOperation query) {
        String select = this.buildSelectSQL(query);
        String selectCommandSQL = select + this.escape(query.getFormName()) + this.buildQuerySQL(query);
        if (query.getGroup() != null) {
            selectCommandSQL += "\nGROUP BY " + query.getGroup().getColumns().stream().map(this::escape).collect(Collectors.joining(", "));
        }
        if (query.getOrder() != null) {
            selectCommandSQL += "\nORDER BY " + this.escape(query.getOrder().getColumn()) + " " + query.getOrder().getOrder();
        }
        selectCommandSQL += this.buildLimitSQL(query.getPagination().getPageSize(), query.getPagination().getOffset(), query.getOrder() != null);
        if (query.isDebug()) {
            logger.warn("SQL Command executed:\n {}",selectCommandSQL);
        }
        List<Values> items = getExecutor().query(selectCommandSQL);
        var finalItems = !query.getSuboperations().isEmpty() ? this.execSuboperations(query, items) : items;
        long total = this.count(query);
        return new DBFormPage(finalItems.isEmpty() ? Collections.EMPTY_LIST : finalItems , total, query.getPagination());
    }

    public List<Values> getRecordIDs(DBFormOperation query) {
        String selectIdsCommandSQL = "SELECT " + this.escape(query.getFormName()) + ".id FROM " + this.escape(query.getFormName()) + this.buildQuerySQL(query);
        if (query.getOrder() != null) {
            selectIdsCommandSQL += "\nORDER BY " + query.getOrder().getColumn() + " " + query.getOrder().getOrder();
        }
        selectIdsCommandSQL += this.buildLimitSQL(query.getLimit(), null, query.getOrder() != null);
        List<Values> recordIDs = getExecutor().query(selectIdsCommandSQL);

        return recordIDs;
    }

    public Values deleteAll(DBFormOperation query) {
        List<Values> recordIDs = getRecordIDs(query);
        int numberOfAffectedRecords = 0;
        List<String> undeletedRecords = new ArrayList<>();
        for (Values recordID : recordIDs) {
            final DataItem dataItem = getBuilder().delete(query.getFormName(), recordID.getString("id"));
            checkDataItemErrors(dataItem, "delete");
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                numberOfAffectedRecords++;
            } else {
                undeletedRecords.add(recordID.getString("id"));
            }
        }
        if (!undeletedRecords.isEmpty() && query.isDebug()) {
            logger.warn("Impossible to delete the following records IDs: [{}]", String.join(", ", undeletedRecords));
        }
        if (query.isDebug()) {
            logger.warn("Number of affected records: " + numberOfAffectedRecords);
        }
        return Values.newMap().set(query.getFormName(), numberOfAffectedRecords);
    }

    public Values cascadeDelete(Values deleteLinks, DBFormOperation query) {
        List<Values> recordIDs = getRecordIDs(query);
        Values affectedForms = new Values();
        Values undeletedRecords = new Values();
        for (Values recordID : recordIDs) {
            for (Map.Entry<String, Object> deleteLink: deleteLinks.entrySet()) {
                String selectDeleteLinkIdsCommandSQL = "SELECT id FROM " + deleteLink.getKey() + " WHERE " + deleteLink.getValue() + " = " + recordID.get("id");
                List<Values> deleteLinkIds = getExecutor().query(selectDeleteLinkIdsCommandSQL);
                for (Values deleteLinkId: deleteLinkIds) {
                    DataItem dataItem = getBuilder().delete(deleteLink.getKey(), deleteLinkId.getString("id"));
                    if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                        affectedForms.set(deleteLink.getKey(), affectedForms.getInt(deleteLink.getKey(), 0) + 1);
                    } else {
                        undeletedRecords.set(deleteLink.getKey(), undeletedRecords.getInt(deleteLink.getKey(), 0) + 1);
                    }
                }
            }
            DataItem dataItem = getBuilder().delete(query.getFormName(), recordID.getString("id"));
            checkDataItemErrors(dataItem, "delete");
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                affectedForms.set(
                        query.getFormName(),
                        (affectedForms.getInt(query.getFormName(), 0) + 1)
                );
            } else {
                undeletedRecords.set(
                        query.getFormName(),
                        (undeletedRecords.getInt(query.getFormName(), 0) + 1)
                );
            }
        }
        if (query.isDebug()) {
            if (!undeletedRecords.isEmpty()) {
                logger.warn("Impossible to delete the records in these forms: {}", undeletedRecords.toJSON());
            }
            logger.warn("Number of rows deleted in these forms: {}", affectedForms.toJSON());
        }
        return affectedForms;
    }

    public int updateFirst(Values data, DBFormOperation query) {
        if (data == null) {
            throw new UnsupportedOperationException("No values in update method");
        }
        List<Values> recordIDs = this.getRecordIDs(query.setLimit(1));
        DataItem dataItem = getBuilder().update(query.getFormName(), recordIDs.getFirst().getString("id"), data);
        if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
            return 1;
        } else {
            if (query.isDebug()) {
                logger.warn("Impossible update the record ID: {}", recordIDs.getFirst().getString("id"));
            }
            return 0;
        }
    }

    public Values updateAll(Values data, DBFormOperation query) {
        if (data == null) {
            throw new UnsupportedOperationException("No values in update method");
        }
        List<Values> recordIDs = this.getRecordIDs(query);
        int numberOfAffectedRecords = 0;
        List<String> unaffectedRecords = new ArrayList<>();
        for (Values recordID : recordIDs) {
            DataItem dataItem = getBuilder().update(query.getFormName(), recordID.getString("id"), data);
            checkDataItemErrors(dataItem, "update");
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                numberOfAffectedRecords++;
            } else {
                unaffectedRecords.add(recordID.getString("id"));
            }
        }
        if (query.isDebug()) {
            if (!unaffectedRecords.isEmpty()) {
                logger.warn("Impossible to update the following records IDs: [{}]", String.join(", ", unaffectedRecords));
            }
            logger.warn("Number of records affected: " + numberOfAffectedRecords);
        }
        return Values.newMap().set(query.getFormName(), numberOfAffectedRecords);
    }

    public String cascadeUpdateSubForms(Values dataValues, Map.Entry<String, Object> updateLink, String recordID) {
        if (dataValues.get("id") != null) {
            String getIdQuerySQL =
                "SELECT "
                    + updateLink.getKey()+".id"
                    + " FROM " + updateLink.getKey()
                    + " WHERE 1 = 1"
                    + " AND id = " + dataValues.getString("id")
                    + " AND " + updateLink.getValue() + " = " + recordID;
            final List<Values> dbID = getExecutor().query(getIdQuerySQL);
            String id = !dbID.isEmpty() ? dbID.getFirst().getString("id") : "0";
            DataItem dataItem = getBuilder().update(updateLink.getKey(), id, validDataValues(dataValues));
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                return dataValues.getString("id");
            }
        } else if (dataValues.get("uid") != null) {
            String getIdQuerySQL =
                "SELECT "
                    + updateLink.getKey()+".id"
                    + " FROM " + updateLink.getKey()
                    + " WHERE 1 = 1"
                    + " AND uid = " + "'" + dataValues.getString("uid")+ "'"
                    + " AND " + updateLink.getValue() + " = " + recordID;
            final List<Values> dbUID = getExecutor().query(getIdQuerySQL);
            String uid = !dbUID.isEmpty() ? dbUID.getFirst().getString("id") : "0";
            DataItem dataItem = getBuilder().update(updateLink.getKey(), uid, validDataValues(dataValues));
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                return uid;
            }
        } else {
            DataItem dataItem = getBuilder().insert(updateLink.getKey(), validDataValues(dataValues.set(updateLink.getValue().toString(), recordID)));
            if (dataItem.getStatusType() == DataItem.StatusType.Ok) {
                return dataItem.getId();
            }
        }
        return null;
    }

    public Values updateCascade(Values data, Values updateLinks, DBFormOperation query) {
        Values affectedValues = new Values();
        String recordID = this.getRecordIDs(query.setLimit(1)).getFirst().getString("id");
        DataItem result = getBuilder().update(query.getFormName(), recordID, validDataValues(data));
        checkDataItemErrors(result, "update");
        affectedValues.set(query.getFormName(), (result.getStatusType() == DataItem.StatusType.Ok) ? 1 : 0);
        for (Map.Entry<String, Object> updateLink : updateLinks.entrySet()) {
            List<String> updatedRecords = new ArrayList<String>();
            List<String> recordsLinkID = getExecutor().query(
                "SELECT " + updateLink.getKey()+".id FROM " + updateLink.getKey() + " WHERE " + updateLink.getValue() + " = " + recordID
            ).stream().map(values -> values.getString("id")).collect(Collectors.toList());
            if (data.get(updateLink.getKey()) instanceof Values && !((Values) data.get(updateLink.getKey())).isEmpty()) {
               final Values dataValues = data.getValues(updateLink.getKey());
               if (dataValues.values().stream().allMatch(object -> object instanceof Values)) {
                    for (int i = 0; i < dataValues.size(); i++) {
                        final String updatedRecordId = cascadeUpdateSubForms(dataValues.getValues(i), updateLink, recordID);
                        if (updatedRecordId != null) {
                            updatedRecords.add(updatedRecordId);
                        }
                    }
               } else {
                   final String updatedRecordId = cascadeUpdateSubForms(dataValues, updateLink, recordID);
                   if (updatedRecordId != null) {
                       updatedRecords.add(updatedRecordId);
                   }
               }
                recordsLinkID.removeAll(updatedRecords);
                affectedValues.set(updateLink.getKey(), (affectedValues.getInt(updateLink.getKey(), 0) + updatedRecords.size()));
                if (!updatedRecords.isEmpty()) {
                    for (String linkId : recordsLinkID) {
                        if (getBuilder().delete(updateLink.getKey(), linkId).getStatusType() == DataItem.StatusType.Ok) {
                            affectedValues.set(updateLink.getKey(), (affectedValues.getInt(updateLink.getKey(), 0) + 1));
                        }
                    }
                }
            }
        }
        if (query.isDebug()) {
            logger.warn("Number of rows updated in these forms: {}", affectedValues.toJSON());
        }
        return affectedValues;
    }

    public Values insert(Values data, DBFormOperation query) {
        if (data == null || data.isEmpty()) {
            throw new ResourceException("Data values cannot be null or empty");
        }
        DataItem dataItem = getBuilder().insert(query.getFormName(), validDataValues(data));
        checkDataItemErrors(dataItem, "insert");
        return new Values().set("id", dataItem.getId());
    }

    public Values insertAndReturn(Values data, DBFormOperation query) {
        if (data == null || data.isEmpty()) {
            throw new ResourceException("Data values cannot be null or empty");
        }
        DataItem dataItem = getBuilder().insert(query.getFormName(), validDataValues(data));
        checkDataItemErrors(dataItem, "insert");
        StringBuilder selectSQL = new StringBuilder();
        selectSQL
                .append(buildSelectSQL(query)).append(query.getFormName())
                .append("\nWHERE ").append(query.getFormName())
                .append(".id = ").append(dataItem.getId());
        return getExecutor().queryFirst(selectSQL.toString());
    }

    public Values cascadeInsert(Values insertLinks, Values data, DBFormOperation query) {
        var newRecords = new Values();
        DataItem formMainDataItem = getBuilder().insert(query.getFormName(), validDataValues(data));
        checkDataItemErrors(formMainDataItem, "insert");
        final String formMainDataId = formMainDataItem.getId();
        newRecords.set(query.getFormName(), formMainDataId);
        for (Map.Entry<String, Object> insertLink : insertLinks.entrySet()) {
            Values dataLink = data.getValues(insertLink.getKey());
            if (dataLink.values().stream().allMatch(object -> object instanceof Values)) {
                var newLinkRecords = new Values();
                for (int i = 0; i < dataLink.size() ; i++) {
                    Values dataLinkValues = dataLink.getValues(i);
                    dataLinkValues.set(insertLink.getValue().toString(), formMainDataId);
                    DataItem linkDataItem = getBuilder().insert(insertLink.getKey(), validDataValues(dataLinkValues));
                    if (linkDataItem.getStatusType() == DataItem.StatusType.Ok) {
                        newLinkRecords.add(linkDataItem.getId());
                    }
                }
                newRecords.set(insertLink.getKey(), newLinkRecords);
            } else {
                dataLink.set(insertLink.getValue().toString(), formMainDataId);
                DataItem dataItemLink = getBuilder().insert(insertLink.getKey(), validDataValues(dataLink));
                if (dataItemLink.getStatusType() == DataItem.StatusType.Ok) {
                    newRecords.set(insertLink.getKey(), dataItemLink.getId());
                }
            }
        }
        return newRecords;
    }

    public Values validDataValues(Values data) {
        data.set("active", !data.containsKey("active") || data.getBoolean("active"));
        return data;
    }

    public void checkDataItemErrors(DataItem dataItem, String action) {
        switch (dataItem.getStatus()) {
            case NotFound -> throw new ResourceException("No records found in the form " + dataItem.getFormName());
            case Error -> throw new ResourceException("Impossible to " + action + " record in the form " + dataItem.getFormName());
            case Exists -> throw new ResourceException("The field " + dataItem.fieldName + " Already exists in the form " + dataItem.formName);
            case Mandatory -> throw new ResourceException("The " + dataItem.fieldName + " field is mandatory in the form " + dataItem.formName);
            case Relations -> throw new ResourceException("Not possible delete record - violation of relations in the form " + dataItem.formName);
        }
    }

    public String escape(String data) {
        if (isOracle()) {
            if (data.contains(".")) {
                var splitData = data.split("\\.");
                return getBuilder().escape(splitData[0]) + "." + getBuilder().escape(splitData[1]);
            }
            return getBuilder().escape(data);
        }
        if (data.contains(".")) {
            var splitData = data.split("\\.");
            return getBuilder().escapeStart() + splitData[0] +getBuilder().escapeEnd() + "." + getBuilder().escapeStart() + splitData[1] +getBuilder().escapeEnd();
        } else {
            return getBuilder().escapeStart() + data + getBuilder().escapeEnd();
        }
    }
}

