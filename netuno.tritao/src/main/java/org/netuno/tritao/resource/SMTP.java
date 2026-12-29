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

import org.apache.logging.log4j.LogManager;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.File;
import org.netuno.psamata.io.OutputStream;
import org.netuno.psamata.mail.Mail;
import org.netuno.psamata.mail.SMTPConfig;
import org.netuno.psamata.mail.SMTPTransport;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ResourceException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TimeZone;

/**
 * SMTP Client - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "smtp")
@LibraryDoc(
        title = "SMTP",
        introduction = "Resource for sending e-mail via SMTP."
)
public class SMTP extends ResourceBase {
    private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(SMTP.class);

    public String key = "";
    public SMTPConfig config = null;
    public boolean enabled = false;
    public String from = "";
    public String to = "";
    public String bcc = "";
    public String cc = "";
    public String replyTo = "";
    public String subjectPrefix = "";
    public String subject = "";
    public String text = "";
    public String html = "";
    public String multipartSubtype = "";

    private SMTPTransport transport = null;

    public SMTP(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    private SMTP(Proteu proteu, Hili hili, String key, SMTPConfig smtpConfig) {
        super(proteu, hili);
        this.key = key;
        this.transport = new SMTPTransport(smtpConfig);
        this.config = smtpConfig;
        this.enabled = smtpConfig.isEnabled();
        this.from = smtpConfig.getFrom();
        this.to = smtpConfig.getTo();
        this.bcc = smtpConfig.getBcc();
        this.cc = smtpConfig.getCc();
        this.replyTo = smtpConfig.getReplyTo();
        this.subjectPrefix = smtpConfig.getSubjectPrefix();
        this.subject = smtpConfig.getSubject();
        this.text = smtpConfig.getText();
        this.html = smtpConfig.getHTML();
        this.multipartSubtype = smtpConfig.getMultipartSubtype();
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_smtp", getProteu().getConfig().getValues("_app:config").getValues("smtp"));
    }

    @MethodDoc(
            description = "Starts a new instance of SMTP using the SMTP configuration of the `default` key.",
            returnDescription = "The new instance of the SMTP resource based on the `default` SMTP configuration."
    )
    public SMTP init() throws ResourceException {
        if (getProteu().getConfig().hasKey("_smtp")) {
            if (getProteu().getConfig().getValues("_smtp").hasKey("default")) {
                return new SMTP(
                        getProteu(),
                        getHili(),
                        "default",
                        config(getProteu().getConfig().getValues("_smtp").getValues("default"))
                );
            }
        }
        throw new ResourceException("App config without default SMTP.");
    }

    @MethodDoc(
            description = "Starts a new instance of SMTP from a specific configuration.",
            parameters = @ParameterDoc(
                    name = "configKey",
                    description = "Key of the SMTP configuration that will be used."
            ),
            returnDescription = "The new instance of the SMTP resource based on the specified SMTP configuration."
    )
    public SMTP init(String configKey) throws ResourceException {
        try {
            if (getProteu().getConfig().hasKey("_smtp")) {
                if (configKey == null || configKey.isEmpty()) {
                    throw new ResourceException("Invalid config name.");
                }
                if (getProteu().getConfig().getValues("_smtp").hasKey(configKey)) {
                    return new SMTP(
                            getProteu(),
                            getHili(),
                            configKey,
                            config(getProteu().getConfig().getValues("_smtp").getValues(configKey))
                    );
                }
                throw new ResourceException("App config without SMTP to " + configKey + ".");
            }
            throw new ResourceException("App config without SMTP.");
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the SMTP configuration.", e);
        }
    }

    @MethodDoc(
            description = "Starts a new instance of SMTP from a configuration that is defined in its own configuration object.",
            parameters = @ParameterDoc(name = "config", description = "Configuration that will be used."),
            returnDescription = "The new instance of the SMTP resource based on the defined configuration."
    )
    public SMTP init(SMTPConfig config) {
        return new SMTP(
                getProteu(),
                getHili(),
                "",
                config
        );
    }

    @MethodDoc(
            description = "Gets the SMTP configuration key that is being used.",
            returnDescription = "Name of the SMTP configuration key being used."
    )
    public String key() {
        return key;
    }

    public String getKey() {
        return key();
    }

    @MethodDoc(
            description = "Starts a new custom configuration.",
            parameters = @ParameterDoc(name = "config", description = "Configuration definition data structure."),
            returnDescription = "Configuration object loaded from received data."
    )
    public SMTPConfig config(Values values) {
        SMTPConfig config = new SMTPConfig();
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
        config.setFrom(values.getString("from", config.getFrom()));
        config.setTo(values.getString("to", config.getTo()));
        config.setCc(values.getString("cc", config.getCc()));
        config.setBcc(values.getString("bcc", config.getBcc()));
        config.setReplyTo(values.getString("replyTo", config.getReplyTo()));
        config.setSubjectPrefix(values.getString("subjectPrefix", config.getSubjectPrefix()));
        config.setSubject(values.getString("subject", config.getSubject()));
        config.setText(values.getString("text", config.getText()));
        config.setHTML(values.getString("html", config.getHTML()));
        config.setMultipartSubtype(values.getString("multipartSubtype", config.getMultipartSubtype()));
        return config;
    }

    @MethodDoc(
            description = "Gets the configuration that is being used.",
            returnDescription = "Object of the active configuration."
    )
    public SMTPConfig getConfig() {
        return config;
    }
    public SMTPConfig config() {
        return getConfig();
    }

    @MethodDoc(
            description = "Defines another configuration to be used.",
            parameters = @ParameterDoc(name = "config", description = "Definition of the new configuration."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setConfig(SMTPConfig config) {
        this.config = config;
        return this;
    }
    public SMTP config(SMTPConfig config) {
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
            returnDescription = "Current SMTP object."
    )
    public SMTP setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    public SMTP enabled(boolean enabled) {
        return setEnabled(enabled);
    }

    @MethodDoc(
            description = "Gets the sender's e-mail address.",
            returnDescription = "The e-mail address of the sender."
    )
    public String getFrom() {
        return from;
    }
    public String from() {
        return getFrom();
    }

    @MethodDoc(
            description = "Sets the sender's e-mail address.",
            parameters = @ParameterDoc(name = "from", description = "The e-mail address of the sender."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setFrom(String from) {
        this.from = from;
        return this;
    }
    public SMTP from(String from) {
        return setFrom(from);
    }
    
    @MethodDoc(
            description = "Gets the recipient's e-mail address.",
            returnDescription = "The recipient's e-mail address."
    )
    public String getTo() {
        return to;
    }
    public String to() {
        return getTo();
    }

    @MethodDoc(
            description = "Sets the recipient's e-mail address.",
            parameters = @ParameterDoc(name = "to", description = "The recipient's e-mail address."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setTo(String to) {
        this.to = to;
        return this;
    }
    public SMTP to(String to) {
        return setTo(to);
    }

    @MethodDoc(
            description = "Gets whoever receives a copy of the e-mail.",
            returnDescription = "The e-mail of whoever will receive the e-mail as a copy."
    )
    public String getCc() {
        return cc;
    }
    public String cc() {
        return getCc();
    }

    @MethodDoc(
            description = "Defines who receives a copy of the e-mail.",
            parameters = @ParameterDoc(
                    name = "cc",
                    description = "The e-mail of whoever will receive the e-mail as a copy."
            ),
            returnDescription = "Current SMTP object."
    )
    public SMTP setCc(String cc) {
        this.cc = cc;
        return this;
    }
    public SMTP cc(String cc) {
        return setCc(cc);
    }
    
    @MethodDoc(
            description = "Gets whoever receives a hidden copy of the e-mail.",
            returnDescription = "The e-mail of whoever will receive the e-mail as a blind copy."
    )
    public String getBcc() {
        return bcc;
    }
    public String bcc() {
        return getBcc();
    }

    @MethodDoc(
            description = "Defines who receives a hidden copy of the e-mail.",
            parameters = @ParameterDoc(
                    name = "bcc",
                    description = "The e-mail of whoever will receive the e-mail as a blind copy."
            ),
            returnDescription = "Current SMTP object."
    )
    public SMTP setBcc(String bcc) {
        this.bcc = bcc;
        return this;
    }
    public SMTP bcc(String bcc) {
        return setBcc(bcc);
    }

    @MethodDoc(
            description = "Gets who should receive the email reply.",
            returnDescription = "The e-mail of whoever will receive the e-mail as a reply."
    )
    public String getReplyTo() {
        return replyTo;
    }
    public String replyTo() {
        return getReplyTo();
    }

    @MethodDoc(
            description = "Defines who should be replied to the email.",
            parameters = @ParameterDoc(
                    name = "replyTo",
                    description = "The e-mail of whoever will receive the e-mail as a reply."
            ),
            returnDescription = "Current SMTP object."
    )
    public SMTP setReplyTo(String replyTo) {
        this.replyTo = replyTo;
        return this;
    }
    public SMTP replyTo(String replyTo) {
        return setReplyTo(replyTo);
    }
    
    @MethodDoc(
            description = "Gets the prefix of the e-mail title.",
            returnDescription = "The prefix of the title that will go in the e-mail."
    )
    public String getSubjectPrefix() {
        return subjectPrefix;
    }
    public String subjectPrefix() {
        return getSubjectPrefix();
    }

    @MethodDoc(
            description = "Defines the prefix of the e-mail title.",
            parameters = @ParameterDoc(
                    name = "subjectPrefix",
                    description = "The prefix of the title that will go in the e-mail."
            ),
            returnDescription = "Current SMTP object."
    )
    public SMTP setSubjectPrefix(String subjectPrefix) {
        this.subjectPrefix = subjectPrefix;
        return this;
    }
    public SMTP subjectPrefix(String subjectPrefix) {
        return setSubjectPrefix(subjectPrefix);
    }
    
    @MethodDoc(
            description = "Gets the title of the email.",
            returnDescription = "The title that will go in the e-mail."
    )
    public String getSubject() {
        return subject;
    }
    public String subject() {
        return getSubject();
    }

    @MethodDoc(
            description = "Sets the title of the e-mail.",
            parameters = @ParameterDoc(name = "subject", description = "The title that will go in the e-mail."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setSubject(String subject) {
        this.subject = subject;
        return this;
    }
    public SMTP subject(String subject) {
        return setSubject(subject);
    }
    
    @MethodDoc(
            description = "Gets the body text of the e-mail.",
            returnDescription = "The text that will go in the e-mail."
    )
    public String getText() {
        return text;
    }
    public String text() {
        return getText();
    }

    @MethodDoc(
            description = "Defines the body text of the e-mail.",
            parameters = @ParameterDoc(name = "text", description = "The text that will go in the e-mail."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setText(String text) {
        this.text = text;
        return this;
    }
    public SMTP text(String text) {
        return setText(text);
    }

    @MethodDoc(
            description = "Gets the HTML of the e-mail body.",
            returnDescription = "The HTML that will go in the e-mail."
    )
    public String getHTML() {
        return html;
    }
    public String html() {
        return getHTML();
    }

    @MethodDoc(
            description = "Defines the HTML of the e-mail body.",
            parameters = @ParameterDoc(name = "html", description = "The HTML that will go in the e-mail."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setHTML(String html) {
        this.html = html;
        return this;
    }
    public SMTP html(String html) {
        return setHTML(html);
    }

    @MethodDoc(
            description = "Gets the multipart subtype, such as `mixed`, `alternative`, `digest` and `parallel`.",
            returnDescription = "The multipart subtype."
    )
    public String getMultipartSubtype() {
        return multipartSubtype;
    }
    public String multipartSubtype() {
        return getMultipartSubtype();
    }

    @MethodDoc(
            description = "Defines the multipart subtype, such as `mixed`, `alternative`, `digest` and `parallel`.",
            parameters = @ParameterDoc(name = "multipartSubtype", description = "The multipart subtype."),
            returnDescription = "Current SMTP object."
    )
    public SMTP setMultipartSubtype(String multipartSubtype) {
        this.multipartSubtype = multipartSubtype;
        return this;
    }
    public SMTP multipartSubtype(String html) {
        return setMultipartSubtype(html);
    }

    @MethodDoc(
            description = "Adds an attachment file to the e-mail.",
            parameters = {
                    @ParameterDoc(name = "name", description = "The name of the attachment."),
                    @ParameterDoc(
                            name = "type",
                            description = "The content type of the attachment, for example image/png, text/html, application/zip, and many others..."
                    ),
                    @ParameterDoc(name = "file", description = "The file."),
                    @ParameterDoc(
                            name = "contentId",
                            description = "The attachment ID to be used in HTML content as `<img src=\"cid:attachment\"/>`."
                    ),
                    @ParameterDoc(
                            name = "inline",
                            description = "Whether or not to be injected into the content."
                    )
            },
            returnDescription = "Current SMTP object."
    )
    public SMTP attachment(String name, String type, File file, String contentId, boolean inline) {
        transport.addAttachment(
                name, type, file, contentId, inline
        );
        return this;
    }
    
    public SMTP attachment(String name, String type, File file, String contentId) {
        transport.addAttachment(
                name, type, file, contentId
        );
        return this;
    }
    
    public SMTP attachment(String name, String type, File file) {
        transport.addAttachment(
                name, type, file
        );
        return this;
    }

    public SMTP attachment(String name, String type, Storage storage, String contentId, boolean inline) {
        transport.addAttachment(
                name, type, storage.file(), contentId, inline
        );
        return this;
    }
    
    public SMTP attachment(String name, String type, Storage storage, String contentId) {
        transport.addAttachment(
                name, type, storage.file(), contentId
        );
        return this;
    }
    
    public SMTP attachment(String name, String type, Storage storage) {
        transport.addAttachment(
                name, type, storage.file()
        );
        return this;
    }

    protected SMTPTransport getTransport() {
        return transport;
    }

    public SMTP with(IMAP imap) {
        transport.with(imap.getClient());
        return this;
    }

    protected java.util.Properties getProperties() {
        return transport.getProperties();
    }

    protected jakarta.mail.Session getSession() {
        return transport.getSession();
    }

    @MethodDoc(
            description = "Performs the sending of the e-mail."
    )
    public void send() {
        if (!enabled) {
            return;
        }
        transport.setFrom(from);
        transport.setTo(to);
        transport.setCc(cc);
        transport.setBcc(bcc);
        transport.setReplyTo(replyTo);
        transport.setSubjectPrefix(subjectPrefix);
        transport.setSubject(subject);
        transport.setText(text);
        transport.setHTML(html);
        transport.setMultipartSubtype(multipartSubtype);
        transport.send();
        sendLog(
                Values.newMap()
                    .set("from", from)
                    .set("to", to)
                    .set("cc", cc)
                    .set("bcc", bcc)
                    .set("subject", subjectPrefix + subject)
        );
    }

    public void send(Mail mail) {
        if (!enabled) {
            return;
        }
        transport.send(mail);
        sendLog(
                Values.newMap()
                        .set("from", mail.from)
                        .set("to", mail.to)
                        .set("cc", mail.cc)
                        .set("bcc", mail.bcc)
                        .set("subject", mail.subject)
        );
    }

    private void sendLog(Values data) {
        data.set("app", org.netuno.tritao.config.Config.getApp(getProteu()));
        data.set("key", key());
        data.set("timezone", TimeZone.getDefault().getID())
                .set("moment", new java.sql.Timestamp(System.currentTimeMillis()).toString());
        try {
            Path logPath = Path.of(org.netuno.cli.Config.getLogsHome(), "smtp-"
                    + new java.sql.Date(System.currentTimeMillis()).toString()
                    .replace("-", "_") + ".log");
            OutputStream.writeToFile(
                    (Files.exists(logPath) && Files.size(logPath) > 0 ?
                            "\n"
                            : "")
                            + data.toJSON(),
                    logPath,
                    true
            );
        } catch(Exception e) {
            logger.error("SMTP send log failed to register.", e);
        }
    }

    public Mail mail() {
        return new Mail()
                .setFrom(from)
                .setTo(Values.of(to.split("[,;]+")))
                .setCc(Values.of(cc.split("[,;]+")))
                .setBcc(Values.of(bcc.split("[,;]+")))
                .setReplyTo(Values.of(replyTo.split("[,;]+")))
                .setSubject(subject)
                .setText(text)
                .setHTML(html)
                .setMultipartSubtype(multipartSubtype);
    }

    public Mail emptyMail() {
        return new Mail();
    }
}
