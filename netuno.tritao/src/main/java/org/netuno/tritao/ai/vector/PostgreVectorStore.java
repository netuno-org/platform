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

package org.netuno.tritao.ai.vector;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.hili.Hili;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * PostgreVectorStore - Resource
 * @author Marcel Gheorghe Becheanu - @marcelbecheanu
 */
@LibraryDoc(
        title = "AI PostgreVectorStore",
        introduction = "Vector storage based on PostgreSQL with the pgvector extension.\n\n"
                + "Allows storing, searching and managing documents with their vector embeddings in provider-isolated collections. "
                + "Supports cosine similarity search, metadata filtering and batch insertion with atomic transaction.\n\n"
                + "The `pgvector` extension is verified and installed automatically if not present. "
                + "Support tables are created automatically on first initialization.",
        howToUse = @SourceCodeDoc(
                code = "const vector = _ai.vector('default')\n"
                        + "const client = _ai.client()\n"
                        + "const chunker = _ai.contextRetrievalChunker()\n"
                        + "\n"
                        + "// Create the collection if it does not yet exist\n"
                        + "if (!vector.collectionExists('netuno')) {\n"
                        + "    vector.createCollection('netuno', 768)\n"
                        + "}\n"
                        + "\n"
                        + "// Recursively collect all Markdown files\n"
                        + "const files = collectFiles(_app.folder(_app.pathStorage() + '/netuno_docs'))\n"
                        + "\n"
                        + "for (const path of files) {\n"
                        + "    const file = _app.file(path)\n"
                        + "    if (file.exists()) {\n"
                        + "        const content = file.input().readAllAndClose()\n"
                        + "        const chunks = chunker.markdown(content, 1500 * 3, 400)\n"
                        + "        for (const chunk of chunks) {\n"
                        + "            const options = _val.init()\n"
                        + "                .set('encoding_format', 'float')\n"
                        + "                .set('dimensions', 768)\n"
                        + "            const embeddingResponse = client.embeddings(\n"
                        + "                'embeddinggemma:latest',\n"
                        + "                chunk.get('text'),\n"
                        + "                options\n"
                        + "            )\n"
                        + "            const embedding = embeddingResponse.get('data').get(0).get('embedding')\n"
                        + "            vector.add('netuno', embedding, chunk.get('text'), null)\n"
                        + "        }\n"
                        + "    }\n"
                        + "}\n"
                        + "\n"
                        + "function collectFiles(folder) {\n"
                        + "    const list = _val.list()\n"
                        + "    folder.list().forEach(item => {\n"
                        + "        if (item.isDirectory()) {\n"
                        + "            collectFiles(item).forEach(f => list.add(f))\n"
                        + "        } else {\n"
                        + "            const path = item.fullPath()\n"
                        + "            if (path.endsWith('.md') || path.endsWith('.mdx')) {\n"
                        + "                list.add(path)\n"
                        + "            }\n"
                        + "        }\n"
                        + "    })\n"
                        + "    return list\n"
                        + "}"
        )
)
public class PostgreVectorStore extends VectorStore {

    private static final Logger LOGGER = LogManager.getLogger(PostgreVectorStore.class);
    private static final String COLLECTIONS_TABLE = "netuno_vector_collections";
    private static final String DOCUMENTS_TABLE = "netuno_vector_documents";

    private String connectionUrl;
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;

