/*
 * Licensed to the Netuno.org under one or more
 * contributor license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The Netuno.org licenses this file to You under the Apache License, Version
 * 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.netuno.tritao.db;

import java.sql.Connection;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.DB;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.event.EventId;
import org.netuno.tritao.hili.Hili;

import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Database Executor
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public class DBExecutor {

    private static Logger logger = LogManager.getLogger(DBExecutor.class);
    private static final Map<String, List<DBExecutor>> instances = new ConcurrentHashMap<>();
    private final List<DBConnection> dbConnections = new ArrayList<>();
    private Proteu proteu = null;
    private Hili hili = null;
    private String key = null;

    public DBExecutor(Proteu proteu, Hili hili, String key) {
        this.proteu = proteu;
        this.hili = hili;
        this.key = key;
        String threadName = Thread.currentThread().getName();
        if (!instances.containsKey(threadName)) {
            instances.put(threadName, new ArrayList<>());
        }
        instances.get(threadName).add(this);
    }

    public static void closeCurrentThreadInstances() {
        String threadName = Thread.currentThread().getName();
        for (DBExecutor dbExecutor : instances.get(threadName)) {
            dbExecutor.closeConnections();
        }
        instances.get(threadName).clear();
        instances.remove(threadName);
    }

    public String getKey() {
        return Config.getDBKey(proteu, key);
    }

    public Connection getConnection() throws SQLException {
        String dbName = Config.getDBNamingBase(proteu, key) + getKey();
        DBConnection dbConnectionClosed = null;
        for (DBConnection dbConnection : dbConnections) {
            if (dbConnection.getDb().equals(dbName)) {
                if (dbConnection.getConnection().isClosed()) {
                    dbConnectionClosed = dbConnection;
                    break;
                } else {
                    return dbConnection.getConnection();
                }
            }
        }
        try {
            if (org.netuno.proteu.Config.getDataSources().hasKey(dbName)) {
                Object ds = org.netuno.proteu.Config.getDataSources().get(dbName);
                java.lang.reflect.Method method = ds.getClass().getMethod(
                        "getConnection", new Class[0]);
                Connection con = (Connection) method.invoke(ds, new Object[0]);
                if (dbConnectionClosed == null) {
                    dbConnections.add(new DBConnection(dbName, con));
                } else {
                    dbConnectionClosed.setConnection(con);
                }
                return con;
            }
        } catch (Exception e) {
            logger.trace(e);
            throw new DBError(e).setLogError("Connection to " + getKey());
        }
        try {
            logger.info(getKey() + " new connection");
            javax.naming.InitialContext ctx = new javax.naming.InitialContext();
            Object ds = ctx.lookup(dbName);
            java.lang.reflect.Method method = ds.getClass().getMethod(
                    "getConnection", new Class[0]);
            Connection con = (Connection) method.invoke(ds, new Object[0]);
            if (dbConnectionClosed == null) {
                dbConnections.add(new DBConnection(dbName, con));
            } else {
                dbConnectionClosed.setConnection(con);
            }
            return con;
        } catch (Exception e) {
            throw new DBError(e).setLogError("Connection to " + getKey());
        }
    }

    private boolean isOracle() {
        return proteu.getConfig().get("_database:builder:"+ key) instanceof Oracle;
    }

    private String prepareOracleSQL(String sql) {
        String trimmed = sql.trim();
        while (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return normalizeOracleSQL(trimmed);
    }

    private static String normalizeOracleSQL(String sql) {
        Set<String> ORACLE_RESERVED_IDENTIFIERS = Set.of("uid", "user", "lock");
        Set<String> ORACLE_FROM_CLAUSE_START = Set.of("from", "join");
        Set<String> ORACLE_FROM_CLAUSE_END = Set.of(
            "select", "where", "on", "using", "group", "order", "having",
            "union", "intersect", "minus", "except", "offset", "fetch",
            "connect", "start", "window", "set", "values", "returning", "with"
        );
        StringBuilder result = new StringBuilder(sql.length() + 16);
        Deque<Boolean> fromClause = new ArrayDeque<>();
        fromClause.push(false);
        int length = sql.length();
        int i = 0;
        while (i < length) {
            char c = sql.charAt(i);
            if (c == '(') {
                fromClause.push(false);
                result.append(c);
                i++;
            } else if (c == ')') {
                if (fromClause.size() > 1) {
                    fromClause.pop();
                }
                result.append(c);
                i++;
            } else if (c == '\'' || c == '"') {
                int end = i + 1;
                while (end < length) {
                    if (sql.charAt(end) == c) {
                        if (c == '\'' && end + 1 < length && sql.charAt(end + 1) == '\'') {
                            end += 2;
                            continue;
                        }
                        break;
                    }
                    end++;
                }
                end = Math.min(end + 1, length);
                result.append(sql, i, end);
                i = end;
            } else if (isOracleIdentifierChar(c)) {
                int end = i + 1;
                while (end < length && isOracleIdentifierChar(sql.charAt(end))) {
                    end++;
                }
                String token = sql.substring(i, end);
                String lowerToken = token.toLowerCase();
                if (ORACLE_FROM_CLAUSE_START.contains(lowerToken)) {
                    fromClause.pop();
                    fromClause.push(true);
                } else if (ORACLE_FROM_CLAUSE_END.contains(lowerToken)) {
                    fromClause.pop();
                    fromClause.push(false);
                }
                if (lowerToken.equals("as") && fromClause.peek()) {
                    // Drops the table alias AS, the surrounding spaces keep the alias separated.
                } else if (ORACLE_RESERVED_IDENTIFIERS.contains(lowerToken)) {
                    result.append('"').append(token.toUpperCase()).append('"');
                } else {
                    result.append(token);
                }
                i = end;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    private static boolean isOracleIdentifierChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '$' || c == '#';
    }

    private List<Values> normalizeUppercaseResult(List<Values> result) {
        if (result == null || !isOracle()) {
            return result;
        }
        List<Values> normalized = new ArrayList<>(result.size());
        for (Values row : result) {
            Values normalizedRow = new Values();
            for (String rowKey : row.keys()) {
                normalizedRow.set(rowKey.toLowerCase(), row.get(rowKey));
            }
            normalized.add(normalizedRow);
        }
        return normalized;
    }

    public List<Values> query(String sql, Object... params) {
        try {
            if (isOracle()) {
                sql = prepareOracleSQL(sql);
            }
            logger.trace("Executing query in " + getKey() + ": "+ sql);
            Connection con = getConnection();
            List<Values> result = null;
            if (params != null) {
                result = DB.executeQuery(getKey(), con, sql, params);
            } else {
                result = DB.executeQuery(getKey(), con, sql);
            }
            if (isOracle()) {
                result = normalizeUppercaseResult(result);
            }
            logger.trace("Query executed in " + getKey() + ": "+ sql);
            return result;
        } catch (Exception e) {
            logger.trace("Query execution failed in " + getKey(), e);
            throw new DBError(e).setLogError("Query execution failed in " + getKey() + ": " + sql);
        }
    }

    public List<Values> query(String sql) {
        return query(sql, null);
    }

    public Values queryFirst(String sql) {
        List<Values> dbRecords = query(sql);
        if (!dbRecords.isEmpty()) {
            return dbRecords.getFirst();
        }
        return null;
    }

    public int execute(String sql, Object... params) {
        if (isOracle()) {
            sql = prepareOracleSQL(sql);
        }
        logger.trace("Executing command in " + getKey() + ": "+ sql);
        try {
            Connection con = getConnection();
            int result = DB.execute(getKey(), con, sql, params);
            logger.trace("Command executed in " + getKey() + ": "+ sql);
            return result;
        } catch (Exception e) {
            logger.trace("Command execution failed in " + getKey(), e);
            throw new DBError(e).setLogError("Command execution failed in " + getKey() + ": " + sql);
        }
    }

    public int execute(String sql) {
        return execute(sql, null);
    }

    public int insert(String sql, Object... params) {
        if (isOracle()) {
            sql = prepareOracleSQL(sql);
        }
        logger.trace("Executing insert in " + getKey() + ": "+ sql);
        try {
            Connection con = getConnection();
            int result = DB.insert(getKey(), con, sql, params);
            logger.trace("Insert executed in " + getKey() + ": "+ sql);
            return result;
        } catch (Exception e) {
            throw new DBError(e).setLogError("Insert execution failed in " + getKey() + ": " + sql);
        }
    }

    public int insert(String sql) {
        return insert(sql, null);
    }

    public void closeConnections() {
        List<DBConnection> dbConnsClosed = new ArrayList<DBConnection>();
        for (DBConnection dbConn : dbConnections) {
            String db = "";
            try {
                db = dbConn.getDb();
                if (dbConn.getConnection() != null) {
                    dbConn.getConnection().close();
                    dbConn.setConnection(null);
                    dbConnsClosed.add(dbConn);
                    logger.debug(dbConn.getDb() + " connection closed");
                }
            } catch (Throwable t) {
                logger.warn("Connection closing in " + db, t);
            }
        }
        for (DBConnection dbConn : dbConnsClosed) {
            dbConnections.remove(dbConn);
        }
    }

    public void scriptSave(Proteu proteu, Hili hili, DataItem dataItem) {
        try {
            boolean setupRunning = proteu.getConfig().getBoolean("_setup:running", false);
            Values eventData = Values.newMap()
                    .set("dataItem", dataItem)
                    .set("setupRunning", setupRunning);
            hili.event().run(EventId.ACTION_SCRIPT_SAVE_BEFORE, eventData);
            hili.sandbox().bind("dataItem", dataItem);
            hili.sandbox().runScriptIfExists(Config.getPathAppActions(proteu), dataItem.getFormName() + "/" + (setupRunning ? "setup_" : "") + "save");
            hili.event().run(EventId.ACTION_SCRIPT_SAVE_AFTER, eventData);
        } finally {
            hili.sandbox().unbind("dataItem");
        }
    }

    public void scriptSaved(Proteu proteu, Hili hili, DataItem dataItem) {
        try {
            boolean setupRunning = proteu.getConfig().getBoolean("_setup:running", false);
            Values eventData = Values.newMap()
                    .set("dataItem", dataItem)
                    .set("setupRunning", setupRunning);
            hili.event().run(EventId.ACTION_SCRIPT_SAVED_BEFORE, eventData);
            hili.sandbox().bind("dataItem", dataItem);
            hili.sandbox().runScriptIfExists(Config.getPathAppActions(proteu), dataItem.getFormName() + "/" + (setupRunning ? "setup_" : "") + "saved");
            hili.event().run(EventId.ACTION_SCRIPT_SAVED_AFTER, eventData);
        } finally {
            hili.sandbox().unbind("dataItem");
        }
    }

    public void scriptRemove(Proteu proteu, Hili hili, DataItem dataItem) {
        try {
            boolean setupRunning = proteu.getConfig().getBoolean("_setup:running", false);
            Values eventData = Values.newMap()
                    .set("dataItem", dataItem)
                    .set("setupRunning", setupRunning);
            hili.event().run(EventId.ACTION_SCRIPT_REMOVE_BEFORE, eventData);
            hili.sandbox().bind("dataItem", dataItem);
            hili.sandbox().runScriptIfExists(Config.getPathAppActions(proteu), dataItem.getFormName() + "/" + (setupRunning ? "setup_" : "") + "remove");
            hili.event().run(EventId.ACTION_SCRIPT_REMOVE_AFTER, eventData);
        } finally {
            hili.sandbox().unbind("dataItem");
        }
    }

    public void scriptRemoved(Proteu proteu, Hili hili, DataItem dataItem) {
        try {
            boolean setupRunning = proteu.getConfig().getBoolean("_setup:running", false);
            Values eventData = Values.newMap()
                    .set("dataItem", dataItem)
                    .set("setupRunning", setupRunning);
            hili.event().run(EventId.ACTION_SCRIPT_REMOVED_BEFORE, eventData);
            hili.sandbox().bind("dataItem", dataItem);
            hili.sandbox().runScriptIfExists(Config.getPathAppActions(proteu), dataItem.getFormName() + "/" + (setupRunning ? "setup_" : "") + "removed");
            hili.event().run(EventId.ACTION_SCRIPT_REMOVED_AFTER, eventData);
        } finally {
            hili.sandbox().unbind("dataItem");
        }
    }

    public boolean isDateFormat(String v) {
        try {
            DB.getDateFormat().parse(v);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDateTimeFormat(String v) {
        try {
            DB.getDateTimeFormat().parse(v);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public DateFormat getDateFormat() {
        return DB.getDateFormat();
    }

    public DateFormat getDateTimeFormat() {
        return DB.getDateTimeFormat();
    }

    private class DBConnection {
        private String db = "";
        private java.sql.Connection connection = null;
        public DBConnection(String db, Connection connection) {
            this.db = db;
            this.connection = connection;
        }

        public Connection getConnection() {
            return connection;
        }

        public void setConnection(Connection connection) {
            this.connection = connection;
        }

        public String getDb() {
            return db;
        }
    }
}
