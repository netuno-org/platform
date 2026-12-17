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

package org.netuno.tritao.db.manager;

import org.apache.commons.collections4.ListUtils;
import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.DB;
import org.netuno.tritao.db.builder.BuilderBase;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.db.DBError;

import java.util.List;

/**
 * Database Table Management
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(translations = {
        @LibraryTranslationDoc(
                language=LanguageDoc.PT,
                title = "DBTable",
                introduction = "Realiza a manipulação de tabelas em base de dados.",
                howToUse = {
                        @SourceCodeDoc(
                                type = SourceCodeTypeDoc.JavaScript,
                                code = "if (_db.checkExists().table(\"clients\")) {\n"
                                + "    _db.table().rename(\n"
                                + "        \"clients\", // Nome Antigo\n"
                                + "        \"client\" // Novo Nome\n"
                                + "    );\n"
                                + "}"
                        )
                }
        )
})
public class DBTable extends ManagerBase {

    public DBTable(BuilderBase base) {
        super(base);
    }

    public DBTable(Proteu proteu, Hili hili, String key) {
        super(proteu, hili, key);
    }

    public DBTable rename(String oldName, String newName) {
        try {
            String oldRawSQLName = DB.sqlInjectionRawName(oldName);
            String newRawSQLName = DB.sqlInjectionRawName(newName);
            if (!new DBCheckExists(this).table(newRawSQLName)) {
                if (isH2() || isPostgreSQL() || isDuckDB() || isOracle()) {
                    getExecutor().execute("ALTER TABLE " + getBuilder().escape(oldRawSQLName) + " RENAME TO " + getBuilder().escape(newRawSQLName) + "");
                } else if (isMariaDB() || isClickHouse()) {
                    getExecutor().execute("RENAME TABLE " + getBuilder().escape(oldRawSQLName) + " TO " + getBuilder().escape(newRawSQLName) + "");
                } else if (isMSSQL()) {
                    getExecutor().execute("EXEC sp_rename 'dbo."+ oldRawSQLName +"', '"+ newRawSQLName +"';");
                }
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Renaming table from "+ oldName +" to "+ newName +".");
        }
        return this;
    }

    public DBTable renameIfExists(String oldName, String newName) {
        try {
            String oldRawSQLName = DB.sqlInjectionRawName(oldName);
            String newRawSQLName = DB.sqlInjectionRawName(newName);
            if (new DBCheckExists(this).table(oldRawSQLName)) {
                rename(oldRawSQLName, newRawSQLName);
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Renaming table from "+ oldName +" to "+ newName +".");
        }
        return this;
    }

    public DBTable drop(String name) {
        try {
            String rawSQLName = DB.sqlInjectionRawName(name);
            if (new DBCheckExists(this).table(rawSQLName)) {
                getExecutor().execute("DROP TABLE "+ getBuilder().escape(rawSQLName));
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Dropping table "+ name +".");
        }
        return this;
    }

    public DBColumn newColumn() {
        return new DBColumn(this);
    }

    public DBTable create(String name, DBColumn... columns) {
        try {
            for (DBColumn column : columns) {
                column.setTableName(name);
            }
            DBCheckExists checkExists = new DBCheckExists(this);
            if (!checkExists.table(name)) {
                if (isH2() || isPostgreSQL() || isMariaDB() || isMSSQL() || isDuckDB() || isClickHouse() || isOracle()) {
                    String columnsDefinitions = "";
                    String extraDefinitions = "";
                    String settings = "";
                    for (DBColumn column : columns) {
                        if (columnsDefinitions.isEmpty()) {
                            columnsDefinitions += column;
                        } else {
                            columnsDefinitions += ", " + column;
                        }
                        if (isMariaDB()) {
                            if (column.isPrimaryKey()) {
                                if (extraDefinitions.isEmpty()) {
                                    extraDefinitions = "PRIMARY KEY(";
                                } else {
                                    extraDefinitions += ", ";
                                }
                                extraDefinitions += getBuilder().escape(column.getName());
                            }
                        }
                        if (isClickHouse() && column.isPrimaryKey() && (column.getType() == DBColumn.Type.INT || column.getType() == DBColumn.Type.BIGINT)) {
                            String serialName = getDatabaseName() +"."+ name +"."+ column.getName();
                            getExecutor().execute("SELECT generateSerialID('"+ serialName +"')");
                        }
                    }
                    if (!extraDefinitions.isEmpty()) {
                        extraDefinitions += ")";
                    }
                    if (isClickHouse()) {
                        settings = " SETTINGS enable_block_number_column = 1, enable_block_offset_column = 1;";
                    }
                    getExecutor().execute("CREATE TABLE " + getBuilder().appendIfNotExists() + " " + getBuilder().escape(DB.sqlInjectionRawName(name)) + "(" +
                            columnsDefinitions
                            + (extraDefinitions.isEmpty() ? "" : ", " + extraDefinitions)
                            + ")" + settings);
                } else {
                    throw new Exception("Not supported!");
                }
            } else {
                String alterTableCommands = "";
                for (DBColumn column : columns) {
                    if (!checkExists.column(name, column.getName())) {
                        String command = "ALTER TABLE "
                                + getBuilder().escape(DB.sqlInjectionRawName(name))
                                + " ADD " + (isH2() || isPostgreSQL() || isDuckDB() || isClickHouse() ? "COLUMN " : "") +
                                column +";";
                        if (isPostgreSQL() || isH2() || isDuckDB() || isClickHouse()) {
                            alterTableCommands += command;
                        } else if (isMariaDB() || isMSSQL() || isOracle()) {
                            getExecutor().execute(command);
                        } else {
                            throw new Exception("Not supported!");
                        }
                    }
                }
                if (!alterTableCommands.isEmpty()) {
                    getExecutor().execute(alterTableCommands);
                }
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Creating table "+ name +".");
        }
        return this;
    }

    public DBTable syncAutoIncrementIds() {
        if (isClickHouse()) {
            var coreTableNames = coreNames();
            var tables = getBuilder().selectTable().stream().map((t) -> t.getString("name")).toList();
            for (var tableName : ListUtils.union(tables, coreTableNames)) {
                var serialName = getDatabaseName() + "." + tableName + ".id";
                var serialExists = getExecutor().queryFirst("SELECT name FROM system.zookeeper WHERE path = '/clickhouse/series' AND name = '" + serialName.replace(".", "%2E") + "'");
                if (serialExists == null) {
                    var dbCount = getExecutor().queryFirst("SELECT MAX(id) AS " + getBuilder().escape("total") + " FROM " + tableName);
                    getExecutor().queryFirst("SELECT generateSerialID('" + serialName + "', " + (dbCount.getLong("total") + 1) + ");");
                }
            }
        }
        return this;
    }

    public final List<String> coreNames() {
        return List.of(
                "netuno_log",
                "netuno_app", "netuno_app_meta", "netuno_app_table",
                "netuno_auth_history", "netuno_auth_jwt_token",
                "netuno_auth_provider", "netuno_auth_provider_user",
                "netuno_client", "netuno_client_hit",
                "netuno_table", "netuno_design",
                "netuno_group", "netuno_group_rule",
                "netuno_user", "netuno_user_rule",
                "netuno_query_history", "netuno_query_stored",
                "netuno_statistic_average", "netuno_statistic_average_type",
                "netuno_statistic_moment", "netuno_statistic_type"
        );
    }
}