    public PostgreVectorStore(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    public PostgreVectorStore(Proteu proteu, Hili hili, String provider) {
        super(proteu, hili, provider);
    }

    @Override
    protected void initializeProvider(Values config) {
        if (config == null || config.isEmpty()) {
            throw new IllegalArgumentException("PostgreSQL configuration is required");
        }

        String configuredUrl = config.getString("url", "").trim();

        if (configuredUrl.isEmpty()) {
            if (!config.containsKey("host") || config.getString("host", "").isEmpty()) {
                throw new IllegalArgumentException("PostgreSQL host is required");
            }
            if (!config.containsKey("port")) {
                throw new IllegalArgumentException("PostgreSQL port is required");
            }
            if (!config.containsKey("name") || config.getString("name", "").isEmpty()) {
                throw new IllegalArgumentException("PostgreSQL database name is required");
            }

            host = config.getString("host");
            port = config.getInt("port");
            database = config.getString("name");
            connectionUrl = getConnectionURL();
        } else {
            connectionUrl = configuredUrl;
        }

        if (!config.containsKey("username") || config.getString("username", "").isEmpty()) {
            throw new IllegalArgumentException("PostgreSQL username is required");
        }

        username = config.getString("username");
        password = config.getString("password", "");

        try {
            checkPgVectorExtension();
            createStoreTables();
            LOGGER.info("PostgreVectorStore initialized successfully for provider '{}'.", provider);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize PostgreVectorStore", e);
        }
    }

    private void checkPgVectorExtension() {
        String sql = "SELECT EXISTS (SELECT 1 FROM pg_extension WHERE extname = 'vector')";

        try (Connection connection = getConnection()) {
            boolean exists;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery()) {
                exists = rs.next() && rs.getBoolean(1);
            }

            if (!exists) {
                LOGGER.info("pgvector extension not found. Attempting to create it.");
                try (Statement statement = connection.createStatement()) {
                    statement.execute("CREATE EXTENSION IF NOT EXISTS vector");
                }

                try (PreparedStatement statement = connection.prepareStatement(sql);
                     ResultSet rs = statement.executeQuery()) {
                    exists = rs.next() && rs.getBoolean(1);
                }
            }

            if (!exists) {
                throw new IllegalStateException("pgvector extension is not available in this PostgreSQL database");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to verify pgvector extension", e);
        }
    }

    private void createStoreTables() {
        String createCollectionsTable = """
                CREATE TABLE IF NOT EXISTS %s (
                    provider VARCHAR(191) NOT NULL,
                    name VARCHAR(191) NOT NULL,
                    dimensions INTEGER NOT NULL CHECK (dimensions > 0),
                    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                    PRIMARY KEY (provider, name)
                )
                """.formatted(COLLECTIONS_TABLE);

        String createDocumentsTable = """
                CREATE TABLE IF NOT EXISTS %s (
                    provider VARCHAR(191) NOT NULL,
                    collection_name VARCHAR(191) NOT NULL,
                    id VARCHAR(191) NOT NULL,
                    content TEXT NOT NULL,
                    embedding vector NOT NULL,
                    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                    PRIMARY KEY (provider, collection_name, id),
                    CONSTRAINT fk_%s_collection
                        FOREIGN KEY (provider, collection_name)
                        REFERENCES %s (provider, name)
                        ON DELETE CASCADE
                )
                """.formatted(DOCUMENTS_TABLE, DOCUMENTS_TABLE, COLLECTIONS_TABLE);

        String createCollectionLookupIndex = """
                CREATE INDEX IF NOT EXISTS %s_lookup_idx
                ON %s (provider, collection_name)
                """.formatted(DOCUMENTS_TABLE, DOCUMENTS_TABLE);

        String createMetadataIndex = """
                CREATE INDEX IF NOT EXISTS %s_metadata_idx
                ON %s USING GIN (metadata)
                """.formatted(DOCUMENTS_TABLE, DOCUMENTS_TABLE);

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(createCollectionsTable);
            statement.execute(createDocumentsTable);
            statement.execute(createCollectionLookupIndex);
            statement.execute(createMetadataIndex);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create PostgreVectorStore tables", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(connectionUrl, username, password);
    }

    private String getConnectionURL() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }

    private void ensureInitialized() {
        if (!isInitialized()) {
            throw new IllegalStateException("PostgreVectorStore is not initialized for provider: " + provider);
        }
    }

    private List<Double> valuesToEmbeddingList(Values embedding) {
        List<Double> list = new ArrayList<>();
        if (embedding == null) {
            return list;
        }

        for (int i = 0; i < embedding.size(); i++) {
            list.add(embedding.getDouble(i));
        }

        return list;
    }

    private Values embeddingListToValues(List<Double> embedding) {
        Values values = new Values().forceList();

        if (embedding == null || embedding.isEmpty()) {
            return values;
        }

        for (Double value : embedding) {
            values.add(value);
        }

        return values;
    }

    private String toVectorLiteral(List<Double> embedding) {
        if (embedding == null || embedding.isEmpty()) {
            throw new IllegalArgumentException("Embedding cannot be null or empty");
        }

        StringBuilder vector = new StringBuilder("[");

        for (int i = 0; i < embedding.size(); i++) {
            Double value = embedding.get(i);

            if (value == null || !Double.isFinite(value)) {
                throw new IllegalArgumentException("Embedding contains invalid numeric values");
            }

            if (i > 0) {
                vector.append(",");
            }

            vector.append(value);
        }

        vector.append("]");
        return vector.toString();
    }

