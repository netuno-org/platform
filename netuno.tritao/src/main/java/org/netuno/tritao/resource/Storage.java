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

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.input.BOMInputStream;
import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.io.SafePath;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.FileSystemPath;
import org.netuno.tritao.resource.util.ResourceException;
import org.netuno.psamata.io.File;
import org.netuno.psamata.io.IO;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * Storage - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "storage")
@LibraryDoc(
        title = "Storage",
        introduction = "Application file management resources that are located in the `storage` folder."
)
public class Storage extends ResourceBase implements IO {

    private boolean database = false;
    private boolean fileSystem = false;
    private boolean fileSystemPublic = false;
    private boolean fileSystemPrivate = false;
    private boolean fileSystemServer = false;

    private boolean hasFile = false;
    
    public String base = null;
    public String subpath = null;

    public Storage(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    public Storage(Proteu proteu, Hili hili, String base, String subpath) {
        super(proteu, hili);
        this.base = base.toLowerCase();
        if (setBase(base)) {
            this.subpath = SafePath.path(subpath);
        }
    }

    public Storage(Proteu proteu, Hili hili, String base, String subpath, String file) {
        super(proteu, hili);
        base = base.toLowerCase();
        if (setBase(base)) {
        	this.hasFile = true;
            this.subpath = (subpath != null && !subpath.isEmpty() ? SafePath.path(subpath) + "/" : "") + SafePath.fileName(file);
        }
    }

    @MethodDoc(
            description = "Gets the base path of the storage being used.",
            returnDescription = "The base path of the storage."
    )
    public String getBase() {
        return base;
    }

    @MethodDoc(
            description = "Defines the base path of the storage to be used.",
            parameters = @ParameterDoc(name = "base", description = "The base path of the storage."),
            returnDescription = "Whether the path is valid and has been defined."
    )
    public boolean setBase(String base) {
        this.base = SafePath.path(base);
        database = false;
        fileSystem = false;
        fileSystemPrivate = false;
        fileSystemPublic = false;
        fileSystemServer = false;
        if (base.startsWith("filesystem/")) {
            fileSystem = true;
            if (base.equalsIgnoreCase("filesystem/private")) {
                fileSystemPrivate = true;
            }
            if (base.equalsIgnoreCase("filesystem/public")) {
                fileSystemPublic = true;
            }
            if (base.equalsIgnoreCase("filesystem/server")) {
                fileSystemServer = true;
            }
            return fileSystemPrivate || fileSystemPublic || fileSystemServer;
        } else if (base.startsWith("database/")) {
            database = true;
            return true;
        }
        return false;
    }

    @MethodDoc(
            description = "Whether storage is defined in the database folder.",
            returnDescription = "Whether the database folder is being used."
    )
    public boolean isDatabase() {
        return database;
    }

    @MethodDoc(
            description = "Whether storage is defined in the filesystem folder.",
            returnDescription = "Whether the filesystem folder is being used."
    )
    public boolean isFileSystem() {
        return fileSystem;
    }

    @MethodDoc(
            description = "Whether storage is defined in the filesystem's public folder.",
            returnDescription = "Whether the filesystem's public folder is being used."
    )
    public boolean isFileSystemPublic() {
        return fileSystemPublic;
    }

    @MethodDoc(
            description = "Whether storage is defined in the filesystem's private folder.",
            returnDescription = "Whether the filesystem's private folder is being used."
    )
    public boolean isFileSystemPrivate() {
        return fileSystemPrivate;
    }

    @MethodDoc(
            description = "Whether storage is defined in the filesystem's server folder.",
            returnDescription = "Whether the filesystem server folder is being used."
    )
    public boolean isFileSystemServer() {
        return fileSystemServer;
    }

    @MethodDoc(
            description = "Starts a new storage for the folder where the files of a table that represents a form are stored.",
            parameters = @ParameterDoc(
                    name = "table",
                    description = "Name of the table that is also the name of the form."
            ),
            returnDescription = "New storage started for the database table."
    )
    public Storage database(String table) {
        Storage storage = new Storage(getProteu(), getHili(), "database", table);
        return storage;
    }

    @MethodDoc(
            description = "Starts a new storage for the folder where the files of a specific column of a table that represents a form field are stored.",
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table that is also the name of the form."
                    ),
                    @ParameterDoc(
                            name = "field",
                            description = "Column name which is also the same as the field name on the form."
                    )
            },
            returnDescription = "New storage started for a database table column."
    )
    public Storage database(String table, String column) {
        Storage storage = new Storage(getProteu(), getHili(), "database/"+ table, column);
        return storage;
    }

    @MethodDoc(
            description = "Starts a new storage for a specific path where the files of a specific column of a table that represents a form field are stored.",
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table that is also the name of the form."
                    ),
                    @ParameterDoc(
                            name = "field",
                            description = "Column name which is also the same as the field name on the form."
                    ),
                    @ParameterDoc(
                            name = "subpath",
                            description = "Relative additional path, usually the name of the file, but it can be a more complex path."
                    )
            },
            returnDescription = "New storage started for the specific path from a column in a database table."
    )
    public Storage database(String table, String column, String subpath) {
        Storage storage = new Storage(getProteu(), getHili(), "database/"+ table +"/"+ column, subpath);
        return storage;
    }

    @MethodDoc(
            description = "Starts a new storage for a specific path where the files of a specific column of a table that represents a form field are stored.",
            parameters = {
                    @ParameterDoc(
                            name = "table",
                            description = "Name of the table that is also the name of the form."
                    ),
                    @ParameterDoc(
                            name = "field",
                            description = "Column name which is also the same as the field name on the form."
                    ),
                    @ParameterDoc(
                            name = "subpath",
                            description = "Relative additional path, usually the name of the file, but it can be a more complex path."
                    ),
                    @ParameterDoc(
                            name = "fileName",
                            description = "Possibility to add the file name separately if there is a very complex, very unusual path structure."
                    )
            },
            returnDescription = "New storage started for the specific path from a column in a database table."
    )
    public Storage database(String table, String column, String subpath, String fileName) {
        Storage storage = new Storage(getProteu(), getHili(), "database/"+ table +"/"+ column, subpath, fileName);
        return storage;
    }

    @MethodDoc(
            description = "Starts a new storage for a specific filesystem path within the storage.",
            parameters = {
                    @ParameterDoc(
                            name = "folder",
                            description = "Name of the folder inside the `storage/filesystem`, it will usually be public, private or server."
                    ),
                    @ParameterDoc(
                            name = "subpath",
                            description = "Relative additional path, usually the name of the file, but it can be a more complex path."
                    )
            },
            returnDescription = "New storage started for the specific path from the storage filesystem."
    )
    public Storage filesystem(String folder, String subpath) {
        Storage storage = new Storage(getProteu(), getHili(), "filesystem/"+ folder, subpath);
        return storage;
    }

    @MethodDoc(
            description = "Starts a new storage for a specific filesystem path within the storage.",
            parameters = {
                    @ParameterDoc(
                            name = "folder",
                            description = "Name of the folder inside the `storage/filesystem`, it will usually be public, private or server."
                    ),
                    @ParameterDoc(
                            name = "subpath",
                            description = "Relative additional path, usually the name of the file, but it can be a more complex path."
                    ),
                    @ParameterDoc(
                            name = "fileName",
                            description = "Possibility to add the file name separately if there is a very complex path structure."
                    )
            },
            returnDescription = "New storage started for the specific path from the storage filesystem."
    )
    public Storage filesystem(String folder, String subpath, String fileName) {
        Storage storage = new Storage(getProteu(), getHili(), "filesystem/" + folder, subpath, fileName);
        return storage;
    }

    @MethodDoc(
            description = "Gets the subpath of the storage being used.",
            returnDescription = "The subpath of the storage."
    )
    public String subpath() {
        return subpath;
    }

    @MethodDoc(
            description = "Gets the full path to the storage being used.",
            returnDescription = "The full storage path."
    )
    public String fullPath() {
        return FileSystemPath.relativeAppFromStorage(getProteu(), this);
    }

    @MethodDoc(
            description = "Gets the absolute path to the storage being used.",
            returnDescription = "The absolute storage path."
    )
    public String absolutePath() {
        return FileSystemPath.absoluteFromStorage(getProteu(), this);
    }

    @MethodDoc(
            description = "Ensures that the folder path exists in the storage; if it doesn't, it will be created.",
            returnDescription = "The storage instance itself."
    )
    public Storage ensurePath() throws ResourceException {
    	java.nio.file.Path filePath = Paths.get(absolutePath());
    	try {
    		Files.createDirectories(hasFile ? filePath.getParent() : filePath);
    	} catch (IOException e) {
    		throw new ResourceException("storage.ensurePath("+ absolutePath() +")", e);
    	}
	    return this;
    }

    @MethodDoc(
            description = "Gets the URL of the storage being used.",
            returnDescription = "The URL for the storage."
    )
    public String url() {
        return Config.getUrlApp(getProteu()) + fullPath().replace('\\', '/');
    }

    @MethodDoc(
            description = "Object for manipulating the file located in the storage being used.",
            returnDescription = "Allows interacting with the file physically."
    )
    public File file() {
        File file = new File(
                FileSystemPath.absoluteFromStorage(getProteu(), this),
                Config.getPathAppBase(getProteu())
        );
        if (file.exists()) {
            if (file.isFile()) {
                return file;
            }
            throw new ResourceException("storage.file("+ file.fullPath() +"):\nThe path is not a file.");
        }
        return file;
    }
    
    @MethodDoc(
            description = "Save the file in the current storage path.",
            parameters = @ParameterDoc(name = "file", description = "File that will be saved in the current storage.")
    )
    public void saveFile(File file) {
        try {
            file.save(FileSystemPath.absoluteFromStorage(getProteu(), this));
        } catch (Exception e) {
            throw new ResourceException("storage.file("+ file.fullPath() +"):\n"+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Checks whether it is a file.",
            returnDescription = "Whether it is a file."
    )
    public boolean isFile() {
        File file = new File(
                FileSystemPath.absoluteFromStorage(getProteu(), this),
                Config.getPathAppBase(getProteu())
        );
        return file.exists() && file.isFile();
    }
    
    @MethodDoc(
            description = "Object for manipulating the folder located in the storage being used.",
            returnDescription = "Allows interacting with the folder physically."
    )
    public File folder() {
        File file = new File(
                FileSystemPath.absoluteFromStorage(getProteu(), this),
                Config.getPathAppBase(getProteu())
        );
        if (file.exists()) {
            if (file.isDirectory()) {
                return file;
            }
            throw new ResourceException("storage.folder("+ file.fullPath() +"):\nThe path is not a folder.");
        }
        return file;
    }
    
    @MethodDoc(
            description = "Checks whether it is a folder.",
            returnDescription = "Whether it is a folder."
    )
    public boolean isFolder() {
        File file = new File(
                FileSystemPath.absoluteFromStorage(getProteu(), this),
                Config.getPathAppBase(getProteu())
        );
        return file.exists() && file.isDirectory();
    }

    @MethodDoc(
            description = "Retrieves the manipulation object for the path in storage that is being used.",
            returnDescription = "Allows interacting with the path physically."
    )
    public File path() {
        File path = new File(
                FileSystemPath.absoluteFromStorage(getProteu(), this),
                Config.getPathAppBase(getProteu())
        );
        return path;
    }
    
    @MethodDoc(
            description = "Gets the output object from Netuno for the storage being used.",
            returnDescription = "Data output object from Netuno to the storage in use."
    )
    public org.netuno.psamata.io.OutputStream output() throws IOException {
        return new org.netuno.psamata.io.OutputStream(file().getOutputStream());
    }

    public org.netuno.psamata.io.OutputStream getOutput() throws IOException {
        return output();
    }
    
    @MethodDoc(
            description = "Gets the Java output object for the storage being used.",
            returnDescription = "Java data output object for the storage in use."
    )
    public java.io.OutputStream outputStream() throws IOException {
        return file().getOutputStream();
    }
    public java.io.OutputStream getOutputStream() throws IOException {
        return outputStream();
    }

    @MethodDoc(
            description = "Gets the output object as Java text for the storage being used.",
            returnDescription = "Output object as Java text for the storage in use."
    )
    public Writer writer() throws IOException {
        return new OutputStreamWriter(file().getOutputStream());
    }
    
    @MethodDoc(
            description = "Gets the input object from Netuno for the storage being used.",
            returnDescription = "Data input object from Netuno to the storage in use."
    )
    public org.netuno.psamata.io.InputStream input() throws IOException {
        if (isFile()) {
            return new org.netuno.psamata.io.InputStream(file().getInputStream());
        } else {            
            throw new ResourceException("storage.input("+ file().fullPath() +"):\nThe path is not a file.");
        }
    }
    public org.netuno.psamata.io.InputStream getInput() throws IOException {
        return input();
    }
    
    @MethodDoc(
            description = "Gets the Java input object for the storage being used.",
            returnDescription = "Java data input object for the storage in use."
    )
    public java.io.InputStream inputStream() throws IOException {
        if (isFile()) {
            return file().getInputStream();
        } else {            
            throw new ResourceException("storage.inputStream("+ file().fullPath() +"):\nThe path is not a file.");
        }
    }
    public java.io.InputStream getInputStream() throws IOException {
        return inputStream();
    }

    @MethodDoc(
            description = "Gets the input object as Java text for the storage being used.",
            returnDescription = "Input object as Java text for the storage in use."
    )
    public Reader reader() throws IOException {
        if (isFile()) {
            return new InputStreamReader(file().getInputStream());
        } else {            
            throw new ResourceException("storage.reader("+ file().fullPath() +"):\nThe path is not a file.");
        }
    }

    @MethodDoc(
            description = "Gets the data entry object as BOM text (byte order mark) from Java for the storage being used.",
            returnDescription = "Java text input object (_BOM_) for the storage in use."
    )
    public Reader readerBOM() throws IOException {
        return readerBOM("UTF-8");
    }

    @MethodDoc(
            description = "Gets the data entry object as BOM text (byte order mark) from Java for the storage being used.",
            parameters = @ParameterDoc(
                    name = "charset",
                    description = "Character encoding type code such as:\n"
                            + "- US-ASCII\n"
                            + "- ISO-8859-1\n"
                            + "- UTF-8\n"
                            + "- UTF-16BE\n"
                            + "- UTF-16LE\n"
                            + "- UTF-16"
            ),
            returnDescription = "Java text input object (_BOM_) for the storage in use."
    )
    public Reader readerBOM(String charsetName) throws IOException {
        if (isFile()) {
            return new InputStreamReader(new BOMInputStream(file().getInputStream()), charsetName);
        } else {            
            throw new ResourceException("storage.readerBOM("+ file().fullPath() +"):\nThe path is not a file.");
        }
    }

    @MethodDoc(
            description = "Gets the file extension.",
            returnDescription = "The file extension."
    )
    public String extension() {
        return FilenameUtils.getExtension(fullPath());
    }

    @MethodDoc(
            description = "Checks whether the file name contains the extension.",
            parameters = @ParameterDoc(name = "extension", description = "File name extension."),
            returnDescription = "Whether the file contains the defined extension."
    )
    public boolean isExtension(String extension) {
        return extension().equalsIgnoreCase(extension);
    }
    
    @MethodDoc(
            description = "Generates a new storage from the current storage but for a file with a random name that does not yet exist and thus can be saved without conflicts.",
            parameters = @ParameterDoc(name = "extension", description = "File name extension."),
            returnDescription = "New storage for a new file with a non-existent random name."
    )
    public Storage newRandomFile(String extension) {
    	while (true) {
            Random random = resource(Random.class);
            String fileName = random.initString() +"."+ extension;
            Storage storage = new Storage(getProteu(), getHili(), base, subpath, fileName);
            if (!storage.file().exists()) {
                return storage;
            }
    	}
    }
    
    @Override
    public String toString() {
        return fullPath();
    }
}
