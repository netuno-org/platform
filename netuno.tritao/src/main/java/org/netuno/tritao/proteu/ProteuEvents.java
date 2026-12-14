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

package org.netuno.tritao.proteu;

import com.clickhouse.jdbc.DataSourceImpl;
import com.vdurmont.emoji.EmojiParser;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.proteu.*;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.SafePath;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.config.ConfigError;
import org.netuno.tritao.db.Builder;
import org.netuno.tritao.db.DBExecutor;
import org.netuno.tritao.event.EventId;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.Setup;
import org.netuno.tritao.resource.URL;
import org.netuno.tritao.util.TemplateBuilder;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.function.Function;
import org.netuno.tritao.db.DBError;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.event.ResourceEventExecutor;

/**
 * Proteu Events - Lifecycle of the HTTP Requests
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public class ProteuEvents implements Events {
    private static final Logger logger = LogManager.getLogger(ProteuEvents.class);

    private static boolean firstStart = true;
    
    private static Values appConfigBase = new Values();
    private static long appConfigBaseLastModified = 0L;

    private static final Values starting = new Values();
    
    private void loadHikariConfig(String app, HikariConfig config, Values db) {
        config.setPoolName(app);
        if (db.hasKey("username")) {
            config.setUsername(db.getString("username"));
        }
        if (db.hasKey("password")) {
            config.setPassword(db.getString("password"));
        }
        
        // Frequently used:
        if (db.has("autoCommit")) {
            config.setAutoCommit(db.getBoolean("autoCommit"));
        }
        if (db.has("connectionTimeout")) {
            config.setConnectionTimeout(db.getInt("connectionTimeout"));
        }
        if (db.has("idleTimeout")) {
            config.setIdleTimeout(db.getInt("idleTimeout"));
        }
        if (db.has("maxLifetime")) {
            config.setMaxLifetime(db.getInt("maxLifetime"));
        }
        if (db.has("minimumIdle")) {
            config.setMinimumIdle(db.getInt("minimumIdle"));
        }
        if (db.has("maximumPoolSize")) {
            config.setMaximumPoolSize(db.getInt("maximumPoolSize"));
        }
        
        // Infrequently used:
        if (db.has("initializationFailTimeout")) {
            config.setInitializationFailTimeout(db.getInt("initializationFailTimeout"));
        }
        if (db.has("catalog")) {
            config.setCatalog(db.getString("catalog"));
        }
        if (db.has("validationTimeout")) {
            config.setValidationTimeout(db.getInt("validationTimeout"));
        }
        if (db.has("leakDetectionThreshold")) {
            config.setLeakDetectionThreshold(db.getInt("leakDetectionThreshold"));
        }
        if (db.has("schema")) {
            config.setSchema(db.getString("schema"));
        }
        
        // Data source configs:
        Values datasource = db.getValues("datasource");
        if (datasource != null && datasource.isMap()) {
            for (String datasourceKey : datasource.keys()) {
                config.addDataSourceProperty(datasourceKey, datasource.getString(datasourceKey));
            }
        }
    }

    public int getPriority() {
        return 100;
    }

    public void beforeStart(Proteu proteu, Faros faros) {
        if (firstStart) {
            firstStart = false;

            Config.BUILD_NUMBER = org.netuno.cli.utils.Build.getNumber();
            
            System.out.println();
            System.out.println("    TRITAO "+ Config.BUILD_NUMBER +" IN ORBIT");
            System.out.println();
            System.out.println();
        }

        Values appConfig = null;
        String app = "";

        String host = Config.getRequestHost(proteu);

        if (host.indexOf(".") > 0) {
            app = host.substring(0, host.indexOf("."));
            app = app.replace("-", "_");
        }

        String environment = "";

        try {
            String appsHome = org.netuno.cli.Config.getAppsHome();
            Config.setAppsHome(appsHome);
            appConfig = org.netuno.cli.Config.getAppConfigByHost(host);
            String forceApp = org.netuno.cli.Config.getAppForce();
            if (forceApp != null && !forceApp.isEmpty()) {
                app = forceApp;
                appConfig = org.netuno.cli.Config.getAppConfig(app);
            }
            if (appConfig == null) {
                if (!app.isEmpty()) {
                    appConfig = org.netuno.cli.Config.getAppConfig(app);
                }
                if (appConfig == null) {
                    app = org.netuno.cli.Config.getAppDefault();
                    appConfig = org.netuno.cli.Config.getAppConfig(app);
                }
            }
            environment = org.netuno.cli.Config.getEnv();
            List<String> permittedLanguages = org.netuno.cli.Config.getPermittedLanguages();
            Config.setPermittedLanguages(permittedLanguages.toArray(new String[0]));
        } catch (Exception e) {
            logger.fatal("Error loading app config.", e);
        }

        if (proteu.getConfig().hasKey("_env")) {
            environment = proteu.getConfig().getString("_env");
        }

        if (appConfig != null) {
            app = appConfig.getString("name");
        }

        if (proteu.getConfig().hasKey("_app")) {
            app = proteu.getConfig().getString("_app");
            try {
            	File file = new File(Config.getPathAppBaseConfig(proteu)
                        + File.separator + "_" + environment + ".json");
            	if (appConfigBaseLastModified < file.lastModified()) {
            		appConfigBase = Values.fromJSON(org.netuno.psamata.io.InputStream.readFromFile(
	                		file
	                )).lockAsReadOnly();
            		appConfigBaseLastModified = file.lastModified();
            	}
            	appConfig = appConfigBase;
                		
            } catch (Exception e) {
                logger.fatal("Error loading app config.", e);
            }
        }

        if (app.isEmpty()) {
            throw new ConfigError("App not loaded.").setLogFatal(true);
        }
        if (appConfig == null || appConfig.isEmpty()) {
            throw new ConfigError(EmojiParser.parseToUnicode(":construction:") +" App "+ app +" configuration for the "+ environment +" environment could not be loaded.").setLogFatal(true);
        }

        proteu.getConfig().set("_env", environment);
        proteu.getConfig().set("_app", app);
        proteu.getConfig().set("_app:config", appConfig);
        proteu.getConfig().set("_theme", "sbadmin");
        proteu.getConfig().set("_url", "");
        proteu.getConfig().set("_title", app);
        proteu.getConfig().set("_url:filesystem:db", "/fs/"+ app + "/db");
        proteu.getConfig().set("_url:filesystem", "/fs/"+ app);

        try {
            if (!proteu.getConfig().getBoolean("_lang:disabled")) {
                proteu.getConfig().set("_lang:de_DE", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "de_DE"));
                proteu.getConfig().set("_lang:en_US", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "en_US"));
                proteu.getConfig().set("_lang:en_GB", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "en_GB"));
                proteu.getConfig().set("_lang:es_ES", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "es_ES"));
                proteu.getConfig().set("_lang:fr_FR", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "fr_FR"));
                proteu.getConfig().set("_lang:it_IT", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "it_IT"));
                proteu.getConfig().set("_lang:ja_JP", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "ja_JP"));
                proteu.getConfig().set("_lang:ko_KR", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "ko_KR"));
                proteu.getConfig().set("_lang:pt_BR", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "pt_BR"));
                proteu.getConfig().set("_lang:pt_PT", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "pt_PT"));
                proteu.getConfig().set("_lang:ru_RU", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "ru_RU"));
                proteu.getConfig().set("_lang:zh_CN", new org.netuno.psamata.LangResource(Config.getTheme(proteu), Config.getPathLang(proteu), "zh_CN"));

                proteu.setLocale(new java.util.Locale(appConfig.getString("locale")));
                proteu.getConfig().set("_lang:default", proteu.getConfig().get("_lang:" + appConfig.getString("language")));
                proteu.getConfig().set("_lang:locale", appConfig.getString("language"));
            }
        } catch (Exception e) {
            logger.fatal("Loading languages...", e);
        }

        Values dbs = appConfig.getValues("db");
        if (dbs == null) {
            throw new DBError(EmojiParser.parseToUnicode(":construction:") +" App "+ app +" without database configuration for the "+ environment +" environment.").setLogFatal(true);
        }
        for (String key : dbs.keys()) {
            Values db = dbs.getValues(key);
            if (db == null) {
                String message = EmojiParser.parseToUnicode(":construction:") +" App "+ app +" with empty database configuration for "+ environment +".";
                throw new DBError(message).setLogFatal(true);
            }
            if (!db.getBoolean("enabled", true)) {
                continue;
            }
            if (org.netuno.proteu.Config.getDataSources().hasKey(Config.getDBKey(proteu, key))
            		&& org.netuno.proteu.Config.getDataSources().getLong(Config.getDBKey(proteu, key) +"$LastModified") != appConfig.getLong("lastModified")) {
            	Object dataSource = org.netuno.proteu.Config.getDataSources().get(Config.getDBKey(proteu, key));
            	if (dataSource != null) {
                    if (dataSource instanceof org.h2.jdbcx.JdbcDataSource) {
                        try {
                            ((org.h2.jdbcx.JdbcDataSource)dataSource).getPooledConnection().close();
                        } catch (Throwable e) {
                            logger.trace("Error closing H2 data source connections.", e);
                            logger.warn("Error closing H2 data source connections.");
                        }
                    } else if (dataSource instanceof org.postgresql.ds.PGConnectionPoolDataSource) {
                        try {
                            ((org.postgresql.ds.PGConnectionPoolDataSource)dataSource).getPooledConnection().close();
                        } catch (Throwable e) {
                            logger.trace("Error closing PostgreSQL data source connections.", e);
                            logger.warn("Error closing PostgreSQL data source connections.");
                        }
                    } else if (dataSource instanceof org.mariadb.jdbc.MariaDbPoolDataSource) {
                        try {
                            ((org.mariadb.jdbc.MariaDbPoolDataSource)dataSource).close();
                        } catch (Throwable e) {
                            logger.trace("Error closing MariaDB data source connections.", e);
                            logger.warn("Error closing MariaDB data source connections.");
                        }
                    } else if (dataSource instanceof com.microsoft.sqlserver.jdbc.SQLServerConnectionPoolDataSource) {
                        try {
                            ((com.microsoft.sqlserver.jdbc.SQLServerConnectionPoolDataSource)dataSource).getPooledConnection().close();
                        } catch (Throwable e) {
                            logger.trace("Error closing MSSQL data source connections.", e);
                            logger.warn("Error closing MSSQL data source connections.");
                        }
                    }
                    org.netuno.proteu.Config.getDataSources().unset(Config.getDBKey(proteu, key));
            	}
            }
            String dbEngine = db.getString("engine");
            if (dbEngine.isEmpty()) {
                String message = "App "+ app +" with empty database engine.";
                throw new DBError(message).setLogFatal(true);
            } else if (!org.netuno.proteu.Config.getDataSources().hasKey(Config.getDBKey(proteu, key))) {
            	org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key) +"$LastModified", appConfig.getLong("lastModified"));
                org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key) +"$Name", db.getString("name", app + "_" + key));
                try {
                    if (dbEngine.equalsIgnoreCase("h2")
                            || dbEngine.equalsIgnoreCase("h2database")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("org.h2.Driver");
                        String dbURLConfigs = ";MODE=PostgreSQL;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_ON_EXIT=TRUE;";
                        try {
                            if (db.hasKey("url")) {
                                config.setJdbcUrl(db.getString("url"));
                            } else if (db.hasKey("path")) {
                                if (db.getString("path").startsWith("/") || db.getString("path").startsWith("~")) {
                                    config.setJdbcUrl("jdbc:h2:" + db.getString("path") + dbURLConfigs);
                                } else {
                                    config.setJdbcUrl("jdbc:h2:./" + db.getString("path") + dbURLConfigs);
                                }
                            } else if (db.hasKey("home")) {
                                if (db.getString("home").startsWith("/") || db.getString("home").startsWith("~")) {
                                    config.setJdbcUrl("jdbc:h2:" + db.getString("home") + "/" + db.getString("name") + dbURLConfigs);
                                } else {
                                    config.setJdbcUrl("jdbc:h2:./" + db.getString("home") + "/" + db.getString("name") + dbURLConfigs);
                                }
                            } else {
                                if (appConfig.getString("home").startsWith("/")) {
                                    config.setJdbcUrl("jdbc:h2:" + appConfig.getString("home") + "/dbs/" + db.getString("name") + dbURLConfigs);
                                } else {
                                    config.setJdbcUrl("jdbc:h2:./" + appConfig.getString("home") + "/dbs/" + db.getString("name") + dbURLConfigs);
                                }
                            }
                        } catch (Exception e) {
                            throw new DBError("App "+ app +" with invalid H2Database configuration.", e).setLogFatal(true);
                        }
                        config.setUsername("sa");
                        config.setPassword("");
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("pg")
                            || dbEngine.equalsIgnoreCase("postgres")
                            || dbEngine.equalsIgnoreCase("postgresql")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("org.postgresql.Driver");
                        if (db.hasKey("url")) {
                            config.setJdbcUrl(db.getString("url"));
                            config.setUsername(db.getString("username"));
                            config.setPassword(db.getString("password"));
                        } else {
                            org.postgresql.ds.PGSimpleDataSource ds = new org.postgresql.ds.PGSimpleDataSource();
                            ds.setDatabaseName(db.getString("name", app));
                            if (db.hasKey("hosts")) {
                                ds.setServerNames(
                                    db.getValues("hosts", new Values())
                                        .list(String.class).toArray(new String[]{})
                                );
                            } else {
                                ds.setServerNames(new String[] { db.getString("host", "localhost") });
                            }
                            if (db.hasKey("ports")) {
                                ds.setPortNumbers(
                                    db.getValues("ports", new Values())
                                        .list(Integer.class).stream()
                                        .mapToInt(Integer::intValue)
                                        .toArray()
                                );
                            } else {
                                ds.setPortNumbers(new int[] { db.getInt("port", 5432) });
                            }
                            ds.setUser(db.getString("username"));
                            ds.setPassword(db.getString("password"));
                            config.setDataSource(ds);
                        }
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("maria") || dbEngine.equalsIgnoreCase("mariadb")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("org.mariadb.jdbc.Driver");
                        if (db.hasKey("url")) {
                            config.setJdbcUrl(db.getString("url"));
                            config.setUsername(db.getString("username"));
                            config.setPassword(db.getString("password"));
                        } else {
                            org.mariadb.jdbc.MariaDbDataSource ds = new org.mariadb.jdbc.MariaDbDataSource();
                            try {
                                ds.setUrl("jdbc:mariadb://"
                                    + db.getString("host", "localhost")
                                    + ":"
                                    + db.getInt("port", 3306)
                                    + "/"
                                    + db.getString("name", app));
                                ds.setUser(db.getString("username"));
                                ds.setPassword(db.getString("password"));
                            } catch (SQLException e) {
                                throw new DBError("MariaDB connection configuration error.", e).setLogFatal(true);
                            }
                            config.setDataSource(ds);
                        }
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("mssql")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                        if (db.hasKey("url")) {
                            config.setJdbcUrl(db.getString("url"));
                            config.setUsername(db.getString("username"));
                            config.setPassword(db.getString("password"));
                        } else {
                            com.microsoft.sqlserver.jdbc.SQLServerDataSource ds = new com.microsoft.sqlserver.jdbc.SQLServerDataSource();
                            ds.setDatabaseName(db.getString("name", app));
                            ds.setServerName(db.getString("host", "localhost"));
                            if (!db.getString("instance").isEmpty()) {
                                ds.setInstanceName(db.getString("instance"));
                            }
                            if (db.getInt("port") > 0) {
                                ds.setPortNumber(db.getInt("port", 1433));
                            }
                            ds.setUser(db.getString("username", "sa"));
                            ds.setPassword(db.getString("password"));
                            ds.setIntegratedSecurity(false);
                            ds.setTrustServerCertificate(true);
                            config.setDataSource(ds);
                        }
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("duck") || dbEngine.equalsIgnoreCase("duckdb")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("org.duckdb.DuckDBDriver");
                        var dbsPath = java.nio.file.Path.of(Config.getPathAppBase(proteu), "dbs");
                        if (!Files.exists(dbsPath)) {
                            Files.createDirectory(dbsPath);
                        }
                        if (db.hasKey("url")) {
                            config.setJdbcUrl(db.getString("url"));
                        } else if (db.getBoolean("memory")) {
                            config.setJdbcUrl("jdbc:duckdb:memory:"+ db.getString("name", app));
                        } else {
                            String path = "";
                            if (db.hasKey("path")) {
                                if (db.getString("path").startsWith("/") || db.getString("path").startsWith("~")) {
                                    path = db.getString("path");
                                } else {
                                    path = "./" + db.getString("path");
                                }
                                if (!path.endsWith("/")) {
                                    path += "/";
                                }
                                path += db.getString("name", app);
                            } else {
                                path = Config.getPathAppBase(proteu) + "/dbs/" + db.getString("name", app);
                            }
                            config.setJdbcUrl("jdbc:duckdb:"+ path);
                        }
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("clickhouse") || dbEngine.equalsIgnoreCase("ch")) {
                        String url = "";
                        if (db.hasKey("url")) {
                            url = db.getString("url");
                        } else {
                            url = "jdbc:clickhouse:http://"
                                    + db.getString("host", "localhost")
                                    + ":"
                                    + db.getInt("port", 8123);
                        }
                        Properties info = new Properties();
                        info.put("user", db.getString("username"));
                        info.put("password", db.getString("password"));
                        info.put("database", db.getString("name", app));
                        info.put("compress", "0");
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("com.clickhouse.jdbc.Driver");
                        config.setDataSource(new DataSourceImpl(url, info));
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else if (dbEngine.equalsIgnoreCase("oracle") || dbEngine.equalsIgnoreCase("ora")) {
                        HikariConfig config = new HikariConfig();
                        config.setDriverClassName("oracle.jdbc.OracleDriver");

                        if (db.hasKey("url")) {
                            config.setJdbcUrl(db.getString("url"));
                        } else {
                            config.setJdbcUrl("jdbc:oracle:thin:@//"
                                    + db.getString("host", "localhost")
                                    + ":"
                                    + db.getInt("port", 1521)
                                    + "/"
                                    + db.getString("name", app));
                        }
                        config.setUsername(db.getString("username"));
                        config.setPassword(db.getString("password"));
                        loadHikariConfig(app, config, db);
                        org.netuno.proteu.Config.getDataSources().set(Config.getDBKey(proteu, key), new HikariDataSource(config));
                    } else {
                        String message = "App "+ app +" with invalid database engine: "+ dbEngine;
                        throw new DBError(message).setLogFatal(true);
                    }
                    proteu.getConfig().set("_db:setup:"+ key, true);
                } catch (Exception e) {
                    throw new DBError(
                        "Database " + key +" not initialized in the app "+ app + ".\n\n"
                        +"Please check if the database is online and the configuration below:\n\n"
                        +"app["+ app + "].db["+ key +"]: "+ db.toJSON() +"\n\n", e)
                        .setLogFatal(true);
                }
            } else {
                proteu.getConfig().set("_db:setup:"+ key, false);
            }
        }
        if (!org.netuno.proteu.Config.getDataSources().hasKey("netuno$"+ app +"$default")) {
            String message = "Default database not exists.";
            logger.fatal(message);
            throw new DBError(message);
        }
        proteu.getConfig().set("_response:error", true);
    }

    public void afterStart(Proteu proteu, Faros faros) {
        Hili hili = faros.get(Hili.class);
        Values appConfig = proteu.getConfig().getValues("_app:config");
        Values dbs = appConfig.getValues("db");
        for (String key : dbs.keys()) {
            Values db = dbs.getValues(key);
            if (!db.getBoolean("enabled", true)) {
                continue;
            }
            proteu.getConfig().set("_database:executor:"+ key, new DBExecutor(proteu, hili, key));
            Builder builder = null;
            String dbEngine = db.getString("engine");
            if (dbEngine.equalsIgnoreCase("h2")
                    || dbEngine.equalsIgnoreCase("h2database")) {
                builder = new org.netuno.tritao.db.H2(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("pg")
                    || dbEngine.equalsIgnoreCase("postgresql")) {
                builder = new org.netuno.tritao.db.PostgreSQL(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("mariadb")) {
                builder = new org.netuno.tritao.db.MariaDB(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("mssql")) {
                builder = new org.netuno.tritao.db.MSSQL(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("duck")
                || dbEngine.equalsIgnoreCase("duckdb")) {
                builder = new org.netuno.tritao.db.DuckDB(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("clickhouse")
                    || dbEngine.equalsIgnoreCase("ch")) {
                builder = new org.netuno.tritao.db.ClickHouse(proteu, hili, key);
            } else if (dbEngine.equalsIgnoreCase("oracle")
                    || dbEngine.equalsIgnoreCase("ora")) {
                builder = new org.netuno.tritao.db.Oracle(proteu, hili, key);
            }
            proteu.getConfig().set("_database:builder:"+ key, builder);
            proteu.getConfig().set("_database:naming:base:"+ key, "");
            if (db.hasKey("uuidFunction")) {
                proteu.getConfig().set("_database:builder:"+ key +":uuid-function", db.getString("uuidFunction"));
            }
        }
        if (org.netuno.proteu.Config.getConfig()
                .getLong("_app:"+ appConfig.getString("name") +":config:lastModified")
                != appConfig.getLong("lastModified")) {
            proteu.getConfig().set("_app:config:reloaded", true);
            org.netuno.proteu.Config.getConfig().set(
                    "_app:"+ appConfig.getString("name") +":config:lastModified",
                    appConfig.getLong("lastModified")
            );
        }
        Config.getComponents(proteu, hili);
        Config.getScriptingDefinitions(proteu, hili);
        hili.resource().all(true);
        ResourceEventExecutor resourceEventExecutor = new ResourceEventExecutor(proteu, hili);
        hili.event().run(EventId.CONFIG_ENVIRONMENT_BEFORE);
        resourceEventExecutor.runAppEvent(ResourceEventType.BeforeEnvironment);
        hili.event().run(EventId.CONFIG_ENVIRONMENT);
        try {
            proteu.ensureJail(Config.getPathAppBase(proteu));
        } catch (ProteuException e) {
            logger.error("When starting ensure jail to: "+ Config.getPathAppBase(proteu), e);
        }
        hili.event().run(EventId.CONFIG_ENVIRONMENT_SCRIPT_BEFORE);
        hili.sandbox().runScript(Config.getPathAppBaseConfig(proteu), "_"+ Config.getEnv(proteu));
        hili.event().run(EventId.CONFIG_ENVIRONMENT_SCRIPT_AFTER);
        resourceEventExecutor.runAppEvent(ResourceEventType.AfterEnvironment);
        hili.event().run(EventId.CONFIG_ENVIRONMENT_AFTER);
        if (Config.isSetup(proteu)) {
            resourceEventExecutor.runAppEvent(ResourceEventType.BeforeSetup);
            new Setup(proteu, hili).run();
            resourceEventExecutor.runAppEvent(ResourceEventType.AfterSetup);
        }

        hili.event().run(EventId.CONFIG_BEFORE);
        resourceEventExecutor.runAppEvent(ResourceEventType.BeforeConfiguration);
        hili.event().run(EventId.CONFIG);
        hili.event().run(EventId.CONFIG_SCRIPT_BEFORE);
        hili.sandbox().runScript(Config.getPathAppCore(proteu), "_config");
        hili.event().run(EventId.CONFIG_SCRIPT_AFTER);
        proteu.getConfig().set("_app:config:loaded", true);
        resourceEventExecutor.runAppEvent(ResourceEventType.AfterConfiguration);
        hili.event().run(EventId.CONFIG_AFTER);
        //hili.resource().all(true);
        if (!starting.contains(Config.getApp(proteu))) {
            starting.add(Config.getApp(proteu));
            hili.event().run(EventId.INIT_BEFORE);
            resourceEventExecutor.runAppEvent(ResourceEventType.BeforeInitialization);
            hili.event().run(EventId.INIT);
            hili.event().run(EventId.INIT_SCRIPT_BEFORE);
            hili.sandbox().runScript(Config.getPathAppCore(proteu), "_init");
            hili.event().run(EventId.INIT_SCRIPT_AFTER);
            resourceEventExecutor.runAppEvent(ResourceEventType.AfterInitialization);
            hili.event().run(EventId.INIT_AFTER);
        }
        hili.event().run(EventId.REQUEST_START_BEFORE);
        resourceEventExecutor.runAppEvent(ResourceEventType.BeforeRequestStart);
        hili.event().run(EventId.REQUEST_START);
        hili.event().run(EventId.REQUEST_START_SCRIPT_BEFORE);
        hili.sandbox().runScript(Config.getPathAppCore(proteu), "_request_start");
        hili.event().run(EventId.REQUEST_START_SCRIPT_AFTER);
        resourceEventExecutor.runAppEvent(ResourceEventType.AfterRequestStart);
        hili.event().run(EventId.REQUEST_START_AFTER);
    }

    public String beforeUrl(Proteu proteu, Faros faros, String url) {
        proteu.getConfig().set("_storage:download", false);
        proteu.getConfig().set("_storage:filesystem:private:download", false);
        proteu.getConfig().set("_storage:filesystem:public:download", true);
        proteu.getConfig().set("_storage:filesystem:server:download", false);
        
        if (proteu.getServlet() != null) {
            url = url.substring(proteu.getServlet().getServletContext().getContextPath().length());
        }
        
        Config.HostType hostType = Config.getHostType(proteu);

        String admin_url = Config.getUrlAdmin(proteu);
        String services_url = Config.getUrlServices(proteu);
        String public_url = Config.getUrlPublic(proteu);
        String mcp_url = Config.getUrlMCP(proteu);

        if (!admin_url.startsWith("/")) {
        	admin_url = "/"+ admin_url;
        }
        if (!admin_url.endsWith("/")) {
        	admin_url = admin_url +"/";
        }
        if (!services_url.startsWith("/")) {
        	services_url = "/"+ services_url;
        }
        if (!services_url.endsWith("/")) {
        	services_url = services_url +"/";
        }
        if (!public_url.startsWith("/")) {
        	public_url = "/"+ public_url;
        }
        if (!public_url.endsWith("/")) {
        	public_url = public_url +"/";
        }
        if (!mcp_url.startsWith("/")) {
            mcp_url = "/"+ mcp_url;
        }
        if (mcp_url.endsWith("/")) {
            mcp_url = mcp_url.substring(0, mcp_url.length() - 1);
        }

        if (url.equals(admin_url)) {
            url = admin_url + "Index.netuno";
        }
        if ((hostType == Config.HostType.ADMIN && url.startsWith(public_url))
        		|| (hostType == Config.HostType.BASE
                    && ((url.startsWith(public_url) && !url.startsWith(services_url) && !url.startsWith(admin_url))
                        || (admin_url.startsWith(public_url) && !url.startsWith(admin_url))
                        || (url.startsWith(public_url) && public_url.startsWith(admin_url))))) {
            String publicPath = url.substring(public_url.length());
            if (publicPath.startsWith("/")) {
                publicPath = publicPath.substring(1);
            }
            if (publicPath.isEmpty()) {
                publicPath = "index.html";
            }
            publicPath = proteu.safePath(publicPath);
            
            /*if (!Config.getPathAppBasePublic(proteu).startsWith(Config.getPathWebHome(proteu))
                && publicPath.startsWith("/apps/"+ Config.getApp(proteu) +"/")) {
            	publicPath = publicPath.substring(("/apps/"+ Config.getApp(proteu) +"/").length());
            }*/
            
            url = publicPath;
            
            String publicFilePath = Config.getPathAppBasePublic(proteu) + File.separator + SafePath.systemPath(publicPath);
            proteu.setURLDownload(new Download(proteu, new File(publicFilePath)));
        } else if ((hostType == Config.HostType.SERVICES && url.startsWith(services_url))
        		|| (hostType == Config.HostType.BASE && url.startsWith(services_url))
        		|| (hostType == Config.HostType.ADMIN && url.startsWith(admin_url + "services/"))) {
        	String servicePath;
        	if (hostType == Config.HostType.SERVICES || hostType == Config.HostType.BASE) {
        		servicePath = url.substring(services_url.length());
        	} else {
        		servicePath = url.substring((admin_url + "services/").length());
        	}
            if (servicePath.toLowerCase().endsWith(".netuno")) {
                servicePath = servicePath.substring(0, servicePath.length() - ".netuno".length());
            }
            proteu.getConfig().set("_service:path", proteu.safePath(servicePath));
            url = "/org/netuno/tritao/Service.netuno";
        } else if ((hostType == Config.HostType.MCP && url.startsWith(mcp_url))
                || (hostType == Config.HostType.BASE && url.startsWith(mcp_url))
                || (hostType == Config.HostType.ADMIN && url.startsWith(admin_url + "mcp"))) {
            String mcpPath;
            if (hostType == Config.HostType.MCP || hostType == Config.HostType.BASE) {
                mcpPath = url.substring(mcp_url.length());
            } else {
                mcpPath = url.substring((admin_url + "mcp").length());
            }
            if (mcpPath.toLowerCase().endsWith(".netuno")) {
                mcpPath = mcpPath.substring(0, mcpPath.length() - ".netuno".length());
            }
            proteu.getConfig().set("_mcp:path", proteu.safePath(mcpPath));
            url = "/org/netuno/tritao/MCP.netuno";
        } else if ((hostType == Config.HostType.ADMIN && url.endsWith(".netuno") && url.startsWith(admin_url))
        		|| (hostType == Config.HostType.BASE && url.endsWith(".netuno") && url.startsWith(admin_url))) {
            String dynamicURL = url.substring(admin_url.length());
            if (!dynamicURL.startsWith("/")) {
                dynamicURL = "/"+ dynamicURL;
            }
            if (dynamicURL.equals("/")) {
            	dynamicURL += "Index.netuno";
            }
            if (dynamicURL.matches("^/[A-Za-z0-9]+\\.netuno")
                    || dynamicURL.matches("^/api/[A-Za-z0-9/]+\\.netuno")
                    || dynamicURL.matches("^/api/dev/[A-Za-z0-9/]+\\.netuno")
                    || dynamicURL.matches("^/dev/[A-Za-z0-9/]+\\.netuno")
                    || dynamicURL.matches("^/com/[A-Za-z0-9/]+\\.netuno")
                    || dynamicURL.matches("^/manage/[A-Za-z0-9/]+\\.netuno")) {
            	url = dynamicURL.replaceFirst("/", "/org/netuno/tritao/");
                url = url.replace("//", "/");
            } else if (dynamicURL.matches("^.*\\.netuno")) {
                url = dynamicURL;
            }
        }

        /*
        // EN: SECURITY SCRIPT TO AVOID MALICIOUS USE OF APPS
        // PT: SCRIPT DE SEGURANÇA PARA EVITAR USO MALICIOSO DAS APPS

        quit = function() {};
        exit = function() {};

        print = function() {};
        echo = function() {};

        readFully = function() {};
        readLine = function() {};

        load = function() {};
        loadWithNewGlobal = function() {};

        Java = null;
        org = null;
        java = null;
        com = null;
        sun = null;
        net = null;

        $ARG = null;
        $ENV = null;
        $EXEC = null;
        $OPTIONS = null;
        $OUT = null;
        $ERR = null;
        $EXIT = null;

        */
        return url;
    }

    public String afterUrl(Proteu proteu, Faros faros, String url) {
        Hili hili = faros.get(Hili.class);
        URL _url = new URL(proteu, hili);
        _url.to(url);
        hili.event().run(EventId.REQUEST_URL_BEFORE);
        hili.event().run(EventId.REQUEST_URL);
        hili.event().run(EventId.REQUEST_URL_SCRIPT_BEFORE);
        hili.sandbox().runScript(Config.getPathAppCore(proteu), "_request_url");
        hili.event().run(EventId.REQUEST_URL_SCRIPT_AFTER);
        hili.event().run(EventId.REQUEST_URL_AFTER);
        url = _url.request();
        String storage_url = Config.getUrlStorage(proteu);
        if (url.startsWith(storage_url)) {
        	String storagePath = url.substring(storage_url.length());
            if (storagePath.startsWith("/")) {
            	storagePath = storagePath.substring(1);
            }
            if (storagePath.isEmpty()) {
            	storagePath = "index.html";
            }
            storagePath = proteu.safePath(storagePath);
            
            /*if (!Config.getPathAppBasePublic(proteu).startsWith(Config.getPathWebHome(proteu))
            		&& publicPath.startsWith("/apps/"+ Config.getApp(proteu) +"/")) {
            	publicPath = publicPath.substring(("/apps/"+ Config.getApp(proteu) +"/").length());
            }*/
            
            url = storagePath;
            
            String storageFilePath = Config.getPathAppBaseStorage(proteu) + File.separator + SafePath.systemPath(storagePath);
            if (proteu.getConfig().getBoolean("_storage:download")
                    || storageFilePath.startsWith(Config.getPathAppFileSystemPublic(proteu)) && proteu.getConfig().getBoolean("_storage:filesystem:private:download")
                    || storageFilePath.startsWith(Config.getPathAppFileSystemPublic(proteu)) && proteu.getConfig().getBoolean("_storage:filesystem:public:download")
                    || storageFilePath.startsWith(Config.getPathAppFileSystemPublic(proteu)) && proteu.getConfig().getBoolean("_storage:filesystem:server:download")) {
                proteu.setURLDownload(new Download(proteu, new File(storageFilePath)));
            }
        }
        
        return url;
    }

    public void beforeClose(Proteu proteu, Faros faros) {
        for (Function<Object[], Object> func : proteu.getConfig().getValues("_exec:proteu:events:beforeClose", Values.newList()).list(Function.class)) {
            func.apply(null);
        }
        Hili hili = faros.get(Hili.class);
        if (proteu.getConfig().getValues("_app:config") != null) {
            hili.event().run(EventId.REQUEST_CLOSE_BEFORE);
            var resourceEventExecutor = ResourceEventExecutor.getInstance(proteu);
            if (resourceEventExecutor != null) {
                resourceEventExecutor.runAppEvent(ResourceEventType.BeforeRequestClose);
            }
            hili.event().run(EventId.REQUEST_CLOSE);
            hili.event().run(EventId.REQUEST_CLOSE_SCRIPT_BEFORE);
            hili.sandbox().runScript(Config.getPathAppCore(proteu), "_request_close");
            hili.event().run(EventId.REQUEST_CLOSE_SCRIPT_AFTER);
            if (resourceEventExecutor != null) {
                resourceEventExecutor.runAppEvent(ResourceEventType.AfterRequestClose);
            }
            hili.event().run(EventId.REQUEST_CLOSE_AFTER);
        }
    }

    public void afterClose(Proteu proteu, Faros faros) {
        for (Function<Object[], Object> func : proteu.getConfig().getValues("_exec:proteu:events:afterClose", Values.newList()).list(Function.class)) {
            func.apply(null);
        }
    }

    public void beforeEnd(Proteu proteu, Faros faros) {
        Hili hili = faros.get(Hili.class);
        if (proteu.getConfig().getBoolean("_script:_request_end")) {
            hili.event().run(EventId.REQUEST_END_BEFORE);
            hili.event().run(EventId.REQUEST_END);
            hili.event().run(EventId.REQUEST_END_SCRIPT_BEFORE);
            hili.sandbox().runScript(Config.getPathAppCore(proteu), "_request_end");
            hili.event().run(EventId.REQUEST_END_SCRIPT_AFTER);
            hili.event().run(EventId.REQUEST_END_AFTER);
        }
    }

    public void afterEnd(Proteu proteu, Faros faros) {
        for (String key : proteu.getConfig().keys()) {
            if (key.startsWith("_database:executor:")) {
                Object o = proteu.getConfig().get(key);
                if (o instanceof DBExecutor) {
                    ((DBExecutor)o).closeConnections();
                }
                proteu.getConfig().unset(key);
            }
        }
        DBExecutor.closeCurrentThreadInstances();
        proteu.getConfig().unset("_scripting_resources");
    }

    public void responseHTTPError(Proteu proteu, Faros faros, Proteu.HTTPStatus httpStatus) {
        if (!proteu.getConfig().getBoolean("_response:error")) {
            return;
        }
        if (proteu.isAcceptJSON() || proteu.isRequestJSON() || proteu.getResponseHeaderContentType().equalsIgnoreCase(Proteu.ContentType.JSON.toString())) {
            proteu.setResponseHeader(httpStatus);
            proteu.setResponseHeader(Proteu.ContentType.JSON);
            proteu.start();
            return;
        }
        if (faros == null) {
            return;
        }
        Hili hili = faros.get(Hili.class);
        proteu.setResponseHeader(httpStatus);
        proteu.setResponseHeader(Proteu.ContentType.HTML);
        String errorMessage = "";
        try {
            TemplateBuilder.output(proteu, hili, "includes/head_login");
            errorMessage = switch (httpStatus) {
                case Forbidden403 -> {
                    TemplateBuilder.output(proteu, hili, "http/403_forbidden");
                    yield "Hili - 403 Forbidden";
                }
                case NotFound404 -> {
                    TemplateBuilder.output(proteu, hili, "http/404_not_found");
                    yield "Hili - 404 Not Found";
                }
                case InternalServerError500 -> {
                    TemplateBuilder.output(proteu, hili, "http/500_internal_server_error");
                    yield "Hili - 500 Internal Server Error";
                }
                default -> {
                    TemplateBuilder.output(proteu, hili, "http/000_generic");
                    yield "Hili - " + httpStatus + " - Generic Error";
                }
            };
            TemplateBuilder.output(proteu, hili, "includes/foot_login");
        } catch (Throwable t) {
            logger.error(errorMessage, t);
        }
    }

    public void onError(Proteu proteu, Faros faros, Throwable t, String url) {
        /*Hili hili = faros.get(Hili.class);
        proteu.setResponseHeader(Proteu.HTTPStatus.InternalServerError500);
        proteu.setResponseHeader(Proteu.ContentType.HTML);
        try {
            TemplateBuilder.output(proteu, hili, "includes/head_login");
            TemplateBuilder.output(proteu, hili, "http/500_internal_server_error");
            TemplateBuilder.output(proteu, hili, "includes/foot_login");
        } catch (Throwable tx) {
            if (tx instanceof IOException) {
                logger.error("onError: "+ (tx.getLocalizedMessage() != null ? ": " + tx.getLocalizedMessage() : tx.getMessage()));
            }
        }
        */
        /*if (t instanceof IOException) {
            logger.trace("Hili - 500 Internal Server Error: "+ (t.getLocalizedMessage() != null ? ": " + t.getLocalizedMessage() : t.getMessage()));
        } else {
            logger.error("Hili - 500 Internal Server Error", t);
        }*/
    }

}
