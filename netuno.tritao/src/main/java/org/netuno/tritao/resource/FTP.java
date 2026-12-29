package org.netuno.tritao.resource;

import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.ftp.FTPClient;
import org.netuno.psamata.ftp.FTPConfig;
import org.netuno.psamata.ftp.FTPFile;
import org.netuno.psamata.io.File;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ErrorException;
import org.netuno.tritao.resource.util.ResourceException;

import java.io.IOException;
import java.util.List;

import org.netuno.library.doc.LanguageDoc;

/**
 * IMAP Client - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "ftp")
@LibraryDoc(
        title = "FTP",
        introduction = "FTP client resource."
)
public class FTP extends ResourceBase implements AutoCloseable {
    public FTPConfig config = null;
    public boolean enabled = false;

    private FTPClient client = null;

    public FTP(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    private FTP(Proteu proteu, Hili hili, FTPConfig ftpConfig) {
        super(proteu, hili);
        this.client = new FTPClient(ftpConfig);
        this.config = ftpConfig;
        this.enabled = ftpConfig.isEnabled();
    }

    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_ftp", getProteu().getConfig().getValues("_app:config").getValues("ftp"));
    }

    @MethodDoc(
            description = "Starts a new instance of FTP using the FTP configuration of the `default` key.",
            returnDescription = "The new instance of the FTP resource based on the `default` FTP configuration."
    )
    public FTP init() throws ResourceException {
        if (getProteu().getConfig().hasKey("_ftp")) {
            if (getProteu().getConfig().getValues("_ftp").hasKey("default")) {
                return new FTP(
                        getProteu(),
                        getHili(),
                        config(getProteu().getConfig().getValues("_ftp").getValues("default"))
                );
            }
        }
        throw new ResourceException("App config without default FTP.");
    }

    @MethodDoc(
            description = "Starts a new instance of FTP from a specific configuration.",
            parameters = @ParameterDoc(name = "configKey", description = "Key of the FTP configuration that will be used."),
            returnDescription = "The new instance of the FTP resource based on the specified FTP configuration."
    )
    public FTP init(String configKey) throws ResourceException {
        try {
            if (getProteu().getConfig().hasKey("_ftp")) {
                if (configKey == null || configKey.isEmpty()) {
                    throw new ResourceException("Invalid config name.");
                }
                if (getProteu().getConfig().getValues("_ftp").hasKey(configKey)) {
                    return new FTP(
                            getProteu(),
                            getHili(),
                            config(getProteu().getConfig().getValues("_ftp").getValues(configKey))
                    );
                }
                throw new ResourceException("App config without FTP to " + configKey + ".");
            }
            throw new ResourceException("App config without FTP.");
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the FTP configuration.", e);
        }
    }

    @MethodDoc(
            description = "Starts a new instance of FTP from a configuration that is defined in its own configuration object.",
            parameters = @ParameterDoc(name = "config", description = "Configuration that will be used."),
            returnDescription = "The new instance of the FTP resource based on the defined configuration."
    )
    public FTP init(FTPConfig config) {
        return new FTP(
                getProteu(),
                getHili(),
                config
        );
    }

    @MethodDoc(
            description = "Starts a new configuration of its own.",
            parameters = @ParameterDoc(name = "config", description = "Data structure defining the configuration."),
            returnDescription = "Configuration object loaded from received data."
    )
    public FTPConfig config(Values values) {
        FTPConfig config = new FTPConfig();
        config.setEnabled(values.getBoolean("enabled", config.isEnabled()));
        config.setDebug(values.getBoolean("debug", config.isDebug()));
        config.setHost(values.getString("host", config.getHost()));
        config.setPort(values.getInt("port", config.getPort()));
        config.setConnectTimeout(values.getInt("connectTimeout", config.getConnectTimeout()));
        config.setUsername(values.getString("username", config.getUsername()));
        config.setPassword(values.getString("password", config.getPassword()));
        config.setSSL(values.getBoolean("ssl", config.isSSL()));
        config.setTLS(values.getBoolean("tls", config.isTLS()));
        config.setSecureImplicit(values.getBoolean("secureImplicit", config.isSecureImplicit()));
        config.setPassiveMode(values.getBoolean("passiveMode", config.isPassiveMode()));
        return config;
    }

    @MethodDoc(
            description = "Gets the configuration that is being used.",
            returnDescription = "Object of the active configuration."
    )
    public FTPConfig getConfig() {
        return config;
    }
    public FTPConfig config() {
        return getConfig();
    }

    @MethodDoc(
            description = "Sets another configuration that should be used.",
            parameters = @ParameterDoc(name = "config", description = "Definition of the new configuration."),
            returnDescription = "Current FTP object."
    )
    public FTP setConfig(FTPConfig config) {
        this.config = config;
        return this;
    }
    public FTP config(FTPConfig config) {
        return setConfig(config);
    }

    @MethodDoc(
            description = "Checks if it is enabled.",
            returnDescription = "Result whether or not it is activated."
    )
    public boolean isEnabled() {
        return enabled;
    }
    public boolean enabled() {
        return isEnabled();
    }

    @MethodDoc(
            description = "Sets whether it is enabled.",
            parameters = @ParameterDoc(name = "enabled", description = "Whether it is active or inactive."),
            returnDescription = "Current FTP object."
    )
    public FTP setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    public FTP enabled(boolean enabled) {
        return setEnabled(enabled);
    }

    @MethodDoc(
            description = "Gets the base FTP client.",
            returnDescription = "Original base FTP client."
    )
    public FTPClient getClient() {
        return client;
    }

    @MethodDoc(
            description = "Starts connecting to the server via FTP.",
            returnDescription = "The current FTP resource."
    )
    public FTP connect() {
        try {
            client.connect();
        } catch (IOException e) {
            throw new ErrorException(getProteu(), getHili(), "FTP connection failed!", e);
        }
        return this;
    }

    @MethodDoc(
            description = "Defines the remote path that should be used to perform operations.",
            parameters = @ParameterDoc(
                    name = "remotePath",
                    description = "Path on the server where the work will be performed."
            ),
            returnDescription = "The current FTP resource."
    )
    public FTP changeWorkingDirectory(String path) {
        try {
            client.changeWorkingDirectory(path);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP changing working directory has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Switches to the previous folder where it should be used to perform operations.",
            returnDescription = "The current FTP resource."
    )
    public FTP changeToParentDirectory() {
        try {
            client.changeToParentDirectory();
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP changing to parent directory has failed."),
                e
            );
        }
    }

    @MethodDoc(
            description = "Gets the current remote working path where operations are being performed.",
            returnDescription = "The full remote path being used."
    )
    public String getWorkingDirectory() {
        try {
            return client.getWorkingDirectory();
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP getting working directory has failed."),
                e
            );
        }
    }

    @MethodDoc(
            description = "Lists the items in the folder on the server.",
            parameters = @ParameterDoc(name = "remotePath", description = "Folder path on the server."),
            returnDescription = "The list of items in the server path."
    )
    public List<FTPFile> list(String path) {
        try {
            return client.list(path);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP listing path has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Creates a folder in the server.",
            parameters = @ParameterDoc(
                    name = "remotePath",
                    description = "Server path where the folder should be created."
            ),
            returnDescription = "The current FTP resource."
    )
    public FTP createDirectory(String path) {
        try {
            client.createDirectory(path);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP creating directory has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends a byte array to be saved in a server file.",
            parameters = {
                    @ParameterDoc(name = "remotePath", description = "File path on the server."),
                    @ParameterDoc(name = "bytes", description = "Array of bytes.")
            },
            returnDescription = "The current FTP resource."
    )
    public FTP uploadBytes(String path, byte[] bytes) {
        try {
            client.uploadBytes(path, bytes);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP uploading bytes has failed: %s", path),
                e
            );
        }
    }

    public FTP uploadText(String path, String content) {
        try {
            client.uploadText(path, content);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP uploading text has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends text content to be saved to a file on the server.",
            parameters = {
                    @ParameterDoc(name = "remotePath", description = "File path on the server."),
                    @ParameterDoc(name = "text", description = "Text content."),
                    @ParameterDoc(name = "charset", description = "Character encoding code.")
            },
            returnDescription = "The current FTP resource."
    )
    public FTP uploadText(String path, String content, String charset) {
        try {
            client.uploadText(path, content, charset);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP uploading text has failed: %s [%s]", path, charset),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends the data of a file to be saved on the server.",
            parameters = {
                    @ParameterDoc(name = "remotePath", description = "File path on the server."),
                    @ParameterDoc(name = "source", description = "Local source file.")
            },
            returnDescription = "The current FTP resource."
    )
    public FTP upload(String path, java.io.InputStream in) {
        try {
            client.upload(path, in);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP uploading the InputStream has failed: %s", path),
                e
            );
        }
    }

    public FTP upload(String path, File file) {
        try {
            client.upload(path, file);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP uploading file has failed: %s >> %s", file.path(), path),
                e
            );
        }
    }

    public FTP upload(String path, Storage file) {
        return upload(path, file);
    }

    @MethodDoc(
            description = "Gets a byte array from the content of a file on the server.",
            parameters = @ParameterDoc(name = "remotePath", description = "File path on the server."),
            returnDescription = "Byte array with the content of the remote file on the server."
    )
    public byte[] downloadBytes(String path) {
        try {
            return client.downloadBytes(path);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP download bytes has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Gets the text content of a file on the server.",
            parameters = {
                    @ParameterDoc(name = "remotePath", description = "File path on the server."),
                    @ParameterDoc(name = "charset", description = "Character encoding code.")
            },
            returnDescription = "Text content of the remote file on the server."
    )
    public String downloadText(String path, String charset) {
        try {
            return client.downloadText(path, charset);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP download text file has failed: %s [%s]", path, charset),
                e
            );
        }
    }

    public String downloadText(String path) {
        try {
            return client.downloadText(path);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP download text file has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Copies a server file to a local file.",
            parameters = {
                    @ParameterDoc(name = "remotePath", description = "File path on the server."),
                    @ParameterDoc(
                            name = "destination",
                            description = "Local destination file to store the remote content."
                    )
            },
            returnDescription = "The current FTP resource."
    )
    public FTP download(String path, java.io.OutputStream out) {
        try {
            client.download(path, out);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP download to OutputStream has failed: %s", path),
                e
            );
        }
    }

    public FTP download(String path, File file) {
        try {
            client.download(path, file);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP download to file has failed: %s >> %s", path, file.path()),
                e
            );
        }
    }

    public FTP download(String path, Storage file) {
        return download(path, file.file());
    }

    @MethodDoc(
            description = "Renames a file or folder on the server.",
            parameters = {
                    @ParameterDoc(
                            name = "oldPath",
                            description = "Path on the server that should be renamed."
                    ),
                    @ParameterDoc(name = "newPath", description = "The destination path on the server.")
            },
            returnDescription = "The current FTP resource."
    )
    public FTP rename(String oldPath, String newPath) {
        try {
            client.rename(oldPath, newPath);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP rename has failed: %s >> %s", oldPath, newPath),
                e
            );
        }
    }

    @MethodDoc(
            description = "Deletes a file in the server.",
            parameters = @ParameterDoc(name = "remotePath", description = "Server path where the file should be removed."),
            returnDescription = "The current FTP resource."
    )
    public FTP deleteFile(String path) {
        try {
            client.deleteDirectory(path);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP delete file has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Deletes a folder in the server.",
            parameters = @ParameterDoc(
                    name = "remotePath",
                    description = "Server path where the folder should be removed."
            ),
            returnDescription = "The current FTP resource."
    )
    public FTP deleteDirectory(String path) {
        try {
            client.deleteDirectory(path);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP delete directory has failed: %s", path),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends a site-specific command.",
            parameters = @ParameterDoc(name = "command", description = "Command that must be sent."),
            returnDescription = "The current FTP resource."
    )
    public FTP sendSiteCommand(String command) {
        try {
            client.sendSiteCommand(command);
            return this;
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP site command has failed: %s", command),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends a specific command with additional arguments required for the FTP command.",
            parameters = {
                    @ParameterDoc(name = "command", description = "Command that must be sent."),
                    @ParameterDoc(name = "args", description = "Additional arguments.")
            },
            returnDescription = "Command result."
    )
    public int sendCommand(String command, String args) {
        try {
            return client.sendCommand(command, args);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP command has failed: %s [%s]", command, args),
                e
            );
        }
    }

    @MethodDoc(
            description = "Sends a specific command.",
            parameters = @ParameterDoc(name = "command", description = "Command that must be sent."),
            returnDescription = "Command result."
    )
    public int sendCommand(String command) {
        try {
            return client.sendCommand(command);
        } catch (IOException e) {
            throw new ErrorException(
                getProteu(), getHili(), 
                String.format("FTP command has failed: %s", command),
                e
            );
        }
    }

    @MethodDoc(
            description = "Aborts the current data transfer operation.",
            returnDescription = "The current FTP resource."
    )
    public FTP abort() {
        try {
            client.abort();
            return this;
        } catch (IOException e) {
            throw new ErrorException(getProteu(), getHili(), "FTP abort has failed.", e);
        }
    }

    @MethodDoc(
            description = "Performs FTP disconnection from the server.",
            returnDescription = "The current FTP resource."
    )
    public FTP disconnect() {
        try {
            client.disconnect();
            client = null;
            return this;
        } catch (IOException e) {
            throw new ErrorException(getProteu(), getHili(), "FTP disconnection failed!", e);
        }
    }
    
    @MethodDoc(
            description = "Closes the FTP connection to the server."
    )
    @Override
    public void close() throws Exception {
        if (client != null) {
            disconnect();
        }
    }
}
