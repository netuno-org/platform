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

package org.netuno.tritao.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonValue;
import com.openai.core.http.StreamResponse;
import com.openai.errors.OpenAIException;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.ReasoningEffort;
import com.openai.models.ResponseFormatJsonObject;
import com.openai.models.ResponseFormatJsonSchema;
import com.openai.models.ResponseFormatText;
import com.openai.models.chat.completions.*;
import com.openai.models.embeddings.CreateEmbeddingResponse;
import com.openai.models.embeddings.EmbeddingCreateParams;
import com.openai.models.models.Model;
import com.openai.models.models.ModelListPage;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson2.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;


/**
 * Client - Resource
 * @author Marcel Gheorghe Becheanu - @marcelbecheanu
 */
@LibraryDoc(
        title = "AI Client",
        introduction = "Artificial intelligence client resource.\n\n"
                + "Allows integration with AI providers compatible with the OpenAI API, "
                + "supporting chat, streaming, embeddings and MCP (Model Context Protocol) tools.",
        howToUse = @SourceCodeDoc(
                code = "const client = _ai.client('openai')\n"
                        + "client.model('gpt-4o')\n"
                        + "\n"
                        + "const messages = _val.list()\n"
                        + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                        + "\n"
                        + "const result = client.chat(messages)\n"
                        + "_out.json(result)"
        )
)
public class Client {

    private static final int DEFAULT_MAX_TOOL_LOOPS = 10;

    @FunctionalInterface
    public interface ToolCallback {
        Values onToolCall(String toolName, Values arguments, McpSyncClient client, McpSchema.Tool tool);
    }

    private static class ChatSettings {
        private String model;
        private String provider;
        private int maxToolLoops;
        private String streamKey;
        private boolean usageTracking = true;

        private Values mcp;
        private Values tools;

        private final List<McpSyncClient> mcpClients = new ArrayList<>();
        private final Map<String, McpToolBinding> toolBindings = new LinkedHashMap<>();
    }

    private static class McpToolBinding {
        McpSyncClient client;
        McpSchema.Tool tool;

        McpToolBinding(McpSyncClient client, McpSchema.Tool tool) {
            this.client = client;
            this.tool = tool;
        }
    }

    private final ObjectMapper mapper = new ObjectMapper();
    private static final Logger LOGGER = LogManager.getLogger(Client.class);

    private static final Map<String, Client> ACTIVE_STREAMS = new ConcurrentHashMap<>();

    private final ChatSettings settings;
    private OpenAIClient client;
    private final Proteu proteu;
    private final Hili hili;

    private final AtomicBoolean streamCancelled = new AtomicBoolean(false);
    private volatile StreamResponse<ChatCompletionChunk> activeStream;

    private static final String[] USAGE_INPUT_KEYS = {
            "prompt_tokens", "input_tokens", "promptTokenCount", "prompt_eval_count"
    };
    private static final String[] USAGE_OUTPUT_KEYS = {
            "completion_tokens", "output_tokens", "candidatesTokenCount", "eval_count"
    };
    private static final String[] USAGE_TOTAL_KEYS = {
            "total_tokens", "totalTokenCount"
    };
    private static final String[] USAGE_CACHED_KEYS = {
            "cached_tokens", "cache_read_input_tokens", "cachedContentTokenCount",
            "cached_content_token_count", "prompt_cache_hit_tokens"
    };
    private static final String[] USAGE_CACHE_WRITE_KEYS = {
            "cache_write_tokens", "cache_creation_input_tokens"
    };
    private static final String[] USAGE_REASONING_KEYS = {
            "reasoning_tokens", "thoughtsTokenCount", "reasoning_token_count"
    };
    private static final String[] USAGE_AUDIO_KEYS = {
            "audio_tokens"
    };
    private static final String[] USAGE_DETAILS_KEYS = {
            "prompt_tokens_details", "input_tokens_details",
            "completion_tokens_details", "output_tokens_details"
    };
    private static final String[] USAGE_INPUT_DETAILS_KEYS = {
            "prompt_tokens_details", "input_tokens_details"
    };
    private static final String[] USAGE_OUTPUT_DETAILS_KEYS = {
            "completion_tokens_details", "output_tokens_details"
    };

    private volatile Values usageTotals = newUsage();

    public Client(Proteu proteu, Hili hili, String provider) {
        this.proteu = Objects.requireNonNull(proteu, "Proteu cannot be null");
        this.hili = Objects.requireNonNull(hili, "Hili cannot be null");

        this.settings = new ChatSettings();
        this.settings.provider = Objects.requireNonNull(provider, "Provider cannot be null");
        this.settings.maxToolLoops = DEFAULT_MAX_TOOL_LOOPS;


        if (!Config.isAppConfigLoaded(proteu)) {
            LOGGER.warn("AI client not initialized: application configuration not loaded.");
            return;
        }

        initialize();
    }

    @MethodDoc(
            description = "Sets the maximum number of tool call cycles (tool loops) during a conversation. "
                    + "Prevents infinite loops when the model keeps invoking tools successively.",
            howToUse = @SourceCodeDoc(code = "client.maxToolLoops(5)"),
            parameters = @ParameterDoc(
                    name = "maxLoops",
                    description = "Maximum number of tool loops. Must be at least 1."
            ),
            returnDescription = "True if the value was applied successfully, false if the value is invalid."
    )
    public boolean maxToolLoops(int maxLoops) {
        if (maxLoops < 1) {
            LOGGER.error("Max tool loops must be at least 1.");
            return false;
        }
        this.settings.maxToolLoops = maxLoops;
        LOGGER.info("Max tool loops set to {}.", maxLoops);
        return true;
    }

    @MethodDoc(
            description = "Gets the configured maximum number of tool call loops.",
            howToUse = @SourceCodeDoc(
                    code = "const maxLoops = client.getMaxToolLoops()\n"
                            + "_out.print(maxLoops)"
            ),
            returnDescription = "Maximum number of tool loops."
    )
    public int getMaxToolLoops() {
        return this.settings.maxToolLoops;
    }

    @MethodDoc(
            description = "Switches the AI provider and reinitializes the client with the new provider settings defined in the application configuration file.",
            howToUse = @SourceCodeDoc(
                    code = "const switched = client.provider('anthropic')\n"
                            + "if (switched) {\n"
                            + "    _log.info('Provider switched successfully.')\n"
                            + "}"
            ),
            parameters = @ParameterDoc(
                    name = "provider",
                    description = "Name of the AI provider as defined in the application settings."
            ),
            returnDescription = "True if the provider was switched successfully, false otherwise."
    )
    public boolean provider(String provider) {
        if (provider == null || provider.isBlank()) {
            LOGGER.error("Provider cannot be null or empty.");
            return false;
        }

        this.settings.provider = provider;
        this.settings.model = null;
        this.client = null;

        initialize();

        if (!isInitialized()) {
            LOGGER.error("Failed to switch to provider '{}'.", provider);
            return false;
        }

        LOGGER.info("Provider switched successfully to '{}'.", provider);
        return true;
    }

    private void initialize() {
        try {
            Values aiConfig = proteu.getConfig()
                    .getValues("_app:config")
                    .getValues("ai")
                    .getValues("client");

            if (aiConfig == null || !aiConfig.keys().contains(this.settings.provider)) {
                LOGGER.warn("AI provider '{}' not found in configuration.", this.settings.provider);
                return;
            }

            Values providerConfig = aiConfig.getValues(this.settings.provider);

            String apiKey = providerConfig.getString("key");
            String baseUrl = normalizeUrl(providerConfig.getString("url"));

            if (apiKey == null || apiKey.isBlank()) {
                LOGGER.error("Missing API key for AI provider '{}'.", this.settings.provider);
                return;
            }

            OpenAIOkHttpClient.Builder builder = OpenAIOkHttpClient.builder()
                    .apiKey(apiKey);

            if (baseUrl != null) {
                builder.baseUrl(baseUrl);
            }

            this.client = builder.build();
            LOGGER.info("AI client initialized successfully for provider '{}'.", this.settings.provider);

        } catch (Exception e) {
            LOGGER.error("Failed to initialize AI client for provider '{}'.", this.settings.provider, e);
        }
    }

    @MethodDoc(
            description = "Checks whether the AI client was successfully initialized for the configured provider.",
            howToUse = @SourceCodeDoc(
                    code = "if (!client.isInitialized()) {\n"
                            + "    _log.error('Client not initialized.')\n"
                            + "}"
            ),
            returnDescription = "True if the client is initialized."
    )
    public boolean isInitialized() {
        return client != null;
    }


    @MethodDoc(
            description = "Gets the internal OpenAI client instance for advanced direct use with the underlying library.",
            howToUse = @SourceCodeDoc(code = "const openAIClient = client.instance()"),
            returnDescription = "OpenAI client instance."
    )
    public OpenAIClient instance() {
        if (!isInitialized()) {
            throw new IllegalStateException(
                    "AI client is not initialized. Check configuration for provider: " + this.settings.provider
            );
        }
        return client;
    }

