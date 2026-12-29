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

import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.File;
import org.netuno.psamata.io.SafePath;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * Application - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "app")
@LibraryDoc(
        title = "App",
        introduction = "General application parameters."
)
public class App extends ResourceBase {
    /*@FieldDoc(translations = {
            @FieldTranslationDoc(
                    language=LanguageDoc.PT,
                    description = "Configuração gerais da aplicação.",
                    howToUse = { }
            )
    })*/
    public Values config = null;
    /*@FieldDoc(translations = {
            @FieldTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Definições à medida da aplicação.",
                    howToUse = { }
            )
    })*/
    public Values settings = null;

    public App(Proteu proteu, Hili hili) {
        super(proteu, hili);
        config = getProteu().getConfig().getValues("_app:config");//.cloneJSON();
        if (config.hasKey("settings")) {
            settings = config.getValues("settings");//.cloneJSON();
        }
    }

    @MethodDoc(
            description = "Gets the name of the application.",
            howToUse = @SourceCodeDoc(code = "const appName = _app.name();"),
            returnDescription = "Returns the name of the application."
    )
    public String name() {
        return Config.getApp(getProteu());
    }

	public String getName() {
		return name();
	}

    @MethodDoc(
            description = "Gets the application url.",
            howToUse = @SourceCodeDoc(code = "const appUrl = _app.url();"),
            returnDescription = "Returns the URL of the application."
    )
    public String url() {
        return Config.getUrlApp(getProteu());
    }

	public String getUrl() {
		return url();
	}
	
    @MethodDoc(
            description = "Gets the application url for the public folder.",
            howToUse = @SourceCodeDoc(code = "const appPublicURL = _app.urlPublic();"),
            returnDescription = "Returns the location of the public folder."
    )
    public String urlPublic() {
        return Config.getUrlAppPublic(getProteu());
    }

	public String getUrlPublic() {
		return urlPublic();
	}
	
    @MethodDoc(
            description = "Gets the application url for the storage folder.",
            howToUse = @SourceCodeDoc(code = "const appStorageURL = _app.urlStorage();"),
            returnDescription = "Returns the location of the storage folder."
    )
    public String urlStorage() {
        return Config.getUrlAppBaseStorage(getProteu());
    }

	public String getUrlStorage() {
		return urlStorage();
	}
	
    @MethodDoc(
            description = "Gets the application url for the filesystem folder.",
            howToUse = @SourceCodeDoc(code = "const fsURL = _app.urlFileSystem();"),
            returnDescription = "Returns the location of the filesystem folder."
    )
    public String urlFileSystem() {
        return Config.getUrlAppFileSystem(getProteu());
    }

	public String getUrlFileSystem() {
		return urlFileSystem();
	}

    @MethodDoc(
            description = "Gets the application url for the private folder.",
            howToUse = @SourceCodeDoc(code = "const fsPrivateURL = _app.urlFileSystemPrivate();"),
            returnDescription = "Returns the location of the filesystem's private folder."
    )
    public String urlFileSystemPrivate() {
        return Config.getUrlAppFileSystemPrivate(getProteu());
    }

	public String getUrlFileSystemPrivate() {
		return urlFileSystemPrivate();
	}

    @MethodDoc(
            description = "Gets the application url for the filesystem's public folder.",
            howToUse = @SourceCodeDoc(code = "const fsPublicURL = _app.urlFileSystemPublic();"),
            returnDescription = "Returns the location of the filesystem's public folder."
    )
    public String urlFileSystemPublic() {
        return Config.getUrlAppFileSystemPublic(getProteu());
    }

	public String getUrlFileSystemPublic() {
		return urlFileSystemPublic();
	}
	
    @MethodDoc(
            description = "Gets the application url for the filesystem's server folder.",
            howToUse = @SourceCodeDoc(code = "const fsServerURL = _app.urlFileSystemServer();"),
            returnDescription = "Returns the location of the filesystem's server folder."
    )
    public String urlFileSystemServer() {
        return Config.getUrlAppFileSystemServer(getProteu());
    }

	public String getUrlFileSystemServer() {
		return urlFileSystemServer();
	}
	
    @MethodDoc(
            description = "Gets the application url for the administration interface.",
            howToUse = @SourceCodeDoc(code = "const adminURL = _app.urlAdmin();"),
            returnDescription = "Returns the location prefix of the administration."
    )
    public String urlAdmin() {
        return Config.getUrlAdmin(getProteu());
    }

