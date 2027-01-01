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

package org.netuno.cli;

import org.netuno.cli.app.*;
import org.netuno.cli.setup.GraalVMSetup;
import org.netuno.cli.utils.ConfigScript;
import org.netuno.cli.utils.Terminal;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.OutputStream;
import picocli.CommandLine;

import java.io.File;
import java.util.Scanner;

/**
 * Create the applications.
 * 
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@CommandLine.Command(name = "app", helpCommand = true, description = "Create or rebuild an application")
public class App implements MainArg {

    @CommandLine.Option(names = { "-n", "name" }, paramLabel = "demo", description = "Create or rebuild all default files and folders to an application.")
    protected String name = "";

    @CommandLine.Option(names = { "-e", "engine" }, paramLabel = "pg", description = "Set your database engine: h2, pg, maria, mssql, oracle, duck, ch...")
    protected String dbEngine = "";

    @CommandLine.Option(names = { "-h", "host" }, paramLabel = "localhost", description = "Set your database host name")
    protected String dbHost = "";

    @CommandLine.Option(names = { "-P", "port" }, paramLabel = "5432", description = "Set your database port number.")
    protected String dbPort = "";

    @CommandLine.Option(names = { "-d", "database" }, paramLabel = "db_name", description = "Set your database name")
    protected String dbName = "";

    @CommandLine.Option(names = { "-u", "username" }, paramLabel = "root", description = "Set your database user name")
    protected String dbUsername = "";

    @CommandLine.Option(names = { "-p", "password" }, paramLabel = "******", description = "Set your database password")
    protected String dbPassword = "";

    @CommandLine.Option(names = { "-l", "language" }, paramLabel = "pt_PT", description = "Set the application language")
    protected String language = "";

    @CommandLine.Option(names = { "-L", "locale" }, paramLabel = "pt_PT", description = "Set the application locale")
    protected String locale = "";

    @CommandLine.Option(names = { "-S", "silent" }, paramLabel = "Avoid inputs", description = "Without inputs and confirmations.")
    protected boolean silent = false;

    @CommandLine.Option(names = { "-r", "reconfig" }, paramLabel = "Reconfigure the App", description = "Configure the app with the default configuration.")
    protected boolean reconfig = false;

    @CommandLine.Option(names = { "-g", "github" }, paramLabel = "GitHub App Install", description = "Install application from a GitHub repository.")
    protected String github = "";

    @CommandLine.Option(names = { "home" }, paramLabel = "home", description = "Change the default home folder.")
    protected String home = Config.getHome();

    @CommandLine.Option(names = { "apps" }, paramLabel = "apps", description = "Change the default apps home folder.")
    protected String appsHome = Config.getAppsHome();

    @CommandLine.Option(names = { "core" }, paramLabel = "core", description = "Change the default core home folder.")
    protected String coreHome = Config.getCoreHome();

    @CommandLine.Option(names = { "logs" }, paramLabel = "logs", description = "Change the default logs folder.")
    protected String logsHome = Config.getLogsHome();

    @CommandLine.Option(names = { "config" }, paramLabel = "config", description = "Configuration script name.")
    protected String configScriptName = Config.getConfigScriptName();

    public void run() throws Exception {
        Config.setConfigScriptName(configScriptName);
        Config.setHome(home);
        Config.setAppsHome(appsHome);
        Config.setCoreHome(coreHome);
        Config.setLogsHome(logsHome);

        GraalVMSetup.checkAndSetup();
        if (!ConfigScript.run()) {
            return;
        }

        System.err.println();
        System.err.println();
        if (reconfig) {
            AppInstall.config(name);
            System.exit(0);
        }
        if (!github.isEmpty()) {
            AppInstall.fromGitHub(github);
            System.exit(0);
        }
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                if (name.length() == 0) {
                    System.out.print(Terminal.render("@|yellow App name:|@ "));
                    name = scanner.nextLine();
                }
                name = name.toLowerCase();
                if (checkAppName(name)) {
                    break;
                } else {
                    name = "";
                    System.err.println(Terminal.render("@|red Invalid application name.|@"));
                }
            }
            while (true) {
                if (dbEngine.length() == 0) {
                    System.out.println();
                    System.out.println(Terminal.render("@|yellow Type of databases available:|@ "));
                    System.out.println(Terminal.render("\t@|green 1|@ - H2 Database (only for Test or Development)"));
                    System.out.println(Terminal.render("\t@|green 2|@ - PostgreSQL"));
                    System.out.println(Terminal.render("\t@|green 3|@ - MariaDB"));
                    System.out.println(Terminal.render("\t@|green 4|@ - Microsoft SQL Server"));
                    System.out.println(Terminal.render("\t@|green 5|@ - Oracle (23ai or later)"));
                    System.out.println(Terminal.render("\t@|green 6|@ - DuckDB"));
                    System.out.println(Terminal.render("\t@|green 7|@ - ClickHouse"));
                    System.out.print(Terminal.render("@|yellow Choose your database:|@ @|cyan [1]|@ "));
                    String option = scanner.nextLine();
                    if (option.isEmpty() || option.equals("1")) {
                        dbEngine = "h2";
                    } else if (option.equals("2")) {
                        dbEngine = "pg";
                    } else if (option.equals("3")) {
                        dbEngine = "maria";
                    } else if (option.equals("4")) {
                        dbEngine = "mssql";
                    } else if (option.equals("5")) {
                        dbEngine = "oracle";
                    } else if (option.equals("6")) {
                        dbEngine = "duck";
                    } else if (option.equals("7")) {
                        dbEngine = "ch";
                    }
                }
                if (!dbEngine.isEmpty()) {
                    break;
                } else {
                    dbEngine = "";
                    System.err.println(Terminal.render("@|red Invalid database engine.|@"));
                }
            }
            if (!dbEngine.equals("h2") && !dbEngine.equals("duck")) {
                while (true) {
                    if (dbHost.length() == 0) {
                        System.out.println();
                        System.out.print(Terminal.render("@|yellow Database host name or ip:|@ @|cyan [localhost]|@ "));
                        dbHost = scanner.nextLine();
                        if (dbHost.isEmpty()) {
                            dbHost = "localhost";
                        }
                    }
                    if (dbPort.length() == 0) {
                        System.out.println();
                        System.out.print(Terminal.render("@|yellow Database host port number:|@ @|cyan ["+
                                (dbEngine.equals("pg") ? "5432" :
                                        dbEngine.equals("mariadb") ? "3306" :
                                                dbEngine.equals("mssql") ? "1433" :
                                                        dbEngine.equals("oracle") ? "1521" :
                                                                dbEngine.equals("ch") ? "8123" : "")
                                +"]|@ "));
                        dbPort = scanner.nextLine();
                        if (dbPort.isEmpty()) {
                            if (dbEngine.equals("pg")) {
                                dbPort = "5432";
                            } else if (dbEngine.equals("mariadb")) {
                                dbPort = "3306";
                            } else if (dbEngine.equals("mssql")) {
                                dbPort = "1433";
                            } else if (dbEngine.equals("oracle")) {
                                dbPort = "1521";
                            } else if (dbEngine.equals("ch")) {
                                dbPort = "8123";
                            }
                        }
                    }
                    if (dbPort.matches("^[0-9]+$")) {
                        break;
                    } else {
                        dbPort = "";
                        System.err.println(Terminal.render("@|red Invalid port number.|@"));
                    }
                }
            }
            while (true) {
                if (dbName.length() == 0) {
                    System.out.println();
                    System.out.print(Terminal.render("@|yellow Database name:|@ @|cyan ["+ name +"]|@ "));
                    dbName = scanner.nextLine();
                    if (dbName.isEmpty()) {
                        dbName = name;
                    }
                }
                dbName = dbName.toLowerCase();
                if (checkAppName(dbName)) {
                    break;
                } else {
                    dbName = "";
                    System.err.println(Terminal.render("@|red Invalid database name.|@"));
                }
            }
            if (dbEngine.equalsIgnoreCase("pg")) {
                System.out.println();
                System.out.println("When using PostgreSQL, execute this command in your database before starting the Netuno Server:");
                System.out.println();
                System.out.println(Terminal.render("@|yellow CREATE EXTENSION IF NOT EXISTS \"uuid-ossp\";|@"));
                System.out.println();
            }
            if (dbEngine.equalsIgnoreCase("oracle")) {
                System.out.println();
                System.out.println("When using Oracle the database name is the service name (e.g. FREEPDB1) and the user schema will hold the Netuno tables.");
                System.out.println();
            }
            if (dbEngine.equalsIgnoreCase("ch")) {
                System.out.println();
                System.out.println("When using ClickHouse, the server must be configured with Keeper.");
                System.out.println();
            }
            if (!dbEngine.equals("h2") && !dbEngine.equals("duck")) {
                if (dbUsername.length() == 0 && silent == false) {
                    System.out.println();
                    System.out.print(Terminal.render("@|yellow Database user name:|@ @|cyan ["+ name +"]|@ "));
                    dbUsername = scanner.nextLine();
                    if (dbUsername.isEmpty()) {
                        dbUsername = name;
                    }
                }
                if (dbPassword.length() == 0 && silent == false) {
                    System.out.println();
                    System.out.print(Terminal.render("@|yellow Database password:|@ "));
                    dbPassword = scanner.nextLine();
                    System.out.println();
                }
            }

            while (true) {
                if (language.length() == 0) {
                    System.out.println();
                    System.out.println(Terminal.render("@|yellow Languages available:|@ "));
                    System.out.println(Terminal.render("\t@|green BR|@ - Brazilian Portuguese (pt_BR)"));
                    System.out.println(Terminal.render("\t@|green CN|@ - Chinese (zh_CN)"));
                    System.out.println(Terminal.render("\t@|green DE|@ - German (de_DE)"));
                    System.out.println(Terminal.render("\t@|green ES|@ - Spanish (es_ES)"));
                    System.out.println(Terminal.render("\t@|green FR|@ - French (fr_FR)"));
                    System.out.println(Terminal.render("\t@|green GB|@ - British English (en_GB)"));
                    System.out.println(Terminal.render("\t@|green IT|@ - Italian (it_IT)"));
                    System.out.println(Terminal.render("\t@|green JP|@ - Japanese (ja_JP)"));
                    System.out.println(Terminal.render("\t@|green KR|@ - Korean (ko_KR)"));
                    System.out.println(Terminal.render("\t@|green PT|@ - Portuguese (pt_PT)"));
                    System.out.println(Terminal.render("\t@|green RU|@ - Russian (ru_RU)"));
                    System.out.println(Terminal.render("\t@|green US|@ - American English (en_US)"));
                    System.out.print(Terminal.render("@|yellow Choose your language:|@ @|cyan [GB]|@ "));
                    String option = scanner.nextLine();
                    if (option.equalsIgnoreCase("BR")) {
                        language = "pt_BR";
                    } else if (option.equalsIgnoreCase("CN")) {
                        language = "zh_CN";
                    } else if (option.equalsIgnoreCase("DE")) {
                        language = "de_DE";
                    } else if (option.equalsIgnoreCase("ES")) {
                        language = "es_ES";
                    } else if (option.equalsIgnoreCase("FR")) {
                        language = "fr_FR";
                    } else if (option.isEmpty() || option.equalsIgnoreCase("GB")) {
                        language = "en_GB";
                    } else if (option.equalsIgnoreCase("IT")) {
                        language = "it_IT";
                    } else if (option.equalsIgnoreCase("JP")) {
                        language = "ja_JP";
                    } else if (option.equalsIgnoreCase("KR")) {
                        language = "ko_KR";
                    } else if (option.equalsIgnoreCase("PT")) {
                        language = "pt_PT";
                    } else if (option.equalsIgnoreCase("RU")) {
                        language = "ru_RU";
                    } else if (option.equalsIgnoreCase("US")) {
                        language = "en_US";
                    }
                }
                if (language.equals("pt_BR")
                        || language.equals("zh_CN")
                        || language.equals("de_DE")
                        || language.equals("es_ES")
                        || language.equals("fr_FR")
                        || language.equals("en_GB")
                        || language.equals("it_IT")
                        || language.equals("ja_JP")
                        || language.equals("ko_KR")
                        || language.equals("pt_PT")
                        || language.equals("ru_RU")
                        || language.equals("en_US")) {
                    break;
                } else {
                    language = "";
                    System.err.println(Terminal.render("@|red Invalid application language.|@"));
                }
            }

            while (true) {
                if (locale.length() == 0) {
                    System.out.println();
                    System.out.println(Terminal.render("@|yellow Locale available:|@ "));
                    System.out.println(Terminal.render("\t@|green BR|@ - Brazil (pt_BR)"));
                    System.out.println(Terminal.render("\t@|green CN|@ - China (zh_CN)"));
                    System.out.println(Terminal.render("\t@|green DE|@ - Germany (de_DE)"));
                    System.out.println(Terminal.render("\t@|green ES|@ - Spanish (es_ES)"));
                    System.out.println(Terminal.render("\t@|green FR|@ - French (fr_FR)"));
                    System.out.println(Terminal.render("\t@|green GB|@ - Great Britain (en_GB)"));
                    System.out.println(Terminal.render("\t@|green IT|@ - Italy (it_IT)"));
                    System.out.println(Terminal.render("\t@|green JP|@ - Japan (ja_JP)"));
                    System.out.println(Terminal.render("\t@|green KR|@ - Korea (ko_KR)"));
                    System.out.println(Terminal.render("\t@|green PT|@ - Portugal (pt_PT)"));
                    System.out.println(Terminal.render("\t@|green RU|@ - Russian (ru_RU)"));
                    System.out.println(Terminal.render("\t@|green US|@ - United States (en_US)"));

                    System.out.print(Terminal.render("@|yellow Choose your language:|@ @|cyan ["+ language.substring(3) +"]|@ "));
                    String option = scanner.nextLine();
                    if (option.equalsIgnoreCase("BR") ||
                            (option.isEmpty() && language.equalsIgnoreCase("pt_BR"))) {
                        locale = "pt_BR";
                    } else if (option.equalsIgnoreCase("CN") ||
                            (option.isEmpty() && language.equalsIgnoreCase("zh_CN"))) {
                        locale = "zh_CN";
                    } else if (option.equalsIgnoreCase("DE") ||
                            (option.isEmpty() && language.equalsIgnoreCase("de_DE"))) {
                        locale = "de_DE";
                    } else if (option.equalsIgnoreCase("ES") ||
                            (option.isEmpty() && language.equalsIgnoreCase("es_ES"))) {
                        locale = "es_ES";
                    } else if (option.equalsIgnoreCase("FR") ||
                            (option.isEmpty() && language.equalsIgnoreCase("fr_FR"))) {
                        locale = "fr_FR";
                    } else if (option.equalsIgnoreCase("GB") ||
                            (option.isEmpty() && language.equalsIgnoreCase("en_GB"))) {
                        locale = "en_GB";
                    } else if (option.equalsIgnoreCase("IT") ||
                            (option.isEmpty() && language.equalsIgnoreCase("it_IT"))) {
                        locale = "it_IT";
                    } else if (option.equalsIgnoreCase("JP") ||
                            (option.isEmpty() && language.equalsIgnoreCase("ja_JP"))) {
                        locale = "ja_JP";
                    } else if (option.equalsIgnoreCase("KR") ||
                            (option.isEmpty() && language.equalsIgnoreCase("ko_KR"))) {
                        locale = "ko_KR";
                    } else if (option.equalsIgnoreCase("PT") ||
                            (option.isEmpty() && language.equalsIgnoreCase("pt_PT"))) {
                        locale = "pt_PT";
                    } else if (option.equalsIgnoreCase("RU") ||
                            (option.isEmpty() && language.equalsIgnoreCase("ru_RU"))) {
                        locale = "ru_RU";
                    } else if (option.equalsIgnoreCase("US") ||
                            (option.isEmpty() && language.equalsIgnoreCase("en_US"))) {
                        locale = "en_US";
                    }
                }
                if (locale.equals("pt_BR")
                        || locale.equals("zh_CN")
                        || locale.equals("de_DE")
                        || locale.equals("es_ES")
                        || locale.equals("fr_FR")
                        || locale.equals("en_GB")
                        || locale.equals("it_IT")
                        || locale.equals("ja_JP")
                        || locale.equals("ko_KR")
                        || locale.equals("pt_PT")
                        || locale.equals("ru_RU")
                        || locale.equals("en_US")) {
                    break;
                } else {
                    locale = "";
                    System.err.println(Terminal.render("@|red Invalid application locale.|@"));
                }
            }
        }

        String website = "";
        /*while (true) {
            if (website.length() == 0) {
                System.out.println();
                System.out.println(OS.consoleOutput("@|yellow Will have a website:|@ "));
                System.out.println(OS.consoleOutput("\t@|green Yy|@ - Yes"));
                System.out.println(OS.consoleOutput("\t@|green Nn|@ - No"));
                System.out.print(OS.consoleOutput("@|yellow Choose if a website is needed:|@ @|cyan [N]|@ "));
                Scanner scanner = new Scanner(System.in);
                String option = scanner.nextLine();
                if (option.isEmpty() || option.equalsIgnoreCase("N")) {
                    website = "N";
                } else if (option.equalsIgnoreCase("Y")) {
                    website = "Y";
                }
            }
            if (website.equals("yarn")
                    || website.equals("npm")) {
                break;
            } else {
                website = "";
                System.err.println(OS.consoleOutput("@|red Only Y for yes or N for no.|@"));
            }
        }*/

        System.out.println();

        String appPath = AppFS.getPath(name);

        AppFS.makeDirs(name, true);

        String serverCoreConfig = AppPath.resourceContent(AppPath.SERVER_CORE, "_config.js");
        
        AppPath.appFile(appPath, AppPath.SERVER_CORE, "_config.js", serverCoreConfig);

        AppPath.copyApp(appPath, AppPath.CONFIG, "README.md");
        AppPath.copyApp(appPath, AppPath.CONFIG, "_development.js");
        AppPath.copyApp(appPath, AppPath.CONFIG, "_production.js");
        AppPath.copyApp(appPath, AppPath.CONFIG, "icon.png");

        AppPath.copyApp(appPath, AppPath.PUBLIC, "README.md");
        AppPath.copyApp(appPath, AppPath.PUBLIC_IMAGES, "logo.png");
        AppPath.copyApp(appPath, AppPath.PUBLIC_IMAGES, "logo-main.png");
        AppPath.copyApp(appPath, AppPath.PUBLIC_IMAGES, "logo-dev.png");
        AppPath.copyApp(appPath, AppPath.PUBLIC_IMAGES, "icon.png");
        AppPath.copyApp(appPath, AppPath.PUBLIC_SCRIPTS, "ui.js");
        AppPath.copyApp(appPath, AppPath.PUBLIC_SCRIPTS, "ui.js.map");
        AppPath.copyApp(appPath, AppPath.PUBLIC_STYLES, "main.css");
        AppPath.copyApp(appPath, AppPath.PUBLIC_STYLES, "ui.css");

        AppPath.copyApp(appPath, AppPath.SERVER, "README.md");
        AppPath.copyApp(appPath, AppPath.SERVER, "package.json");
        AppPath.copyApp(appPath, AppPath.SERVER, "tsconfig.json");

        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "README.md");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_config.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_init.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_request_close.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_request_end.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_request_error.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_request_start.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_request_url.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_service_config.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_service_end.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_service_error.js");
        AppPath.copyApp(appPath, AppPath.SERVER_CORE, "_service_start.js");

        AppPath.copyApp(appPath, AppPath.SERVER_SERVICES, "README.md");

        AppPath.copyApp(appPath, AppPath.SERVER_SETUP, "README.md");
        AppPath.copyApp(appPath, AppPath.SERVER_SETUP, "_start.js");
        AppPath.copyApp(appPath, AppPath.SERVER_SETUP, "_cleanup.js");
        AppPath.copyApp(appPath, AppPath.SERVER_SETUP, "_end.js");

        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "README.md");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "dashboard.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "scripts.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "scripts_dev.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "scripts_login.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "styles.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "styles_dev.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES, "styles_login.html");
        AppPath.copyApp(appPath, AppPath.SERVER_TEMPLATES_DEV, "dashboard.html");

        AppPath.copyApp(appPath, AppPath.STORAGE, "README.md");
        AppPath.copyApp(appPath, AppPath.STORAGE_FILESYSTEM_PRIVATE, "info.txt");
        AppPath.copyApp(appPath, AppPath.STORAGE_FILESYSTEM_PUBLIC, "info.txt");
        AppPath.copyApp(appPath, AppPath.STORAGE_FILESYSTEM_SERVER, "info.txt");

        AppPath.copyApp(appPath, AppPath.UI_SRC_CONTAINERS_DASHBOARDCONTAINER, "index.jsx");
        AppPath.copyApp(appPath, AppPath.UI_SRC_CONTAINERS_DASHBOARDCONTAINER, "index.less");
        AppPath.copyApp(appPath, AppPath.UI_SRC_COMPONENTS_MYBUTTON, "index.jsx");
        AppPath.copyApp(appPath, AppPath.UI_SRC_STYLES, "main.less");

        AppPath.copyApp(appPath, AppPath.UI_SRC, "index.jsx");

        AppPath.copyApp(appPath, AppPath.UI, "_.gitignore");
        AppPath.copyApp(appPath, AppPath.UI, "index.html");
        AppPath.copyApp(appPath, AppPath.UI, "package.json");
        AppPath.copyApp(appPath, AppPath.UI, "README.md");
        AppPath.copyApp(appPath, AppPath.UI, "vite.config.js");

        AppPath.copyApp(appPath, null, "_.gitignore");
        AppPath.copyApp(appPath, null, ".editorconfig");
        AppPath.copyApp(appPath, null, "AGENTS.md");

        Values configJSON = new Values();
        configJSON.set("name", name);
        configJSON.set("language", language);
        configJSON.set("locale", locale);

        configJSON.set("settings",
                new Values()
                        .set("public", new Values().forceMap())
        );

        configJSON.set("db", new Values()
                .set("default", new Values()
                                .set("engine", dbEngine)
                                .set("host", dbHost)
                                .set("port", dbPort)
                                .set("name", dbName)
                                .set("username", dbEngine.equals("h2") ? "sa" : dbUsername)
                                .set("password", dbPassword)
                )
        );

        configJSON.set("cron", new Values()
                .set("jobs", new Values().forceList())
        );

        configJSON.set("smtp", new Values());

        configJSON.set("remote", new Values());

        configJSON.set("setup", new Values()
                .set("enabled", true)
                .set("schema", new Values()
                        .set("auto_create", true)
                        .set("execution", true)
                ).set("scripts", new Values()
                        .set("execution", true)
                )
        );
        
        OutputStream.writeToFile(configJSON.toJSON(2), AppPath.app(appPath, AppPath.CONFIG) + File.separator + "_production.json", false);
        
        Values commands = new Values().add(
                new Values()
                    .set("enabled", false)
                    .set("path", AppPath.UI.toString())
                    //.set("env", new Values().add("PORT=9001"))
                    .set("command", "bun run watch")
                    .set("install", "bun install")
        );
        if (website.equals("Y")) {
            commands.add(
                    new Values()
                        .set("enabled", true)
                        .set("path", AppPath.WEBSITE.toString())
                        //.set("env", new Values().add("PORT=9002"))
                        .set("command", "bun run start")
                        .set("install", "bun install")
            );
        }
        configJSON.set("commands", commands);
        
        Values cors = new Values().add(
                new Values()
                    .set("enabled", true)
                    .set("origins", new Values().add("*"))
        );
        configJSON.set("cors", cors);
        
        /*configJSON.set("jwt", new Values()
                .set("enabled", false)
                .set("secret", "")
                .set("secret", 60)
                .set("algorithm", "HS512")
        );*/

        OutputStream.writeToFile(configJSON.toJSON(2), AppPath.app(appPath, AppPath.CONFIG) + File.separator + "_development.json", false);
        
        System.out.println();

        AppCreated.printSuccess(name);

        System.exit(0);
    }

    public static void setup() {
        for (String appName : Config.getAppConfig().keys()) {
        	AppFS.makeDirs(appName);
        }
    }

    public static boolean checkAppName(String name) {
        return name.matches("^"+ AppConstants.APP_NAME_REGEX + "$");
    }
    
    public static String getURL(String appName, String url) {
        if (!url.isEmpty()) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                if (!url.startsWith("/")) {
                    url = "/"+ url;
                }
                url = "http://"+ appName.replace("_", "-") + ".local.netu.no:"+ Config.getPort() + url;
            }
        }
        return url;
    }
}