    private String normalizeUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }

        try {
            URI uri = new URI(url.trim());
            URL parsed = uri.toURL();

            String protocol = parsed.getProtocol();
            if (!protocol.equals("http") && !protocol.equals("https")) {
                LOGGER.error("Invalid protocol in URL: {}", url);
                return null;
            }

            return url.replaceAll("/+$", "");

        } catch (Exception e) {
            LOGGER.error("Invalid URL format: {}", url);
            return null;
        }
    }


    @MethodDoc(
            description = "Lists all models available on the configured AI provider.",
            howToUse = @SourceCodeDoc(
                    code = "const models = client.models()\n"
                            + "_out.json(models.toJSON())"
            ),
            returnDescription = "List of available models, each as an object with its metadata."
    )
    public Values models() {
        Values models = Values.newList();

        if (!isInitialized()) {
            LOGGER.error("AI client '{}' not initialized.", this.settings.provider);
            return models;
        }

        try {
            ModelListPage page = instance().models().list();

            for (Model modelInfo : page.autoPager()) {
                try {
                    String json = mapper.writeValueAsString(modelInfo);
                    Values model = Values.fromJSON(json);
                    model.remove("valid");
                    models.add(model);
                } catch (Exception e) {
                    LOGGER.error(
                            "Failed to serialize model for provider '{}'.",
                            this.settings.provider,
                            e
                    );
                }
            }

        } catch (Exception e) {
            logProviderError("Models listing", null, e);
        }

        return models;
    }

    @MethodDoc(
            description = "Sets the AI model to use in chat, stream and embeddings operations. "
                    + "The model is validated against the list of available models on the provider.",
            howToUse = @SourceCodeDoc(
                    code = "const ok = client.model('gpt-4o')\n"
                            + "if (!ok) {\n"
                            + "    _log.error('Invalid or unavailable model.')\n"
                            + "}"
            ),
            parameters = @ParameterDoc(
                    name = "model",
                    description = "Identifier of the model to use, for example: `gpt-4o`."
            ),
            returnDescription = "True if the model is valid and was set, false otherwise."
    )
    public boolean model(String model) {
        if (!isValidModel(model)) {
            return false;
        }
        this.settings.model = model;
        return true;
    }

    private boolean isValidModel(String modelName) {
        if (modelName == null || modelName.isBlank()) {
            return false;
        }

        try {
            ModelListPage page = instance().models().list();
            for (Model model : page.autoPager()) {
                if (model.id().equals(modelName)) {
                    return true;
                }
            }
        } catch (Exception e) {
            logProviderError("Model validation", modelName, e);
        }

        return false;
    }

    // -------------------------------------------------------------------------
    // CHAT
    // -------------------------------------------------------------------------

    @MethodDoc(
            description = "Runs a conversation with the configured AI model, sending a list of messages and returning the full response.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'system').set('content', 'You are a helpful assistant.'))\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'What is the capital of Portugal?'))\n"
                            + "\n"
                            + "const response = client.chat(messages)\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = @ParameterDoc(
                    name = "messages",
                    description = "List of conversation messages. Each message must have the fields `role` "
                            + "(system, user, assistant) and `content`.\n\n"
                            + "The `content` is usually text, but on the `user` messages it can be a list of parts, "
                            + "which is how images, files and audio are sent:\n"
                            + "- `type: 'text'` with the `text` field\n"
                            + "- `type: 'image_url'` with the `image_url` field, which takes the `url` and optionally the `detail` "
                            + "(`low`, `high` or `auto`). The `url` accepts a public address or a data URL with the content in base64\n"
                            + "- `type: 'file'` with the `file` field, which takes the `file_data` in a data URL, a PDF for example, "
                            + "or instead the `file_id` of a file already uploaded to the provider, and optionally the `filename`\n"
                            + "- `type: 'input_audio'` with the `input_audio` field, which takes the `data` in plain base64, "
                            + "without a prefix, and the `format`, `wav` or `mp3`"
            ),
            returnDescription = "Object with the full API response, including choices, usage and other metadata."
    )
    public Values chat(Values messages) {
        return chatInternal(this.settings.model, messages, null, null);
    }


    @MethodDoc(
            description = "Runs a conversation with the configured AI model, with additional options such as temperature and max_tokens.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map()\n"
                            + "    .set('temperature', 0.7)\n"
                            + "    .set('max_tokens', 200)\n"
                            + "\n"
                            + "const response = client.chat(messages, options)\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(Values messages, Values options) {
        return chatInternal(this.settings.model, messages, options, null);
    }


    @MethodDoc(
            description = "Runs a conversation with the configured AI model with MCP tool support via callback. "
                    + "The callback is invoked before each tool call, allowing you to intercept or override the result.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'What time is it?'))\n"
                            + "\n"
                            + "const response = client.chat(messages, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null // null = let the client execute normally\n"
                            + "})\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(Values messages, ToolCallback toolCallback) {
        return chatInternal(this.settings.model, messages, null, toolCallback);
    }

    @MethodDoc(
            description = "Runs a conversation with the configured AI model, with additional options and MCP tool support via callback.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "const response = client.chat(messages, options, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(Values messages, Values options, ToolCallback toolCallback) {
        return chatInternal(this.settings.model, messages, options, toolCallback);
    }

    @MethodDoc(
            description = "Runs a conversation explicitly specifying the model to use, overriding the default configured model.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const response = client.chat('gpt-4o-mini', messages)\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(String model, Values messages) {
        return chatInternal(model, messages, null, null);
    }

    @MethodDoc(
            description = "Runs a conversation explicitly specifying the model to use, with additional options, overriding the default configured model.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "const response = client.chat('gpt-4o-mini', messages, options)\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(String model, Values messages, Values options) {
        return chatInternal(model, messages, options, null);
    }

    @MethodDoc(
            description = "Runs a conversation explicitly specifying the model to use, with MCP tool support via callback, overriding the default configured model.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'What time is it?'))\n"
                            + "\n"
                            + "const response = client.chat('gpt-4o-mini', messages, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(String model, Values messages, ToolCallback toolCallback) {
        return chatInternal(model, messages, null, toolCallback);
    }

    @MethodDoc(
            description = "Runs a conversation explicitly specifying the model to use, with additional options and MCP tool support via callback, overriding the default configured model.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "const response = client.chat('gpt-4o-mini', messages, options, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            },
            returnDescription = "Object with the full API response."
    )
    public Values chat(String model, Values messages, Values options, ToolCallback toolCallback) {
        return chatInternal(model, messages, options, toolCallback);
    }

    private Values chatInternal(String model, Values messages, Values options, ToolCallback toolCallback) {
        Values result = new Values();

        if (!isInitialized()) {
            LOGGER.error("AI client '{}' not initialized.", this.settings.provider);
            return result;
        }

        if (model == null || model.isBlank()) {
            LOGGER.error("Model cannot be null or empty.");
            return result;
        }

        if (messages == null || messages.isEmpty()) {
            LOGGER.error("Messages cannot be null or empty.");
            return result;
        }

        this.usageTotals = newUsage();

        try {
            ChatCompletionCreateParams.Builder builder = createChatBuilder(model, messages, options);

            for (int loop = 0; loop < this.settings.maxToolLoops; loop++) {
                ChatCompletion completion = instance().chat().completions().create(builder.build());

                String json = mapper.writeValueAsString(completion);
                result = Values.fromJSON(json);
                result.remove("valid");

                accumulateUsage(result);

                if (completion.choices() == null || completion.choices().isEmpty()) {
                    return result;
                }

                boolean hadToolCalls = false;

                for (ChatCompletion.Choice choice : completion.choices()) {
                    builder.addMessage(choice.message());

                    List<ChatCompletionMessageToolCall> toolCalls = choice.message()
                            .toolCalls()
                            .orElse(List.of());

                    if (toolCalls.isEmpty()) {
                        continue;
                    }

                    hadToolCalls = true;

                    for (ChatCompletionMessageToolCall toolCall : toolCalls) {
                        Values toolResult = executeToolCall(toolCall, toolCallback);
                        builder.addMessage(
                                ChatCompletionToolMessageParam.builder()
                                        .toolCallId(toolCall.asFunction().id())
                                        .content(toolResult.toJSON())
                                        .build()
                        );
                    }
                }

                if (!hadToolCalls) {
                    return result;
                }
            }

            LOGGER.warn("Max tool-call loops reached.");
            return result;

        } catch (Exception e) {
            logProviderError("Chat completion", model, e);
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // STREAM
    // -------------------------------------------------------------------------

    @MethodDoc(
            description = "Runs a streaming conversation with the configured AI model, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Tell me a short story.'))\n"
                            + "\n"
                            + "client.stream(messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    )
            }
    )
    public void stream(Values messages, Consumer<Values> onToken) {
        streamInternal(this.settings.model, messages, null, onToken, null);
    }

    @MethodDoc(
            description = "Runs a streaming conversation with the configured AI model, with additional options, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "client.stream(messages, options, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    )
            }
    )
    public void stream(Values messages, Values options, Consumer<Values> onToken) {
        streamInternal(this.settings.model, messages, options, onToken, null);
    }

    @MethodDoc(
            description = "Runs a streaming conversation with the configured AI model, with MCP tool support via callback, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'What time is it?'))\n"
                            + "\n"
                            + "client.stream(messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "}, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            }
    )
    public void stream(Values messages, Consumer<Values> onToken, ToolCallback toolCallback) {
        streamInternal(this.settings.model, messages, null, onToken, toolCallback);
    }

    @MethodDoc(
            description = "Runs a streaming conversation with the configured AI model, with additional options and MCP tool support via callback, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "client.stream(messages, options, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "}, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            }
    )
    public void stream(Values messages, Values options, Consumer<Values> onToken, ToolCallback toolCallback) {
        streamInternal(this.settings.model, messages, options, onToken, toolCallback);
    }

    @MethodDoc(
            description = "Runs a streaming conversation explicitly specifying the model to use, overriding the default configured model, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Tell me a short story.'))\n"
                            + "\n"
                            + "client.stream('gpt-4o-mini', messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    )
            }
    )
    public void stream(String model, Values messages, Consumer<Values> onToken) {
        streamInternal(model, messages, null, onToken, null);
    }

    @MethodDoc(
            description = "Runs a streaming conversation explicitly specifying the model to use, with additional options, overriding the default configured model, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "client.stream('gpt-4o-mini', messages, options, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    )
            }
    )
    public void stream(String model, Values messages, Values options, Consumer<Values> onToken) {
        streamInternal(model, messages, options, onToken, null);
    }

    @MethodDoc(
            description = "Runs a streaming conversation explicitly specifying the model to use, with MCP tool support via callback, overriding the default configured model, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'What time is it?'))\n"
                            + "\n"
                            + "client.stream('gpt-4o-mini', messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "}, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            }
    )
    public void stream(String model, Values messages, Consumer<Values> onToken, ToolCallback toolCallback) {
        streamInternal(model, messages, null, onToken, toolCallback);
    }

    @MethodDoc(
            description = "Runs a streaming conversation explicitly specifying the model to use, with additional options and MCP tool support via callback, overriding the default configured model, processing each token as it is generated.",
            howToUse = @SourceCodeDoc(
                    code = "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Hello!'))\n"
                            + "\n"
                            + "const options = _val.map().set('temperature', 0.7)\n"
                            + "\n"
                            + "client.stream('gpt-4o-mini', messages, options, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "}, (toolName, args, mcpClient, tool) => {\n"
                            + "    _log.info('Tool invoked: ' + toolName)\n"
                            + "    return null\n"
                            + "})"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the model to use in this call."
                    ),
                    @ParameterDoc(
                            name = "messages",
                            description = "List of conversation messages. The `content` can be text or, on the `user` messages, "
                                    + "a list of parts with `type` `text`, `image_url`, `file` or `input_audio`."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options, with the same names as the API:\n"
                                    + "- Generation: `temperature` (0.0–2.0), `top_p`, `frequency_penalty` (-2.0–2.0), "
                                    + "`presence_penalty` (-2.0–2.0), `seed`, `n`, `stop` (text or list of texts)\n"
                                    + "- Limits: `max_tokens`, `max_completion_tokens`\n"
                                    + "- Reasoning and format: `reasoning_effort` (`none` to `max`), `verbosity` (`low`, `medium`, `high`), "
                                    + "`response_format` for the answer in JSON (`text`, `json_object` or `json_schema`)\n"
                                    + "- Tools: `parallel_tool_calls`, ignored when there are no tools configured\n"
                                    + "- Diagnostics: `logprobs`, `top_logprobs` (0–20)\n"
                                    + "- Identification and infrastructure: `user`, `safety_identifier`, `prompt_cache_key`, "
                                    + "`store`, `service_tier`"
                    ),
                    @ParameterDoc(
                            name = "onToken",
                            description = "Callback invoked for each token received, receiving the response chunk as argument."
                    ),
                    @ParameterDoc(
                            name = "toolCallback",
                            description = "Callback invoked before each tool execution. Return null for normal execution or a Values to override the result."
                    )
            }
    )
    public void stream(String model, Values messages, Values options, Consumer<Values> onToken, ToolCallback toolCallback) {
        streamInternal(model, messages, options, onToken, toolCallback);
    }

    private void streamInternal(
            String model,
            Values messages,
            Values options,
            Consumer<Values> onToken,
            ToolCallback toolCallback
    ) {
        if (!isInitialized()) {
            LOGGER.error("AI client '{}' not initialized.", this.settings.provider);
            return;
        }

        if (model == null || model.isBlank()) {
            LOGGER.error("Model cannot be null or empty.");
            return;
        }

        if (messages == null || messages.isEmpty()) {
            LOGGER.error("Messages cannot be null or empty.");
            return;
        }

        String streamKey = this.settings.streamKey;

        this.streamCancelled.set(false);
        this.usageTotals = newUsage();

        if (streamKey != null && !streamKey.isBlank()) {
            Client previous = ACTIVE_STREAMS.put(streamKey, this);
            if (previous != null && previous != this) {
                LOGGER.warn("Stream key '{}' is already in use, cancelling the previous stream.", streamKey);
                previous.cancel();
            }
        }

        try {
            ChatCompletionCreateParams.Builder builder = createChatBuilder(model, messages, options);

            if (this.settings.usageTracking) {
                builder.streamOptions(
                        ChatCompletionStreamOptions.builder()
                                .includeUsage(true)
                                .build()
                );
            }

            for (int loop = 0;  loop < this.settings.maxToolLoops; loop++) {
                if (isCancelled()) {
                    LOGGER.info("Chat stream cancelled for provider '{}', model '{}'.", this.settings.provider, model);
                    return;
                }

                StringBuilder assistantText = new StringBuilder();
                Map<Integer, ToolCallState> toolCallStates = new TreeMap<>();
                Values streamUsage = null;
                boolean streamHadChunks = false;

                try (StreamResponse<ChatCompletionChunk> streamingResponse =
                             instance().chat().completions().createStreaming(builder.build())) {
                    this.activeStream = streamingResponse;

                    for (ChatCompletionChunk chunk : (Iterable<ChatCompletionChunk>) streamingResponse.stream()::iterator) {
                        if (isCancelled()) {
                            break;
                        }

                        try {
                            streamHadChunks = true;

                            String json = mapper.writeValueAsString(chunk);
                            Values chunkValues = Values.fromJSON(json);
                            chunkValues.remove("valid");

                            if (onToken != null) {
                                onToken.accept(chunkValues);
                            }

                            if (usageNode(chunkValues) != null) {
                                streamUsage = chunkValues;
                            }

                            Values choices = chunkValues.getValues("choices");
                            if (choices == null || choices.isEmpty()) {
                                continue;
                            }

                            for (int i = 0; i < choices.size(); i++) {
                                Values choice = choices.getValues(i);
                                if (choice == null) {
                                    continue;
                                }

                                Values delta = choice.getValues("delta");
                                if (delta == null) {
                                    continue;
                                }

                                String content = delta.getString("content");
                                if (content != null) {
                                    assistantText.append(content);
                                }

                                Values toolCalls = delta.getValues("tool_calls");
                                if (toolCalls == null || toolCalls.isEmpty()) {
                                    continue;
                                }

                                for (int j = 0; j < toolCalls.size(); j++) {
                                    Values toolCall = toolCalls.getValues(j);
                                    if (toolCall == null) {
                                        continue;
                                    }

                                    int index = 0;
                                    try {
                                        index = toolCall.getInt("index");
                                    } catch (Exception ignored) {
                                    }

                                    ToolCallState state = toolCallStates.computeIfAbsent(index, k -> new ToolCallState());

                                    String id = toolCall.getString("id");
                                    if (id != null && !id.isBlank()) {
                                        state.id = id;
                                    }

                                    String type = toolCall.getString("type");
                                    if (type != null && !type.isBlank()) {
                                        state.type = type;
                                    }

                                    Values function = toolCall.getValues("function");
                                    if (function != null) {
                                        String name = function.getString("name");
                                        if (name != null && !name.isBlank()) {
                                            state.name = name;
                                        }

                                        String arguments = function.getString("arguments");
                                        if (arguments != null) {
                                            state.arguments.append(arguments);
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            LOGGER.error("Failed to process stream chunk.", e);
                        }
                    }
                } finally {
                    this.activeStream = null;
                }

                if (streamUsage != null) {
                    accumulateUsage(streamUsage);
                }

                if (isCancelled()) {
                    LOGGER.info("Chat stream cancelled for provider '{}', model '{}'.", this.settings.provider, model);
                    return;
                }

                if (!streamHadChunks) {
                    LOGGER.warn("Streaming response returned no chunks.");
                    return;
                }

                List<ChatCompletionMessageToolCall> toolCalls = new ArrayList<>();
                for (ToolCallState state : toolCallStates.values()) {
                    if (state.id == null || state.id.isBlank() || state.name == null || state.name.isBlank()) {
                        LOGGER.warn("Skipping incomplete streamed tool call: id='{}', name='{}'.", state.id, state.name);
                        continue;
                    }

                    toolCalls.add(
                            ChatCompletionMessageToolCall.ofFunction(
                                    ChatCompletionMessageFunctionToolCall.builder()
                                            .id(state.id)
                                            .function(
                                                    ChatCompletionMessageFunctionToolCall.Function.builder()
                                                            .name(state.name)
                                                            .arguments(state.arguments.toString())
                                                            .build()
                                            )
                                            .build()
                            )
                    );
                }

                boolean hadToolCalls = !toolCalls.isEmpty();

                if (hadToolCalls) {
                    ChatCompletionAssistantMessageParam.Builder assistantMessageBuilder =
                            ChatCompletionAssistantMessageParam.builder()
                                    .role(JsonValue.from("assistant"))
                                    .toolCalls(toolCalls);

                    if (!assistantText.isEmpty()) {
                        assistantMessageBuilder.content(assistantText.toString());
                    }

                    builder.addMessage(assistantMessageBuilder.build());

                    for (ChatCompletionMessageToolCall toolCall : toolCalls) {
                        Values toolResult = executeToolCall(toolCall, toolCallback);

                        builder.addMessage(
                                ChatCompletionToolMessageParam.builder()
                                        .role(JsonValue.from("tool"))
                                        .toolCallId(toolCall.asFunction().id())
                                        .content(toolResult != null ? toolResult.toJSON() : "{}")
                                        .build()
                        );
                    }

                    continue;
                }

                if (!assistantText.isEmpty()) {
                    builder.addMessage(
                            ChatCompletionAssistantMessageParam.builder()
                                    .role(JsonValue.from("assistant"))
                                    .content(assistantText.toString())
                                    .build()
                    );
                }

                return;
            }

            LOGGER.warn("Max stream tool-call loops reached.");

        } catch (Exception e) {
            if (isCancelled()) {
                LOGGER.info("Chat stream cancelled for provider '{}', model '{}'.", this.settings.provider, model);
            } else if (e.getMessage() == null || !e.getMessage().contains("Stream closed")) {
                logProviderError("Chat stream", model, e);
            }
        } finally {
            this.activeStream = null;

            if (streamKey != null && !streamKey.isBlank()) {
                ACTIVE_STREAMS.remove(streamKey, this);
            }
        }
    }

    private static final class ToolCallState {
        String id;
        String type = "function";
        String name;
        StringBuilder arguments = new StringBuilder();
    }

    // -------------------------------------------------------------------------
    // STREAM CANCELLATION
    // -------------------------------------------------------------------------

    @MethodDoc(
            description = "Sets the key that identifies this client streaming, allowing it to be cancelled from another request or process through the `cancelStream` method. "
                    + "The key is registered when the streaming starts and removed when it ends. "
                    + "If a streaming is already active with the same key, that previous streaming is cancelled.",
            howToUse = @SourceCodeDoc(
                    code = "client.streamKey('conversation-'+ _user.code())\n"
                            + "\n"
                            + "client.stream(messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "})"
            ),
            parameters = @ParameterDoc(
                    name = "key",
                    description = "Unique key that identifies the streaming. Use null or empty to not register the streaming."
            ),
            returnDescription = "The client instance itself, allowing chained calls."
    )
    public Client streamKey(String key) {
        this.settings.streamKey = key;
        return this;
    }

    @MethodDoc(
            description = "Gets the key that identifies this client streaming.",
            howToUse = @SourceCodeDoc(code = "_out.print(client.getStreamKey())"),
            returnDescription = "Streaming key or null if it is not defined."
    )
    public String getStreamKey() {
        return this.settings.streamKey;
    }

    @MethodDoc(
            description = "Cancels the ongoing streaming of this client. "
                    + "It can be invoked inside the callback that receives the tokens or from another process that has access to this instance. "
                    + "The streaming is interrupted immediately, the connection is closed and no more tool calls are executed.",
            howToUse = @SourceCodeDoc(
                    code = "// Interrupts the streaming from the callback itself\n"
                            + "let total = 0\n"
                            + "\n"
                            + "client.stream(messages, (chunk) => {\n"
                            + "    _out.print(chunk.get('choices').get(0).get('delta').get('content'))\n"
                            + "\n"
                            + "    total++\n"
                            + "    if (total > 100) {\n"
                            + "        client.cancel()\n"
                            + "    }\n"
                            + "})"
            ),
            returnDescription = "True if the cancellation was registered now, false if the streaming was already cancelled."
    )
    public boolean cancel() {
        boolean cancelledNow = this.streamCancelled.compareAndSet(false, true);

        StreamResponse<ChatCompletionChunk> stream = this.activeStream;
        if (stream != null) {
            try {
                stream.close();
            } catch (Exception e) {
                LOGGER.debug("Failed to close the stream while cancelling.", e);
            }
        }

        return cancelledNow;
    }

    @MethodDoc(
            description = "Cancels the streaming registered with the given key, even if it is running in another request. "
                    + "The key is defined with the `streamKey` method before starting the streaming.",
            howToUse = @SourceCodeDoc(
                    code = "// Service that stops the streaming started in another request\n"
                            + "const cancelled = _ai.client().cancelStream('conversation-'+ _user.code())\n"
                            + "_out.json(_val.map().set('cancelled', cancelled))"
            ),
            parameters = @ParameterDoc(name = "key", description = "Streaming key previously defined with `streamKey`."),
            returnDescription = "True if there was an active streaming with that key and the cancellation was registered now."
    )
    public boolean cancelStream(String key) {
        if (key == null || key.isBlank()) {
            LOGGER.error("Stream key cannot be null or empty.");
            return false;
        }

        Client target = ACTIVE_STREAMS.get(key);
        if (target == null) {
            LOGGER.warn("No active stream found with the key '{}'.", key);
            return false;
        }

        return target.cancel();
    }

    @MethodDoc(
            description = "Checks whether the ongoing streaming of this client was cancelled. "
                    + "The state is reset whenever a new streaming is started.",
            howToUse = @SourceCodeDoc(
                    code = "if (client.isCancelled()) {\n"
                            + "    _log.info('Streaming cancelled.')\n"
                            + "}"
            ),
            returnDescription = "True if the streaming was cancelled."
    )
    public boolean isCancelled() {
        return this.streamCancelled.get();
    }

    @MethodDoc(
            description = "Checks whether there is an active streaming registered with the given key.",
            howToUse = @SourceCodeDoc(
                    code = "if (client.isStreaming('conversation-'+ _user.code())) {\n"
                            + "    _log.info('There is already a streaming running.')\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "key", description = "Streaming key previously defined with `streamKey`."),
            returnDescription = "True if there is an active streaming with that key."
    )
    public boolean isStreaming(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        return ACTIVE_STREAMS.containsKey(key);
    }


    // -------------------------------------------------------------------------
    // MCP
    // -------------------------------------------------------------------------


    @MethodDoc(
            description = "Configures the MCP (Model Context Protocol) servers to use in chat and stream operations. "
                    + "Each server exposes tools that the model can invoke automatically during the conversation. "
                    + "Tools are available with the prefix `serverName__toolName`.\n\n"
                    + "Supported transport types:\n"
                    + "- `remote`: connects to an MCP server via HTTP Streamable (SSE/HTTP)\n"
                    + "- `stdio`: starts a local process and communicates via stdin/stdout",
            howToUse = @SourceCodeDoc(
                    code = "// Remote MCP server via HTTP\n"
                            + "const servers = _val.list()\n"
                            + "    .add(\n"
                            + "        _val.map()\n"
                            + "            .set('type', 'remote')\n"
                            + "            .set('name', 'myServer')\n"
                            + "            .set('url', 'https://mcp.example.com')\n"
                            + "            .set('endpoint', '/mcp')\n"
                            + "            .set('headers',\n"
                            + "                _val.map().set('Authorization', 'Bearer YOUR_TOKEN')\n"
                            + "            )\n"
                            + "    )\n"
                            + "\n"
                            + "client.mcp(servers)\n"
                            + "\n"
                            + "const messages = _val.list()\n"
                            + "    .add(_val.map().set('role', 'user').set('content', 'Use the available tool.'))\n"
                            + "\n"
                            + "const response = client.chat(messages)\n"
                            + "_out.json(response.toJSON())"
            ),
            parameters = @ParameterDoc(
                    name = "configs",
                    description = "List of MCP server configurations. Each entry is an object with the following fields:\n\n"
                            + "**Common fields:**\n"
                            + "- `type` _(required)_: transport type — `remote` or `stdio`\n"
                            + "- `name` _(optional)_: server name, used as a prefix for tools. If omitted, it is auto-generated\n\n"
                            + "**For `type: remote`:**\n"
                            + "- `url` _(required)_: base URL of the MCP server, e.g. `https://mcp.example.com`\n"
                            + "- `endpoint` _(optional)_: MCP endpoint path. Default: `/mcp`\n"
                            + "- `headers` _(optional)_: object with additional HTTP headers, e.g. `Authorization`\n\n"
                            + "**For `type: stdio`:**\n"
                            + "- `command` _(required)_: command to execute\n"
                            + "- `args` _(optional)_: list of command arguments\n"
                            + "- `env` _(optional)_: object with environment variables"
            )
    )
    public void mcp(Values configs) {
        this.settings.mcp = configs;
        this.settings.tools = new Values().setForceList(true);
        this.settings.toolBindings.clear();
        this.closeMcpClients();

        if (configs == null || configs.isEmpty()) {
            return;
        }

        for (Values serverConfig : configs.listOfValues()) {
            McpClientTransport transport = buildTransport(serverConfig);
            if (transport == null) {
                continue;
            }

            try {
                McpSyncClient client = McpClient.sync(transport)
                        .requestTimeout(Duration.ofSeconds(60))
                        .build();

                client.initialize();
                this.settings.mcpClients.add(client);

                String serverName = serverConfig.getString("name");
                if (serverName == null || serverName.isBlank()) {
                    serverName = "mcp" + this.settings.mcpClients.size();
                }

                for (McpSchema.Tool tool : client.listTools().tools()) {
                    String originalToolName = tool.name();
                    String exposedToolName = serverName + "__" + originalToolName;

                    this.settings.toolBindings.put(
                            exposedToolName,
                            new McpToolBinding(client, tool)
                    );

                    Values t = new Values()
                            .set("name", exposedToolName)
                            .set("description", tool.description())
                            .set("inputSchema", tool.inputSchema());

                    this.settings.tools.add(t);
                }
            } catch (Exception e) {
                LOGGER.error("Failed to initialize MCP client.", e);
            }
        }
    }

    private void closeMcpClients() {
        for (McpSyncClient c : settings.mcpClients) {
            try {
                c.closeGracefully();
            } catch (Exception ignored) {
            }
        }
        settings.mcpClients.clear();
    }

    private McpClientTransport buildTransport(Values values) {
        String type = values.getString("type");

        if (type == null || type.isBlank()) {
            LOGGER.error("MCP server config is missing required 'type' field: {}", values.toJSON());
            return null;
        }

        if (type.equalsIgnoreCase("remote")) {
            String url = values.getString("url");
            if (url == null || url.isBlank()) {
                LOGGER.error("MCP 'remote' transport requires a 'url' field.");
                return null;
            }

            String normalizedUrl = normalizeUrl(url);
            if (normalizedUrl == null) {
                LOGGER.error("MCP remote transport has invalid URL: {}", url);
                return null;
            }

            String endpoint = values.getString("endpoint");
            if (endpoint == null || endpoint.isBlank()) {
                endpoint = "/mcp";
            }

            HttpClientStreamableHttpTransport.Builder builder =
                    HttpClientStreamableHttpTransport.builder(normalizedUrl)
                            .endpoint(endpoint);

            Values headers = values.getValues("headers");
            if (headers != null && !headers.isEmpty()) {
                builder.httpRequestCustomizer((requestBuilder, method, uri, body, context) -> {
                    for (String key : headers.keys()) {
                        requestBuilder.header(key, headers.getString(key));
                    }
                });
            }

            LOGGER.info("MCP remote Streamable HTTP transport {}{}", normalizedUrl, endpoint);
            return builder.build();

        } else if (type.equalsIgnoreCase("stdio")) {
            String command = values.getString("command");
            if (command == null || command.isBlank()) {
                LOGGER.error("MCP 'stdio' requires a 'command'.");
                return null;
            }

            ServerParameters.Builder b = ServerParameters.builder(command);

            Values argsList = values.getValues("args");
            if (argsList != null && !argsList.isEmpty()) {
                List<String> args = new ArrayList<>();
                for (int i = 0; i < argsList.size(); i++) {
                    args.add(argsList.getString(i));
                }
                b.args(args);
            }

            Values envMap = values.getValues("env");
            if (envMap != null && !envMap.isEmpty()) {
                Map<String, String> env = new LinkedHashMap<>();
                for (String key : envMap.keys()) {
                    env.put(key, envMap.getString(key));
                }
                b.env(env);
            }

            LOGGER.info("MCP stdio transport {} {}",
                    command,
                    values.getValues("args") != null ? values.getValues("args").toJSON() : "[]");

            return new StdioClientTransport(b.build(), new JacksonMcpJsonMapper(mapper));
        }

        LOGGER.error("Unsupported MCP transport type: {}", type);
        return null;
    }

    // -------------------------------------------------------------------------
    // EMBEDDINGS
    // -------------------------------------------------------------------------

    @MethodDoc(
            description = "Generates a vector embedding for a text input using the configured model.",
            howToUse = @SourceCodeDoc(
                    code = "const result = client.embeddings('The sky is blue.')\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = @ParameterDoc(
                    name = "input",
                    description = "Text input for which the embedding will be generated."
            ),
            returnDescription = "Object with the API response, including the generated vectors and usage metadata."
    )
    public Values embeddings(String input) {
        return embeddingsInternal(this.settings.model, List.of(input), null);
    }

    @MethodDoc(
            description = "Generates a vector embedding for a text input by explicitly specifying the model to use.",
            howToUse = @SourceCodeDoc(
                    code = "const result = client.embeddings('text-embedding-3-small', 'The sky is blue.')\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the embeddings model to use, for example: `text-embedding-3-small`."
                    ),
                    @ParameterDoc(
                            name = "input",
                            description = "Text input for which the embedding will be generated."
                    )
            },
            returnDescription = "Object with the API response, including the generated vectors and usage metadata."
    )
    public Values embeddings(String model, String input) {
        return embeddingsInternal(model, List.of(input), null);
    }

    @MethodDoc(
            description = "Generates a vector embedding for a text input by explicitly specifying the model and additional options.",
            howToUse = @SourceCodeDoc(
                    code = "const options = _val.map().set('dimensions', 512)\n"
                            + "\n"
                            + "const result = client.embeddings('text-embedding-3-small', 'The sky is blue.', options)\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the embeddings model to use, for example: `text-embedding-3-small`."
                    ),
                    @ParameterDoc(
                            name = "input",
                            description = "Text input for which the embedding will be generated."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options: `dimensions` (number of vector dimensions), `encoding_format` (`float` or `base64`), `user` (end-user identifier)."
                    )
            },
            returnDescription = "Object with the API response, including the generated vectors and usage metadata."
    )
    public Values embeddings(String model, String input, Values options) {
        return embeddingsInternal(model, List.of(input), options);
    }

    @MethodDoc(
            description = "Generates vector embeddings for multiple text inputs using the configured model. "
                    + "The list must contain text values only.",
            howToUse = @SourceCodeDoc(
                    code = "const texts = _val.list()\n"
                            + "    .add('The sky is blue.')\n"
                            + "    .add('The grass is green.')\n"
                            + "\n"
                            + "const result = client.embeddings(texts)\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = @ParameterDoc(
                    name = "inputs",
                    description = "List of text inputs. Each element must be a plain text string."
            ),
            returnDescription = "Object with the API response, including the generated vectors for each text and usage metadata."
    )
    public Values embeddings(Values inputs) {
        return embeddingsInternal(this.settings.model, Arrays.asList(inputs.toStringArray()), null);
    }

    @MethodDoc(
            description = "Generates vector embeddings for multiple text inputs using the configured model, with additional options. "
                    + "The list must contain text values only.",
            howToUse = @SourceCodeDoc(
                    code = "const texts = _val.list()\n"
                            + "    .add('The sky is blue.')\n"
                            + "    .add('The grass is green.')\n"
                            + "\n"
                            + "const options = _val.map().set('dimensions', 512)\n"
                            + "\n"
                            + "const result = client.embeddings(texts, options)\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "inputs",
                            description = "List of text inputs. Each element must be a plain text string."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options: `dimensions` (number of vector dimensions), `encoding_format` (`float` or `base64`), `user` (end-user identifier)."
                    )
            },
            returnDescription = "Object with the API response, including the generated vectors for each text and usage metadata."
    )
    public Values embeddings(Values inputs, Values options) {
        return embeddingsInternal(this.settings.model, Arrays.asList(inputs.toStringArray()), options);
    }

    @MethodDoc(
            description = "Generates vector embeddings for multiple text inputs by explicitly specifying the model to use. "
                    + "The list must contain text values only.",
            howToUse = @SourceCodeDoc(
                    code = "const texts = _val.list()\n"
                            + "    .add('The sky is blue.')\n"
                            + "    .add('The grass is green.')\n"
                            + "\n"
                            + "const result = client.embeddings('text-embedding-3-small', texts)\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the embeddings model to use, for example: `text-embedding-3-small`."
                    ),
                    @ParameterDoc(
                            name = "inputs",
                            description = "List of text inputs. Each element must be a plain text string."
                    )
            },
            returnDescription = "Object with the API response, including the generated vectors for each text and usage metadata."
    )
    public Values embeddings(String model, Values inputs) {
        return embeddingsInternal(model, Arrays.asList(inputs.toStringArray()), null);
    }

    @MethodDoc(
            description = "Generates vector embeddings for multiple text inputs by explicitly specifying the model to use and additional options. "
                    + "The list must contain text values only.",
            howToUse = @SourceCodeDoc(
                    code = "const texts = _val.list()\n"
                            + "    .add('The sky is blue.')\n"
                            + "    .add('The grass is green.')\n"
                            + "\n"
                            + "const options = _val.map().set('dimensions', 512)\n"
                            + "\n"
                            + "const result = client.embeddings('text-embedding-3-small', texts, options)\n"
                            + "_out.json(result.toJSON())"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "model",
                            description = "Identifier of the embeddings model to use, for example: `text-embedding-3-small`."
                    ),
                    @ParameterDoc(
                            name = "inputs",
                            description = "List of text inputs. Each element must be a plain text string."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "Additional options: `dimensions` (number of vector dimensions), `encoding_format` (`float` or `base64`), `user` (end-user identifier)."
                    )
            },
            returnDescription = "Object with the API response, including the generated vectors for each text and usage metadata."
    )
    public Values embeddings(String model, Values inputs, Values options) {
        return embeddingsInternal(model, Arrays.asList(inputs.toStringArray()), options);
    }

    private Values embeddingsInternal(String model, List<String> inputs, Values options) {
        Values result = new Values();

        if (!isInitialized()) {
            LOGGER.error("AI client '{}' not initialized.", this.settings.provider);
            return result;
        }

        if (model == null || model.isBlank()) {
            LOGGER.error("Model cannot be null or empty.");
            return result;
        }

        if (inputs == null || inputs.isEmpty()) {
            LOGGER.error("Inputs cannot be null or empty.");
            return result;
        }

        this.usageTotals = newUsage();

        try {
            EmbeddingCreateParams.Builder builder = EmbeddingCreateParams.builder()
                    .model(model)
                    .input(EmbeddingCreateParams.Input.ofArrayOfStrings(inputs));

            if (options != null) {
                if (options.containsKey("dimensions")) {
                    builder.dimensions(options.getLong("dimensions"));
                }
                if (options.containsKey("encoding_format")) {
                    builder.encodingFormat(
                            EmbeddingCreateParams.EncodingFormat.of(options.getString("encoding_format"))
                    );
                }
                if (options.containsKey("user")) {
                    builder.user(options.getString("user"));
                }
            }

            CreateEmbeddingResponse response = instance().embeddings().create(builder.build());
            String json = mapper.writeValueAsString(response);
            result = Values.fromJSON(json);
            result.remove("valid");

            accumulateUsage(result);

        } catch (Exception e) {
            logProviderError("Embeddings request", model, e);
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // USAGE
    // -------------------------------------------------------------------------

    @MethodDoc(
            description = "Gets the tokens consumed in the last `chat`, `stream` or `embeddings` execution, "
                    + "summing every request made to the provider, including the tool call loops.\n\n"
                    + "The counters are normalized and always have the same meaning, whatever the provider is:\n"
                    + "- `input`: input tokens, always including the ones that came from the cache\n"
                    + "- `output`: generated tokens\n"
                    + "- `cached`: input tokens read from the cache\n"
                    + "- `cache_write`: input tokens written to the cache\n"
                    + "- `reasoning`: reasoning tokens, already included in `output`\n"
                    + "- `audio_input`: audio tokens sent, already included in `input`\n"
                    + "- `audio_output`: audio tokens generated, already included in `output`\n"
                    + "- `total`: total tokens\n"
                    + "- `requests`: number of requests made to the provider\n"
                    + "- `raw`: original counters exactly as the provider returned them on the last request\n\n"
                    + "On streaming the counters are only available at the end, because the provider sends them in the last chunk.",
            howToUse = @SourceCodeDoc(
                    code = "const response = client.chat(messages)\n"
                            + "\n"
                            + "const tokens = client.usage()\n"
                            + "_log.info('Input: '+ tokens.getLong('input')\n"
                            + "    +' | Output: '+ tokens.getLong('output')\n"
                            + "    +' | Cache: '+ tokens.getLong('cached'))"
            ),
            returnDescription = "Object with the normalized token counters of the last execution."
    )
    public Values usage() {
        return this.usageTotals;
    }

    @MethodDoc(
            description = "Normalizes the token counters of a response returned by any provider, "
                    + "accepting the full `chat` response, a `stream` chunk, the `embeddings` response "
                    + "or just the counters object.\n\n"
                    + "It recognizes the several forms used by the APIs, for example `prompt_tokens` and `completion_tokens` (OpenAI), "
                    + "`input_tokens` and `output_tokens` (Anthropic), `promptTokenCount` and `candidatesTokenCount` (Google) "
                    + "or `prompt_eval_count` and `eval_count` (Ollama), as well as the several forms of reporting the cache: "
                    + "`prompt_tokens_details.cached_tokens`, `cache_read_input_tokens`, `cachedContentTokenCount` or `prompt_cache_hit_tokens`.",
            howToUse = @SourceCodeDoc(
                    code = "const response = client.chat(messages)\n"
                            + "const tokens = client.usage(response)\n"
                            + "\n"
                            + "_out.json(tokens.toJSON())"
            ),
            parameters = @ParameterDoc(
                    name = "response",
                    description = "Response, streaming chunk or counters object to normalize."
            ),
            returnDescription = "Object with the normalized token counters, all zero if the response does not include them."
    )
    public Values usage(Values response) {
        return normalizeUsage(response);
    }

    @MethodDoc(
            description = "Enables or disables the token counting on streaming, which is enabled by default.\n\n"
                    + "When enabled the `stream_options.include_usage` parameter is sent so that the provider "
                    + "returns the counters in the last chunk. Only disable it if the provider does not support that parameter.",
            howToUse = @SourceCodeDoc(code = "client.usageTracking(false)"),
            parameters = @ParameterDoc(name = "enabled", description = "True to request the token counters on streaming."),
            returnDescription = "The client instance itself, allowing chained calls."
    )
    public Client usageTracking(boolean enabled) {
        this.settings.usageTracking = enabled;
        return this;
    }

    @MethodDoc(
            description = "Checks whether the token counting on streaming is enabled.",
            howToUse = @SourceCodeDoc(
                    code = "if (client.isUsageTracking()) {\n"
                            + "    _log.info('The streaming tokens will be counted.')\n"
                            + "}"
            ),
            returnDescription = "True if the token counting on streaming is enabled."
    )
    public boolean isUsageTracking() {
        return this.settings.usageTracking;
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private ChatCompletionCreateParams.Builder createChatBuilder(String model, Values messages, Values options) {
        ChatCompletionCreateParams.Builder builder = ChatCompletionCreateParams.builder()
                .model(model);

        addMessages(builder, messages);
        applyChatOptions(builder, options);
        addMcpTools(builder);

        return builder;
    }

    private void addMessages(ChatCompletionCreateParams.Builder builder, Values messages) {
        for (Values msg : messages.listOfValues()) {
            String role = msg.getString("role");
            Object rawContent = msg.get("content");

            if (role == null || role.isBlank()) {
                role = "user";
            }

            if ("tool".equals(role)) {
                String toolCallId = msg.getString("tool_call_id");
                String content = msg.getString("content");
                if (toolCallId != null && !toolCallId.isBlank() && content != null) {
                    builder.addMessage(
                            ChatCompletionToolMessageParam.builder()
                                    .toolCallId(toolCallId)
                                    .content(content)
                                    .build()
                    );
                }
                continue;
            }

            if (rawContent == null) {
                continue;
            }

            // The content in parts is how the API receives images along with the text.
            if (rawContent instanceof Values && ((Values) rawContent).isList()) {
                addContentParts(builder, role, (Values) rawContent);
                continue;
            }

            String content = msg.getString("content");

            switch (role) {
                case "system":
                    builder.addSystemMessage(content);
                    break;
                case "assistant":
                    builder.addAssistantMessage(content);
                    break;
                default:
                    builder.addUserMessage(content);
                    break;
            }
        }
    }

    /**
     * Adds a message whose content is a list of parts, each one a text or an image.
     * Only the user messages accept this format.
     */
    private void addContentParts(ChatCompletionCreateParams.Builder builder, String role, Values parts) {
        if (!"user".equals(role)) {
            LOGGER.error("Only the user messages accept the content in parts, '{}' message ignored.", role);
            return;
        }

        List<ChatCompletionContentPart> contentParts = new ArrayList<>();

        for (Values part : parts.listOfValues()) {
            if (part == null || part.isEmpty()) {
                continue;
            }

            String type = part.getString("type");
            if (type == null || type.isBlank()) {
                if (part.containsKey("image_url")) {
                    type = "image_url";
                } else if (part.containsKey("file")) {
                    type = "file";
                } else if (part.containsKey("input_audio")) {
                    type = "input_audio";
                } else {
                    type = "text";
                }
            }

            if (type.equals("image_url")) {
                ChatCompletionContentPart image = buildImagePart(part);
                if (image != null) {
                    contentParts.add(image);
                }
                continue;
            }

            if (type.equals("file")) {
                ChatCompletionContentPart file = buildFilePart(part);
                if (file != null) {
                    contentParts.add(file);
                }
                continue;
            }

            if (type.equals("input_audio")) {
                ChatCompletionContentPart audio = buildAudioPart(part);
                if (audio != null) {
                    contentParts.add(audio);
                }
                continue;
            }

            if (type.equals("text")) {
                String text = part.getString("text");
                if (text == null) {
                    LOGGER.error("The 'text' content part requires the 'text' field.");
                    continue;
                }
                contentParts.add(
                        ChatCompletionContentPart.ofText(
                                ChatCompletionContentPartText.builder()
                                        .text(text)
                                        .build()
                        )
                );
                continue;
            }

            LOGGER.error("Unsupported content part type: {}", type);
        }

        if (contentParts.isEmpty()) {
            LOGGER.error("The message was ignored, none of its content parts is valid.");
            return;
        }

        builder.addMessage(
                ChatCompletionUserMessageParam.builder()
                        .contentOfArrayOfContentParts(contentParts)
                        .build()
        );
    }

    /**
     * The image accepts a public URL or a data URL with the content in base64.
     */
    private ChatCompletionContentPart buildImagePart(Values part) {
        Values image = part.getValues("image_url");

        if (image == null || image.isEmpty()) {
            LOGGER.error("The 'image_url' content part requires the 'image_url' field.");
            return null;
        }

        String url = image.getString("url");
        if (url == null || url.isBlank()) {
            LOGGER.error("The 'image_url' content part requires a 'url'.");
            return null;
        }

        ChatCompletionContentPartImage.ImageUrl.Builder imageUrl =
                ChatCompletionContentPartImage.ImageUrl.builder().url(url);

        String detail = image.getString("detail");
        if (detail != null && !detail.isBlank()) {
            imageUrl.detail(ChatCompletionContentPartImage.ImageUrl.Detail.of(detail));
        }

        return ChatCompletionContentPart.ofImageUrl(
                ChatCompletionContentPartImage.builder()
                        .imageUrl(imageUrl.build())
                        .build()
        );
    }

    /**
     * The file, a PDF for example, travels in base64 on the 'file_data' or is referenced
     * by the 'file_id' of a file already uploaded to the provider.
     */
    private ChatCompletionContentPart buildFilePart(Values part) {
        Values file = part.getValues("file");

        if (file == null || file.isEmpty()) {
            LOGGER.error("The 'file' content part requires the 'file' field.");
            return null;
        }

        String fileData = file.getString("file_data");
        String fileId = file.getString("file_id");

        if ((fileData == null || fileData.isBlank()) && (fileId == null || fileId.isBlank())) {
            LOGGER.error("The 'file' content part requires the 'file_data' or the 'file_id'.");
            return null;
        }

        ChatCompletionContentPart.File.FileObject.Builder fileObject =
                ChatCompletionContentPart.File.FileObject.builder();

        if (fileData != null && !fileData.isBlank()) {
            fileObject.fileData(fileData);
        }

        if (fileId != null && !fileId.isBlank()) {
            fileObject.fileId(fileId);
        }

        String filename = file.getString("filename");
        if (filename != null && !filename.isBlank()) {
            fileObject.filename(filename);
        }

        return ChatCompletionContentPart.ofFile(
                ChatCompletionContentPart.File.builder()
                        .file(fileObject.build())
                        .build()
        );
    }

    /**
     * The audio travels in plain base64, without the data URL prefix, and the format
     * is given apart, only 'wav' and 'mp3' being accepted.
     */
    private ChatCompletionContentPart buildAudioPart(Values part) {
        Values audio = part.getValues("input_audio");

        if (audio == null || audio.isEmpty()) {
            LOGGER.error("The 'input_audio' content part requires the 'input_audio' field.");
            return null;
        }

        String data = audio.getString("data");
        if (data == null || data.isBlank()) {
            LOGGER.error("The 'input_audio' content part requires the 'data' in base64.");
            return null;
        }

        String format = audio.getString("format");
        if (format == null || format.isBlank()) {
            LOGGER.error("The 'input_audio' content part requires the 'format', 'wav' or 'mp3'.");
            return null;
        }

        return ChatCompletionContentPart.ofInputAudio(
                ChatCompletionContentPartInputAudio.builder()
                        .inputAudio(
                                ChatCompletionContentPartInputAudio.InputAudio.builder()
                                        .data(data)
                                        .format(
                                                ChatCompletionContentPartInputAudio.InputAudio.Format.of(format)
                                        )
                                        .build()
                        )
                        .build()
        );
    }

    private void applyChatOptions(ChatCompletionCreateParams.Builder builder, Values options) {
        if (options == null || options.isEmpty()) {
            return;
        }

        if (options.containsKey("temperature")) {
            builder.temperature(options.getDouble("temperature"));
        }

        if (options.containsKey("max_tokens")) {
            builder.maxCompletionTokens(options.getInt("max_tokens"));
        }

        if (options.containsKey("top_p")) {
            builder.topP(options.getDouble("top_p"));
        }

        if (options.containsKey("max_completion_tokens")) {
            builder.maxCompletionTokens(options.getLong("max_completion_tokens"));
        }

        if (options.containsKey("frequency_penalty")) {
            builder.frequencyPenalty(options.getDouble("frequency_penalty"));
        }

        if (options.containsKey("presence_penalty")) {
            builder.presencePenalty(options.getDouble("presence_penalty"));
        }

        if (options.containsKey("seed")) {
            builder.seed(options.getLong("seed"));
        }

        if (options.containsKey("n")) {
            builder.n(options.getLong("n"));
        }

        if (options.containsKey("stop")) {
            applyStop(builder, options.get("stop"));
        }

        if (options.containsKey("logprobs")) {
            builder.logprobs(options.getBoolean("logprobs"));
        }

        if (options.containsKey("top_logprobs")) {
            builder.topLogprobs(options.getLong("top_logprobs"));
        }

        if (options.containsKey("reasoning_effort")) {
            builder.reasoningEffort(ReasoningEffort.of(options.getString("reasoning_effort")));
        }

        if (options.containsKey("verbosity")) {
            builder.verbosity(
                    ChatCompletionCreateParams.Verbosity.of(options.getString("verbosity"))
            );
        }

        if (options.containsKey("service_tier")) {
            builder.serviceTier(
                    ChatCompletionCreateParams.ServiceTier.of(options.getString("service_tier"))
            );
        }

        // The providers reject this option when the request has no tools.
        if (options.containsKey("parallel_tool_calls")) {
            if (settings.tools != null && !settings.tools.isEmpty()) {
                builder.parallelToolCalls(options.getBoolean("parallel_tool_calls"));
            } else {
                LOGGER.warn("Option 'parallel_tool_calls' ignored, there are no tools configured.");
            }
        }

        if (options.containsKey("store")) {
            builder.store(options.getBoolean("store"));
        }

        if (options.containsKey("prompt_cache_key")) {
            builder.promptCacheKey(options.getString("prompt_cache_key"));
        }

        if (options.containsKey("safety_identifier")) {
            builder.safetyIdentifier(options.getString("safety_identifier"));
        }

        if (options.containsKey("user")) {
            builder.user(options.getString("user"));
        }

        if (options.containsKey("response_format")) {
            applyResponseFormat(builder, options.getValues("response_format"));
        }
    }

    /**
     * The stop sequences accept a single text or a list of texts.
     */
    private void applyStop(ChatCompletionCreateParams.Builder builder, Object stop) {
        if (stop == null) {
            return;
        }

        if (stop instanceof Values && ((Values) stop).isList()) {
            Values list = (Values) stop;
            if (list.isEmpty()) {
                return;
            }
            builder.stop(
                    ChatCompletionCreateParams.Stop.ofStrings(
                            Arrays.asList(list.toStringArray())
                    )
            );
            return;
        }

        String text = stop.toString();
        if (!text.isBlank()) {
            builder.stop(ChatCompletionCreateParams.Stop.ofString(text));
        }
    }

    /**
     * Applies the response format, which makes the model answer in JSON,
     * optionally following a JSON Schema.
     */
    private void applyResponseFormat(ChatCompletionCreateParams.Builder builder, Values responseFormat) {
        if (responseFormat == null || responseFormat.isEmpty()) {
            return;
        }

        String type = responseFormat.getString("type");
        if (type == null || type.isBlank()) {
            type = "json_object";
        }

        switch (type) {
            case "text":
                builder.responseFormat(ResponseFormatText.builder().build());
                return;
            case "json_object":
                builder.responseFormat(ResponseFormatJsonObject.builder().build());
                return;
            case "json_schema":
                break;
            default:
                LOGGER.error("Unsupported response format type: {}", type);
                return;
        }

        Values jsonSchema = responseFormat.getValues("json_schema");
        if (jsonSchema == null || jsonSchema.isEmpty()) {
            LOGGER.error("Response format 'json_schema' requires the 'json_schema' field.");
            return;
        }

        String name = jsonSchema.getString("name");
        if (name == null || name.isBlank()) {
            LOGGER.error("Response format 'json_schema' requires a 'name'.");
            return;
        }

        try {
            ResponseFormatJsonSchema.JsonSchema.Builder schemaBuilder =
                    ResponseFormatJsonSchema.JsonSchema.builder().name(name);

            String description = jsonSchema.getString("description");
            if (description != null && !description.isBlank()) {
                schemaBuilder.description(description);
            }

            if (jsonSchema.containsKey("strict")) {
                schemaBuilder.strict(jsonSchema.getBoolean("strict"));
            }

            Values schema = jsonSchema.getValues("schema");
            if (schema != null && !schema.isEmpty()) {
                ResponseFormatJsonSchema.JsonSchema.Schema.Builder valuesBuilder =
                        ResponseFormatJsonSchema.JsonSchema.Schema.builder();

                for (Map.Entry<String, Object> entry : convertToMap(schema).entrySet()) {
                    valuesBuilder.putAdditionalProperty(
                            entry.getKey(),
                            JsonValue.from(entry.getValue())
                    );
                }

                schemaBuilder.schema(valuesBuilder.build());
            }

            builder.responseFormat(
                    ResponseFormatJsonSchema.builder()
                            .jsonSchema(schemaBuilder.build())
                            .build()
            );
        } catch (Exception e) {
            LOGGER.error("Failed to apply the JSON Schema response format '{}'.", name, e);
        }
    }

    private void addMcpTools(ChatCompletionCreateParams.Builder builder) {
        if (settings.tools == null || settings.tools.isEmpty()) {
            return;
        }

        for (Values t : settings.tools.listOfValues()) {
            try {
                String toolName = t.getString("name");
                String description = t.getString("description");

                Object schemaObject = t.get("inputSchema");
                Map<String, Object> schemaMap = convertToMap(schemaObject);

                FunctionParameters.Builder parametersBuilder = FunctionParameters.builder();
                for (Map.Entry<String, Object> entry : schemaMap.entrySet()) {
                    parametersBuilder.putAdditionalProperty(
                            entry.getKey(),
                            JsonValue.from(entry.getValue())
                    );
                }

                builder.addTool(
                        ChatCompletionFunctionTool.builder()
                                .function(
                                        FunctionDefinition.builder()
                                                .name(toolName)
                                                .description(description != null ? description : "")
                                                .parameters(parametersBuilder.build())
                                                .build()
                                )
                                .build()
                );
            } catch (Exception e) {
                LOGGER.error("Failed to add MCP tool '{}'.", t.getString("name"), e);
            }
        }
    }

    private Values executeToolCall(ChatCompletionMessageToolCall toolCall, ToolCallback toolCallback) {
        try {
            ChatCompletionMessageFunctionToolCall functionCall = toolCall.asFunction();
            String toolName = functionCall.function().name();
            String argumentsJson = functionCall.function().arguments();

            McpToolBinding binding = settings.toolBindings.get(toolName);
            if (binding == null) {
                return new Values()
                        .set("error", true)
                        .set("message", "Tool not found: " + toolName);
            }

            Values arguments = parseJsonValues(argumentsJson);

            if (toolCallback != null) {
                Values overridden = toolCallback.onToolCall(toolName, arguments, binding.client, binding.tool);
                if (overridden != null) {
                    return overridden;
                }
            }

            return invokeTool(toolName, arguments);
        } catch (Exception e) {
            LOGGER.error("Failed to execute tool call.", e);
            return new Values()
                    .set("error", true)
                    .set("message", e.getMessage() != null ? e.getMessage() : "Tool execution failed.");
        }
    }

    public Values invokeTool(String toolName, Values arguments) {
        if (toolName == null || toolName.isBlank()) {
            return new Values().set("error", true).set("message", "Tool name is required.");
        }
        McpToolBinding binding = settings.toolBindings.get(toolName);
        if (binding == null) {
            return new Values().set("error", true).set("message", "Tool not found: " + toolName);
        }
        try {
            Map<String, Object> argumentsMap = convertToMap(arguments);
            McpSchema.CallToolResult callResult = binding.client.callTool(
                    new McpSchema.CallToolRequest(binding.tool.name(), argumentsMap)
            );
            Values out = new Values();
            String jsonContent = mapper.writeValueAsString(callResult.content());
            out.set("content", jsonContent);
            return out;
        } catch (Exception e) {
            LOGGER.error("Failed to invoke tool '{}'.", toolName, e);
            return new Values()
                    .set("error", true)
                    .set("message", e.getMessage() != null ? e.getMessage() : "Tool execution failed.");
        }
    }

    private static Values newUsage() {
        return new Values()
                .set("input", 0L)
                .set("output", 0L)
                .set("cached", 0L)
                .set("cache_write", 0L)
                .set("reasoning", 0L)
                .set("audio_input", 0L)
                .set("audio_output", 0L)
                .set("total", 0L)
                .set("requests", 0);
    }


    private Values usageNode(Values response) {
        if (response == null || response.isEmpty()) {
            return null;
        }

        Values usage = response.getValues("usage");
        if (usage == null) {
            usage = response.getValues("usageMetadata");
        }
        if (usage == null) {
            usage = response.getValues("usage_metadata");
        }
        if (usage == null
                && (firstLong(response, USAGE_INPUT_KEYS) >= 0 || firstLong(response, USAGE_OUTPUT_KEYS) >= 0)) {
            usage = response;
        }

        return usage;
    }

    private long firstLong(Values values, String[] keys) {
        if (values == null) {
            return -1;
        }
        for (String key : keys) {
            long value = values.getLong(key, -1L);
            if (value >= 0) {
                return value;
            }
        }
        return -1;
    }


    private long deepLong(Values usage, String[] keys) {
        long value = firstLong(usage, keys);
        if (value >= 0) {
            return value;
        }

        for (String detailsKey : USAGE_DETAILS_KEYS) {
            value = firstLong(usage.getValues(detailsKey), keys);
            if (value >= 0) {
                return value;
            }
        }

        return -1;
    }

    /**
     * Looks for the counter only inside the given details objects, which is how the audio
     * of the entry is told apart from the audio of the answer, both named 'audio_tokens'.
     */
    private long groupLong(Values usage, String[] detailsKeys, String[] keys) {
        for (String detailsKey : detailsKeys) {
            long value = firstLong(usage.getValues(detailsKey), keys);
            if (value >= 0) {
                return value;
            }
        }

        return -1;
    }

    private Values normalizeUsage(Values response) {
        Values usage = usageNode(response);
        if (usage == null) {
            return newUsage();
        }

        long input = Math.max(firstLong(usage, USAGE_INPUT_KEYS), 0);
        long output = Math.max(firstLong(usage, USAGE_OUTPUT_KEYS), 0);
        long cached = Math.max(deepLong(usage, USAGE_CACHED_KEYS), 0);
        long cacheWrite = Math.max(deepLong(usage, USAGE_CACHE_WRITE_KEYS), 0);
        long reasoning = Math.max(deepLong(usage, USAGE_REASONING_KEYS), 0);
        long audioInput = Math.max(groupLong(usage, USAGE_INPUT_DETAILS_KEYS, USAGE_AUDIO_KEYS), 0);
        long audioOutput = Math.max(groupLong(usage, USAGE_OUTPUT_DETAILS_KEYS, USAGE_AUDIO_KEYS), 0);

        if (usage.hasKey("input_tokens") && !usage.hasKey("prompt_tokens")) {
            input += cached + cacheWrite;
        }

        long total = firstLong(usage, USAGE_TOTAL_KEYS);
        if (total < 0) {
            total = input + output;
        }

        return newUsage()
                .set("input", input)
                .set("output", output)
                .set("cached", cached)
                .set("cache_write", cacheWrite)
                .set("reasoning", reasoning)
                .set("audio_input", audioInput)
                .set("audio_output", audioOutput)
                .set("total", total)
                .set("requests", 1)
                .set("raw", usage);
    }

    private void accumulateUsage(Values response) {
        Values current = normalizeUsage(response);
        if (current.getInt("requests", 0) == 0) {
            return;
        }

        Values previous = this.usageTotals;

        this.usageTotals = newUsage()
                .set("input", previous.getLong("input", 0) + current.getLong("input", 0))
                .set("output", previous.getLong("output", 0) + current.getLong("output", 0))
                .set("cached", previous.getLong("cached", 0) + current.getLong("cached", 0))
                .set("cache_write", previous.getLong("cache_write", 0) + current.getLong("cache_write", 0))
                .set("reasoning", previous.getLong("reasoning", 0) + current.getLong("reasoning", 0))
                .set("audio_input", previous.getLong("audio_input", 0) + current.getLong("audio_input", 0))
                .set("audio_output", previous.getLong("audio_output", 0) + current.getLong("audio_output", 0))
                .set("total", previous.getLong("total", 0) + current.getLong("total", 0))
                .set("requests", previous.getInt("requests", 0) + 1)
                .set("raw", current.getValues("raw"));
    }

    /**
     * The errors coming from the provider are logged in a single line, whether they are an
     * answer with a status or a connection that did not happen. The full trace stays in debug.
     */
    private void logProviderError(String operation, String model, Exception e) {
        String target = model == null || model.isBlank()
                ? "provider '" + this.settings.provider + "'"
                : "provider '" + this.settings.provider + "', model '" + model + "'";

        if (e instanceof OpenAIException) {
            LOGGER.error("{} failed for {}: {}", operation, target, causeChain(e));
            LOGGER.debug("{} error detail.", operation, e);
            return;
        }

        LOGGER.error("{} failed for {}.", operation, target, e);
    }

    /**
     * Joins the messages of the exception and of its causes, because the useful reason is
     * often in the cause, the address that refused the connection for example.
     */
    private String causeChain(Throwable error) {
        StringBuilder text = new StringBuilder();
        Throwable current = error;

        for (int depth = 0; current != null && depth < 4; depth++) {
            String message = firstLine(current.getMessage());

            if (message != null && text.indexOf(message) < 0) {
                if (text.length() > 0) {
                    text.append(": ");
                }
                text.append(message);
            }

            current = current.getCause();
        }

        return text.length() == 0 ? error.getClass().getSimpleName() : text.toString();
    }

    private String firstLine(String message) {
        if (message == null || message.isBlank()) {
            return null;
        }

        int end = message.indexOf('\n');
        return (end < 0 ? message : message.substring(0, end)).trim();
    }

    private Values parseJsonValues(String json) {
        if (json == null || json.isBlank()) {
            return new Values();
        }

        try {
            return Values.fromJSON(json);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse tool arguments JSON: {}", json, e);
            return new Values();
        }
    }
    @SuppressWarnings("unchecked")
    private Map<String, Object> convertToMap(Object input) {
        if (input == null) return new LinkedHashMap<>();
        if (input instanceof Map) {
            Map<String, Object> map = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) input).entrySet()) {
                map.put(e.getKey().toString(), convertValue(e.getValue()));
            }
            return map;
        }
        if (input instanceof Values) {
            return convertValuesToMap((Values) input);
        }
        try {
            String json = mapper.writeValueAsString(input);
            Object obj = mapper.readValue(json, Object.class);
            if (obj instanceof Map) {
                return new LinkedHashMap<>((Map<String, Object>) obj);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to convert object to map.", e);
        }
        return new LinkedHashMap<>();
    }

    private Map<String, Object> convertValuesToMap(Values values) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (String key : values.keys()) {
            map.put(key, convertValue(values.get(key)));
        }
        return map;
    }

    private Object convertValue(Object val) {
        if (val == null) return null;
        if (val instanceof Values) {
            Values v = (Values) val;
            if (v.isList()) {
                List<Object> list = new ArrayList<>();
                for (int i = 0; i < v.size(); i++) {
                    list.add(convertValue(v.get(i)));
                }
                return list;
            } else {
                return convertValuesToMap(v);
            }
        }
        return val;
    }
}