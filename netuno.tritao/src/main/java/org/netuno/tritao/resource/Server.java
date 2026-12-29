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
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.proteu.Proteu;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.server.ServerConfig;

/**
 * Server - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "server")
@LibraryDoc(
        title = "Server",
        introduction = "Interacts with the server and obtains configuration parameters specified in `config.js`, which is in Netuno root folder."
)
public class Server extends ResourceBase {
    
    public Server(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    @MethodDoc(
            description = "Gets the Netuno server name, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server name in the output:\n"
                            + "_out.print(\n"
                            + "    _server.name()\n"
                            + ")"
            ),
            returnDescription = "Netuno server name."
    )
    public String name() {
        return getName();
    }
    
    @MethodDoc(
            description = "Gets the Netuno server name, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server name in the service output:\n"
                            + "_log.info(\n"
                            + "    _server.getName()\n"
                            + ")"
            ),
            returnDescription = "Netuno server name."
    )
    public String getName() {
        return ServerConfig.getName();
    }
    
    @MethodDoc(
            description = "Gets the configured network hostname or IP of the Netuno server, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server hostname or IP in the logs and in the terminal:\n"
                            + "_log.info(\n"
                            + "    _server.host()\n"
                            + ")"
            ),
            returnDescription = "Network hostname or IP of the Netuno server."
    )
    public String host() {
        return getHost();
    }
    
    @MethodDoc(
            description = "Gets the configured network hostname or IP of the Netuno server, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server hostname or IP in the logs and in the terminal:\n"
                            + "_log.info(\n"
                            + "    _server.getHost()\n"
                            + ")"
            ),
            returnDescription = "Network hostname or IP of the Netuno server."
    )
    public String getHost() {
        return ServerConfig.getHost();
    }
    
    @MethodDoc(
            description = "Gets the configured network port of the Netuno server, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server port in the logs and in the terminal:\n"
                            + "_log.info(\n"
                            + "    `Server port: ${_server.port()}`\n"
                            + ")"
            ),
            returnDescription = "Network port number of the Netuno server."
    )
    public int port() {
        return getPort();
    }
    
    @MethodDoc(
            description = "Gets the configured network port of the Netuno server, specified in config.js in the Netuno root folder.",
            howToUse = @SourceCodeDoc(
                    code = "// Displays the server port in the logs and in the terminal:\n"
                            + "_log.info(\n"
                            + "    `Server port: ${_server.getPort()}`\n"
                            + ")"
            ),
            returnDescription = "Network port number of the Netuno server."
    )
    public int getPort() {
        return ServerConfig.getPort();
    }
    
    @MethodDoc(
            description = "Shuts down the Netuno server.",
            howToUse = @SourceCodeDoc(
                    code = "// Completely shuts down Netuno:\n"
                            + "_server.shutdown()"
            )
    )
    public void shutdown() {
        System.exit(0);
    }
    
    @MethodDoc(
            description = "Shuts down the Netuno server after some time.",
            howToUse = @SourceCodeDoc(
                    code = "// After 10 seconds, completely shuts down Netuno:\n"
                            + "_server.shutdown(10000)"
            ),
            parameters = @ParameterDoc(name = "interval", description = "Delay time before shutting down the server.")
    )
    public void shutdown(int interval) throws InterruptedException {
        new java.util.Timer().schedule( 
            new java.util.TimerTask() {
                @Override
                public void run() {
                    System.exit(0);
                }
            }, 
            interval 
        );
    }

    @MethodDoc(
            description = "Prints a message directly to the Netuno server terminal.",
            parameters = @ParameterDoc(
                    name = "message",
                    description = "Message that will be displayed on the server terminal."
            )
    )
    public void print(String output) {
        System.out.print(output);
    }

    @MethodDoc(
            description = "Prints a line with a message directly to the Netuno server terminal.",
            parameters = @ParameterDoc(
                    name = "message",
                    description = "Message that will be displayed on the server terminal."
            )
    )
    public void println(String output) {
        System.out.println(output);
    }
}
