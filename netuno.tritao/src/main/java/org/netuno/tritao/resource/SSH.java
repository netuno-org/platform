package org.netuno.tritao.resource;

import java.io.IOException;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.ssh.SSHSCP;
import org.netuno.psamata.ssh.SSHSFTP;
import org.netuno.psamata.ssh.SSHClient;
import org.netuno.psamata.ssh.SSHSession;
import org.netuno.psamata.ssh.SSHConfig;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ErrorException;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * SSH Client - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "ssh")
@LibraryDoc(
        title = "SSH",
        introduction = "Resource to connect, transfer files and execute commands via SSH."
)
public class SSH extends ResourceBase implements AutoCloseable {
    public SSHConfig config = null;
    public boolean enabled = false;

    private SSHClient client = null;

    public SSH(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    private SSH(Proteu proteu, Hili hili, SSHConfig sshConfig) throws ResourceException {
        super(proteu, hili);
        try {
            this.client = new SSHClient(sshConfig);
        } catch (Exception e) {
            throw new ResourceException("SSH client failed to initialize.", e);
        }
        this.config = sshConfig;
        this.enabled = sshConfig.isEnabled();
    }

    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_ssh", getProteu().getConfig().getValues("_app:config").getValues("ssh"));
    }

    @MethodDoc(
            description = "Starts a new instance of SSH using the SSH configuration of the `default` key.",
            returnDescription = "The new instance of the SSH resource based on the `default` SSH configuration."
    )
    public SSH init() throws ResourceException {
        if (getProteu().getConfig().hasKey("_ssh")) {
            if (getProteu().getConfig().getValues("_ssh").hasKey("default")) {
                return new SSH(
                        getProteu(),
                        getHili(),
                        config(getProteu().getConfig().getValues("_ssh").getValues("default"))
                );
            }
        }
        throw new ResourceException("App config without default SSH.");
    }

    @MethodDoc(
            description = "Starts a new instance of SSH from a specific configuration.",
            parameters = @ParameterDoc(name = "configKey", description = "Key of the SSH configuration that will be used."),
            returnDescription = "The new instance of the SSH resource based on the specified SSH configuration."
    )
    public SSH init(String configKey) throws ResourceException {
        try {
            if (getProteu().getConfig().hasKey("_ssh")) {
                if (configKey == null || configKey.isEmpty()) {
                    throw new ResourceException("Invalid config name.");
                }
                if (getProteu().getConfig().getValues("_ssh").hasKey(configKey)) {
                    return new SSH(
                            getProteu(),
                            getHili(),
                            config(getProteu().getConfig().getValues("_ssh").getValues(configKey))
                    );
                }
                throw new ResourceException("App config without SSH to " + configKey + ".");
            }
            throw new ResourceException("App config without SSH.");
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the SSH configuration.", e);
        }
    }

    @MethodDoc(
            description = "Starts a new instance of SSH from a configuration that is defined in its own configuration object.",
            parameters = @ParameterDoc(name = "config", description = "Configuration that will be used."),
            returnDescription = "The new instance of the SSH resource based on the defined configuration."
    )
    public SSH init(SSHConfig config) {
        return new SSH(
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
    public SSHConfig config(Values values) {
        SSHConfig config = new SSHConfig();
        config.setEnabled(values.getBoolean("enabled", config.isEnabled()));
        config.setDebug(values.getBoolean("debug", config.isDebug()));
        config.setHost(values.getString("host", config.getHost()));
        config.setPort(values.getInt("port", config.getPort()));
        config.setConnectTimeout(values.getInt("connectTimeout", config.getConnectTimeout()));
        config.setUsername(values.getString("username", config.getUsername()));
        config.setPassword(values.getString("password", config.getPassword()));
        config.setPublicKey(values.getString("publicKey", config.getPublicKey()));
        config.setCompression(values.getBoolean("compression", config.isCompression()));
        return config;
    }

    @MethodDoc(
            description = "Gets the configuration that is being used.",
            returnDescription = "Object of the active configuration."
    )
    public SSHConfig getConfig() {
        return config;
    }
    public SSHConfig config() {
        return getConfig();
    }

    @MethodDoc(
            description = "Sets another configuration that should be used.",
            parameters = @ParameterDoc(name = "config", description = "Definition of the new configuration."),
            returnDescription = "Current SSH resource."
    )
    public SSH setConfig(SSHConfig config) {
        this.config = config;
        return this;
    }
    public SSH config(SSHConfig config) {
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
            returnDescription = "Current SSH resource."
    )
    public SSH setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    public SSH enabled(boolean enabled) {
        return setEnabled(enabled);
    }

    @MethodDoc(
            description = "Gets the base SSH client.",
            returnDescription = "Original base SSH client."
    )
    public SSHClient getClient() {
        return client;
    }

    @MethodDoc(
            description = "Starts connecting to the server via SSH.",
            returnDescription = "Current SSH resource."
    )
    public SSH connect() {
        try {
            client.connect();
        } catch (IOException e) {
            throw new ErrorException(getProteu(), getHili(), "SSH connection failed!", e);
        }
        return this;
    }

    @MethodDoc(
            description = "Closes all open sessions and performs SSH disconnection from the server.",
            returnDescription = "Current SSH resource."
    )
    public SSH disconnect() {
        try {
            client.disconnect();
            client = null;
            return this;
        } catch (Exception e) {
            throw new ErrorException(getProteu(), getHili(), "SSH disconnection failed!", e);
        }
    }

    @MethodDoc(
            description = "Starts SSH session to execute commands.",
            returnDescription = "The session started to execute commands."
    )
    public SSHSession initSession() throws Exception {
        return client.initSession();
    }
    
    @MethodDoc(
            description = "Starts SFTP session to manage folders and transfer files.",
            returnDescription = "The SFTP session started to execute commands."
    )
    public SSHSFTP initSFTP() throws IOException {
        return client.initSFTP();
    }

    @MethodDoc(
            description = "Starts SCP session to manage folders and transfer files.",
            returnDescription = "The SCP session started to execute commands."
    )
    public SSHSCP initSCP() throws IOException {
        return client.initSCP();
    }

    @MethodDoc(
            description = "Closes all open sessions and performs SSH disconnection from the server.",
            returnDescription = "Current SSH object."
    )
    @Override
    public void close() throws Exception {
        if (client != null) {
            disconnect();
        }
    }
}
