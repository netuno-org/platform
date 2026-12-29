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

package org.netuno.tritao.resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.PsamataException;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.db.DBExecutor;
import org.netuno.tritao.db.form.DBFormOperation;
import org.netuno.tritao.db.form.OperationEngine;
import org.netuno.tritao.db.form.join.DBFormRelationship;
import org.netuno.tritao.db.form.join.RelationshipType;
import org.netuno.tritao.db.form.link.DBFormLink;
import org.netuno.tritao.db.form.link.LinkEngine;
import org.netuno.tritao.db.form.link.DBFormRelationshipLink;
import org.netuno.tritao.db.form.pagination.DBFormPagination;
import org.netuno.tritao.db.form.suboperation.SuboperationEngine;
import org.netuno.tritao.db.form.where.DBFormWhere;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.db.Builder;
import org.netuno.tritao.db.DataItem;
import org.netuno.tritao.db.DataSelected;
import org.netuno.tritao.db.manager.*;
import org.netuno.tritao.resource.util.ErrorException;
import org.netuno.tritao.resource.util.ResourceException;

import java.sql.*;
import java.sql.Time;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Database - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@Resource(name = "db")
@LibraryDoc(
        title = "DB",
        introduction = "Datasource loading resource.\n\n"
                + "This resource allows you to load the datasource that suits you best, supports connection to MariaDB, MSSQLServer, PostgreSQL, H2 and Oracle.",
        howToUse = @SourceCodeDoc(
                code = "// Be careful when entering parameters in queries,\n"
                        + "// you must not use the string concatenation\n"
                        + "// to ensure security against SQL Injection as it follows:\n"
                        + "\n"
                        + "const NOK = _db.query(\n"
                        + "  'select * from client where id = '+ _req.getString('id')\n"
                        + ");\n"
                        + "\n"
                        + "// WARNING: The above example is incorrect.\n"
                        + "// Follow the pattern below to ensure safety\n"
                        + "// when injecting parameters:\n"
                        + "\n"
                        + "const OK = _db.query(\n"
                        + "  'select * from client where id = ?', _val.list().add( _req.getString('id') )\n"
                        + ");"
        )
)
public class DB extends ResourceBase {

    private static Logger logger = LogManager.getLogger(DB.class);

    private String key = "default";
    private org.netuno.psamata.DB dbOps = null;
    private OperationEngine operationEngine = new OperationEngine(getProteu(), getHili());
    private LinkEngine linkEngine = new LinkEngine(getProteu(), getHili());
    private SuboperationEngine populateEngine = new SuboperationEngine(getProteu(), getHili());
    private DBExecutor dbExecutor = new DBExecutor(getProteu(), getHili(), key);

    public DB(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    private org.netuno.psamata.DB ops() {
        if (dbOps != null) {
            return dbOps;
        }
        Connection connection = null;
        try {
            connection = Config.getDBExecutor(getProteu(), key).getConnection();
        } catch (Throwable e) {
            logger.trace(e);
            throw new ErrorException(getProteu(), getHili(), "Database connection failed!");
        }
        dbOps = new org.netuno.psamata.DB(key, connection);
        return dbOps;
    }

    @MethodDoc(
            description = "Starts a new DB resource for the connection name that is passed.\n"
                    + "The connection details must be defined in the application's environment configuration document, more information in the [Multiple Databases](/docs/academy/server/database/multiple-databases) tutorial.",
            howToUse = @SourceCodeDoc(
                    code = "// Run a query in another database                                                                                              \n"
                            + "\n"
                            + "const dbCountries = _db.init('countries')\n"
                            + "\n"
                            + "const countries = dbCountries.query('select code, name from country')\n"
                            + "\n"
                            + "_out.json(countries)"
            ),
            parameters = @ParameterDoc(
                    name = "key",
                    description = "Base connection name defined in the application's environment configurations."
            ),
            returnDescription = "The new database resource that uses another database."
    )
    public DB init(String key) throws SQLException {
        DB _db = new DB(getProteu(), getHili());
        _db.key = key;
        try {
            _db.dbOps = new org.netuno.psamata.DB(key, Config.getDBExecutor(getProteu(), key).getConnection());
            _db.dbExecutor = new DBExecutor(getProteu(), getHili(), key);
        } catch (Throwable e) {
            throw new ErrorException(getProteu(), getHili(), "Database connection failed!", e);
        }
        return _db;
    }

    @MethodDoc(
            description = "Gets the name of the database connection configuration being used.\n"
                    + "The connection details must be defined in the application environment configuration document, more information in the [Multiple Databases](/docs/academy/server/database/multiple-databases) tutorial.",
            howToUse = @SourceCodeDoc(
                    code = "_header.contentTypePlain()\n"
                            + "\n"
                            + "const db_DEFAULT_ConnectionName = _db.getKey()\n"
                            + "_out.print(`The DEFAULT DB connection is: ${db_DEFAULT_ConnectionName}\\n`)\n"
                            + "\n"
                            + "const db_OTHER_ConnectionName = _db.init(\"countries\").getKey()\n"
                            + "_out.print(`The OTHER DB connection is: ${db_OTHER_ConnectionName}\\n`)\n"
            ),
            returnDescription = "Name of the connection configuration to the database being used."
    )
    public String getKey() {
        return key;
    }

    public String key() {
        return getKey();
    }

    @MethodDoc(
            description = "Gets the connection configuration to the database being used.\n"
                    + "The connection details are defined in the application environment configuration document, more information in the [Multiple Databases](/docs/academy/server/database/multiple-databases) tutorial.",
            howToUse = @SourceCodeDoc(
                    code = "_header.contentTypePlain()\n"
                            + "\n"
                            + "const db_DEFAULT_Config = _db.getConfig()\n"
                            + "_out.print(`The DEFAULT DB connection is: ${db_DEFAULT_Config.toJSON()}\\n`)\n"
                            + "\n"
                            + "const db_OTHER_Config = _db.init(\"countries\").getConfig()\n"
                            + "_out.print(`The OTHER DB connection is: ${db_OTHER_Config.toJSON()}\\n`)\n"
            ),
            returnDescription = "Configuration of the connection to the database being used."
    )
    public Values getConfig() {
        return resource(App.class).config().getValues("db", new Values()).getValues(getKey(), null);
    }

    public Values config() {
        return getConfig();
    }

    @MethodDoc(
            description = "It certifies that the content passed is a valid path to be used in direct queries to the database, if it is not then an error is returned.\n"
                    + "For example, valid if the path is compatible with `table_name`.`column_name`.",
            howToUse = @SourceCodeDoc(code = "var rawPath = _db.toRawPath('worker.name')"),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "String that will be checked to be used as path in queries to the DB."
            ),
            returnDescription = "Returns the path that is safe to use directly in queries."
    )
    public String toRawPath(String text) throws Exception {
        return org.netuno.psamata.DB.toRawPath(text);
    }

