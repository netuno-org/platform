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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.sandbox.ScriptResult;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * MCP - Resource
 * @author Marcel Gheorghe Becheanu - @marcelbecheanu
 */
@LibraryDoc(
        title = "MCP - Model Context Protocol",
        introduction = "Resource to implement the Model Context Protocol (MCP) that allows exposing tools "
                + "through scripts dynamically loaded from the `app/mcp/` folder. Each script can register one or more "
                + "tools that can be executed remotely, following the MCP pattern for integration with AI assistants.\n\n"
                + "MCP automatically loads all JavaScript scripts from the `app/mcp/` folder and makes the registered tools "
                + "available for execution. It supports middlewares to intercept calls before execution, enabling validations, logs, authorization, etc.\n\n"
                + "MCP server configuration is done in the `_app/config.json` file in the `mcp.server` section.",
        howToUse = {
                @SourceCodeDoc(
                        code = "// Example script in app/mcp/calculator.js\n"
                                + "// Register an addition tool\n"
                                + "_mcp.registerTool(\n"
                                + "    'add',\n"
                                + "    'Adds two integer numbers',\n"
                                + "    _val.map()\n"
                                + "        .set('type', 'object')\n"
                                + "        .set('properties', _val.map()\n"
                                + "            .set('a', _val.map().set('type', 'number').set('description', 'First number'))\n"
                                + "            .set('b', _val.map().set('type', 'number').set('description', 'Second number'))\n"
                                + "        )\n"
                                + "        .set('required', _val.list().add('a').add('b')),\n"
                                + "    (input) => {\n"
                                + "        const result = input.get('a') + input.get('b');\n"
                                + "        return _val.map().set('success', true).set('result', result);\n"
                                + "    }\n"
                                + ");\n"
                                + "\n"
                                + "// Register a multiplication tool\n"
                                + "_mcp.registerTool(\n"
                                + "    'multiply',\n"
                                + "    'Multiplies two integer numbers',\n"
                                + "    _val.map()\n"
                                + "        .set('type', 'object')\n"
                                + "        .set('properties', _val.map()\n"
                                + "            .set('a', _val.map().set('type', 'number').set('description', 'First number'))\n"
                                + "            .set('b', _val.map().set('type', 'number').set('description', 'Second number'))\n"
                                + "        )\n"
                                + "        .set('required', _val.list().add('a').add('b')),\n"
                                + "    (input) => {\n"
                                + "        const result = input.get('a') * input.get('b');\n"
                                + "        return _val.map().set('success', true).set('result', result);\n"
                                + "    }\n"
                                + ");"
                ),
                @SourceCodeDoc(
                        code = "// Example of listing and executing tools\n"
                                + "// List all available tools\n"
                                + "const tools = _mcp.listAvailableTools();\n"
                                + "for (const tool of tools) {\n"
                                + "    _log.info('Tool: ' + tool.get('name') + ' - ' + tool.get('description'));\n"
                                + "}\n"
                                + "\n"
                                + "// Execute a tool\n"
                                + "const result = _mcp.executeTool('add', _val.map().set('a', 5).set('b', 3));\n"
                                + "if (result.get('success')) {\n"
                                + "    _log.info('Result: ' + result.get('result'));\n"
                                + "}"
                )
        }
)
@Resource(name = "mcp")
public class MCP extends ResourceBase {
    private static final Logger logger = LogManager.getLogger(MCP.class);

    private final Map<String, MCPTool> tools = new HashMap<>();
    private final List<MCPMiddleware> middlewares = new ArrayList<>();

    private boolean isEnabled = true;
    private String title = "Netuno MCP";
    private String version = "1.0";

    public MCP(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Checks if the MCP server is active and available to process requests.",
            howToUse = @SourceCodeDoc(
                    code = "if (_mcp.isEnabled()) {\n"
                            + "    _log.info('MCP server is active');\n"
                            + "}"
            ),
            returnDescription = "True if the MCP server is active, false otherwise."
    )
    public boolean isEnabled() {
        return isEnabled;
    }

