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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.SafePath;
import org.netuno.psamata.script.ScriptRunner;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ResourceException;
import org.netuno.tritao.sandbox.ScriptResult;
import org.netuno.tritao.sandbox.ScriptSourceCode;

/**
 * Execution - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "exec")
@LibraryDoc(
        title = "Exec",
        introduction = "Functionalities to aid code execution.\n\n"
                + "It performs the execution of other scripts, it also supports the execution of scripts in other programming languages.\n\n"
                + "Executes the indicated script, returning its output.\n\n"
                + "Main functions:\n"
                + "- [bind](#bind)\n"
                + "- [core](#core)\n"
                + "- [service](#service)\n"
                + "- [sleep](#sleep)\n"
                + "- [stop](#stop)\n"
                + "- [gc](#gc)\n",
        howToUse = @SourceCodeDoc(
                code = "// Run another App script in `server/core/`\n" +
                        "const outputOutput = _exec.core(\"other-script\");\n" +
                        "\n"+
                        "// Run another App script in `server/services/`\n" +
                        "const outputService = _exec.service(\"other-service\");\n" +
                        "\n"+
                        "// Pause for 2 seconds:`\n" +
                        "_exec.sleep(2000);\n"+
                        "\n"+
                        "// Execution stop:`\n" +
                        "_exec.stop();\n"
        )
)
public class Exec extends ResourceBaseValues {

    public Exec(Proteu proteu, Hili hili) {
        super(proteu, hili, new Values());
    }

    @MethodDoc(
            description = "Transfers variables between scripts, including between different programming languages.",
            howToUse = @SourceCodeDoc(
                    code = "const originalVar = \"test\";\n" +
                            "_exec" +
                            "    .bind(\"transitVar\", originalVar)" +
                            "    .core(\"another-script-maybe-in-another-language\");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "key",
                            description = "Variable name that will be available in the other script that will be executed."
                    ),
                    @ParameterDoc(
                            name = "value",
                            description = "Object to be passed to the other script that will be executed."
                    )
            }
    )
    public Exec bind(String key,
            Object object) {
        getHili().sandbox().bind(key, object);
        return this;
    }

    @MethodDoc(
            description = "Execution of scripts that are in the `server/core/` folder.",
            howToUse = @SourceCodeDoc(code = "_exec.core(\"another-script-maybe-in-another-language\");"),
            parameters = {
                    @ParameterDoc(
                            name = "path",
                            description = "Script path with source in `core/` to execute."
                    ),
                    @ParameterDoc(
                            name = "path",
                            description = "Script path with source in `core/` to execute."
                    ),
                    @ParameterDoc(
                            name = "preserveContext",
                            description = "Whether to keep the same execution context or start a new one."
                    )
            }
    )
    public ScriptResult core(String path, boolean preserveContext) throws ResourceException {
        path = SafePath.systemPath(path);
        String scriptPath = ScriptRunner.searchScriptFile(Config.getPathAppCore(getProteu()) + "/" +  path);
        if (scriptPath != null) {
            return getHili().sandbox().runScript(Config.getPathAppCore(getProteu()), path, preserveContext);
        }
        throw new ResourceException("Core script not found: "+ path);
    }
    public ScriptResult core(String path) throws ResourceException {
        return core(path, true);
    }

    @MethodDoc(
            description = "Execution of scripts that are in the `server/services/` folder.",
            howToUse = @SourceCodeDoc(code = "_exec.service(\"another-script-maybe-in-another-language\");"),
            parameters = {
                    @ParameterDoc(
                            name = "path",
                            description = "Script path originating from 'services/' to be executed."
                    ),
                    @ParameterDoc(
                            name = "preserveContext",
                            description = "Whether to keep the same execution context or start a new one."
                    )
            }
    )
    public ScriptResult service(String path, boolean preserveContext) throws ResourceException {
        path = SafePath.systemPath(path);
        String scriptPath = ScriptRunner.searchScriptFile(Config.getPathAppServices(getProteu()) + "/" +  path);
        if (scriptPath != null) {
            return getHili().sandbox().runScript(Config.getPathAppServices(getProteu()), path, preserveContext);
        }
        throw new ResourceException("Service script not found: "+ path);
    }
    public ScriptResult service(String path) throws ResourceException {
        return service(path, true);
    }

    public ScriptResult js(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "js", code, bindings);
    }

    public ScriptResult js(String id, String code) {
        return js(id, code, null);
    }

    public ScriptResult py(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "py", code, bindings);
    }

    public ScriptResult py(String id, String code) {
        return py(id, code, null);
    }

    public ScriptResult rb(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "rb", code, bindings);
    }

    public ScriptResult rb(String id, String code) {
        return rb(id, code, null);
    }

    public ScriptResult kts(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "kts", code, bindings);
    }

    public ScriptResult kts(String id, String code) {
        return kts(id, code, null);
    }

    public ScriptResult groovy(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "groovy", code, bindings);
    }

    public ScriptResult groovy(String id, String code) {
        return groovy(id, code, null);
    }

    public ScriptResult cj(String id, String code, Values bindings) {
        return getHili().sandbox().runScriptCode(id, "cj", code, bindings);
    }

    public ScriptResult cj(String id, String code) {
        return cj(id, code, null);
    }
    
    @MethodDoc(
            description = "Pauses execution, useful for causing some controlled processing delay.",
            howToUse = @SourceCodeDoc(
                    code = "// Pause execution for 3 seconds:\n"
                            + "_exec.sleep(3000);"
            ),
            parameters = @ParameterDoc(
                    name = "interval",
                    description = "Time interval in milliseconds to pause execution."
            )
    )
    public void sleep(long interval) throws InterruptedException {
        Thread.sleep(interval);
    }

    @MethodDoc(
            description = "Stops the execution of the current script, useful for interrupting execution.",
            howToUse = @SourceCodeDoc(
                    code = "// Stop execution:\n"
                            + "_out.println('Stopping...<br/>');\n"
                            + "_exec.stop();\n"
                            + "_out.println('Will not reach this line.');"
            )
    )
    public void stop() {
        getHili().sandbox().stopScript();
    }

    @MethodDoc(
            description = "Performs memory cleanup by running the garbage collector ([JVM garbage collector](https://www.baeldung.com/jvm-garbage-collectors)).",
            howToUse = @SourceCodeDoc(
                    code = "// Free up memory by running the Garbage Collector:\n"
                            + "_exec.gc();"
            )
    )
    public void gc() {
        System.gc();
    }

    public void debug() {
        getHili().sandbox().debugger();
    }

    public void beforeClose(Function<Object[], Object> function) {
        if (getProteu().getConfig().getValues("_exec:proteu:events:beforeClose") == null) {
            getProteu().getConfig().set("_exec:proteu:events:beforeClose", Values.newList());
        }
        getProteu().getConfig().getValues("_exec:proteu:events:beforeClose").add(function);
    }

    public void afterClose(Function<Object[], Object> function) {
        if (getProteu().getConfig().getValues("_exec:proteu:events:afterClose") == null) {
            getProteu().getConfig().set("_exec:proteu:events:afterClose", Values.newList());
        }
        getProteu().getConfig().getValues("_exec:proteu:events:afterClose").add(function);
    }

    public void onError(Function<Object[], Object> function) {
        if (getProteu().getConfig().getValues("_exec:service:onError") == null) {
            getProteu().getConfig().set("_exec:service:onError", Values.newList());
        }
        getProteu().getConfig().getValues("_exec:service:onError").add(function);
    }
    
    @MethodDoc(
            description = "Manages the execution of functions."
    )
    public Functions functions() throws ResourceException {
        return new Functions();
    }
    public Functions functions(Function<Object[], Object>... functions) throws ResourceException {
        return new Functions(functions);
    }
    
    public Functions functions(Object data) throws ResourceException {
        return new Functions(data);
    }
    
    public Functions functions(Object data, Function<Object[], Object>... functions) throws ResourceException {
        return new Functions(data, functions);
    }
    
    @LibraryDoc(
            title = "Functions",
            introduction = "Orchestrates the execution of functions."
    )
    public class Functions {
        private List<Function<Object[], Object>> functions = new ArrayList<>();
        private Function<Object[], Object> end = null;
        private Object data = null;
        private List<Metric> metrics = new ArrayList<>(); 
        
        private Functions() {

        }

        private Functions(Function<Object[], Object>[] functions) {
            this.functions.addAll(Arrays.asList(functions));
        }
        
        private Functions(Object data) {
            this.data = data;
        }
        
        private Functions(Object data, Function<Object[], Object>[] functions) {
            this.functions.addAll(Arrays.asList(functions));
            this.data = data;
        }

        public Functions add(Function<Object[], Object> function) {
            this.functions.add(function);
            return this;
        }

        public Object data() {
            return data;
        }

        public Object getData() {
            return this.data();
        }

        public Functions data(Object data) {
            this.data = data;
            return this;
        }

        public Functions setData(Object data) {
            return this.data(data);
        }

        public Functions atEnd(Function<Object[], Object> end) {
            this.end = end;
            return this;
        }

        public Functions setAtEnd(Function<Object[], Object> end) {
            return this.atEnd(end);
        }

        public List<Metric> metrics() {
            return metrics;
        }

        public List<Metric> getMetrics() {
            return metrics();
        }
        
        public Functions start() {
            for (int i = 0; i < functions.size(); i++) {
                Function<Object[], Object> function = functions.get(i);
                Metric metric = new Metric(i);
                metric.start();
                if (data != null) {
                    function.apply(new Object[] { data });
                } else {
                    function.apply(new Object[] {});
                }
                metric.end();
                metrics.add(metric);
            }
            if (end != null) {
                Metric metric = new Metric();
                metric.start();
                if (data != null) {
                    end.apply(new Object[] { data });
                } else {
                    end.apply(new Object[] {});
                }
                metric.end();
                metrics.add(metric);
            }
            return this;
        }

        public class Metric {
            public int index = -1;
            public long time = 0L;
            private long timer = 0L;

            private Metric() {

            }

            private Metric(int index) {
                this.index = index;
            }

            public int index() {
                return index;
            }

            public int getIndex() {
                return index();
            }

            public long time() {
                return time;
            }

            public long getTime() {
                return time();
            }

            private void start() {
                timer = System.currentTimeMillis();
            }

            private void end() {
                time = System.currentTimeMillis() - timer;
            }
        }
    }

}