    @MethodDoc(
            description = "It certifies that the content passed is a valid name to be used in direct queries to the database, if it is not then an error is returned.\n"
                    + "For example valid if the name is in the format to be a name of `table_name` or of `column_name`.",
            howToUse = @SourceCodeDoc(code = "var toRawName = _db.toRawName('worker')"),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Name that will be checked to be used as table name or column name."
            ),
            returnDescription = "Returns the name that is safe to use directly in queries."
    )
    public String toRawName(String text) throws Exception {
        return org.netuno.psamata.DB.toRawName(text);
    }

    @MethodDoc(
            description = "Ensures that it is a valid string to be used directly in a query avoiding SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "// Avoid SQL Injection                                                                                                          \n"
                            + "\n"
                            + "const safeName = _db.toString(_req.getString('name'))\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _db.query(`                                                                                                                 \n"
                            + "        select * from client                                                                                                    \n"
                            + "        where name = '${safeName}'                                                                                              \n"
                            + "    `)\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "String that will be verified to be used directly in queries to the DB."
            ),
            returnDescription = "Content that is safe to use directly in query as string/varchar/text."
    )
    public String toString(String text) throws Exception {
        return org.netuno.psamata.DB.toString(text);
    }

    @MethodDoc(
            description = "Ensures that it is a valid integer to be used directly in a query avoiding SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "const safeID = _db.toInt(_req.getString(\"id\"))\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _db.query(`\n"
                            + "        select * from client\n"
                            + "        where id = ${safeID}\n"
                            + "    `)\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Number that will be checked if it's integer to use in the query."
            ),
            returnDescription = "Content that is safe to use directly in query as number/integer."
    )
    public String toInt(String text) {
        return org.netuno.psamata.DB.toInt(text);
    }

    @MethodDoc(
            description = "It ensures that it is a sequence of numbers separated by commas to be used directly in a query avoiding SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "// Ensures that the sequence of IDs looks something like:"
                            + "// 3,5,600,1000"
                            + "\n"
                            + "const safeIDs = _db.toIntSequence(_req.getString(\"ids\"))\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _db.query(`\n"
                            + "        select * from client\n"
                            + "        where id in (${safeIDs})\n"
                            + "    `)\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Numbers that will be checked if they are integers to use in the query."
            ),
            returnDescription = "Sequential numeric content that is safe to use directly in query."
    )
    public String toSequence(String text) {
        return org.netuno.psamata.DB.toSequence(text);
    }

    @MethodDoc(
            description = "Ensures that it is a valid number with decimal places to be used directly in a query avoiding SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "const safeMaxAmount = _db.toFloat(_req.getString(\"max_amount\"))\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _db.query(`\n"
                            + "        select * from product\n"
                            + "        where price < ${safeMaxAmount}\n"
                            + "    `)\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Number that will be checked if it's float to use in the query."
            ),
            returnDescription = "Content that is safe to use directly in query as a number with decimal places (_float_)."
    )
    public String toFloat(String text) {
        return org.netuno.psamata.DB.toFloat(text);
    }

    @MethodDoc(
            description = "From an object that has the structure similar to an SQL query, you get a list of the data found in the search conditions.\n"
                    + "Build the query compatible with any type of database.\n"
                    + "Allows conditions, ordering, avoids SQL Injection, among others.\n"
                    + "Example that demonstrates how to define columns, conditions, ordering and pagination:",
            howToUse = @SourceCodeDoc(
                    code = "const list = _db.find(\n"
                            + "    \"pessoa\",\n"
                            + "    _val.map()\n"
                            + "        .set(\n"
                            + "            \"columns\",\n"
                            + "            _val.list()\n"
                            + "                .add(\"uid\")\n"
                            + "                .add(\n"
                            + "                    _val.map()\n"
                            + "                        .set(\"name\", \"John\")\n"
                            + "                        .set(\"surname\", \"Lennon\")\n"
                            + "                    )\n"
                            + "                .add(\"email\")\n"
                            + "        )\n"
                            + "        .set(\n"
                            + "            \"where\",\n"
                            + "            _val.map()\n"
                            + "                .set(\"grupo\", 1)\n"
                            + "                .set(\n"
                            + "                    \"email\",\n"
                            + "                    _val.map()\n"
                            + "                        .set(\"operator\", \"like\")\n"
                            + "                        .set(\"value\", \"%@e-mail.sample\")\n"
                            + "                 )\n"
                            + "        )\n"
                            + "        .set(\n"
                            + "            \"order\",\n"
                            + "            _val.list()\n"
                            + "                .add(\"name\")\n"
                            + "                .add(\"surname\")\n"
                            + "        )\n"
                            + "        .set(\"limit\", 10)\n"
                            + "        .set(\"offset\", 5)\n"
                            + ")\n"
                            + "_out.json(\n"
                            + "    list\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table name."),
                    @ParameterDoc(
                            name = "params",
                            description = "Query definition, supports limiting columns (_columns_), adding conditions (_where_), ordering (_order_), among others."
                    )
            },
            returnDescription = "List of data records found."
    )
    public List<Values> find(String table, Values params) throws ResourceException {
        return new Data(getProteu(), getHili(), key).find(table, params);
    }

    @MethodDoc(
            description = "From an object that has the structure similar to an SQL query, it generates a query to make a selection.\n"
                    + "Build the query compatible with any type of database.\n"
                    + "Allows conditions, ordering, avoids SQL Injection, among others.\n"
                    + "Example that demonstrates how to define columns, conditions, ordering and pagination:",
            howToUse = @SourceCodeDoc(
                    code = "const record = _db.findQuery(\n"
                            + "    \"pessoa\",\n"
                            + "    _val.map()\n"
                            + "        .set(\n"
                            + "            \"where\",\n"
                            + "            _val.map()\n"
                            + "                .set(\"email\", \"pessoa@e-mail.exemplo\")\n"
                            + "        )\n"
                            + ")\n"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table name."),
                    @ParameterDoc(
                            name = "params",
                            description = "Query definition, supports limiting columns (_columns_), adding conditions (_where_), ordering (_order_), among others."
                    )
            },
            returnDescription = "The query with the parameters ready to be used."
    )
    public String findQuery(String table, Values params) throws ResourceException {
        return new Data(getProteu(), getHili(), key).findQuery(table, params);
    }

    @MethodDoc(
            description = "From an object that has the structure similar to an SQL query, you get a list of the data found in the search conditions.\n"
                    + "Build the query compatible with any type of database.\n"
                    + "Allows conditions, ordering, avoids SQL Injection, among others.\n"
                    + "Example that demonstrates how to define columns, conditions, ordering and pagination:",
            howToUse = @SourceCodeDoc(
                    code = "const record = _db.findFirst(\n"
                            + "    \"pessoa\",\n"
                            + "    _val.map()\n"
                            + "        .set(\n"
                            + "            \"where\",\n"
                            + "            _val.map()\n"
                            + "                .set(\"email\", \"pessoa@e-mail.exemplo\")\n"
                            + "        )\n"
                            + ")\n"
                            + "_out.json(\n"
                            + "    record\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table name."),
                    @ParameterDoc(
                            name = "params",
                            description = "Query definition, supports limiting columns (_columns_), adding conditions (_where_), ordering (_order_), among others."
                    )
            },
            returnDescription = "Data of the found record row."
    )
    public Values findFirst(String table, Values params) throws ResourceException {
        List<Values> list = this.find(table, params);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @MethodDoc(
            description = "Run a SQL query directly on the database. Be very careful with SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "const safeMaxAmount = _db.toFloat(_req.getString(\"max_amount\"))\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _db.query(`\n"
                            + "        select * from product\n"
                            + "        where price < ${safeMaxAmount}\n"
                            + "    `)\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "query",
                    description = "Command that will be executed on the database to get records."
            ),
            returnDescription = "List of data obtained with the direct query to the database."
    )
    public List<Values> query(String query) throws ResourceException {
        try {
            return dbExecutor.query(query);
        } catch (Exception e) {
            throw new ResourceException("db.query(" + query + ")", e);
        }
    }

    @MethodDoc(
            description = "Run a SQL query directly on the database. Be very careful with SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "_out.json(\n"
                            + "    _db.query(`\n"
                            + "        select * from product\n"
                            + "        where price < ?\n"
                            + "    `, _req.getString(\"max_price\"))\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "query",
                            description = "Command that will be executed on the database to get records."
                    ),
                    @ParameterDoc(
                            name = "params",
                            description = "List of parameter values that will be injected into the database query."
                    )
            },
            returnDescription = "List of data obtained with the direct query to the database."
    )
    public List<Values> query(String query, List params) throws ResourceException {
        return query(query, params.toArray());
    }

    public List<Values> query(String query, Values params) throws ResourceException {
        return query(query, params.toArray());
    }

    public List<Values> query(String query, Object... params) throws ResourceException {
        if (params.length == 1 && Values.isList(params[0])) {  // Jython Compatibility
            params = new Values(params[0]).toArray();
        }
        try {
            return dbExecutor.query(query, params);
        } catch (Exception e) {
            throw new ResourceException("db.query(" + query + ")", e);
        }
    }

    @MethodDoc(
            description = "Run an SQL query directly on the database and get only the first record. Be very careful with SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "const productFound = _db.queryFirst(`\n"
                            + "    select * from product\n"
                            + "    where name like '%${_db.sanitize(_req.getString('term'))}%'\n"
                            + "`)\n"
                            + "_log.info('The first product found:', productFound)"
            ),
            parameters = @ParameterDoc(
                    name = "query",
                    description = "Command that will be executed on the database to get the record."
            ),
            returnDescription = "The first data record obtained with the direct database query."
    )
    public Values queryFirst(String query) throws ResourceException {
        List<Values> results = query(query);
        if (results.size() == 0) {
            return null;
        }
        return results.get(0);
    }

    @MethodDoc(
            description = "Run an SQL query directly on the database and get only the first record. Be very careful with SQL Injection.",
            howToUse = @SourceCodeDoc(
                    code = "const productFound = _db.queryFirst(`\n"
                            + "    select * from product\n"
                            + "    where name like ?\n"
                            + "`, `%${_db.sanitize(_req.getString('term'))}%`)\n"
                            + "_log.info('The first product found:', productFound)"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "query",
                            description = "Command that will be executed on the database to get the record."
                    ),
                    @ParameterDoc(
                            name = "params",
                            description = "List of parameter values that will be injected into the database query."
                    )
            },
            returnDescription = "The first data record obtained with the direct database query."
    )
    public Values queryFirst(String query, List params) throws ResourceException {
        return queryFirst(query, params.toArray());
    }

    public Values queryFirst(String query, Values params) throws ResourceException {
        return queryFirst(query, params.toArray());
    }

    public Values queryFirst(String query, Object... params) throws ResourceException {
        if (params.length == 1 && Values.isList(params[0])) {  // Jython Compatibility
            params = new Values(params[0]).toArray();
        }
        List<Values> results = query(query, params);
        if (results.size() == 0) {
            return null;
        }
        return results.get(0);
    }
    
    @MethodDoc(
            description = "Starts batch processing of database executions.",
            howToUse = @SourceCodeDoc(
                    code = "const batchParameters = _db.batch(`\n" +
                            "        insert into product(id, uid, name, price, active)\n" +
                            "        values(nextval('product_id'), ?, ?, ?, true)\n" +
                            "    `)\n" +
                            "    .put(_uid.generate(), \"Netuno Batch 1\", 3.2)\n" +
                            "    .put(_uid.generate(), \"Netuno Batch 2\", 5.4)\n" +
                            "const results = batchParameters.execute()"
            ),
            parameters = @ParameterDoc(name = "sql"),
            returnDescription = "Batch execution manager."
    )
    public DBBatch batch() throws ResourceException {
        try {
            return new DBBatch(ops().batch());
        } catch (SQLException e) {
            throw new ResourceException("db.batch()", e);
        }
    }
    
    @MethodDoc(
            description = "Starts the batch processing of executions in the database, based on a single command that will be executed multiple times with variation of the data.",
            howToUse = @SourceCodeDoc(
                    code = "const batchParameters = _db.batch(`\n" +
                            "        insert into product(id, uid, name, price, active)\n" +
                            "        values(nextval('product_id'), ?, ?, ?, true)\n" +
                            "    `)\n" +
                            "    .put(_uid.generate(), \"Netuno Batch 1\", 3.2)\n" +
                            "    .put(_uid.generate(), \"Netuno Batch 2\", 5.4)\n" +
                            "const results = batchParameters.execute()"
            ),
            parameters = @ParameterDoc(
                    name = "sqlCommand",
                    description = "SQL command that will be used as the basis for all interactions."
            ),
            returnDescription = "Batch execution manager."
    )
    public DBBatch batch(String sqlCommand) throws ResourceException {
        try {
            return new DBBatch(ops().batch(sqlCommand), sqlCommand);
        } catch (SQLException e) {
            throw new ResourceException("db.batch(" + sqlCommand + ")", e);
        }
    }
    
    @MethodDoc(
            description = "Execute commands directly on the database, commands such as inserts and updates can be executed as required.",
            howToUse = @SourceCodeDoc(
                    code = "const rowsAffected = _db.execute(`\n" +
                            "    insert into product(id, uid, name, price, active)\n" +
                            "    values(nextval('product_id'), '${_uid.generate()}', '${_db.sanitize('Netuno Insert Test 1')}', 3.2, true)\n" +
                            "`)"
            ),
            parameters = @ParameterDoc(
                    name = "sqlCommand",
                    description = "SQL command that will be executed directly on the database."
            ),
            returnDescription = "Number of lines affected by the executed command."
    )
    public int execute(String command) throws ResourceException {
        try {
            return dbExecutor.execute(command);
        } catch (Exception e) {
            throw new ResourceException("db.execute(" + command + ")", e);
        }
    }

    @MethodDoc(
            description = "Execute commands directly on the database, commands such as inserts and updates can be executed as required.",
            howToUse = @SourceCodeDoc(
                    code = "const rowsAffected = _db.execute(`\n" +
                            "    insert into product(id, uid, name, price, active)\n" +
                            "    values(nextval('product_id'), ?, ?, ?, true)\n" +
                            "    `, _val.list()\n" +
                            "        .add(_uid.generate())\n" +
                            "        .add(\"Netuno Insert Test 1\")\n" +
                            "        .add(3.2)\n" +
                            ")"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "sqlCommand",
                            description = "SQL command that will be executed directly on the database."
                    ),
                    @ParameterDoc(
                            name = "params",
                            description = "List of parameter values that are injected into the command."
                    )
            },
            returnDescription = "Number of lines affected by the executed command."
    )
    public int execute(String command, List params) throws ResourceException {
        return execute(command, params.toArray());
    }

    public int execute(String command, Values params) throws ResourceException {
        return execute(command, params.toArray());
    }

    @MethodDoc(
            description = "Execute commands directly on the database, commands such as inserts and updates can be executed as required.",
            howToUse = @SourceCodeDoc(
                    code = "const rowsAffected = _db.execute(`\n" +
                            "    insert into product(id, uid, name, price, active)\n" +
                            "    values(nextval('product_id'), ?, ?, ?, true)\n" +
                            "`, _uid.generate(), \"Netuno Insert Test 1\", 3.2)"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "sqlCommand",
                            description = "SQL command that will be executed directly on the database."
                    ),
                    @ParameterDoc(
                            name = "params",
                            description = "The sequence of parameter values that are injected into the command."
                    )
            },
            returnDescription = "Number of lines affected by the executed command."
    )
    public int execute(String command, Object... params) throws ResourceException {
        if (params.length == 1 && Values.isList(params[0])) {  // Jython Compatibility
            params = new Values(params[0]).toArray();
        }
        try {
            return dbExecutor.execute(command, params);
        } catch (Exception e) {
            throw new ResourceException("db.execute(" + command + ")", e);
        }
    }

    @MethodDoc(
            description = "Performs a search on a table returning an object of type DBSearchResult.",
            howToUse = @SourceCodeDoc(
                    code = "var query = _db.search(\n" +
                            "   'worker',\n" +
                            "   _val.map()\n" +
                            "       .set('active','1')" +
                            ");\n" +
                            "\n" +
                            "_out.json({data: query.getResults(),total: query.getTotal()});"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should obtain the data."
                    ),
                    @ParameterDoc(name = "data", description = "Data to carry out the search."),
                    @ParameterDoc(
                            name = "wildcards",
                            description = "Whether or not to use wildcards in the search."
                    )
            },
            returnDescription = "Object of type DBSearchResult."
    )
    public DBSearchResult search(String table, Map data) throws ResourceException {
        return search(table, new Values(data));
    }

    public DBSearchResult search(String table, Values data) throws ResourceException {
        return search(table, data, false);
    }
    
    public DBSearchResult search(String table, Map data, boolean wildcards) throws ResourceException {
        return search(table, new Values(data), false);
    }
    
    public DBSearchResult search(String table, Values data, boolean wildcards) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        DataSelected dataSelected = builder.selectSearch(table, data, wildcards);
        return new DBSearchResult()
                .setResults(dataSelected.getResults())
                .setOffset(dataSelected.getOffset())
                .setLength(dataSelected.getLength())
                .setTotal(dataSelected.getTotal())
                .setFullTotal(dataSelected.getFullTotal());
    }

    @MethodDoc(
            description = "Obtains the record data from the database through the name of the table and the ID.",
            howToUse = @SourceCodeDoc(
                    code = "// All registry data with the given ID.\n"
                            + "\n"
                            + "const dbClientRecord = _db.get(\n"
                            + "    \"client\",\n"
                            + "    100\n"
                            + ")\n"
                            + "\n"
                            + "_out.json(dbClientRecord);"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should obtain the data."
                    ),
                    @ParameterDoc(name = "id", description = "Record ID that should get the data.")
            },
            returnDescription = "The item data found or null if it does not exist."
    )
    public Values get(String table, long id) throws ResourceException {
        try {
            table = org.netuno.psamata.DB.sqlInjectionRawName(table);
        } catch (PsamataException e) {
            throw new ResourceException("db.get(" + table + ", " + id + ")", e);
        }
        return queryFirst("select * from " + table + " where id = ?", id);
    }

    @MethodDoc(
            description = "Obtains the record data from the database through the name of the table and the UID.",
            howToUse = @SourceCodeDoc(
                    code = "// All registry data with the given UID.\n"
                            + "\n"
                            + "const dbClientRecord = _db.get(\n"
                            + "    \"client\",\n"
                            + "    \"cbe8bd5a-98c9-48b2-bbac-6a11ac46f2a8\"\n"
                            + ")\n"
                            + "\n"
                            + "_out.json(dbClientRecord);"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should obtain the data."
                    ),
                    @ParameterDoc(name = "uid", description = "Record UID that should get the data.")
            },
            returnDescription = "The item data found or null if it does not exist."
    )
    public Values get(
            String table,
            String uid) throws ResourceException {
        if (uid.matches("^\\d+$")) {
            return get(table, Integer.valueOf(uid));
        }
        try {
            table = org.netuno.psamata.DB.sqlInjectionRawName(table);
        } catch (PsamataException e) {
            throw new ResourceException("db.get(" + table + ", " + uid + ")", e);
        }
        if (isH2DataBase()) {
            return queryFirst("select * from " + table + " where uid = ?", UUID.fromString(uid));
        }
        if (isPostgreSQL()) {
            return queryFirst("select * from " + table + " where uid = ?::uuid", uid);
        }
        return queryFirst("select * from " + table + " where uid = ?", uid);
    }

    @MethodDoc(
            description = "Selects all the data from a table.",
            howToUse = @SourceCodeDoc(code = "_db.all('client');"),
            parameters = @ParameterDoc(
                    name = "table",
                    description = "Table's name where the query is going to be executed."
            ),
            returnDescription = "The data found on the table or null if it does not exist."
    )
    public List<Values> all(String tableName) throws ResourceException {
        try {
            return dbExecutor.query("select * from " + org.netuno.psamata.DB.sqlInjectionRawName(tableName));
        } catch (Exception e) {
            throw new ResourceException("db.all(" + tableName + ")", e);
        }
    }

    @MethodDoc(
            description = "Executes the insertion of multiple rows into a table using an Array of Objects or a List of Values.",
            howToUse = @SourceCodeDoc(
                    code = "_db.insertMany(\n" +
                            "    'worker',\n" +
                            "    _val.list()\n" +
                            "        .add(_val.map()\n" +
                            "            .set('name','Netuno')\n" +
                            "        )\n" +
                            "        .add(_val.map()\n" +
                            "            .set('name','Sitana')\n" +
                            "        )\n" +
                            ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should receive the data to be entered."
                    ),
                    @ParameterDoc(
                            name = "dataItems",
                            description = "Array or list of objects with the data structure to be inserted."
                    )
            },
            returnDescription = "An array with the IDs of the inserted data."
    )
    public long[] insertMany(String table, List dataItems) throws ResourceException {
        return insertMany(table, dataItems.toArray());
    }

    public long[] insertMany(String table, Values dataItems) throws ResourceException {
        return insertMany(table, dataItems.toArray());
    }

    public long[] insertMany(String table, Object... dataItems) throws ResourceException {
        if (dataItems.length == 1 && Values.isList(dataItems[0])) {  // Jython Compatibility
            dataItems = new Values(dataItems[0]).toArray();
        }
        long[] ids = new long[dataItems.length];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = insert(table, new Values(dataItems[i]));
        }
        return ids;
    }

    @MethodDoc(
            description = "Executes the insertion of new data in the database and returns the id of the same.",
            howToUse = @SourceCodeDoc(
                    code = "// Executes the insertion of new record and returns the ID\n"
                            + "\n"
                            + "const id = _db.insert(\n"
                            + "    \"client\",\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Sitana\"),\n"
                            + "        .set(\"mail\", \"admin@sitana.pt\")\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    _val.map().set(\"id\", id)\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should receive the data to be entered."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure to be inserted."
                    )
            }
    )
    public long insert(String table, Map data) throws ResourceException {
        return insert(table, new Values(data));
    }

    public long insert(String table, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        DataItem dataItem = checkErrors("insert", table, null, data, builder.insert(table, data));
        long id = Integer.valueOf(dataItem.getId()).longValue();
        dataItem = null;
        return id;
    }

    @MethodDoc(
            description = "Executes the insertion of a value if it does not exist or returns the ID if it already exists.",
            howToUse = @SourceCodeDoc(
                    code = "var insertedData = _db.insertIfNotExists(\n" +
                            "    'worker',\n" +
                            "    _val.map()\n" +
                            "        .set('name','Netuno')\n" +
                            ");\n" +
                            "_out.json({insertedData: insertedData})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should receive the data to be entered."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure to be inserted."
                    )
            },
            returnDescription = "ID of the data that was inserted or ID of the existing data."
    )
    public long insertIfNotExists(String table, Map data) throws ResourceException {
        return insertIfNotExists(table, new Values(data));
    }

    public long insertIfNotExists(String table, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        DataSelected dataSelected = builder.selectSearch(table, data, false);
        if (dataSelected.getTotal() == 0) {
            DataItem dataItem = checkErrors("insert", table, null, data, builder.insert(table, data));
            long id = Long.valueOf(dataItem.getId()).longValue();
            dataItem = null;
            return id;
        } else {
            if (dataSelected.getResults().size() == 1) {
                return dataSelected.getResults().get(0).getLong(table + "_id");
            }
            throw new ResourceException("db.insertIfNotExists(" + table + ", " + data.toJSON() + "):\nDuplicate records found: " + dataSelected.getResults().size());
        }
    }

    @MethodDoc(
            description = "Deletes a record if it exists.",
            howToUse = @SourceCodeDoc(
                    code = "const removed = _db.deleteIfExists(\n" +
                            "    'worker',\n" +
                            "    _val.map()\n" +
                            "        .set('name','Netuno')\n" +
                            ");\n" +
                            "if (removed) {\n" +
                            "  _log.info('There were records, therefore they were successfully removed.');\n" +
                            "}\n"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database from which the data should be deleted."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure to be deleted."
                    )
            },
            returnDescription = "If any records were found and deleted."
    )
    public boolean deleteIfExists(String table, Map data) throws ResourceException {
        return deleteIfExists(table, new Values(data));
    }

    public boolean deleteIfExists(String table, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        DataSelected dataSelected = builder.selectSearch(table, data, false);
        if (dataSelected.getTotal() == 0) {
            return false;
        }
        for (Values item : dataSelected.getResults()) {
            checkErrors("delete", table, null, data, builder.delete(table, item.getString(table +"_id")));
        }
        return true;

    }

    @MethodDoc(
            description = "\n" +
                    "Performs an update of a value if it exists based on a primary key or an insert when no data exists with the same primary key. "+
                    "This type of operation is useful when it is not possible to use IDs in certain operations.",
            howToUse = @SourceCodeDoc(
                    code = "// If there is data in the worker table with the name field (the primary key in this table)\n" +
                            "// equal to the one provided, all matching data will be updated\n" +
                            "// If no data exists, the information will be inserted into the table\n" +
                            "var storedData = _db.store(\n" +
                            "    'worker',\n" +
                            "    _val.map()\n" +
                            "        .set('name','Netuno')\n" +
                            ");\n" +
                            "_out.json({storedData: storedData})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should receive the data to be entered."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure to be inserted."
                    )
            },
            returnDescription = "ID of the data that was inserted or ID of the existing data."
    )
    public long store(String table, Map data) throws ResourceException {
        return store(table, new Values(data));
    }

    public long store(String table, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        Form form = resource(Form.class);
        List<String> uniqueFields = form.uniqueFields(table);
        if (uniqueFields == null) {
            throw new ResourceException("db.store(" + table + "):\nForm not found.");
        }
        if (uniqueFields.size() == 0) {
            throw new ResourceException("db.store(" + table + "):\nForm without any unique field to be used as a primary key.");
        }
        Values filters = new Values();
        for (String uniqueField : uniqueFields) {
            if (data.has(uniqueField)) {
                filters.set(uniqueField, data.get(uniqueField));
            } else {
                throw new ResourceException("db.store(" + table + ", " + data.toJSON() + "):\nWithout the unique key: " + uniqueField);
            }
        }
        DataSelected dataSelected = builder.selectSearch(table, filters, false);
        filters = null;
        if (dataSelected.getTotal() == 0) {
            DataItem dataItem = checkErrors("insert", table, null, data, builder.insert(table, data));
            long id = Long.valueOf(dataItem.getId()).longValue();
            dataItem = null;
            return id;
        } else {
            if (dataSelected.getResults().size() == 1) {
                long id = dataSelected.getResults().get(0).getLong(table + "_id");
                checkErrors("update", table, "" + id, data, builder.update(table, "" + id, data));
                return id;
            }
            throw new ResourceException("db.store(" + table + ", " + data.toJSON() + "):\nDuplicate records found: " + dataSelected.getResults().size());
        }
    }

    @MethodDoc(
            description = "Executes the update of multiple rows in a table using an Array of Objects or a List of Values. Each object must have the id or uid of the data to be updated.",
            howToUse = @SourceCodeDoc(
                    code = "var updatedData = _db.updateMany(\n" +
                            "    'worker',\n" +
                            "    _val.list()\n" +
                            "        .add(_val.map()\n" +
                            "            .set('id', 1)\n" +
                            "            .set('name','Netuno')\n" +
                            "        )\n" +
                            "        .add(_val.map()\n" +
                            "            .set('id', 2)\n" +
                            "            .set('name','Sitana')\n" +
                            "        )\n" +
                            ");\n" +
                            "_out.json({updatedData: updatedData})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database that should receive the data to be entered."
                    ),
                    @ParameterDoc(
                            name = "dataItems",
                            description = "Array or list of objects with the data structure to be inserted."
                    )
            },
            returnDescription = "Array with number of records affected by the update for each object inside the list."
    )
    public long[] updateMany(String table, List dataItems) throws ResourceException {
        return updateMany(table, dataItems.toArray());
    }

    public long[] updateMany(String table, Values dataItems) throws ResourceException {
        return updateMany(table, dataItems.toArray());
    }

    public long[] updateMany(String table, Object... dataItems) throws ResourceException {
        if (dataItems.length == 1 && Values.isList(dataItems[0])) { // Jython Compatibility
            dataItems = new Values(dataItems[0]).toArray();
        }
        long[] results = new long[dataItems.length];
        for (int i = 0; i < results.length; i++) {
            results[i] = update(table, new Values(dataItems[i]));
        }
        return results;
    }

    @MethodDoc(
            description = "Performs the update of existing data according to the id or uid contained in the data that is passed.",
            howToUse = @SourceCodeDoc(
                    code = "var result = _db.update(\n"
                            + "    \"client\",\n"
                            + "    _val.map()\n"
                            + "        .set(\"id\", 1)\n"
                            + "        .set(\"name\", \"Sitana\")\n"
                            + "        .set(\"mail\", \"admin@sitana.pt\")\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table containing the records that must be updated."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure that is to be updated."
                    )
            },
            returnDescription = "Number of records affected by the update."
    )
    public long update(String table, Map data) throws ResourceException {
        Values values = new Values(data);
        return update(table, values);
    }

    public long update(String table, Values data) throws ResourceException {
        int id = data.getInt("id");
        if (id > 0) {
            return update(table, id, data);
        }
        String uid = data.getString("uid");
        if (uid.isEmpty()) {
            throw new ResourceException("db.update(" + table + ", " + data.toJSON() + "):\nHas no id neither uid.");
        }
        return update(table, uid, data);
    }

    @MethodDoc(
            description = "Performs the update of existing data according to the id or uid contained in the data that is passed.",
            howToUse = @SourceCodeDoc(
                    code = "var result = _db.update(\n"
                            + "    \"client\",\n"
                            + "    1, // ID of the registry that will be affected.\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Sitana\")\n"
                            + "        .set(\"mail\", \"admin@sitana.pt\")\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table containing the records that must be updated."
                    ),
                    @ParameterDoc(
                            name = "id",
                            description = "ID of the registry that will be affected by the update."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure that is to be updated."
                    )
            },
            returnDescription = "Number of records affected by the update."
    )
    public long update(String table, long id, Map data) throws ResourceException {
        return update(table, id, new Values(data));
    }

    @MethodDoc(
            description = "Performs the update of existing data according to a specific id.",
            howToUse = @SourceCodeDoc(
                    code = "var uid = \"98502cff-d1e1-4efc-8efe-840320925316\";\n"
                            + "\n"
                            + "var result = _db.update(\n"
                            + "    \"client\",\n"
                            + "    uid,\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Sitana\")\n"
                            + "        .set(\"mail\", \"admin@sitana.pt\")\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table containing the records that must be updated."
                    ),
                    @ParameterDoc(
                            name = "uid",
                            description = "UID of the record that will be affected by the update."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure that should be updated."
                    )
            },
            returnDescription = "Number of records affected by the update."
    )
    public long update(String table, String uid, Map data) throws ResourceException {
        return update(table, uid, new Values(data));
    }

    public long update(String table, long id, Values data) throws ResourceException {
        return update(table, Long.toString(id), new Values(data));
    }

    public long update(String table, String id, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        id = ensureIDFromUID(table, id);
        if (id == null) {
            throw new ResourceException("db.update(" + table + ", " + id + ", " + data.toJSON() + "):\nNot found.");
        }
        DataItem dataItem = checkErrors("update", table, id, data, builder.update(table, id, data));
        long counter = dataItem.getCounter();
        dataItem = null;
        return counter;
    }

    @MethodDoc(
            description = "Executes the deletion of multiple rows from a table using an Array of Objects or a List of Values. It's necessary that each object has the id or uid for the data that will be deleted.",
            howToUse = @SourceCodeDoc(
                    code = "var deletedData = _db.deleteMany(\n" +
                            "    'worker',\n" +
                            "    _val.list()\n" +
                            "        .add(_val.map()\n" +
                            "            .set('id', 1)\n" +
                            "        )\n" +
                            "        .add(_val.map()\n" +
                            "            .set('id', 2)\n" +
                            "        )\n" +
                            ");\n" +
                            "_out.json({deletedData: deletedData})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table in the database from which the data will be deleted."
                    ),
                    @ParameterDoc(
                            name = "dataItems",
                            description = "Array or list of objects identifying the data to be deleted."
                    )
            },
            returnDescription = "Array with number of records affected by the deletion for each object inside the list."
    )
    public long[] deleteMany(String table, List dataItems) throws ResourceException {
        return deleteMany(table, dataItems.toArray());
    }

    public long[] deleteMany(String table, Values dataItems) throws ResourceException {
        return deleteMany(table, dataItems.toArray());
    }

    public long[] deleteMany(String table, Object... dataItems) throws ResourceException {
        if (dataItems.length == 1 && Values.isList(dataItems[0])) {  // Jython Compatibility
            dataItems = new Values(dataItems[0]).toArray();
        }
        long[] results = new long[dataItems.length];
        for (int i = 0; i < results.length; i++) {
            if (dataItems[i] instanceof Integer) {
                results[i] = delete(table, (Integer) dataItems[i]);
            } else {
                results[i] = delete(table, new Values(dataItems[i]));
            }
        }
        return results;
    }

    @MethodDoc(
            description = "Performs the deletion of records in the database based on the ID or UID passed on the data object.",
            howToUse = @SourceCodeDoc(
                    code = "// Performs data deletion via ID or UID\n"
                            + "\n"
                            + "const result = _db.delete(\n"
                            + "    \"client\",\n"
                            + "    _val.map().set(\"id\", 1)\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table name in the database."),
                    @ParameterDoc(
                            name = "data",
                            description = "Data structure that should be deleted based on its ID or UID."
                    )
            },
            returnDescription = "Number of records affected by deletion."
    )
    public long delete(String table, Map data) throws ResourceException {
        return delete(table, new Values(data));
    }

    public long delete(String table, Values data) throws ResourceException {
        int id = data.getInt("id");
        if (id > 0) {
            return delete(table, id);
        }
        String uid = data.getString("uid");
        if (uid.isEmpty()) {
            throw new ResourceException("db.delete(" + table + ", " + data.toJSON() + "):\nHas no id neither uid.");
        }
        return delete(table, uid);
    }

    @MethodDoc(
            description = "Performs the deletion of records in the database based on the ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Performs data deletion via ID\n"
                            + "\n"
                            + "const id = 1;\n"
                            + "\n"
                            + "const result = _db.delete(\n"
                            + "    \"client\",\n"
                            + "    id\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table's name in the database."),
                    @ParameterDoc(name = "id", description = "Record's ID to be deleted.")
            },
            returnDescription = "Number of records affected by the deletion."
    )
    public long delete(String table, long id) throws ResourceException {
        return delete(table, Long.toString(id));
    }

    @MethodDoc(
            description = "Performs the deletion of records in the database based on the UID.",
            howToUse = @SourceCodeDoc(
                    code = "// Performs deletion via UID\n"
                            + "\n"
                            + "const uid = \"1d8722f4-fa28-4a08-8098-6dd5cab1b212\";\n"
                            + "\n"
                            + "const result = _db.delete(\n"
                            + "    \"client\",\n"
                            + "    uid\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table's name in the database."),
                    @ParameterDoc(name = "uid", description = "Record's UID to be deleted.")
            },
            returnDescription = "Number of records affected by the deletion."
    )
    public long delete(String table, String id) throws ResourceException {
        Builder builder = Config.getDBBuilder(getProteu());
        id = ensureIDFromUID(table, id);
        if (id == null) {
            throw new ResourceException("db.delete(" + table + ", " + id + "):\nNot found.");
        }
        DataItem dataItem = checkErrors("delete", table, id, null, builder.delete(table, id));
        long counter = dataItem.getCounter();
        dataItem = null;
        return counter;
    }

    @MethodDoc(
            description = "Executes the insertion or update of a record in the database based on the UID.",
            howToUse = @SourceCodeDoc(
                    code = "// Performs addition via UID\n"
                            + "\n"
                            + "const uid = \"1d8722f4-fa28-4a08-8098-6dd5cab1b212\";\n"
                            + "\n"
                            + "const result = _db.save(\n"
                            + "    \"client\",\n"
                            + "    uid,\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"nome\")\n"
                            + "        .set(\"mail\", \"mail@netuno.org\")\n"
                            + ");\n"
                            + "\n"
                            + "_out.json(\n"
                            + "    \"result\": result\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(name = "table", description = "Table's name in the database."),
                    @ParameterDoc(name = "uid", description = "Record's UID to be deleted."),
                    @ParameterDoc(
                            name = "data",
                            description = "Object with the data structure that should be updated."
                    )
            },
            returnDescription = "Number of records affected by the deletion."
    )
    public long save(String table, long id, Map data) throws ResourceException {
        return save(table, id, new Values(data));
    }

    public long save(String table, String id, Map data) throws ResourceException {
        return save(table, id, new Values(data));
    }

    public long save(String table, long id, Values data) throws ResourceException {
        return save(table, Long.toString(id), new Values(data));
    }

    public long save(String table, String id, Values data) throws ResourceException {
        if (!data.hasKey("active")) {
            data.set("active", true);
        }
        Builder builder = Config.getDBBuilder(getProteu());
        String existsId = ensureIDFromUID(table, id);
        if (existsId == null) {
            DataItem dataItem = checkErrors("save", table, id, data, builder.insert(table, data));
            long insertedId = Long.parseLong(dataItem.getId());
            dataItem = null;
            if (!id.matches("^\\d+$")) {
                if (isH2DataBase()) {
                    execute("update " + escape(table) + " set uid = ? where id = ?", UUID.fromString(id), insertedId);
                } else if (isPostgreSQL()) {
                    execute("update " + escape(table) + " set uid = ?::uuid where id = ?", id, insertedId);
                } else {
                    execute("update " + escape(table) + " set uid = ? where id = ?", id, insertedId);
                }
            }
            return insertedId;
        }
        DataItem dataItem = checkErrors("save", table, id, data, builder.update(table, existsId, data));
        long finalId = Integer.parseInt(dataItem.getId());
        dataItem = null;
        return finalId;
    }

    private String ensureIDFromUID(String table, String id) {
        if (!id.matches("^\\d+$")) {
            Builder builder = Config.getDBBuilder(getProteu());
            Values item = builder.getItemByUId(table, id);
            if (item == null) {
                return null;
            }
            id = item.getString("id");
            item = null;
        }
        return id;
    }

    private DataItem checkErrors(String method, String table, String id, Values data, DataItem dataItem) throws ResourceException {
        String source = "db." + method + "(" + table + ", ";
        if (id != null) {
            source += id + ", ";
        }
        if (data != null) {
            source += data.toJSON() + ", ";
        }
        source = source.substring(0, source.length() - 2) + ")";
        if (dataItem.getStatusType() == DataItem.StatusType.Error) {
            if (dataItem.getErrorTitle() != null && !dataItem.getErrorTitle().isEmpty()
                    && dataItem.getErrorMessage() != null && !dataItem.getErrorMessage().isEmpty()) {
                throw new ResourceException(source + ":\n  " + dataItem.getErrorTitle() + "\n  " + dataItem.getErrorMessage());
            }
            if (dataItem.getErrorTitle() != null && !dataItem.getErrorTitle().isEmpty()) {
                throw new ResourceException(source + ":\n  " + dataItem.getErrorTitle());
            }
            if (dataItem.getErrorMessage() != null && !dataItem.getErrorMessage().isEmpty()) {
                throw new ResourceException(source + ":\n  " + dataItem.getErrorMessage());
            }
            if (dataItem.getFieldName() != null && !dataItem.getFieldName().isEmpty()) {
                throw new ResourceException(source + ":\n  " + dataItem.getFieldName() + " - " + dataItem.getStatus().name());
            }
        }
        return dataItem;
    }

    @MethodDoc(
            description = "Checks whether the connected database is H2 Database.",
            returnDescription = "Whether it is H2 Database."
    )
    public boolean isH2() {
        return ManagerBase.isH2(Config.getDBBuilder(getProteu()));
    }

    @MethodDoc(
            description = "Checks whether the connected database is H2 Database.",
            returnDescription = "Whether it is H2 Database."
    )
    public boolean isH2DataBase() {
        return ManagerBase.isH2(Config.getDBBuilder(getProteu()));
    }

    @MethodDoc(
            description = "Checks whether the connected database is PostgreSQL.",
            returnDescription = "Whether it is PostgreSQL."
    )
    public boolean isPG() {
        return ManagerBase.isPostgreSQL(Config.getDBBuilder(getProteu()));
    }

    @MethodDoc(
            description = "Checks whether the connected database is PostgreSQL.",
            returnDescription = "Whether it is PostgreSQL."
    )
    public boolean isPostgreSQL() {
        return ManagerBase.isPostgreSQL(Config.getDBBuilder(getProteu()));
    }

    @MethodDoc(
            description = "Checks whether the connected database is MariaDB.",
            returnDescription = "Whether it is MariaDB."
    )
    public boolean isMariaDB() {
        return ManagerBase.isMariaDB(Config.getDBBuilder(getProteu()));
    }

    @MethodDoc(
            description = "Checks whether the connected database is Oracle.",
            howToUse = @SourceCodeDoc(
                    code = "const dbOracle = _db.init('oracle')\n"
                            + "\n"
                            + "if (dbOracle.isOracle()) {\n"
                            + "    // The database is Oracle\n"
                            + "}"
            ),
            returnDescription = "Whether it is Oracle."
    )
    public boolean isOracle() {
        return ManagerBase.isOracle(Config.getDBBuilder(getProteu(), key));
    }

    @MethodDoc(
            description = "Gets the start encoding for defining names in the database, usually quotes (**\"**).",
            returnDescription = "Beginning of names in database."
    )
    public String escapeStart() {
        Builder builder = Config.getDBBuilder(getProteu());
        return builder.escapeStart();
    }

    @MethodDoc(
            description = "Gets the end encoding for defining names in the database, usually quotes (**\"**).",
            returnDescription = "End of names in database."
    )
    public String escapeEnd() {
        Builder builder = Config.getDBBuilder(getProteu());
        return builder.escapeEnd();
    }

    @MethodDoc(
            description = "It guarantees the encoding to define names in the database, usually quotation marks (**\"**).",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Name that needs to be used in the database, such as table or column name"
            ),
            returnDescription = "Safe name to use in databases, as in tables and columns."
    )
    public String escape(String data) {
        Builder builder = Config.getDBBuilder(getProteu());
        return builder.escape(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject in a direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used in a database, with the risk of SQL Injection."
            ),
            returnDescription = "Safe content to use directly in queries."
    )
    public String sanitize(String data) {
        return org.netuno.psamata.DB.sqlInjection(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as an integer in a direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as an integer in a database with risk of SQL Injection."
            ),
            returnDescription = "Content as a safe integer to use directly in queries."
    )
    public String sanitizeInt(String data) {
        return org.netuno.psamata.DB.sqlInjectionInt(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as a big integer in a direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as a big integer in a database with risk of SQL Injection."
            ),
            returnDescription = "Content as a safe big integer to use directly in queries."
    )
    public String sanitizeLong(String data) {
        return org.netuno.psamata.DB.sqlInjectionLong(data);
    }
    
    @MethodDoc(
            description = "It certifies that the content is safe to inject as a decimal number in a direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as a decimal number in a database with risk of SQL Injection."
            ),
            returnDescription = "Content as a safe decimal number to use directly in queries."
    )
    public String sanitizeFloat(String data) {
        return org.netuno.psamata.DB.sqlInjectionFloat(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as a big decimal number in a direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as a big decimal number in a database with risk of SQL Injection."
            ),
            returnDescription = "Content as a safe big decimal number to use directly in queries."
    )
    public String sanitizeDouble(String data) {
        return org.netuno.psamata.DB.sqlInjectionDouble(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as boolean (true or false) in a direct query to the database, preventing SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as boolean (true or false) in a database with the risk of SQL Injection."
            ),
            returnDescription = "Content like Boolean (true or false) safe to use directly in queries."
    )
    public String sanitizeBoolean(String data) {
        Builder builder = Config.getDBBuilder(getProteu());
        return builder.booleanValue(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as a table or column name in a direct query to the database, preventing SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as a table or column name in a database with the risk of SQL Injection."
            ),
            returnDescription = "Content such as table or column name safe to use directly in queries."
    )
    public String sanitizeName(String data) throws PsamataException {
        return org.netuno.psamata.DB.sqlInjectionRawName(data);
    }

    @MethodDoc(
            description = "It certifies that the content is safe to inject as a table name path followed by a period and then the column name (table.column), in direct query to the database, prevents SQL Injection attacks.",
            parameters = @ParameterDoc(
                    name = "data",
                    description = "Information that needs to be used as a path (table.name) in a database with the risk of SQL Injection."
            ),
            returnDescription = "Content as a safe path (table.name) to use directly in queries."
    )
    public String sanitizePath(String data) throws PsamataException {
        return org.netuno.psamata.DB.sqlInjectionRawPath(data);
    }

    @MethodDoc(
            description = "Get the database version number.",
            howToUse = @SourceCodeDoc(
                    code = "if (_db.isMariaDB() && _db.version() > 10.5) {\n" +
                            "    // The database is MariaDB and the version is higher than 10.5.\n" +
                            "}"
            ),
            returnDescription = "The version of the database in numeric format, for example: 10.5"
    )
    public float getVersion() {
        return new DBVersion(getProteu(), getHili(), key).getVersion();
    }
    public float version() {
        return new DBVersion(getProteu(), getHili(), key).getVersion();
    }

    @MethodDoc(
            description = "Checks if sequences, tables, columns and indexes exist in the database.",
            howToUse = @SourceCodeDoc(
                    code = "if (!_db.checkExists().table(\"client\")) {\n" +
                            "    _db.table().create(\n" +
                            "        \"client\",\n" +
                            "        _db.column().setName(\"id\").setType(\"int\").setPrimaryKey(true),\n" +
                            "        _db.column().setName(\"name\").setType(\"varchar\").setNotNull(true).setDefault()\n" +
                            "    );\n" +
                            "}"
            )
    )
    public DBCheckExists checkExists() {
        return new DBCheckExists(getProteu(), getHili(), key);
    }

    @MethodDoc(
            description = "Performs the manipulation of columns in the database.",
            howToUse = @SourceCodeDoc(
                    code = "if (!_db.checkExists().column(\"client\", \"description\")) {\n" +
                            "    _db.column().rename(\n" +
                            "        \"client\", // Table\n" +
                            "        \"description\", // Old Name\n" +
                            "        \"name\" // New Name\n" +
                            "    );\n" +
                            "}"
            )
    )
    public DBColumn column() {
        return new DBColumn(getProteu(), getHili(), key);
    }

    @MethodDoc(
            description = "Performs the manipulation of indexes in the database.",
            howToUse = @SourceCodeDoc(
                    code = "if (!_db.checkExists().index(\"client\", \"name\")) {\n" +
                            "   _db.index().create(\n" +
                            "       \"client\", // Table Name\n" +
                            "       \"name\" // Column Name\n" +
                            "   ); // The index client_name_idx will be created.\n" +
                            "}"
            )
    )
    public DBIndex index() {
        return new DBIndex(getProteu(), getHili(), key);
    }

    @MethodDoc(
            description = "Performs the manipulation of sequences in a database.",
            howToUse = @SourceCodeDoc(
                    code = "if (!_db.checkExists().sequence(\"client\", \"name\")) {\n" +
                            "   _db.index().create(\n" +
                            "       \"client\", // Table's name\n" +
                            "       \"name\" // Column's name\n" +
                            "   ); // The index client_name_idx will be created.\n" +
                            "}"
            )
    )
    public DBSequence sequence() {
        return new DBSequence(getProteu(), getHili(), key);
    }

    @MethodDoc(
            description = "Checks if sequences, tables, columns and indexes exist in the database.",
            howToUse = @SourceCodeDoc(
                    code = "if (!_db.checkExists().table(\"client\")) {\n" +
                            "    _db.table().create(\n" +
                            "        \"client\",\n" +
                            "        _db.column().setName(\"id\").setType(\"int\").setPrimaryKey(true),\n" +
                            "        _db.column().setName(\"name\").setType(\"varchar\").setNotNull(true).setDefault()\n" +
                            "    );\n" +
                            "}"
            )
    )
    public DBTable table() {
        return new DBTable(getProteu(), getHili(), key);
    }

    public String param(String type) {
        if (type != null) {
            if (type.equalsIgnoreCase("int") || type.equalsIgnoreCase("integer")) {
                if (isPG()) {
                    return "?::int";
                }
            }
            if (type.equalsIgnoreCase("numeric") || type.equalsIgnoreCase("decimal") || type.equalsIgnoreCase("float")) {
                if (isPG()) {
                    return "?::numeric";
                }
            }
            if (type.equalsIgnoreCase("double") || type.equalsIgnoreCase("double precision")) {
                if (isPG()) {
                    return "?::double precision";
                }
            }
            if (type.equalsIgnoreCase("uid") || type.equalsIgnoreCase("uuid") || type.equalsIgnoreCase("guid")) {
                if (isPG()) {
                    return "?::uuid";
                }
            }
            if (type.equalsIgnoreCase("time")) {
                if (isPG()) {
                    return "?::time";
                }
            }
            if (type.equalsIgnoreCase("date")) {
                if (isPG()) {
                    return "?::date";
                }
            }
            if (type.equalsIgnoreCase("timestamp")) {
                if (isPG()) {
                    return "?::timestamp";
                }
            }
        }
        return "?";
    }

    @MethodDoc(
            description = "Gets the current date and time to be used in database operations.",
            returnDescription = "Current date and time."
    )
    public Timestamp timestamp() {
        return Timestamp.valueOf(LocalDateTime.now());
    }

    @MethodDoc(
            description = "With the text content you get the date and time object to be used in database operations.",
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Text containing date and time in the format: `yyyy-MM-dd HH:mm:ss`"
            ),
            returnDescription = "Date and time obtained from the text."
    )
    public Timestamp timestamp(String s) {
        return Timestamp.valueOf(s);
    }

    @MethodDoc(
            description = "Using the LocalDateTime object, it creates a new Timestamp object to be used in database operations.",
            parameters = @ParameterDoc(name = "localDateTime", description = "Object of type: _java.time.LocalDateTime_"),
            returnDescription = "New object of type: _java.sql.Timestamp_"
    )
    public Timestamp timestamp(LocalDateTime localDateTime) {
        return Timestamp.valueOf(localDateTime);
    }

    @MethodDoc(
            description = "Using the Instant object, it creates a new Timestamp object to be used in database operations.",
            parameters = @ParameterDoc(name = "instant", description = "Object of type: _java.time.Instant_"),
            returnDescription = "New object of type: _java.sql.Timestamp_"
    )
    public Timestamp timestamp(Instant instant) {
        return Timestamp.from(instant);
    }

    @MethodDoc(
            description = "Through the long number that identifies the exact time, it creates a new Timestamp object to be used in database operations.",
            parameters = @ParameterDoc(name = "time", description = "Long number referring to the exact time."),
            returnDescription = "New object of type: _java.sql.Timestamp_"
    )
    public Timestamp timestamp(Long time) {
        return new Timestamp(time);
    }

    @MethodDoc(
            description = "Gets the current date to be used in database operations.",
            returnDescription = "Current date."
    )
    public Date date() {
        return Date.valueOf(LocalDateTime.now().toLocalDate());
    }
    
    @MethodDoc(
            description = "With the text content you get the date object to be used in database operations.",
            parameters = @ParameterDoc(name = "text", description = "Text containing date in the format: `yyyy-MM-dd`"),
            returnDescription = "Date obtained from the text."
    )
    public Date date(String s) {
        return Date.valueOf(s);
    }

    @MethodDoc(
            description = "Using the LocalDateTime object, it creates a new Date object to be used in database operations.",
            parameters = @ParameterDoc(name = "localDate", description = "Object of type: _java.time.LocalDate_"),
            returnDescription = "New object of type: _java.sql.Date_"
    )
    public Date date(LocalDate localDate) {
        return Date.valueOf(localDate);
    }

    @MethodDoc(
            description = "Using the Instant object, it creates a new Date object with java.sql.**Date.from**, to be used in database operations.",
            parameters = @ParameterDoc(name = "instant", description = "Object of type: _java.time.Instant_"),
            returnDescription = "New object of type: _java.util.Date_"
    )
    public java.util.Date date(Instant instant) {
        return Date.from(instant);
    }

    @MethodDoc(
            description = "Through the long number that identifies the exact date, it creates a new Date object to be used in database operations.",
            parameters = @ParameterDoc(name = "time", description = "Long number for the exact date."),
            returnDescription = "New object of type: _java.sql.Date_"
    )
    public Date date(Long time) {
        return new Date(time);
    }

    @MethodDoc(
            description = "Gets the current time to be used in database operations.",
            returnDescription = "Current time."
    )
    public Time time() {
        return Time.valueOf(LocalDateTime.now().toLocalTime());
    }


    @MethodDoc(
            description = "With the text content you get the time object to be used in database operations.",
            parameters = @ParameterDoc(name = "text", description = "Text containing time in the format: `HH:mm:ss`"),
            returnDescription = "Time obtained from the text."
    )
    public Time time(String s) {
        return Time.valueOf(s);
    }

    @MethodDoc(
            description = "Using the LocalDateTime object, it creates a new Time object to be used in database operations.",
            parameters = @ParameterDoc(name = "localDateTime", description = "Object of type: _java.time.LocalDateTime_"),
            returnDescription = "New object of type: _java.sql.Time_"
    )
    public Time time(LocalTime localTime) {
        return Time.valueOf(localTime);
    }

    @MethodDoc(
            description = "Using the Instant object, it creates a new Date object with java.sql.**Time.from**, to be used in database operations.",
            parameters = @ParameterDoc(name = "instant", description = "Object of type: _java.time.Instant_"),
            returnDescription = "New object of type: _java.util.Date_"
    )
    public java.util.Date time(Instant instant) {
        return Time.from(instant);
    }

    @MethodDoc(
            description = "Through the long number that identifies the exact time, it creates a new Time object to be used in database operations.",
            parameters = @ParameterDoc(name = "time", description = "Long number referring to the exact time."),
            returnDescription = "New object of type: _java.sql.Time_"
    )
    public Time time(Long time) {
        return new Time(time);
    }
    
    @LibraryDoc(
            title = "DBSearchResult",
            introduction = "Result of the research carried out on the database."
    )
    public class DBSearchResult {

        public List<Values> results = null;
        public long total = -1;
        public long offset = -1;
        public long length = -1;
        public long fullTotal = -1;

        public DBSearchResult() {

        }

        public List<Values> getResults() {
            return results;
        }

        public DBSearchResult setResults(List<Values> results) {
            this.results = results;
            return this;
        }

        public long getTotal() {
            return total;
        }

        public DBSearchResult setTotal(long total) {
            this.total = total;
            return this;
        }

        public long getOffset() {
            return offset;
        }

        public DBSearchResult setOffset(long offset) {
            this.offset = offset;
            return this;
        }

        public long getLength() {
            return length;
        }

        public DBSearchResult setLength(long length) {
            this.length = length;
            return this;
        }

        public long getFullTotal() {
            return fullTotal;
        }

        public DBSearchResult setFullTotal(long fullTotal) {
            this.fullTotal = fullTotal;
            return this;
        }
    }
    
    @LibraryDoc(
            title = "DBBatch",
            introduction = "Manages the execution of massive batch commands to the database."
    )
    public class DBBatch {
        private org.netuno.psamata.DB.DBBatch dbBatch = null;
        private String sql = null;
        
        public DBBatch(org.netuno.psamata.DB.DBBatch dbBatch) throws SQLException {
            this.dbBatch = dbBatch;
        }
        
        public DBBatch(org.netuno.psamata.DB.DBBatch dbBatch, String sql) throws SQLException {
            this.dbBatch = dbBatch;
            this.sql = sql;
        }
        
        public DBBatch add(String sql) throws SQLException {
            try {
                dbBatch.add(sql);
            } catch (SQLException e) {
                throw new ResourceException("db.batch().add("+ sql +")", e);
            }
            return this;
        }
        
        public DBBatch put(final Object... params) throws SQLException {
            try {
                dbBatch.put(params);
            } catch (SQLException e) {
                throw new ResourceException("db.batch("+ sql +").put(...)", e);
            }
            return this;
        }
        
        public void clear() throws ResourceException {
            try {
                dbBatch.clear();
            } catch (SQLException e) {
                if (sql != null) {
                    throw new ResourceException("db.batch("+ sql +").clear()", e);
                } else {
                    throw new ResourceException("db.batch().clear()", e);
                }
            }
        }
        
        public int[] execute() throws ResourceException {
            try {
                return dbBatch.execute();
            } catch (SQLException e) {
                if (sql != null) {
                    throw new ResourceException("db.batch("+ sql +").execute()", e);
                } else {
                    throw new ResourceException("db.batch().execute()", e);
                }
            }
        }
        
        public void close() throws ResourceException {
            try {
                dbBatch.close();
            } catch (SQLException e) {
                if (sql != null) {
                    throw new ResourceException("db.batch("+ sql +").close()", e);
                } else {
                    throw new ResourceException("db.batch().close()", e);
                }
            }
        }
    }
    
    public static class Query {
        
        public Select select = new Select(this);
        
        public Where where = new Where(this);
        
        public Order order = new Order(this);
        
        public int limit = -1;
        
        public int offset = -1;
        
        public Query() {
            
        }
        
        public Select select() {
            return select;
        }
        
        public Where where() {
            return where;
        }
        
        public Order order() {
            return order;
        }
        
        
    }
    
    public static class Select {
        public Select(Query query) {
            
        }
    }
    
    public static class Where {
        public Where(Query query) {
            
        }
    }
    
    public static class Order {
        public Order(Query query) {
            
        }
    }
    
    @MethodDoc(
            description = "Returns a new Operation object ready to be configured.",
            parameters = @ParameterDoc(name = "tableName", description = "Table name."),
            returnDescription = "A new Operation object"
    )
    public DBFormOperation form(String formName) {
        return new DBFormOperation(formName, operationEngine, linkEngine, populateEngine);
    }

    public DBFormOperation form(String formName, DBFormWhere where) {
        return new DBFormOperation(formName, where, operationEngine, linkEngine, populateEngine);
    }

    @MethodDoc(
            description = "Returns a new Many To One relationship.",
            parameters = {
                    @ParameterDoc(name = "tableName", description = "Table name."),
                    @ParameterDoc(name = "column", description = "Column name.")
            },
            returnDescription = "Many To One relationship."
    )
    public DBFormRelationship manyToOne(String tableName, String column) {
        return new DBFormRelationship(tableName, column, RelationshipType.ManyToOne);
    }

    public DBFormRelationship manyToOne(String tableName, String alias, String column) {
        return new DBFormRelationship(tableName, alias, column, RelationshipType.ManyToOne);
    }

    public DBFormRelationship manyToOne(String tableName, String column, DBFormWhere where) {
        return new DBFormRelationship(tableName, column, where, RelationshipType.ManyToOne);
    }
    
    @MethodDoc(
            description = "Returns a new One To Many relationship.",
            parameters = {
                    @ParameterDoc(name = "tableName", description = "Table name."),
                    @ParameterDoc(name = "column", description = "Column name.")
            },
            returnDescription = "One To Many relationship."
    )
    public DBFormRelationship oneToMany(String tableName, String column) {
        return new DBFormRelationship(tableName, column, RelationshipType.OneToMany);
    }

    public DBFormRelationship oneToMany(String tableName, String alias, String column) {
        return new DBFormRelationship(tableName, alias, column, RelationshipType.OneToMany);
    }

    public DBFormRelationship oneToMany(String tableName, String column, DBFormWhere where) {
        return new DBFormRelationship(tableName, column, where, RelationshipType.OneToMany);
    }

    @MethodDoc(
            description = "Returns the object for pagination configuration when using Query's page() method.",
            parameters = {
                    @ParameterDoc(name = "page", description = "Page number."),
                    @ParameterDoc(name = "pageSize", description = "Number of elements per page.")
            },
            returnDescription = "Pagination object."
    )
    public DBFormPagination pagination(int page, int pageSize) {
        return new DBFormPagination(page, pageSize);
    }
    
        @MethodDoc(
                description = "Returns the object for pagination configuration when using Query's page() method.",
                parameters = {
                        @ParameterDoc(name = "page", description = "Page number."),
                        @ParameterDoc(name = "pageSize", description = "Number of elements per page.")
                },
                returnDescription = "Pagination object."
        )
    public DBFormPagination page(int page, int pageSize) {
        return new DBFormPagination(page, pageSize);
    }

    @MethodDoc(
            description = "Returns a relationship with a form.",
            parameters = @ParameterDoc(name = "formLink", description = "Name of the form to be related."),
            returnDescription = "Link object."
    )
    public DBFormLink link(String formLink) {
        return new DBFormLink(new DBFormRelationshipLink(formLink));
    }

    @MethodDoc(
            description = "Returns a relationship with a form using an alias in the join.",
            parameters = {
                    @ParameterDoc(name = "formLink", description = "Name of the form to be related."),
                    @ParameterDoc(name = "alias", description = "Alias of the related form in the query.")
            },
            returnDescription = "Link object."
    )
    public DBFormLink link(String formLink, String alias) {
        return new DBFormLink(new DBFormRelationshipLink(formLink, alias));
    }

    public DBFormLink link(String formLink, DBFormWhere where) {
        return new DBFormLink(new DBFormRelationshipLink(formLink), where);
    }

    public DBFormLink link(String formLink, DBFormWhere where, DBFormLink link) {
        link.getRelationLink().setFormLink(formLink);
        link.getWhere().add(where);
        return link;
    }

    @MethodDoc(
            description = "Returns a new Where object ready to be configured.",
            parameters = @ParameterDoc(name = "column", description = "Column name."),
            returnDescription = "A new Where object"
    )
    public DBFormWhere where(String column) {
        return new DBFormWhere(column);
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
            returnDescription = "The Where object with its validity set by the condition."
    )
    public DBFormWhere whereIf(boolean condition, DBFormWhere where) {
        return where.setValid(condition);
    }

    @MethodDoc(
            description = "Returns a new empty Where object, without a defined column, ready to be configured.",
            returnDescription = "A new Where object."
    )
    public DBFormWhere where() {
        return new DBFormWhere();
    }
}
