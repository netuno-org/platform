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

package org.netuno.tritao.resource.mongo;

import java.net.URLEncoder;
import java.nio.charset.Charset;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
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
import org.netuno.psamata.Values;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.Resource;
import org.netuno.tritao.resource.ResourceBase;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ResourceException;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.model.CountOptions;
import com.mongodb.client.model.DeleteOptions;
import com.mongodb.client.model.DropCollectionOptions;
import com.mongodb.client.model.EstimatedDocumentCountOptions;
import com.mongodb.client.model.FindOneAndDeleteOptions;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.InsertManyOptions;
import com.mongodb.client.model.InsertOneOptions;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.TextSearchOptions;
import com.mongodb.client.model.UpdateOptions;

// https://www.mongodb.com/docs/drivers/java/sync/current/connection/mongoclient/
/**
 * MongoDB
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "mongo")
@LibraryDoc(
        title = "MongoDB - Client",
        introduction = "Resource for MongoDB integrations."
)
public class Mongo extends ResourceBase implements AutoCloseable {
    private static final Logger logger = LogManager.getLogger(Mongo.class);

    public MongoClient client;
    public MongoDatabase database;

    public Mongo(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    private Mongo(Proteu proteu, Hili hili, MongoClient client) {
        super(proteu, hili);
        this.client = client;
    }

    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_mongo", getProteu().getConfig().getValues("_app:config").getValues("mongo"));
    }

    @MethodDoc(
            description = "Initializes the connection to MongoDB using the default configuration.",
            returnDescription = "The MongoDB client instance."
    )
    public Mongo init() {
        return init("default");
    }

    @MethodDoc(
            description = "Initializes the connection to MongoDB using a configuration key or connection URL.",
            howToUse = @SourceCodeDoc(code = "const mongo = _mongo.init('mongodb://localhost:27017/mydb');"),
            parameters = @ParameterDoc(
                    name = "configKeyOrUrl",
                    description = "The configuration key or the MongoDB connection URL."
            ),
            returnDescription = "The MongoDB client instance."
    )
    public Mongo init(String configKeyOrUrl) {
        try {
            if (configKeyOrUrl == null || configKeyOrUrl.isEmpty()) {
                throw new ResourceException("Invalid information, must be a config key or a connection URL.");
            }
            String url = "";
            if (configKeyOrUrl.contains("://")) {
                url = configKeyOrUrl;
            } else {
                if (getProteu().getConfig().hasKey("_mongo")) {
                    var configKey = configKeyOrUrl;
                    if (getProteu().getConfig().getValues("_mongo").hasKey(configKey)) {
                        var config = getProteu().getConfig().getValues("_mongo").getValues(configKey, Values.newMap());
                        if (config.isEmpty() && !getProteu().getConfig().getValues("_mongo").getString(configKey).isEmpty()) {
                            url = getProteu().getConfig().getValues("_mongo").getString(configKey);
                        } else {
                            url = config.getString("url");
                            if (url.isEmpty()) {
                                var credentials = URLEncoder.encode(config.getString("username"), Charset.defaultCharset())
                                        + ":" + URLEncoder.encode(config.getString("password"), Charset.defaultCharset());
                                if (credentials.equals(":")) {
                                    credentials = "";
                                } else {
                                    credentials += "@";
                                }
                                var host = config.getString("host", "localhost");
                                var port = ":" + config.getString("port", "27017");
                                var database = "/" + config.getString("database", configKey);
                                url = config.getString("protocol", "mongodb")
                                        + "://" + credentials + host + port + database;
                                var params = config.getValues("params", Values.newMap()).toString("&", "=");
                                if (!params.isEmpty()) {
                                    url += "?" + params;
                                }
                            }
                        }
                    } else {
                        throw new ResourceException("The "+ configKey +" does not exist as a MongoDB configuration.");
                    }
                }
                if (url.isEmpty()) {
                    throw new ResourceException("Invalid MongoDB configuration for: "+ configKeyOrUrl);
                }
            }
            var client = MongoClients.create(
                    MongoClientSettings.builder()
                            .applyConnectionString(new ConnectionString(url))
                            .build()
            );
            return new Mongo(getProteu(), getHili(), client);
        } catch (Exception e) {
            throw new ResourceException("Something wrong with the MongoDB configuration.", e);
        }
    }

    @MethodDoc(
            description = "Gets an instance of a MongoDB database.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            const mongo = _mongo.init('netunoapp');
                                            const db = mongo.database('mydb');
                                            """
            ),
            parameters = @ParameterDoc(name = "name", description = "The database name."),
            returnDescription = "The MongoDB database instance."
    )
    public MongoDatabase database(String name) {
        return new MongoDatabase(this, client.getDatabase(name));
    }

    @MethodDoc(
            description = "Creates a new empty document.",
            howToUse = @SourceCodeDoc(code = "const doc = _mongo.document();"),
            returnDescription = "A new empty document."
    )
    public Document document() {
        return new Document();
    }

    @MethodDoc(
            description = "Converts a Values object to a BSON document.",
            howToUse = @SourceCodeDoc(code = "const doc = _mongo.valToDoc(values);"),
            parameters = @ParameterDoc(name = "values", description = "The Values object to convert."),
            returnDescription = "The resulting BSON document."
    )
    public Document valToDoc(Values values) {
        var doc = new Document();
        doc.putAll(values.unvaluedMap());
        return doc;
    }

    @MethodDoc(
            description = "Converts a BSON document to a Values object.",
            howToUse = @SourceCodeDoc(code = "const values = _mongo.docToVal(doc);"),
            parameters = @ParameterDoc(name = "doc", description = "The BSON document to convert."),
            returnDescription = "The resulting Values object."
    )
    public Values docToVal(Document doc) {
        return new Values(doc);
    }

    @MethodDoc(
            description = "Creates a factory for defining query filters.",
            howToUse = @SourceCodeDoc(code = "collection.find(_mongo.filters().eq('status', 'Active'));"),
            returnDescription = "The filter factory."
    )
    public MongoFilters filters() {
        return new MongoFilters();
    }

    @MethodDoc(
            description = "Creates a factory for defining data updates.",
            howToUse = @SourceCodeDoc(
                    code = "collection.updateOne(filter, _mongo.updates().set('name', 'New Name'));"
            ),
            returnDescription = "The updates factory."
    )
    public MongoUpdates updates() {
        return new MongoUpdates();
    }

    @MethodDoc(
            description = "A factory for defining index keys.",
            howToUse = @SourceCodeDoc(
                    code = "collection.createIndex(_mongo.indexes().ascending('quantity', 'price'));"
            ),
            returnDescription = "The index factory."
    )
    public MongoIndexes indexes() {
        return new MongoIndexes();
    }

    @MethodDoc(
            description = "Creates a factory for defining sorts.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().sort(_mongo.sorts().ascending('name')).all();"
            ),
            returnDescription = "The sort factory."
    )
    public MongoSorts sorts() {
        return new MongoSorts();
    }

    @MethodDoc(
            description = "Creates a factory for defining field projections.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().projection(_mongo.projections().include('name', 'quantity')).all();"
            ),
            returnDescription = "The projection factory."
    )
    public MongoProjections projections() {
        return new MongoProjections();
    }

    @MethodDoc(
            description = "Creates a factory for defining aggregation stages.",
            howToUse = @SourceCodeDoc(
                    code = "collection.aggregate(_mongo.aggregates().match(_mongo.filters().eq('status', 'Active')));"
            ),
            returnDescription = "The aggregation factory."
    )
    public MongoAggregates aggregates() {
        return new MongoAggregates();
    }

    @MethodDoc(
            description = "Creates a factory for defining aggregation accumulators.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.aggregates().group('$customerId', _mongo.accumulators().sum('total', '$price'));"
            ),
            returnDescription = "The accumulator factory."
    )
    public MongoAccumulators accumulators() {
        return new MongoAccumulators();
    }

    @MethodDoc(
            description = "Creates options for inserting a single document.",
            returnDescription = "The insert one options."
    )
    public InsertOneOptions insertOneOptions() {
        return new InsertOneOptions();
    }

    @MethodDoc(
            description = "Creates options for inserting multiple documents.",
            returnDescription = "The insert many options."
    )
    public InsertManyOptions insertManyOptions() {
        return new InsertManyOptions();
    }

    @MethodDoc(
            description = "Creates options for update operations.",
            returnDescription = "The update options."
    )
    public UpdateOptions updateOptions() {
        return new UpdateOptions();
    }

    @MethodDoc(
            description = "Creates options for finding and updating a single document.",
            returnDescription = "The find one and update options."
    )
    public FindOneAndUpdateOptions findOneAndUpdateOptions() {
        return new FindOneAndUpdateOptions();
    }

    @MethodDoc(
            description = "Creates options for replace operations.",
            returnDescription = "The replace options."
    )
    public ReplaceOptions replaceOptions() {
        return new ReplaceOptions();
    }

    @MethodDoc(
            description = "Creates options for finding and replacing a single document.",
            returnDescription = "The find one and replace options."
    )
    public FindOneAndReplaceOptions findOneAndReplaceOptions() {
        return new FindOneAndReplaceOptions();
    }

    @MethodDoc(
            description = "Creates options for delete operations.",
            returnDescription = "The delete options."
    )
    public DeleteOptions deleteOptions() {
        return new DeleteOptions();
    }

    @MethodDoc(
            description = "Creates options for finding and deleting a single document.",
            returnDescription = "The find one and delete options."
    )
    public FindOneAndDeleteOptions findOneAndDeleteOptions() {
        return new FindOneAndDeleteOptions();
    }

    @MethodDoc(
            description = "Creates options for dropping a collection.",
            returnDescription = "The drop collection options."
    )
    public DropCollectionOptions dropCollectionOptions() {
        return new DropCollectionOptions();
    }

    @MethodDoc(
            description = "Creates options for counting documents.",
            returnDescription = "The count options."
    )
    public CountOptions countOptions() {
        return new CountOptions();
    }

    @MethodDoc(
            description = "Creates options for estimated document count.",
            returnDescription = "The estimated document count options."
    )
    public EstimatedDocumentCountOptions estimatedDocumentCountOptions() {
        return new EstimatedDocumentCountOptions();
    }

    @MethodDoc(
            description = "Creates options for text search.",
            returnDescription = "The text search options."
    )
    public TextSearchOptions textSearchOptions() {
        return new TextSearchOptions();
    }

    @MethodDoc(
            description = "Closes the MongoDB connection.",
            howToUse = @SourceCodeDoc(code = "_mongo.close();")
    )
    public void close() {
        if (client != null) {
            client.close();
        }
    }
}