    private Values vectorLiteralToValues(String vectorLiteral) {
        Values values = new Values().forceList();

        if (vectorLiteral == null || vectorLiteral.isBlank()) {
            return values;
        }

        String clean = vectorLiteral.trim();
        if (clean.startsWith("[")) {
            clean = clean.substring(1);
        }
        if (clean.endsWith("]")) {
            clean = clean.substring(0, clean.length() - 1);
        }

        if (clean.isBlank()) {
            return values;
        }

        String[] parts = clean.split(",");

        for (String part : parts) {
            values.add(Double.parseDouble(part.trim()));
        }

        return values;
    }

    private Values jsonToValues(String json) {
        if (json == null || json.isBlank()) {
            return new Values();
        }

        try {
            return Values.fromJSON(json);
        } catch (Exception e) {
            LOGGER.warn("Could not parse metadata JSON: {}", json, e);
            return new Values();
        }
    }

    private String valuesToJson(Values values) {
        if (values == null || values.isEmpty()) {
            return "{}";
        }

        return values.toJSON();
    }

    private Integer getCollectionDimensions(Connection connection, String collection) throws SQLException {
        String sql = """
                SELECT dimensions
                FROM %s
                WHERE provider = ? AND name = ?
                LIMIT 1
                """.formatted(COLLECTIONS_TABLE);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("dimensions");
                }
            }
        }

        return null;
    }

    private void ensureCollectionDimensions(Connection connection, String collection, int dimensions) throws SQLException {
        Integer currentDimensions = getCollectionDimensions(connection, collection);

        if (currentDimensions == null) {
            String insertCollection = """
                    INSERT INTO %s (provider, name, dimensions)
                    VALUES (?, ?, ?)
                    ON CONFLICT (provider, name) DO NOTHING
                    """.formatted(COLLECTIONS_TABLE);

            try (PreparedStatement statement = connection.prepareStatement(insertCollection)) {
                statement.setString(1, provider);
                statement.setString(2, collection);
                statement.setInt(3, dimensions);
                statement.executeUpdate();
            }

            currentDimensions = getCollectionDimensions(connection, collection);
        }

        if (currentDimensions == null) {
            throw new IllegalStateException("Collection could not be created: " + collection);
        }

        if (!Objects.equals(currentDimensions, dimensions)) {
            throw new IllegalArgumentException("Embedding dimensions do not match collection dimensions");
        }
    }

    private void upsertDocument(
            Connection connection,
            String collection,
            String id,
            String text,
            List<Double> embedding,
            Values metadata
    ) throws SQLException {
        String sql = """
                INSERT INTO %s (provider, collection_name, id, content, embedding, metadata, created_at)
                VALUES (?, ?, ?, ?, ?::vector, ?::jsonb, NOW())
                ON CONFLICT (provider, collection_name, id)
                DO UPDATE SET
                    content = EXCLUDED.content,
                    embedding = EXCLUDED.embedding,
                    metadata = EXCLUDED.metadata,
                    created_at = NOW()
                """.formatted(DOCUMENTS_TABLE);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);
            statement.setString(3, id);
            statement.setString(4, text);
            statement.setString(5, toVectorLiteral(embedding));
            statement.setString(6, valuesToJson(metadata));
            statement.executeUpdate();
        }
    }

    @Override
    @MethodDoc(
            description = "Inserts or updates a document in a collection with an auto-generated ID. "
                    + "If the collection does not yet exist, it is created automatically with the dimensions of the provided embedding. "
                    + "If a document with the same ID already exists, the content, embedding and metadata are updated.",
            howToUse = @SourceCodeDoc(
                    code = "const options = _val.init()\n"
                            + "    .set('encoding_format', 'float')\n"
                            + "    .set('dimensions', 768)\n"
                            + "\n"
                            + "const embeddingResponse = client.embeddings('embeddinggemma:latest', 'Document text.', options)\n"
                            + "const embedding = embeddingResponse.get('data').get(0).get('embedding')\n"
                            + "\n"
                            + "vector.add('netuno', embedding, 'Document text.', _val.map().set('source', 'web'))"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection where the document will be inserted."
                    ),
                    @ParameterDoc(
                            name = "embedding",
                            description = "List of numeric values representing the document vector."
                    ),
                    @ParameterDoc(name = "text", description = "Textual content of the document to store."),
                    @ParameterDoc(
                            name = "metadata",
                            description = "Object with arbitrary metadata associated with the document, usable for filtering in searches. Can be null."
                    )
            }
    )
    public void add(String collection, Values embedding, String text, Values metadata) {
        add(collection, null, embedding, text, metadata);
    }

    @Override
    @MethodDoc(
            description = "Inserts or updates a document in a collection with an explicit ID. "
                    + "If the collection does not yet exist, it is created automatically with the dimensions of the provided embedding. "
                    + "If a document with the same ID already exists, the content, embedding and metadata are updated.",
            howToUse = @SourceCodeDoc(
                    code = "const options = _val.init()\n"
                            + "    .set('encoding_format', 'float')\n"
                            + "    .set('dimensions', 768)\n"
                            + "\n"
                            + "const embeddingResponse = client.embeddings('embeddinggemma:latest', 'Document text.', options)\n"
                            + "const embedding = embeddingResponse.get('data').get(0).get('embedding')\n"
                            + "\n"
                            + "vector.add('netuno', 'doc-001', embedding, 'Document text.', _val.map().set('source', 'web'))"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection where the document will be inserted."
                    ),
                    @ParameterDoc(
                            name = "id",
                            description = "Unique identifier of the document. If null or empty, a UUID is auto-generated."
                    ),
                    @ParameterDoc(
                            name = "embedding",
                            description = "List of numeric values representing the document vector."
                    ),
                    @ParameterDoc(name = "text", description = "Textual content of the document to store."),
                    @ParameterDoc(
                            name = "metadata",
                            description = "Object with arbitrary metadata associated with the document, usable for filtering in searches. Can be null."
                    )
            }
    )
    public void add(String collection, String id, Values embedding, String text, Values metadata) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection name cannot be null or empty");
        }

        if (embedding == null || embedding.isEmpty()) {
            throw new IllegalArgumentException("Embedding cannot be null or empty");
        }

        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }

        String documentId = id;
        if (documentId == null || documentId.trim().isEmpty()) {
            documentId = UUID.randomUUID().toString();
        }

        List<Double> embeddingList = valuesToEmbeddingList(embedding);

        try (Connection connection = getConnection()) {
            ensureCollectionDimensions(connection, collection, embeddingList.size());
            upsertDocument(connection, collection, documentId, text, embeddingList, metadata);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add document to PostgreVectorStore", e);
        }
    }

    @Override
    @MethodDoc(
            description = "Inserts or updates multiple documents in a collection in a single atomic transaction. "
                    + "If any document fails, the entire operation is rolled back. "
                    + "Each item in the list must be an object with the fields `text` (required), `embedding` (required), "
                    + "`id` (optional, auto-generated if absent) and `metadata` (optional).",
            howToUse = @SourceCodeDoc(
                    code = "const options = _val.init().set('encoding_format', 'float').set('dimensions', 768)\n"
                            + "\n"
                            + "const documents = _val.list()\n"
                            + "\n"
                            + "const texts = _val.list().add('First document.').add('Second document.')\n"
                            + "const embeddingResponse = client.embeddings('embeddinggemma:latest', texts, options)\n"
                            + "\n"
                            + "const data = embeddingResponse.get('data')\n"
                            + "for (let i = 0; i < data.size(); i++) {\n"
                            + "    const item = data.get(i)\n"
                            + "    documents.add(\n"
                            + "        _val.map()\n"
                            + "            .set('text', texts.get(i))\n"
                            + "            .set('embedding', item.get('embedding'))\n"
                            + "            .set('metadata', _val.map().set('index', i))\n"
                            + "    )\n"
                            + "}\n"
                            + "\n"
                            + "vector.addBatch('netuno', documents)"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection where the documents will be inserted."
                    ),
                    @ParameterDoc(
                            name = "documents",
                            description = "List of documents. Each item must contain: `text` (document text), `embedding` (numeric vector), `id` (optional) and `metadata` (optional)."
                    )
            }
    )
    public void addBatch(String collection, Values documents) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection name cannot be null or empty");
        }

        if (documents == null || documents.isEmpty()) {
            return;
        }

        try (Connection connection = getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                Integer dimensions = getCollectionDimensions(connection, collection);

                for (Object item : documents.values()) {
                    if (!(item instanceof Values document)) {
                        throw new IllegalArgumentException("Each item in addBatch must be a Values object");
                    }

                    String text = document.getString("text", null);
                    if (text == null || text.trim().isEmpty()) {
                        throw new IllegalArgumentException("Each item in addBatch must contain a non-empty 'text' key");
                    }

                    Object embeddingObject = document.get("embedding");
                    if (!(embeddingObject instanceof Values embeddingValues)) {
                        throw new IllegalArgumentException("Each item in addBatch must contain an 'embedding' key of type Values");
                    }

                    List<Double> embedding = valuesToEmbeddingList(embeddingValues);
                    if (embedding.isEmpty()) {
                        continue;
                    }

                    if (dimensions == null) {
                        ensureCollectionDimensions(connection, collection, embedding.size());
                        dimensions = embedding.size();
                    } else if (dimensions != embedding.size()) {
                        throw new IllegalArgumentException("Embedding dimensions do not match collection dimensions");
                    }

                    String id = document.getString("id", "");
                    if (id == null || id.trim().isEmpty()) {
                        id = UUID.randomUUID().toString();
                    }

                    Values metadata = document.getValues("metadata", new Values());
                    upsertDocument(connection, collection, id, text, embedding, metadata);
                }

                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to add batch to PostgreVectorStore", e);
        }
    }

    @Override

    @MethodDoc(
            description = "Searches for the most similar documents to the provided embedding in a collection, using cosine distance. "
                    + "Returns the `topK` closest documents, ordered by descending similarity score.",
            howToUse = @SourceCodeDoc(
                    code = "const results = store.search('articles', embedding, 5)\n"
                            + "\n"
                            + "for (const r of results) {\n"
                            + "    _log.info('Score: ' + r.get('score') + ' | ' + r.get('text'))\n"
                            + "}"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection where the search will be performed."
                    ),
                    @ParameterDoc(
                            name = "embedding",
                            description = "Query vector to compare against stored documents."
                    ),
                    @ParameterDoc(name = "topK", description = "Maximum number of results to return.")
            },
            returnDescription = "List of matching documents, each with the fields: `id`, `text`, `embedding`, `metadata`, `score` (0.0–1.0) and `timestamp`."
    )
    public Values search(String collection, Values embedding, int topK) {
        return search(collection, embedding, topK, null);
    }

    @Override
    @MethodDoc(
            description = "Searches for the most similar documents to the provided embedding in a collection, with additional metadata filtering. "
                    + "The filter is applied as exact JSON subset matching (PostgreSQL `@>` operator). "
                    + "Returns the `topK` closest documents that satisfy the filter, ordered by descending similarity score.",
            howToUse = @SourceCodeDoc(
                    code = "const filter = _val.map().set('source', 'pdf')\n"
                            + "\n"
                            + "const results = store.search('articles', embedding, 5, filter)\n"
                            + "\n"
                            + "for (const r of results) {\n"
                            + "    _log.info('Score: ' + r.get('score') + ' | ' + r.get('text'))\n"
                            + "}"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection where the search will be performed."
                    ),
                    @ParameterDoc(
                            name = "embedding",
                            description = "Query vector to compare against stored documents."
                    ),
                    @ParameterDoc(name = "topK", description = "Maximum number of results to return."),
                    @ParameterDoc(
                            name = "filter",
                            description = "Metadata object to filter results. Only documents whose metadata contains all key-value pairs of the filter are returned."
                    )
            },
            returnDescription = "List of matching documents, each with the fields: `id`, `text`, `embedding`, `metadata`, `score` (0.0–1.0) and `timestamp`."
    )
    public Values search(String collection, Values embedding, int topK, Values filter) {
        ensureInitialized();

        Values results = new Values().forceList();

        if (collection == null || collection.trim().isEmpty()) {
            return results;
        }

        if (embedding == null || embedding.isEmpty()) {
            return results;
        }

        if (topK <= 0) {
            return results;
        }

        List<Double> embeddingList = valuesToEmbeddingList(embedding);

        try (Connection connection = getConnection()) {
            Integer dimensions = getCollectionDimensions(connection, collection);

            if (dimensions == null) {
                return results;
            }

            if (dimensions != embeddingList.size()) {
                throw new IllegalArgumentException("Embedding dimensions do not match collection dimensions");
            }

            StringBuilder sql = new StringBuilder("""
                SELECT
                    id,
                    content,
                    embedding::text AS embedding_text,
                    metadata::text AS metadata_json,
                    EXTRACT(EPOCH FROM created_at) * 1000 AS timestamp_ms,
                    (1 - (embedding <=> ?::vector)) AS score
                FROM %s
                WHERE provider = ?
                  AND collection_name = ?
                """.formatted(DOCUMENTS_TABLE));

            appendMetadataFilterClauses(sql, filter);
            sql.append(" ORDER BY embedding <=> ?::vector ASC LIMIT ?");

            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                String vectorLiteral = toVectorLiteral(embeddingList);
                int index = 1;
                statement.setString(index++, vectorLiteral);
                statement.setString(index++, provider);
                statement.setString(index++, collection);
                index = bindMetadataFilter(statement, filter, index);
                statement.setString(index++, vectorLiteral);
                statement.setInt(index, topK);

                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Values item = new Values().forceMap();
                        item.put("id", rs.getString("id"));
                        item.put("text", rs.getString("content"));
                        item.put("metadata", jsonToValues(rs.getString("metadata_json")));
                        item.put("embedding", vectorLiteralToValues(rs.getString("embedding_text")));
                        item.put("score", rs.getDouble("score"));
                        item.put("timestamp", rs.getLong("timestamp_ms"));
                        results.add(item);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search in PostgreVectorStore", e);
        }

        return results;
    }

    @Override
    @MethodDoc(
            description = "Removes a specific document from a collection by its ID. If the ID does not exist, the operation is silently ignored.",
            howToUse = @SourceCodeDoc(code = "store.delete('articles', 'doc-001')"),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection containing the document."
                    ),
                    @ParameterDoc(name = "id", description = "Unique identifier of the document to remove.")
            }
    )
    public void delete(String collection, String id) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            return;
        }

        if (id == null || id.trim().isEmpty()) {
            return;
        }

        String sql = """
                DELETE FROM %s
                WHERE provider = ? AND collection_name = ? AND id = ?
                """.formatted(DOCUMENTS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);
            statement.setString(3, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete document from PostgreVectorStore", e);
        }
    }

    @Override
    @MethodDoc(
            description = "Removes an entire collection and all its documents. The operation is cascading: deleting the collection automatically deletes all associated documents.",
            howToUse = @SourceCodeDoc(code = "store.deleteCollection('articles')"),
            parameters = @ParameterDoc(name = "collection", description = "Name of the collection to remove.")
    )
    public void deleteCollection(String collection) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            return;
        }

        String sql = """
                DELETE FROM %s
                WHERE provider = ? AND name = ?
                """.formatted(COLLECTIONS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete collection from PostgreVectorStore", e);
        }
    }

    @Override
    @MethodDoc(
            description = "Explicitly creates a collection with a fixed number of dimensions. "
                    + "If the collection already exists, the operation is silently ignored and returns `false`. "
                    + "Normally there is no need to call this method directly, as the collection is created automatically on the first call to `add` or `addBatch`.",
            howToUse = @SourceCodeDoc(
                    code = "const created = store.createCollection('articles', 1536)\n"
                            + "if (created) {\n"
                            + "    _log.info('Collection created successfully.')\n"
                            + "}"
            ),
            parameters = {
                    @ParameterDoc(name = "collection", description = "Name of the collection to create."),
                    @ParameterDoc(
                            name = "dimensions",
                            description = "Number of dimensions of the vectors in this collection. Must be greater than zero and consistent with the embeddings model used."
                    )
            },
            returnDescription = "True if the collection was created, false if it already existed."
    )
    public boolean createCollection(String collection, int dimensions) {
        if (!isInitialized()) {
            LOGGER.error("Cannot create collection '{}' — Is not initialized.", collection);
            return false;
        }

        if (collection == null || collection.isBlank()) {
            LOGGER.warn("Collection name cannot be null or blank.");
            return false;
        }

        if (dimensions <= 0) {
            LOGGER.warn("Dimensions must be greater than zero, got: {}", dimensions);
            return false;
        }

        String sql = """
                INSERT INTO %s (provider, name, dimensions)
                VALUES (?, ?, ?)
                ON CONFLICT (provider, name) DO NOTHING
                """.formatted(COLLECTIONS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);
            statement.setInt(3, dimensions);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create collection in PostgreVectorStore", e);
        }
    }

    @Override
    @MethodDoc(
            description = "Checks whether a collection exists for the configured provider.",
            howToUse = @SourceCodeDoc(
                    code = "if (!store.collectionExists('articles')) {\n"
                            + "    store.createCollection('articles', 1536)\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "collection", description = "Name of the collection to check."),
            returnDescription = "True if the collection exists, false otherwise."
    )
    public boolean collectionExists(String collection) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            return false;
        }

        String sql = """
                SELECT 1
                FROM %s
                WHERE provider = ? AND name = ?
                LIMIT 1
                """.formatted(COLLECTIONS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check collection in PostgreVectorStore", e);
        }
    }

    @Override
    @MethodDoc(
            description = "Lists all existing collections for the configured provider, including the number of dimensions and the total number of documents in each one.",
            howToUse = @SourceCodeDoc(
                    code = "const collections = store.listCollections()\n"
                            + "\n"
                            + "for (const c of collections) {\n"
                            + "    _log.info(c.get('name') + ' | dims: ' + c.get('dimensions') + ' | docs: ' + c.get('count'))\n"
                            + "}"
            ),
            returnDescription = "List of collections, each with the fields: `name` (collection name), `dimensions` (number of dimensions) and `count` (total number of documents)."
    )
    public Values listCollections() {
        ensureInitialized();

        Values results = new Values().forceList();

        String sql = """
                SELECT
                    c.name AS name,
                    c.dimensions AS dimensions,
                    COUNT(d.id) AS total
                FROM %s c
                LEFT JOIN %s d
                    ON d.provider = c.provider  
                    AND d.collection_name = c.name
                WHERE c.provider = ?
                GROUP BY c.name, c.dimensions
                ORDER BY c.name
                """.formatted(COLLECTIONS_TABLE, DOCUMENTS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Values item = new Values();
                    item.put("name", rs.getString("name"));
                    item.put("dimensions", rs.getInt("dimensions"));
                    item.put("count", rs.getLong("total"));
                    results.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list collections in PostgreVectorStore", e);
        }

        return results;
    }

    @Override
    @MethodDoc(
            description = "Returns the total number of documents in a collection for the configured provider.",
            howToUse = @SourceCodeDoc(
                    code = "const total = store.count('articles')\n"
                            + "_log.info('Total documents: ' + total)"
            ),
            parameters = @ParameterDoc(name = "collection", description = "Name of the collection to count."),
            returnDescription = "Total number of documents in the collection. Returns 0 if the collection does not exist or is empty."
    )
    public int count(String collection) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            return 0;
        }

        String sql = """
                SELECT COUNT(*) AS total
                FROM %s
                WHERE provider = ? AND collection_name = ?
                """.formatted(DOCUMENTS_TABLE);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, provider);
            statement.setString(2, collection);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count documents in PostgreVectorStore", e);
        }

        return 0;
    }


    @Override
    @MethodDoc(
            description = "Returns all documents in a collection, without any filtering.",
            howToUse = @SourceCodeDoc(
                    code = "const documents = store.getAll('articles')\n"
                            + "\n"
                            + "for (const doc of documents) {\n"
                            + "    _log.info(doc.get('id') + ' | ' + doc.get('text'))\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "collection", description = "Name of the collection to query."),
            returnDescription = "List of all documents in the collection. Each item contains: `id`, `text`, `embedding`, `metadata` and `timestamp`."
    )
    public Values getAll(String collection) {
        return getAll(collection, null);
    }

    @Override
    @MethodDoc(
            description = "Returns all documents in a collection that match the provided metadata filter. "
                    + "The filter is applied as exact JSON subset matching (PostgreSQL `@>` operator). "
                    + "For list values, `= ANY()` is used instead of the subset operator.",
            howToUse = @SourceCodeDoc(
                    code = "const filter = _val.map().set('source', 'web')\n"
                            + "\n"
                            + "const documents = store.getAll('articles', filter)\n"
                            + "\n"
                            + "for (const doc of documents) {\n"
                            + "    _log.info(doc.get('id') + ' | ' + doc.get('text'))\n"
                            + "}"
            ),
            parameters = {
                    @ParameterDoc(name = "collection", description = "Name of the collection to query."),
                    @ParameterDoc(
                            name = "metadataFilter",
                            description = "Object with key-value pairs to filter documents by their metadata. If null or empty, all documents are returned."
                    )
            },
            returnDescription = "List of matching documents. Each item contains: `id`, `text`, `embedding`, `metadata` and `timestamp`."
    )
    public Values getAll(String collection, Values metadataFilter) {
        ensureInitialized();

        Values results = new Values().forceList();

        if (collection == null || collection.trim().isEmpty()) {
            return results;
        }

        StringBuilder sql = new StringBuilder("""
                SELECT
                    id,
                    content,
                    embedding::text AS embedding_text,
                    metadata::text AS metadata_json,
                    EXTRACT(EPOCH FROM created_at) * 1000 AS timestamp_ms
                FROM %s
                WHERE provider = ?
                  AND collection_name = ?
                """.formatted(DOCUMENTS_TABLE));

        appendMetadataFilterClauses(sql, metadataFilter);
        sql.append(" ORDER BY created_at ASC");

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, provider);
            statement.setString(index++, collection);
            bindMetadataFilter(statement, metadataFilter, index);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Values item = new Values().forceMap();
                    item.put("id", rs.getString("id"));
                    item.put("text", rs.getString("content"));
                    item.put("embedding", vectorLiteralToValues(rs.getString("embedding_text")));
                    item.put("metadata", jsonToValues(rs.getString("metadata_json")));
                    item.put("timestamp", rs.getLong("timestamp_ms"));
                    results.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to getAll from PostgreVectorStore", e);
        }

        return results;
    }

    @Override
    @MethodDoc(
            description = "Removes all documents from a collection that match the provided metadata filter. "
                    + "The filter is mandatory and cannot be null or empty, to prevent accidental deletion of the entire collection. "
                    + "To delete the entire collection use `deleteCollection`.",
            howToUse = @SourceCodeDoc(
                    code = "const filter = _val.map().set('source', 'web')\n"
                            + "\n"
                            + "store.deleteByMetadata('articles', filter)\n"
                            + "_log.info('Documents with source=web removed.')"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "collection",
                            description = "Name of the collection from which documents will be removed."
                    ),
                    @ParameterDoc(
                            name = "metadataFilter",
                            description = "Object with key-value pairs identifying the documents to remove. Cannot be null or empty."
                    )
            }
    )
    public void deleteByMetadata(String collection, Values metadataFilter) {
        ensureInitialized();

        if (collection == null || collection.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection name cannot be null or empty");
        }

        if (metadataFilter == null || metadataFilter.isEmpty()) {
            throw new IllegalArgumentException(
                    "metadataFilter cannot be null or empty in deleteByMetadata — use deleteCollection to remove all documents"
            );
        }

        StringBuilder sql = new StringBuilder("""
                DELETE FROM %s
                WHERE provider = ?
                  AND collection_name = ?
                """.formatted(DOCUMENTS_TABLE));

        appendMetadataFilterClauses(sql, metadataFilter);

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, provider);
            statement.setString(index++, collection);
            bindMetadataFilter(statement, metadataFilter, index);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to deleteByMetadata in PostgreVectorStore", e);
        }
    }


    /**
     * Builds the metadata filter WHERE clauses and binds parameters to the statement.
     * Returns the next available parameter index after binding.
     */
    private int bindMetadataFilter(PreparedStatement statement, Values metadataFilter, int startIndex) throws SQLException {
        int index = startIndex;
        if (metadataFilter == null || metadataFilter.isEmpty()) {
            return index;
        }
        for (Object keyObj : metadataFilter.toMap().keySet()) {
            String key = keyObj.toString();
            Object value = metadataFilter.get(key);
            if (value instanceof Values v && v.isList()) {
                String[] arr = v.list().stream()
                        .map(Object::toString)
                        .toArray(String[]::new);
                statement.setArray(index++, statement.getConnection().createArrayOf("text", arr));
            } else {
                Values singleFilter = new Values();
                singleFilter.put(key, value);
                statement.setString(index++, valuesToJson(singleFilter));
            }
        }
        return index;
    }

    /**
     * Appends metadata filter clauses to a SQL StringBuilder.
     */
    private void appendMetadataFilterClauses(StringBuilder sql, Values metadataFilter) {
        if (metadataFilter == null || metadataFilter.isEmpty()) {
            return;
        }
        for (Object keyObj : metadataFilter.toMap().keySet()) {
            String key = keyObj.toString();
            Object value = metadataFilter.get(key);
            if (value instanceof Values v && v.isList()) {
                sql.append(" AND metadata->>'").append(key).append("' = ANY(?::text[])");
            } else {
                sql.append(" AND metadata @> ?::jsonb");
            }
        }
    }
}
