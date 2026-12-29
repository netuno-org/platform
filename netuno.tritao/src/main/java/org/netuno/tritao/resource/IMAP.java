package org.netuno.tritao.resource;

import java.util.List;

import org.netuno.library.doc.IgnoreDoc;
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
import org.netuno.psamata.mail.IMAPClient;
import org.netuno.psamata.mail.IMAPConfig;
import org.netuno.psamata.mail.Mail;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * IMAP Client - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "imap")
@LibraryDoc(
        title = "IMAP",
        introduction = "Resource for querying the mailbox via IMAP."
)
public class IMAP extends ResourceBase implements AutoCloseable {
    public IMAPConfig config = null;
    public boolean enabled = false;
    public String from = "";
    public String to = "";
    public String bcc = "";
    public String cc = "";
    public String subjectPrefix = "";
    public String subject = "";
    public String text = "";
    public String html = "";
    public String multipartSubtype = "";

    private IMAPClient client = null;

    public IMAP(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    private IMAP(Proteu proteu, Hili hili, IMAPConfig imapConfig) {
        super(proteu, hili);
        this.client = new IMAPClient(imapConfig);
        this.config = imapConfig;
        this.enabled = imapConfig.isEnabled();
    }

    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_imap", getProteu().getConfig().getValues("_app:config").getValues("imap"));
    }

    @MethodDoc(
            description = "Starts a new instance of IMAP using the IMAP configuration of the `default` key.",
            returnDescription = "The new instance of the IMAP resource based on the `default` IMAP configuration."
    )
    public IMAP init() throws ResourceException {
        if (getProteu().getConfig().hasKey("_imap")) {
            if (getProteu().getConfig().getValues("_imap").hasKey("default")) {
                return new IMAP(
                        getProteu(),
                        getHili(),
                        config(getProteu().getConfig().getValues("_imap").getValues("default"))
                );
            }
        }
        throw new ResourceException("App config without default IMAP.");
    }

    @MethodDoc(
            description = "Starts a new instance of IMAP from a specific configuration.",
            parameters = @ParameterDoc(
                    name = "configKey",
                    description = "Key of the IMAP configuration that will be used."
            ),
            returnDescription = "The new instance of the IMAP resource based on the specified IMAP configuration."
    )
    public IMAP init(String configKey) throws ResourceException {
        try {
            if (getProteu().getConfig().hasKey("_imap")) {
                if (configKey == null || configKey.isEmpty()) {
                    throw new ResourceException("Invalid config name.");
                }
                if (getProteu().getConfig().getValues("_imap").hasKey(configKey)) {
                    return new IMAP(
                            getProteu(),
                            getHili(),
                            config(getProteu().getConfig().getValues("_imap").getValues(configKey))
                    );
                }
                throw new ResourceException("App config without IMAP to " + configKey + ".");
            }
            throw new ResourceException("App config without IMAP.");
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the IMAP configuration.", e);
        }
    }

    @MethodDoc(
            description = "Starts a new instance of IMAP from a configuration that is defined in its own configuration object.",
            parameters = @ParameterDoc(name = "config", description = "Configuration that will be used."),
            returnDescription = "The new instance of the IMAP resource based on the defined configuration."
    )
    public IMAP init(IMAPConfig config) {
        return new IMAP(
                getProteu(),
                getHili(),
                config
        );
    }

    @MethodDoc(
            description = "Starts a new custom configuration.",
            parameters = @ParameterDoc(name = "config", description = "Configuration definition data structure."),
            returnDescription = "Configuration object loaded from received data."
    )
    public IMAPConfig config(Values values) {
        IMAPConfig config = new IMAPConfig();
        config.setEnabled(values.getBoolean("enabled", config.isEnabled()));
        config.setDebug(values.getBoolean("debug", config.isDebug()));
        config.setProtocol(values.getString("protocol", config.getProtocol()));
        config.setHost(values.getString("host", config.getHost()));
        config.setPort(values.getInt("port", config.getPort()));
        config.setSSL(values.getBoolean("ssl", config.isSSL()));
        config.setTLS(values.getBoolean("tls", config.isTLS()));
        config.setSocketFactoryFallback(values.getBoolean("socketFactoryFallback", config.isSocketFactoryFallback()));
        config.setSocketFactoryClass(values.getString("socketFactoryClass", config.getSocketFactoryClass()));
        config.setSocketFactoryPort(values.getInt("socketFactoryPort", config.getSocketFactoryPort()));
        config.setQuitWait(values.getBoolean("quitWait", config.isQuitWait()));
        config.setAuthMechanisms(values.getString("authMechanisms", config.getAuthMechanisms()));
        config.setAuthNTLMDomain(values.getString("authNTLMDomain", config.getAuthNTLMDomain()));
        config.setUsername(values.getString("username", config.getUsername()));
        config.setPassword(values.getString("password", config.getPassword()));
        return config;
    }