	public String getUrlAdmin() {
		return urlAdmin();
	}

	@MethodDoc(
         description = "Gets the URL prefix defined in the configuration, as a custom URL prefix.",
         howToUse = @SourceCodeDoc(code = "const urlCustom = _app.url('name-of-my-configured-url');"),
         parameters = @ParameterDoc(name = "key", description = "Name of the configured url."),
         returnDescription = "Returns the location prefix defined in the configuration."
	)
    public String url(String key) {
        return Config.getUrl(getProteu(), key);
    }

	public String getUrl(String key) {
		return url(key);
	}

    @MethodDoc(
            description = "Gets the application url for the services folder.",
            howToUse = @SourceCodeDoc(code = "const servicesURL = _app.urlServices();"),
            returnDescription = "Returns the location of the services."
    )
    public String urlServices() {
        return Config.getUrlServices(getProteu());
    }

	public String getUrlServices() {
		return urlServices();
	}

	public String buildServiceURL(String path) {
		return Config.getServiceURL(getProteu(), path);
	}

	public String buildServiceFullURL(String path) {
		return Config.getServiceFullURL(getProteu(), path);
	}
	
    @MethodDoc(
            description = "Gets the application path for the base/home directory.",
            howToUse = @SourceCodeDoc(code = "const appRootPath = _app.pathBase();"),
            returnDescription = "Returns the base location of the application."
    )
    public String pathBase() {
        return Config.getPathAppBase(getProteu());
    }

	public String getPathBase() {
		return pathBase();
	}
    
    @MethodDoc(
            description = "Gets the application path for the home/base directory.",
            howToUse = @SourceCodeDoc(code = "const appRootPath = _app.pathHome();"),
            returnDescription = "Returns the base location of the application."
    )
    public String pathHome() {
        return Config.getPathAppBase(getProteu());
    }

	public String getPathHome() {
		return pathHome();
	}
	
    @MethodDoc(
            description = "Gets the path to the application config folder.",
            howToUse = @SourceCodeDoc(code = "const configPath = _app.pathConfig();"),
            returnDescription = "Returns the location of the configuration folder."
    )
    public String pathConfig() {
        return Config.getPathAppBaseConfig(getProteu());
    }

	public String getPathConfig() {
		return pathConfig();
	}
	
    @MethodDoc(
            description = "Gets the public folder location.",
            howToUse = @SourceCodeDoc(code = "const publicPath = _app.pathPublic();"),
            returnDescription = "Returns the public folder location."
    )
    public String pathPublic() {
        return Config.getPathAppBasePublic(getProteu());
    }

	public String getPathPublic() {
		return pathPublic();
	}
	
    @MethodDoc(
            description = "Gets the server folder location.",
            howToUse = @SourceCodeDoc(code = "const serverPath = _app.pathServer();"),
            returnDescription = "Returns the server folder location."
    )
    public String pathServer() {
        return Config.getPathAppBaseServer(getProteu());
    }

	public String getPathServer() {
		return pathServer();
	}

    @MethodDoc(
            description = "Gets the storage folder location.",
            howToUse = @SourceCodeDoc(code = "const storagePath = _app.pathStorage();"),
            returnDescription = "Returns the storage folder location."
    )
    public String pathStorage() {
        return Config.getPathAppBaseStorage(getProteu());
    }

	public String getPathStorage() {
		return pathStorage();
	}

