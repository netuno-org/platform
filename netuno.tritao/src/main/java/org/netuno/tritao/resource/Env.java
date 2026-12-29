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
import org.netuno.psamata.script.GraalRunner;
import org.netuno.tritao.hili.Hili;

/**
 * Environment - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "env")
@LibraryDoc(
        title = "Env",
        introduction = "Allows you to consult the development environment that is configured " +
                "in the `config.js` file which is found in the root of Netuno.\n\n" +
                "The configuration of the application that has its environment name is used.",
        howToUse = @SourceCodeDoc(
                code = "// Configured in $NETUNO_HOME/config.js:\n" +
                        "config.env = 'development'"
        )
)
public class Env extends ResourceBase {

    public String current = "";

    public final boolean graal = GraalRunner.isGraal();

    public Env(Proteu proteu, Hili hili) {
        super(proteu, hili);
        current = current();
    }

    @MethodDoc(
            description = "Name of the environment that is configured in Netuno.",
            howToUse = @SourceCodeDoc(code = "_out.println(`Current Environment: ${_env.current()}`)"),
            returnDescription = "The name of the current environment."
    )
    public String current() {
        return getProteu().getConfig().getString("_env");
    }

    @MethodDoc(
            description = "Serves to check the current environment, useful in `if` conditions.",
            parameters = @ParameterDoc(
                    name = "name",
                    description = "Compares whether the configured environment name in use is the same as the value passed."
            ),
            returnDescription = "Whether the configured environment has the same name."
    )
    public boolean is(String name) {
        return current().equalsIgnoreCase(name)
                || current().toLowerCase().startsWith(name.toLowerCase())
                || name.toLowerCase().startsWith(current().toLowerCase());
    }

    @MethodDoc(
            description = "Serves to check if you are using Graal.",
            returnDescription = "If Graal is in use, true will be returned."
    )
    public boolean isGraal() {
        return GraalRunner.isGraal();
    }

    public String toString() {
        return current();
    }
}
