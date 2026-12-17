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

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.DB;
import org.netuno.tritao.db.builder.BuilderBase;
import org.netuno.tritao.hili.Hili;

/**
 * Check Exists Operations
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(translations = {
        @LibraryTranslationDoc(
                language=LanguageDoc.PT,
                title = "DBCheckExists",
                introduction = "Verifica se sequências, tabelas, colunas e indexes existem na base de dados.",
                howToUse = {
                        @SourceCodeDoc(
                                type = SourceCodeTypeDoc.JavaScript,
                                code = "if (!_db.checkExists().table(\"client\")) {\n"
                                + "    _db.table().create(\n"
                                + "        \"client\",\n"
                                + "        _db.column().setName(\"id\").setType(\"int\").setPrimaryKey(true),\n"
                                + "        _db.column().setName(\"name\").setType(\"varchar\").setNotNull(true).setDefault()\n"
                                + "    );\n"
                                + "}"
                        )
                }
        )
})
public class DBCheckExists extends ManagerBase {

    public DBCheckExists(BuilderBase base) {
        super(base);
    }

    public DBCheckExists(Proteu proteu, Hili hili, String key) {
        super(proteu, hili, key);
    }
    
    public boolean sequence(String tableName, String columnName) {
    	return index(tableName +"_"+ columnName +"_idx");
    }

    public boolean sequence(String name) {
        if (isH2()) {
            return getExecutor().query("select sequence_name from INFORMATION_SCHEMA.sequences where sequence_name = '"+ DB.sqlInjection(name) +"'").size() > 0;
        } else if (isPostgreSQL()) {
            return getExecutor().query("select * from pg_class where relname = '" + DB.sqlInjection(name) + "' and relkind = 'S'").size() == 1;
        } else if (isDuckDB()) {
            return getExecutor().query("select * from duckdb_sequences() where sequence_name = '" + DB.sqlInjection(name) + "'").size() == 1;
        } else if (isOracle()) {
            return getExecutor().query("select sequence_name from user_sequences where sequence_name = upper('" + DB.sqlInjection(name) + "')").size() == 1;
        }
        return false;
    }

    public boolean table(String table) {
        if (isH2()) {
            return getExecutor().query("select column_name from INFORMATION_SCHEMA.columns where table_name = '"+ DB.sqlInjection(table) +"'").size() > 0;
        } else if (isPostgreSQL()) {
            return getExecutor().query("select * from pg_class where relname = '" + DB.sqlInjection(table) + "' and relkind = 'r'").size() == 1;
        } else if (isMariaDB() || isClickHouse()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.tables where table_schema = DATABASE() and table_name = '" + DB.sqlInjection(table) + "'").size() == 1;
        } else if (isMSSQL()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.tables where table_schema = 'dbo' and table_name = '" + DB.sqlInjection(table) + "'").size() == 1;
        } else if (isDuckDB()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.tables where table_name = '" + DB.sqlInjection(table) + "'").size() == 1;
        } else if (isOracle()) {
            return getExecutor().query("select table_name from user_tables where table_name = upper('" + DB.sqlInjection(table) + "')").size() == 1;
        }
        return false;
    }

    public boolean column(String table, String column) {
        if (isH2()) {
            return getExecutor().query("select column_name from INFORMATION_SCHEMA.columns where table_name = '"+ DB.sqlInjection(table) +"' and column_name = '"+ DB.sqlInjection(column) +"'").size() == 1;
        } else if (isPostgreSQL()) {
            return getExecutor().query("select attname from pg_attribute where attrelid = (select oid from pg_class where relname = '" + DB.sqlInjection(table) + "') and attname = '" + DB.sqlInjection(column) + "'").size() == 1;
        } else if (isMariaDB() || isClickHouse()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.columns where table_schema = DATABASE() and table_name = '" + DB.sqlInjection(table) + "' and column_name = '"+ DB.sqlInjection(column) +"'").size() == 1;
        } else if (isMSSQL()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.columns where table_schema = 'dbo' and table_name = '" + DB.sqlInjection(table) + "' and column_name = '"+ DB.sqlInjection(column) +"'").size() == 1;
        } else if (isDuckDB()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.columns where table_name = '" + DB.sqlInjection(table) + "' and column_name = '"+ DB.sqlInjection(column) +"'").size() == 1;
        } else if (isOracle()) {
            return getExecutor().query("select column_name from user_tab_columns where table_name = upper('" + DB.sqlInjection(table) + "') and column_name = upper('"+ DB.sqlInjection(column) +"')").size() == 1;
        }
        return false;
    }
    
    public boolean index(String tableName, String columnName) {
    	return index(tableName +"_"+ columnName +"_idx");
    }

    public boolean index(String index) {
        if (isH2()) {
            return getExecutor().query("select index_name from INFORMATION_SCHEMA.indexes where index_name = '"+ DB.sqlInjection(index) +"'").size() == 1;
        } else if (isPostgreSQL()) {
            return getExecutor().query("select * from pg_class where relname = '" + DB.sqlInjection(index) + "' and relkind = 'i'").size() == 1;
        } else if (isMariaDB() || isClickHouse()) {
            return getExecutor().query("select * from INFORMATION_SCHEMA.statistics where table_schema = DATABASE() and index_name = '"+ DB.sqlInjection(index) +"'").size() == 1;
        } else if (isMSSQL()) {
            return getExecutor().query("select * from sys.indexes where name = '"+ DB.sqlInjection(index) +"'").size() == 1;
        } else if (isDuckDB()) {
            return getExecutor().query("select * from duckdb_indexes() where index_name = '"+ DB.sqlInjection(index) +"'").size() == 1;
        } else if (isOracle()) {
            return getExecutor().query("select index_name from user_indexes where index_name = upper('"+ DB.sqlInjection(index) +"')").size() == 1;
        }
        return false;
    }
}