    @MethodDoc(
            description = "Gets the MCP server information, including configured name and version.",
            howToUse = @SourceCodeDoc(
                    code = "const info = _mcp.getServerInfo();\n"
                            + "_log.info('Server: ' + info.get('name') + ' v' + info.get('version'));"
            ),
            returnDescription = "Object with the fields `name` (server name) and `version` (server version)."
    )
    public Values getServerInfo(){
        return new Values()
                .set("name", title)
                .set("version", version);
    }

    public void init() {
        if (!Config.isAppConfigLoaded(getProteu())) {
            logger.warn("MCP server not initialized: application configuration not loaded.");
            return;
        }

        try {
            Values mcpConfig = getProteu().getConfig()
                    .getValues("_app:config")
                    .getValues("mcp", Values.newMap())
                    .getValues("server", null);

            if (mcpConfig == null || mcpConfig.isEmpty() || !mcpConfig.getBoolean("enabled")) {
                this.isEnabled = false;
                return;
            }
            this.title = mcpConfig.getString("name", "Netuno MCP");
            this.version = mcpConfig.getString("version", "1.0");
        } catch (Exception e) {
            logger.error("Error loading MCP config", e);
        }

        Path mcpPath = Paths.get(Config.getPathAppMCP(getProteu()));

        try {
            if (Files.notExists(mcpPath)) {
                Files.createDirectories(mcpPath);
                logger.info("MCP folder created: {}", mcpPath);
            }

            try (Stream<Path> files = Files.walk(mcpPath)) {
                files
                        .filter(Files::isRegularFile)
                        .sorted()
                        .forEach(file -> loadScript(mcpPath, file));

            } catch (IOException e) {
                logger.fatal("Error walking MCP folder: {}", mcpPath, e);
            }

        } catch (IOException e) {
            logger.fatal("Error initializing MCP folder: {}", mcpPath, e);
        }
    }

    private void loadScript(Path rootPath, Path file) {
        String fileName = FilenameUtils.removeExtension(file.getFileName().toString());
        Path relativePath = rootPath.relativize(file);

        try {
            ScriptResult result = getHili()
                    .sandbox()
                    .runScript(file.getParent().toString(), fileName);

            if (result.isSuccess()) {
                logger.info("Loaded MCP script: {}", relativePath);
            } else {
                logger.error("Failed loading MCP tool script: {}", relativePath);
            }
        } catch (Exception e) {
            logger.error("Error executing MCP script: {}", relativePath, e);
        }
    }

    @MethodDoc(
            description = "Adds middlewares that will be executed before each tool. "
                    + "If a middleware returns a non-null result, the tool execution is interrupted and that result is returned.",
            howToUse = @SourceCodeDoc(
                    code = "// Example middleware for logging\n"
                            + "_mcp.addMiddlewares((tool) => {\n"
                            + "    _log.info('Executing tool: ' + tool.name);\n"
                            + "    return null; // Continues execution\n"
                            + "});"
            ),
            parameters = @ParameterDoc(name = "middlewares", description = "One or more middlewares to add.")
    )
    public void addMiddlewares(MCPMiddleware... middlewares) {
        Collections.addAll(this.middlewares, middlewares);
    }

