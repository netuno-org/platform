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

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ErrorException;
import org.netuno.tritao.resource.util.ResourceException;

import java.net.InetAddress;
import java.net.Socket;
import java.util.Map;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.psamata.io.File;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;

/**
 * Remote (Web Client) - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "remote")
@LibraryDoc(
        title = "Remote",
        introduction = "Remote API invocation resource.\n\n"
                + "Remote facilitates this integration and makes it simple to integrate "
                + "with external web services via REST and SOAP."
)
public class Remote extends org.netuno.psamata.net.Remote {

    private Proteu proteu = null;
    private Hili hili = null;

    public String name = "default";

    public Remote(Proteu proteu, Hili hili) {
        super();
        this.proteu = proteu;
        this.hili = hili;
    }

    public Remote(Proteu proteu, Hili hili, String name) {
        super();
        this.proteu = proteu;
        this.hili = hili;
        this.name = name;
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        proteu.getConfig().set("_remote", proteu.getConfig().getValues("_app:config").getValues("remote"));
    }

    @MethodDoc(
            description = "Starts a new Remote.",
            returnDescription = "New Remote instance."
    )
    public Remote init() {
        return new Remote(proteu, hili);
    }

    @MethodDoc(
            description = "Starts a new Remote based on the configuration key.",
            parameters = @ParameterDoc(name = "configName", description = "Name of the configuration that will be used."),
            returnDescription = "New Remote instance."
    )
    public Remote init(String configName) throws ResourceException {
        try {
            if (proteu.getConfig().hasKey("_remote")) {
                if (configName == null || configName.isEmpty()) {
                    throw new ResourceException("Invalid config name.");
                }
                if (proteu.getConfig().getValues("_remote").hasKey(configName)) {
                    Values config = proteu.getConfig().getValues("_remote").getValues(configName).cloneJSON();
                    config.set("name", configName);
                    return init(config);
                }
                throw new ResourceException("App config without Remote to " + configName + ".");
            }
            throw new ResourceException("App config without Remote.");
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the Remote configuration.", e);
        }
    }
    
    public Remote init(Values config) throws ResourceException {
        Remote remote = new Remote(
                proteu,
                hili,
                config.getString("name")
        );
        if (config.hasKey("urlPrefix")) {
            remote.setURLPrefix(
                    Config.getFullOrLocalURL(proteu, config.getString("urlPrefix"))
            );
        }
        if (config.hasKey("url")) {
            if (remote.getURLPrefix().isEmpty()) {
                remote.setURL(
                    Config.getFullOrLocalURL(
                            proteu,
                            config.getString("url")
                    )
                );
            } else {
                remote.setURL(config.getString("url"));
            }
        }
        if (config.hasKey("text") && config.getBoolean("text")) {
            remote.asText();
        }
        if (config.hasKey("form") && config.getBoolean("form")) {
            remote.asForm();
        }
        if (config.hasKey("json") && config.getBoolean("json")) {
            remote.asJSON();
        }
        if (config.hasKey("connectTimeout") && config.getInt("connectTimeout") > 0) {
            remote.setConnectTimeout(config.getInt("connectTimeout"));
        }
        if (config.hasKey("readTimeout") && config.getInt("readTimeout") > 0) {
            remote.setReadTimeout(config.getInt("readTimeout"));
        }
        if (config.hasKey("data") && config.getValues("data") != null) {
            remote.setData(config.getValues("data"));
        }
        if (config.hasKey("authorization")) {
            Values authorizationConfig = config.getValues("authorization");
            if (authorizationConfig != null && authorizationConfig.hasKey("username") && authorizationConfig.hasKey("password")) {
                remote.setAuthorization(authorizationConfig.getString("username"), authorizationConfig.getString("password"));
            } else {
                remote.setAuthorization(config.getString("authorization"));
            }
        }
        return remote;
    }

    @MethodDoc(
            description = "Defines whether to follow redirects on the remote connection.",
            parameters = @ParameterDoc(name = "followRedirects", description = "Whether or not to follow redirects."),
            returnDescription = "The current Remote instance."
    )
    public Remote setFollowRedirects(boolean followRedirects) {
        super.setFollowRedirects(followRedirects);
        return this;
    }

    @MethodDoc(
            description = "Defines the character encoding to be used for the remote connection.",
            parameters = @ParameterDoc(name = "charset", description = "Character encoding code."),
            returnDescription = "The current Remote instance."
    )
    public Remote setCharset(String charset) {
        super.setCharset(charset);
        return this;
    }

    @MethodDoc(
            description = "Defines the type of content to be used for the remote connection.",
            parameters = @ParameterDoc(name = "contentType", description = "Content type code."),
            returnDescription = "The current Remote instance."
    )
    public Remote setContentType(String contentType) {
        super.setContentType(contentType);
        return this;
    }

    @MethodDoc(
            description = "Defines the parameterization of the query string data, that is, the parameters with data passed in the address of the remote connection.",
            parameters = @ParameterDoc(name = "data", description = "Parameter map with data to be passed in the URL."),
            returnDescription = "The current Remote instance."
    )
    public Remote setQS(Values data) {
        this.data = data;
        return this;
    }

    @MethodDoc(
            description = "Defines the parameterization of the query string data, that is, the parameters with data passed in the address of the remote connection.",
            parameters = @ParameterDoc(name = "data", description = "Parameter map with data to be passed in the URL."),
            returnDescription = "The current Remote instance."
    )
    public Remote setQueryString(Values data) {
        this.data = data;
        return this;
    }

    @MethodDoc(
            description = "Defines the parameterization of the data that will be sent as content of the remote connection, via POST or PUT.",
            parameters = @ParameterDoc(name = "data", description = "Parameter map with data to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setData(Values data) {
        this.data = data;
        return this;
    }

    @MethodDoc(
            description = "Defines that the content will be received in application/json format.",
            returnDescription = "The current Remote instance."
    )
    public Remote acceptJSON() {
        super.acceptJSON();
        return this;
    }

    @MethodDoc(
            description = "Defines that the data content will be submitted in the application/x-www-form-urlencoded format.",
            returnDescription = "The current Remote instance."
    )
    public Remote asForm() {
        super.asForm();
        return this;
    }

    @MethodDoc(
            description = "Defines that the data content will be submitted in the application/json format.",
            returnDescription = "The current Remote instance."
    )
    public Remote asJSON() {
        super.asJSON();
        return this;
    }

    @MethodDoc(
            description = "Defines that the data content will be submitted in the text/plain format.",
            returnDescription = "The current Remote instance."
    )
    public Remote asText() {
        super.asText();
        return this;
    }

    @MethodDoc(
            description = "Defines that the data content will be submitted in the multipart/form-data format.",
            returnDescription = "The current Remote instance."
    )
    public Remote asMultipartFormData() {
        super.asMultipartFormData();
        return this;
    }
    
    @MethodDoc(
            description = "Forces data to be sent in the HTTP request body, even in the case of the <code>GET</code> method.",
            returnDescription = "The current Remote instance."
    )
    public Remote alwaysBodyData() {
        super.alwaysBodyData();
        return this;
    }

    @MethodDoc(
            description = "Forces data to be sent in the HTTP request body, even in the case of the <code>GET</code> method.",
            parameters = @ParameterDoc(
                    name = "alwaysDataBody",
                    description = "Defines whether the data should always be sent in the body of the HTTP communication that will be sent over the remote connection."
            ),
            returnDescription = "The current Remote instance."
    )
    public Remote setAlwaysBodyData(boolean alwaysBodyData) {
        super.setAlwaysBodyData(alwaysBodyData);
        return this;
    }

    @MethodDoc(
            description = "Defines the exact authorization content that will go in the header of the communication that will be sent over the remote connection.",
            parameters = @ParameterDoc(
                    name = "authorization",
                    description = "Content of the authorization to be submitted."
            ),
            returnDescription = "The current Remote instance."
    )
    public Remote setAuthorization(String authorization) {
        super.setAuthorization(authorization);
        return this;
    }
    
    @MethodDoc(
            description = "Defines the content of the basic authorization with user and password that will go in the header of the communication that will be sent over the remote connection.",
            parameters = {
                    @ParameterDoc(
                            name = "username",
                            description = "Username of the authorization to be submitted."
                    ),
                    @ParameterDoc(
                            name = "password",
                            description = "Password of the authorization to be submitted."
                    )
            },
            returnDescription = "The current Remote instance."
    )
    public Remote setAuthorization(String username, String password) {
        super.setAuthorization(username, password);
        return this;
    }

    @MethodDoc(
            description = "Sets the address of the remote connection.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setURL(String url) {
        super.setURL(url);
        return this;
    }

    @MethodDoc(
            description = "Sets the prefix of the address of the remote connection.",
            parameters = @ParameterDoc(name = "url", description = "Address prefix to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setURLPrefix(String url) {
        super.setURLPrefix(url);
        return this;
    }

    @MethodDoc(
            description = "Defines that the content data received by the remote connection is in binary format, such as downloading files, images, zip, etc...",
            returnDescription = "The current Remote instance."
    )
    public Remote asBinary() {
        super.asBinary();
        return this;
    }

    @MethodDoc(
            description = "Defines that the content data received by the remote connection is in binary format, such as downloading files, images, zip, etc...",
            parameters = @ParameterDoc(name = "binary", description = "Whether it will be a file download."),
            returnDescription = "The current Remote instance."
    )
    public Remote setBinary(boolean binary) {
        super.setBinary(binary);
        return this;
    }

    @MethodDoc(
            description = "Sets the SOAP address of the remote connection.",
            parameters = @ParameterDoc(name = "soapURL", description = "SOAP address to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setSOAPURL(String soapURL) {
        super.setSOAPURL(soapURL);
        return this;
    }

    @MethodDoc(
            description = "Defines the SOAP \"action\" (operation, method, etc.) of the remote connection.",
            parameters = @ParameterDoc(
                    name = "soapAction",
                    description = "SOAP action (operation or method) that will be invoked on submission."
            ),
            returnDescription = "The current Remote instance."
    )
    public Remote setSOAPAction(String soapAction) {
        super.setSOAPAction(soapAction);
        return this;
    }

    @MethodDoc(
            description = "Defines the SOAP namespace on the remote connection.",
            parameters = @ParameterDoc(name = "soapNS", description = "SOAP namespace for submission."),
            returnDescription = "The current Remote instance."
    )
    public Remote setSOAPNS(String soapNS) {
        super.setSOAPNS(soapNS);
        return this;
    }

    @MethodDoc(
            description = "Defines the data to be submitted as form to the remote connection.",
            parameters = @ParameterDoc(name = "formData", description = "Form data to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setFormData(Values formData) {
        super.setFormData(formData);
        return this;
    }

    @MethodDoc(
            description = "Defines the header of the request that is submitted on the remote connection.",
            parameters = @ParameterDoc(name = "requestHeader", description = "Header data of the request to be submitted."),
            returnDescription = "The current Remote instance."
    )
    public Remote setHeader(Values requestHeader) {
        super.setHeader(requestHeader);
        return this;
    }

    @MethodDoc(
            description = "Defines the default data if there is no other data defined to be sent over the remote connection.",
            parameters = @ParameterDoc(
                    name = "requestHeader",
                    description = "Default data that will be submitted if there is no other data defined."
            ),
            returnDescription = "The current Remote instance."
    )
    public Remote setDefaultSubmitData(String defaultSubmitData) {
        super.setDefaultSubmitData(defaultSubmitData);
        return this;
    }
    
    @MethodDoc(
            description = "Sets the timeout to stabilize the remote connection.",
            parameters = @ParameterDoc(name = "timeout", description = "Timeout in milliseconds."),
            returnDescription = "The current Remote instance."
    )
    public Remote setConnectTimeout(int timeout) {
        super.setConnectTimeout(timeout);
        return this;
    }
    
    @MethodDoc(
            description = "Sets the time limit for reading data.",
            parameters = @ParameterDoc(name = "timeout", description = "Timeout in milliseconds."),
            returnDescription = "The current Remote instance."
    )
    public Remote setReadTimeout(int timeout) {
        super.setReadTimeout(timeout);
        return this;
    }

    @MethodDoc(
            description = "Submit the request for remote connection using the GET method.",
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse get() {
        return new RemoteResponse(proteu, super.get());
    }

    @MethodDoc(
            description = "Submit the request for remote connection using the POST method.",
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse post() {
        return new RemoteResponse(proteu, super.post());
    }

    @MethodDoc(
            description = "Submit the request for remote connection using the PUT method.",
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse put() {
        return new RemoteResponse(proteu, super.put());
    }
    
    @MethodDoc(
            description = "Submit the request for remote connection using the PATCH method.",
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse patch() {
        return new RemoteResponse(proteu, super.patch());
    }

    @MethodDoc(
            description = "Submit the request for remote connection using the DELETE method.",
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse delete() {
        return new RemoteResponse(proteu, super.delete());
    }

    @MethodDoc(
            description = "With the assigned address it submits the request for remote connection using the GET method.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse get(String url) {
        return new RemoteResponse(proteu, super.get(url));
    }

    @MethodDoc(
            description = "With the assigned address it submits the request for remote connection using the POST method.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse post(String url) {
        return new RemoteResponse(proteu, super.post(url));
    }

    @MethodDoc(
            description = "With the assigned address it submits the request for remote connection using the PUT method.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse put(String url) {
        return new RemoteResponse(proteu, super.put(url));
    }

    @MethodDoc(
            description = "With the assigned address it submits the request for remote connection using the PATCH method.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse patch(String url) {
        return new RemoteResponse(proteu, super.patch(url));
    }

    @MethodDoc(
            description = "With the assigned address it submits the request for remote connection using the DELETE method.",
            parameters = @ParameterDoc(name = "url", description = "Address to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse delete(String url) {
        return new RemoteResponse(proteu, super.delete(url));
    }

    @MethodDoc(
            description = "With the assigned address and data map, submit the request for remote connection using the GET method.",
            parameters = {
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse get(String url, Map data) {
        return new RemoteResponse(proteu, super.get(url, data));
    }

    @MethodDoc(
            description = "With the assigned address and data map, submit the request for remote connection using the POST method.",
            parameters = {
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse post(String url, Map data) {
        return new RemoteResponse(proteu, super.post(url, data));
    }

    @MethodDoc(
            description = "With the assigned address and data map, submit the request for remote connection using the PUT method.",
            parameters = {
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse put(String url, Map data) {
        return new RemoteResponse(proteu, super.put(url, data));
    }

    @MethodDoc(
            description = "With the assigned address and data map, submit the request for remote connection using the PATCH method.",
            parameters = {
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse patch(String url, Map data) {
        return new RemoteResponse(proteu, super.patch(url, data));
    }

    @MethodDoc(
            description = "With the assigned address and data map, submit the request for remote connection using the DELETE method.",
            parameters = {
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    @Override
    public RemoteResponse delete(String url, Map data) {
        return new RemoteResponse(proteu, super.delete(url, data));
    }
    
    @Override
    public RemoteResponse get(String url, Values data) {
        return new RemoteResponse(proteu, super.get(url, data));
    }
    
    @Override
    public RemoteResponse post(String url, Values data) {
        return new RemoteResponse(proteu, super.post(url, data));
    }
    
    @Override
    public RemoteResponse put(String url, Values data) {
        return new RemoteResponse(proteu, super.put(url, data));
    }
    
    @Override
    public RemoteResponse patch(String url, Values data) {
        return new RemoteResponse(proteu, super.patch(url, data));
    }
    
    @Override
    public RemoteResponse delete(String url, Values data) {
        return new RemoteResponse(proteu, super.delete(url, data));
    }

    @MethodDoc(
            description = "With the map of assigned data it submits the request for remote connection through the GET method.",
            parameters = @ParameterDoc(name = "data", description = "Data map to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse get(Map data) {
        return new RemoteResponse(proteu, super.get(data));
    }

    @MethodDoc(
            description = "With the map of assigned data it submits the request for remote connection through the POST method.",
            parameters = @ParameterDoc(name = "data", description = "Data map to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse post(Map data) {
        return new RemoteResponse(proteu, super.post(data));
    }

    @MethodDoc(
            description = "With the map of assigned data it submits the request for remote connection through the PUT method.",
            parameters = @ParameterDoc(name = "data", description = "Data map to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse put(Map data) {
        return new RemoteResponse(proteu, super.put(data));
    }

    @MethodDoc(
            description = "With the map of assigned data it submits the request for remote connection through the PATCH method.",
            parameters = @ParameterDoc(name = "data", description = "Data map to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse patch(Map data) {
        return new RemoteResponse(proteu, super.patch(data));
    }

    @MethodDoc(
            description = "With the map of assigned data it submits the request for remote connection through the DELETE method.",
            parameters = @ParameterDoc(name = "data", description = "Data map to be submitted."),
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse delete(Map data) {
        return new RemoteResponse(proteu, super.delete(data));
    }
    
    public RemoteResponse get(Values data) {
        return new RemoteResponse(proteu, super.get(data));
    }

    public RemoteResponse post(Values data) {
        return new RemoteResponse(proteu, super.post(data));
    }

    public RemoteResponse put(Values data) {
        return new RemoteResponse(proteu, super.put(data));
    }

    public RemoteResponse patch(Values data) {
        return new RemoteResponse(proteu, super.patch(data));
    }

    public RemoteResponse delete(Values data) {
        return new RemoteResponse(proteu, super.delete(data));
    }

    @MethodDoc(
            description = "Through the HTTP method and assigned data map it submits the data as JSON for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submitJSON(String method, Values data) {
        return new RemoteResponse(proteu, super.submitJSON(method, data));
    }
    
    public RemoteResponse submitJSON(String method, Map data) {
        return new RemoteResponse(proteu, super.submitJSON(method, data));
    }

    @MethodDoc(
            description = "Through the HTTP method, address and assigned data map it submits the data as JSON for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submitJSON(String method, String url, Values data) {
        return new RemoteResponse(proteu, super.submitJSON(method, url, data));
    }
    
    public RemoteResponse submitJSON(String method, String url, Map data) {
        return new RemoteResponse(proteu, super.submitJSON(method, url, data));
    }

    @MethodDoc(
            description = "Through the HTTP method and assigned data map it submits the data as form for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submitForm(String method, Values data) {
        return new RemoteResponse(proteu, super.submitForm(method, data));
    }
    
    public RemoteResponse submitForm(String method, Map data) {
        return new RemoteResponse(proteu, super.submitForm(method, data));
    }

    @MethodDoc(
            description = "Through the HTTP method and assigned data map it submits the data as form for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submitForm(String method, String url, Values data) {
        return new RemoteResponse(proteu, super.submitForm(method, url, data));
    }
    
    public RemoteResponse submitForm(String method, String url, Map data) {
        return new RemoteResponse(proteu, super.submitForm(method, url, data));
    }

    @MethodDoc(
            description = "Through the HTTP method and assigned address it submits to the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submit(String method, String url) {
        return new RemoteResponse(proteu, super.submit(method, url));
    }

    @MethodDoc(
            description = "Through the HTTP method, address and assigned data, submit for remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submit(String method, String url, String data) {
        return new RemoteResponse(proteu, super.submit(method, url, data));
    }

    public RemoteResponse submit(String method, String url, Values data) {
        return new RemoteResponse(proteu, super.submit(method, url, data));
    }
    
    public RemoteResponse submit(String method, String url, Map data) {
        return new RemoteResponse(proteu, super.submit(method, url, data));
    }

    @MethodDoc(
            description = "Through the HTTP method, address, query string, content type and assigned data, it submits to the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "querystring", description = "Data for the querystring."),
                    @ParameterDoc(name = "contentType", description = "Content type code."),
                    @ParameterDoc(name = "data", description = "Data to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse submit(String method, String url, Values qs, String contentType, String data) {
        try {
            return new RemoteResponse(proteu, super.submit(method, url, qs, contentType, data));
        } catch (Throwable t) {
            throw new ErrorException(proteu, hili, "Remote " + name + " requesting " + method.toUpperCase() + " " + url + " failed", t);
        }
    }
    
    public RemoteResponse submit(String method, String url, Map qs, String contentType, String data) {
        try {
            return new RemoteResponse(proteu, super.submit(method, url, qs, contentType, data));
        } catch (Throwable t) {
            throw new ErrorException(proteu, hili, "Remote " + name + " requesting " + method.toUpperCase() + " " + url + " failed", t);
        }
    }

    @MethodDoc(
            description = "Through the HTTP method and assigned address it submits as JSON for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse json(String method, String url) {
        return new RemoteResponse(proteu, super.json(method, url));
    }

    @MethodDoc(
            description = "Through the HTTP method, address and assigned data map it submits the data as JSON for the remote connection.",
            parameters = {
                    @ParameterDoc(name = "method", description = "HTTP method code."),
                    @ParameterDoc(name = "url", description = "Address to be submitted."),
                    @ParameterDoc(name = "data", description = "Data map to be submitted.")
            },
            returnDescription = "Submission response, with status, header, content, etc."
    )
    public RemoteResponse json(String method, String url, Values data) {
        return new RemoteResponse(proteu, super.json(method, url, data));
    }
    
    public RemoteResponse json(String method, String url, Map data) {
        return new RemoteResponse(proteu, super.json(method, url, data));
    }
    
    public RemoteResponse json(String method, String url, String data) {
        return new RemoteResponse(proteu, super.json(method, url, data));
    }

    @MethodDoc(
            description = "Gets the IP address of a host.",
            parameters = @ParameterDoc(name = "host", description = "Host name."),
            returnDescription = "Host IP address."
    )
    public Response hostAddress(String host) {
        Response response = new Response();
        long time = System.currentTimeMillis();
        try {
            InetAddress target = InetAddress.getByName(host);
            String hostAddress = target.getHostAddress();
            response.setHost(hostAddress);
            response.setContent(hostAddress);
        } catch (Exception e) {
            response.setError(e);
        }
        response.setTime(System.currentTimeMillis() - time);
        return response;
    }
    public Response getHostAddress(String host) {
        return hostAddress(host);
    }

    @MethodDoc(
            description = "Checks whether the server name or IP is available.",
            parameters = {
                    @ParameterDoc(name = "host", description = "Server name or IP."),
                    @ParameterDoc(name = "timeout", description = "Timeout to perform ping in milliseconds.")
            },
            returnDescription = "Indicates whether the address is available."
    )
    public Response ping(String host, int timeout) {
        Response response = new Response();
        long time = System.currentTimeMillis();
        try {
            InetAddress target = InetAddress.getByName(host);
            if (target.isReachable(timeout)) {
                response.setStatusCode(200);
            }
        } catch (Exception e) {
            response.setError(e);
        }
        response.setTime(System.currentTimeMillis() - time);
        return response;
    }
    public Response ping(String host) {
        return ping(host, 1000);
    }

    @MethodDoc(
            description = "Checks if the port is available for a server name or IP.",
            parameters = {
                    @ParameterDoc(name = "host", description = "Server name or IP."),
                    @ParameterDoc(name = "port", description = "Port number.")
            },
            returnDescription = "Indicates whether the port is available."
    )
    public Response portListening(String host, int port) {
        Response response = new Response();
        long time = System.currentTimeMillis();
        try {
            InetAddress target = InetAddress.getByName(host);
            Socket socket = new Socket(target, port);
            socket.close();
            response.setStatusCode(200);
        } catch (Exception e) {
            response.setError(e);
        }
        response.setTime(System.currentTimeMillis() - time);
        return response;
    }

    @LibraryDoc(
            title = "RemoteResponse",
            introduction = "Object that contains the details of the response obtained through the remote connection, when using the Remote resource."
    )
    public class RemoteResponse extends org.netuno.psamata.net.Remote.Response {
        private Proteu proteu = null;

        public RemoteResponse(Proteu proteu, org.netuno.psamata.net.Remote.Response response) {
            this.proteu = proteu;
            this.setTime(response.time);
            this.setMethod(response.method);
            this.setURL(response.url);
            this.setStatusCode(response.statusCode);
            this.setHeader(response.header);
            this.setBytes(response.bytes);
            this.setContent(response.content);
            this.setError(response.error);
        }

        public RemoteResponse time(long time) {
            super.method(method);
            return this;
        }

        public RemoteResponse setTime(long time) {
            super.setTime(time);
            return this;
        }
        
        @MethodDoc(
                description = "Defines the HTTP method code that was used for the remote connection.",
                parameters = @ParameterDoc(name = "method", description = "HTTP method code."),
                returnDescription = "Remote connection submission response."
        )
        public RemoteResponse method(String method) {
            super.method(method);
            return this;
        }

        public RemoteResponse setMethod(String method) {
            super.setMethod(method);
            return this;
        }

        public Response setURL(String url) {
            super.setURL(url);
            return this;
        }

        public RemoteResponse setStatusCode(int statusCode) {
            super.setStatusCode(statusCode);
            return this;
        }

        public RemoteResponse setHeader(Values header) {
            super.setHeader(header);
            return this;
        }

        public RemoteResponse setBytes(byte[] bytes) {
            super.setBytes(bytes);
            return this;
        }
        
        public File file() {
            return super.file()
                    .ensureJail(Config.getPathAppBase(proteu));
        }
        
        public File getFile() {
            return super.getFile()
                    .ensureJail(Config.getPathAppBase(proteu));
        }

        public RemoteResponse setContent(Object content) {
            super.setContent(content);
            return this;
        }

        public RemoteResponse setError(Throwable error) {
            super.setError(error);
            return this;
        }

        @Override
        public String toString() {
            return super.toString();
        }
    }
}