    @MethodDoc(
            description = "Gets the configuration that is being used.",
            returnDescription = "Object of the active configuration."
    )
    public IMAPConfig getConfig() {
        return config;
    }
    public IMAPConfig config() {
        return getConfig();
    }

    @MethodDoc(
            description = "Defines another configuration to be used.",
            parameters = @ParameterDoc(name = "config", description = "Definition of the new configuration."),
            returnDescription = "Current IMAP object."
    )
    public IMAP setConfig(IMAPConfig config) {
        this.config = config;
        return this;
    }
    public IMAP config(IMAPConfig config) {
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
            returnDescription = "Current IMAP object."
    )
    public IMAP setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    public IMAP enabled(boolean enabled) {
        return setEnabled(enabled);
    }

    @MethodDoc(
            description = "Returns the IMAPClient object where the resource settings are located.",
            returnDescription = "IMAPClient object."
    )
    public IMAPClient getClient() {
        return client;
    }

    @MethodDoc(
            description = "Defines a new SMTP configuration different from the current one.",
            parameters = @ParameterDoc(name = "smtp", description = "SMTP configuration to be used."),
            returnDescription = "Current IMAP resource."
    )
    public IMAP with(SMTP smtp) {
        client.with(smtp.getTransport());
        return this;
    }

    @MethodDoc(
            description = "Makes the connection to the IMAP server.",
            returnDescription = "IMAPClient object."
    )
    public IMAP connect() {
        client.connect();
        return this;
    }

    @MethodDoc(
            description = "Opens the server's INBOX folder (reading mode).",
            parameters = @ParameterDoc(name = "name", description = "INBOX folder name."),
            returnDescription = "Current IMAP resource."
    )
    public IMAP openFolder(String name) {
        client.openFolder(name);
        return this;
    }

    @MethodDoc(
            description = "Opens the server's INBOX folder, however, specifying whether it is in writing mode or not.",
            parameters = {
                    @ParameterDoc(name = "name", description = "INBOX folder name."),
                    @ParameterDoc(name = "write", description = "Whether or not it is in writing mode.")
            },
            returnDescription = "Current IMAP resource."
    )
    public IMAP openFolder(String name, boolean write) {
        client.openFolder(name, write);
        return this;
    }

    @MethodDoc(
            description = "Returns the size (in bytes) of messages in an IMAP folder.",
            returnDescription = "The size (in bytes) of messages."
    )
    public int size() {
        return client.size();
    }

    @MethodDoc(
            description = "Deletes messages from an IMAP folder and returns the size (in bytes) of deleted messages.",
            returnDescription = "Size (in bytes) of deleted messages."
    )
    public int deletedSize() {
        return client.deletedSize();
    }

    @MethodDoc(
            description = "Returns the size (in bytes) of new (unread) messages in an IMAP folder.",
            returnDescription = "Size (in bytes) of new (unread) messages."
    )
    public int newSize() {
        return client.newSize();
    }


    @MethodDoc(
            description = "Returns the size (in bytes) of all unread messages in an IMAP folder.",
            returnDescription = "Size (in bytes) of unread messages."
    )
    public int unreadSize() {
        return client.unreadSize();
    }

    @MethodDoc(
            description = "Returns all messages contained in the folder.",
            returnDescription = "Message list."
    )
    public List<Mail> mails() {
        return getMails();
    }

    @IgnoreDoc
    public List<Mail> getMails() {
        return client.getMails();
    }

    @MethodDoc(
            description = "Returns a specific range of messages contained in the IMAP folder.",
            parameters = {
                    @ParameterDoc(name = "start", description = "First message index"),
                    @ParameterDoc(name = "start", description = "Index of last message.")
            },
            returnDescription = "Message list."
    )
    public List<Mail> mails(int start, int end) {
        return getMails(start, end);
    }

    @IgnoreDoc
    public List<Mail> getMails(int start, int end) {
        return client.getMails(start, end);
    }

    @MethodDoc(
            description = "Returns a specific message in the IMAP folder.",
            parameters = @ParameterDoc(name = "position", description = "Message index"),
            returnDescription = "Message."
    )
    public Mail mail(int position) {
        return client.getMail(position);
    }

    @IgnoreDoc
    public Mail getMail(int position) {
        return client.getMail(position);
    }

    @MethodDoc(
            description = "Closes and terminates the connection to the current IMAP folder."
    )
    @Override
    public void close() throws Exception {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