    @MethodDoc(
            description = "Registers a new tool in the MCP server, making it available for remote execution. "
                    + "The schema must follow the JSON Schema format for input parameter validation.",
            howToUse = @SourceCodeDoc(
                    code = "_mcp.registerTool(\n"
                            + "    'greeting',\n"
                            + "    'Returns a personalized greeting',\n"
                            + "    _val.map()\n"
                            + "        .set('type', 'object')\n"
                            + "        .set('properties', _val.map()\n"
                            + "            .set('name', _val.map().set('type', 'string').set('description', 'Person\\'s name'))\n"
                            + "        )\n"
                            + "        .set('required', _val.list().add('name')),\n"
                            + "    (input) => {\n"
                            + "        return _val.map()\n"
                            + "            .set('success', true)\n"
                            + "            .set('message', 'Hello, ' + input.get('name') + '!');\n"
                            + "    }\n"
                            + ");"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "name",
                            description = "Unique name of the tool. Must be used to execute the tool later."
                    ),
                    @ParameterDoc(
                            name = "description",
                            description = "Textual description of the tool's functionality."
                    ),
                    @ParameterDoc(
                            name = "schema",
                            description = "JSON schema that defines the tool's input parameters."
                    ),
                    @ParameterDoc(
                            name = "execute",
                            description = "Function that implements the tool's logic. Receives input parameters and returns the result."
                    )
            }
    )
    public void registerTool(String name, String description, Values schema, Function<Values, Values> execute) {
        tools.put(name, new MCPTool(name, description, schema, execute));
    }

    @MethodDoc(
            description = "Checks if a tool with the specified name is registered.",
            howToUse = @SourceCodeDoc(
                    code = "if (_mcp.containsTool('add')) {\n"
                            + "    _log.info('Addition tool is available');\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "name", description = "Name of the tool to check."),
            returnDescription = "True if the tool exists, false otherwise."
    )
    public boolean containsTool(String name) {
        return tools.containsKey(name);
    }

    @MethodDoc(
            description = "Lists all tools registered in the MCP server, including name, description and input schema.",
            howToUse = @SourceCodeDoc(
                    code = "const tools = _mcp.listAvailableTools();\n"
                            + "for (const tool of tools) {\n"
                            + "    _log.info('Name: ' + tool.get('name'));\n"
                            + "    _log.info('Description: ' + tool.get('description'));\n"
                            + "    _log.info('Schema: ' + JSON.stringify(tool.get('inputSchema')));\n"
                            + "}"
            ),
            returnDescription = "List of objects, each containing the fields: `name` (tool name), `description` (description) and `inputSchema` (JSON schema of parameters)."
    )
    public Values listAvailableTools() {
        Values list = new Values().forceList();

        tools.values().forEach(tool -> {
            Values t = new Values();
            t.set("name", tool.name);
            t.set("description", tool.description);
            t.set("inputSchema", tool.schema);
            list.add(t);
        });

        return list;
    }

    @MethodDoc(
            description = "Executes a registered tool with the provided parameters. "
                    + "If the tool does not exist, returns an object with `success: false` and an error message. "
                    + "If any middleware interrupts execution, returns the middleware's result. "
                    + "If an error occurs during execution, returns an object with `success: false` and the error message.",
            howToUse = @SourceCodeDoc(
                    code = "const result = _mcp.executeTool('add', _val.map().set('a', 10).set('b', 20));\n"
                            + "if (result.get('success')) {\n"
                            + "    _log.info('Result: ' + result.get('result'));\n"
                            + "} else {\n"
                            + "    _log.error('Error: ' + result.get('error'));\n"
                            + "}"
            ),
            parameters = {
                    @ParameterDoc(name = "name", description = "Name of the tool to execute."),
                    @ParameterDoc(
                            name = "input",
                            description = "Object with input parameters according to the schema defined when registering the tool."
                    )
            },
            returnDescription = "Execution result. On success, contains `success: true` and the data returned by the tool. On error, contains `success: false` and `error` with the error message."
    )
    public Values executeTool(String name, Values input) {
        MCPTool tool = tools.get(name);

        if (tool == null) {
            return buildError("Tool not found: " + name);
        }

        for (MCPMiddleware middleware : middlewares) {
            Values result = middleware.intercept(tool);
            if (result == null) {
                continue;
            }
            return buildError(result.toJSON());
        }

        try {
            return tool.execute.apply(input);
        } catch (Exception e) {
            logger.error("Error executing tool: {}", name, e);
            return buildError(e.getMessage());
        }
    }

    private Values buildError(String message) {
        Values error = new Values();
        error.set("success", false);
        error.set("error", message);
        return error;
    }

    @FunctionalInterface
    public interface MCPMiddleware {
        Values intercept(MCPTool tool);
    }

    private record MCPTool(
            String name,
            String description,
            Values schema,
            Function<Values, Values> execute
    ) {}
}