    @MethodDoc(
            description = "Obtains the application configuration data present in the file in the config folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Returns the name of the app configured in config/_[environment].json\n" +
                            "\n" +
                            "const appName = _app.config().getString(\"name\");\n" +
                            "_out.println(`App Name: ${appName}`);"
            ),
            returnDescription = "Returns a structure with the configuration parameters."
    )
    public Values config() {
        return config;
    }


	public Values getConfig() {
		return config();
	}

	@MethodDoc(
         description = "Checks whether the application configuration has been changed.",
         howToUse = @SourceCodeDoc(
                 code = "// Validates whether the configuration has been changed.\n" +
                         "\n" +
                         "if (_app.configReloaded()) {\n" +
                         "  _out.println(`App config is up to date.`);\n" +
                         "}"
         ),
         returnDescription = "Returns whether the configuration was changed and reloaded."
	)
	public boolean configReloaded() {
		return Config.isAppConfigReloaded(getProteu());
	}

	public boolean isConfigReloaded() {
		return configReloaded();
	}

	@MethodDoc(
         description = "Obtains the application settings data present in the file of the config.",
         howToUse = @SourceCodeDoc(
                 code = "// Returns the custom settings that are in config/_[environment].json\n" +
                         "// in ... \"settings\": { \"maxTickets\": 8 } \n" +
                         "\n" +
                         "const maxTickets = _app.settings().getString(\"maxTickets\");\n" +
                         "_out.println(`The maximum limit for tickets is: ${maxTickets}`);"
         ),
         returnDescription = "Returns the custom settings."
	)
    public Values settings() {
        return settings;
    }

	public Values getSettings() {
		return settings();
	}

	@MethodDoc(
         description = "Provides the file manipulation object for the path within the application.",
         howToUse = @SourceCodeDoc(
                 code = "// Create the temp folder in the app's root directory.\n"+
                         "_app.path(\"temp\").mkdir()"
         ),
         parameters = @ParameterDoc(
                 name = "path",
                 description = "Relative path of the file or folder within the application."
         ),
         returnDescription = "Returns the manipulation object for the path."
	)
	public File getPath(String path) {
		return path(path);
	}

	public File path(String path) {
		return new File(
				SafePath.systemPath(path),
				Config.getPathAppBase(getProteu())
		);
	}

    @MethodDoc(
            description = "Processes files within the application.",
            howToUse = @SourceCodeDoc(
                    code = "// Load the full path of the Logo:\n" +
                            "const logo = _app.file(\"public/images/logo.png\");\n" +
                            "_out.println(`<p>Full logo path: ${logo.fullPath()}</p>`);\n"+
                            "// Creates the JSON file within the app at public/data.json:\n"+
                            "_app.file(\"public/data.json\").output().writeAndClose(\n"+
                            "    _val.map()\n"+
                            "        .set(\"result\", true)\n"+
                            "        .toJSON(2)\n"+
                            ")\n"+
                            "// Load the JSON file into the app at public/data.json:\n"+
                            "const jsonFile = _app.file(\"public/data.json\")\n"+
                            "if (jsonFile.exists()) {\n"+
                            "    const data = _val.fromJSON(\n"+
                            "        jsonFile.input().readAllAndClose()\n"+
                            "    )\n"+
                            "    _out.println(`<p>JSON Result: ${data.getString(\"result\")}</p>`)\n"+
                            "}"
            ),
            parameters = @ParameterDoc(name = "path", description = "Relative file path within the application."),
            returnDescription = "Returns the file object obtained through the path."
    )
    public File getFile(String path) {
		return file(path);
	}

    public File file(String path) {
        File file = new File(
            SafePath.systemPath(path),
            Config.getPathAppBase(getProteu())
        );
        if (file.exists()) {
            if (file.isFile()) {
                return file;
            }
            throw new ResourceException("app.file("+ file.fullPath() +"):\nThe path is not a file.");
        }
        return file;
    }

	@MethodDoc(
         description = "Checks if a file exists.",
         parameters = @ParameterDoc(name = "path", description = "Path of the file."),
         returnDescription = "Returns a boolean verification of the existence of the file and locates it."
	)
    public boolean isFile(String path) {
        File file = new File(
                SafePath.systemPath(path),
                Config.getPathAppBase(getProteu())
        );
        return file.exists() && file.isFile();
    }

	@MethodDoc(
         description = "Searches for the files present in the folder at the given path.",
         parameters = @ParameterDoc(name = "path", description = "Path of the file."),
         returnDescription = "Returns all files present in the folder of the inserted path."
	)
    public File getFolder(String path) {
		return folder(path);
	}

    public File folder(String path) {
        File file = new File(
                SafePath.systemPath(path),
                Config.getPathAppBase(getProteu())
        );
        if (file.exists()) {
            if (file.isDirectory()) {
                return file;
            }
            throw new ResourceException("app.folder("+ file.fullPath() +"):\nThe path is not a folder.");
        }
        return file;
    }

	@MethodDoc(
         description = "Checks whether a folder exists at the given path.",
         parameters = @ParameterDoc(name = "path", description = "Path of the folder."),
         returnDescription = "Returns a boolean verification of the existence of the folder and locates the folder where it is found."
	)
    public boolean isFolder(String path) {
        File file = new File(
                SafePath.systemPath(path),
                Config.getPathAppBase(getProteu())
        );
        return file.exists() && file.isDirectory();
    }
}
