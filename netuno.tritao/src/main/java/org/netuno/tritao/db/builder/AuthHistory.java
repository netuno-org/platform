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

package org.netuno.tritao.db.builder;

import org.netuno.psamata.DB;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.db.DataItem;
import org.netuno.tritao.event.EventId;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Authentication History
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public interface AuthHistory extends BuilderBase {
    default boolean checkAuthHistoryConsecutiveFailure(String userId) {
        return checkAuthHistoryConsecutiveFailure(userId, null);
    }

    default boolean checkAuthHistoryConsecutiveFailure(String userId, String ip) {
        boolean authAttemptsEnabled = Config.getAuthAttemptsEnabled(getProteu());
        if (!authAttemptsEnabled) {
            return false;
        }
        int authAttemptsInterval = Config.getAuthAttemptsInterval(getProteu());
        int authAttemptsMaxFails = Config.getAuthAttemptsMaxFails(getProteu());
        String select = " success ";
        String from = " netuno_auth_history ";
        String where = "WHERE 1 = 1";
        where += " AND user_id = "+ DB.sqlInjectionLong(userId);
        if (ip != null && !ip.isBlank() && !ip.equals("0.0.0.0")) {
            where += " AND ip = '" + DB.sqlInjection(ip) + "'";
        }
        where += " AND moment >= " + (isOracle() ? "TIMESTAMP " : "") + "'" + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now().minusMinutes(authAttemptsInterval)) + "'";
        String order = " ORDER BY moment DESC";
        String sql = "SELECT ";
        if (isMSSQL()) {
            sql += " TOP "+ authAttemptsMaxFails;
        }
        sql += select + " FROM " + from + where + order;
        if (isOracle()) {
            sql += " FETCH FIRST "+ authAttemptsMaxFails +" ROWS ONLY";
        } else if (!isMSSQL()) {
            sql += " LIMIT "+ authAttemptsMaxFails;
        }
        List<Values> rows = getExecutor().query(sql);
        return (int)rows.stream().filter((r) -> !r.getBoolean("success")).count() == authAttemptsMaxFails;
    }

    default void authHistoryLockAttemptInsert(String userId, String ip) {
        insertAuthHistory(
                Values.newMap()
                        .set("user_id", userId)
                        .set("ip", ip)
                        .set("success", false)
                        .set("lock", true)
                        .set("unlock", false)
        );
    }

    default boolean authHistoryFailureInsert(String userId, String ip) {
        insertAuthHistory(
                Values.newMap()
                        .set("user_id", userId)
                        .set("ip", ip)
                        .set("success", false)
                        .set("lock", false)
                        .set("unlock", false)
        );
        if (checkAuthHistoryConsecutiveFailure(userId, ip)) {
            insertAuthHistory(
                    Values.newMap()
                            .set("user_id", userId)
                            .set("ip", ip)
                            .set("success", false)
                            .set("lock", true)
                            .set("unlock", false)
            );
            return true;
        }
        return false;
    }

    default void authHistoryForceUnlock(String userId, String ip) {
        insertAuthHistory(
                Values.newMap()
                        .set("user_id", userId)
                        .set("ip", ip)
                        .set("success", true)
                        .set("lock", false)
                        .set("unlock", true)
        );
    }

    default long insertAuthHistory(Values values) {
        DataItem dataItem = new DataItem(getProteu(), "0", "");
        dataItem.setFormName("netuno_auth_history");
        dataItem.setValues(values);
        dataItem.setStatus(DataItem.Status.Insert);
        getHili().event().run(EventId.ACTION_SAVE, Values.newMap().set("dataItem", dataItem));
        getExecutor().scriptSave(getProteu(), getHili(), dataItem);

        if (dataItem.isStatusAsError()) {
            return 0;
        }

        Values data = new Values();
        if (values.hasKey("uid")) {
            data.set("uid", "'" + DB.sqlInjection(values.getString("uid")) + "'");
        }
        if (values.hasKey("user_id")) {
            data.set("user_id", values.getLong("user_id"));
        }
        data.set("moment", getBuilder().getCurrentTimeStampFunction());
        if (values.hasKey("ip")) {
            data.set("ip", "'" + DB.sqlInjection(values.getString("ip")) + "'");
        }
        if (values.hasKey("success")) {
            data.set("success", values.getBoolean("success"));
        }
        if (values.hasKey("lock")) {
            data.set("lock", values.getBoolean("lock"));
        }
        if (values.hasKey("unlock")) {
            data.set("unlock", values.getBoolean("unlock"));
        }

        long id = insertInto("netuno_auth_history", data);
        Values record = getAuthHistoryById("" + id);
        dataItem.setRecord(getAuthHistoryById("" + id));
        dataItem.setStatus(DataItem.Status.Inserted);
        dataItem.setId(record.getString("id"));
        getHili().event().run(EventId.ACTION_SAVED, Values.newMap().set("dataItem", dataItem));
        getExecutor().scriptSaved(getProteu(), getHili(), dataItem);
        return id;
    }

    default Values getAuthHistoryById(String id) {
        if (id.isEmpty() || id.equals("0")) {
            return null;
        }
        String select = " * ";
        String from = " netuno_auth_history ";
        String where = "WHERE id = " + DB.sqlInjectionLong(id);
        String sql = "SELECT " + select + " FROM " + from + where;
        List<Values> results = getExecutor().query(sql);
        if (results.size() == 1) {
            return results.getFirst();
        }
        return null;
    }

    default Values getAuthHistoryUserLatest(String userId) {
        if (userId.isEmpty() || userId.equals("0")) {
            return null;
        }
        String select = " * ";
        String from = " netuno_auth_history ";
        String where = "WHERE user_id = " + DB.sqlInjectionLong(userId);
        String order = " ORDER BY moment DESC";
        String sql = "SELECT ";
        if (isMSSQL()) {
            sql += " TOP 1";
        }
        sql += select + " FROM " + from + where + order;
        if (isOracle()) {
            sql += " FETCH FIRST 1 ROWS ONLY";
        } else if (!isMSSQL()) {
            sql += " LIMIT 1";
        }
        List<Values> results = getExecutor().query(sql);
        if (results.size() == 1) {
            return results.getFirst();
        }
        return null;
    }

    default List<Values> allAuthHistoryForUser(String userId, int page) {
        if (userId.isEmpty() || userId.equals("0")) {
            return null;
        }
        String select = " * ";
        String from = " netuno_auth_history ";
        String where = "WHERE user_id = " + DB.sqlInjectionLong(userId);
        String order = " ORDER BY moment DESC";
        int pageSize = 10;
        String sql = "SELECT "+ select + " FROM " + from + where + order;
        if (isMSSQL() || isOracle()) {
            sql += " OFFSET "+ (page * pageSize) +" ROWS";
            sql += " FETCH NEXT "+ pageSize +" ROWS ONLY";
        } else {
            sql += " LIMIT "+ pageSize;
            if (page > 0) {
                sql += " OFFSET "+ (page * pageSize);
            }
        }
        return getExecutor().query(sql);
    }
}
