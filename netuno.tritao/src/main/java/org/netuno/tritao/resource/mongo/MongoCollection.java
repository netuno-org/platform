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

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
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
import org.netuno.psamata.Values;

import com.mongodb.MongoNamespace;
import com.mongodb.client.model.DeleteOptions;
import com.mongodb.client.model.FindOneAndDeleteOptions;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.InsertManyOptions;
import com.mongodb.client.model.InsertOneOptions;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.UpdateOptions;

/**
 * MongoCollection
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(
        title = "MongoCollection",
        introduction = "Allows you to interact with MongoDB collections."
)
public class MongoCollection {
    private final Mongo mongo;
    public final com.mongodb.client.MongoCollection<Document> collection;

    protected MongoCollection(Mongo mongo, com.mongodb.client.MongoCollection<Document> collection) {
        this.mongo = mongo;
        this.collection = collection;
    }

    @MethodDoc(
            description = "Drops this collection from the database."
    )
    public void drop() {
        collection.drop();
    }

    @MethodDoc(
            description = "Drops this collection from the database.",
            parameters = @ParameterDoc(name = "options", description = "Various options for dropping the collection.")
    )
    public void drop(com.mongodb.client.model.DropCollectionOptions dropCollectionOptions) {
        collection.drop(dropCollectionOptions);
    }

    @MethodDoc(
            description = "Renames the collection to the provided full name.",
            howToUse = @SourceCodeDoc(code = "collection.renameCollection('database.newCollection');"),
            parameters = @ParameterDoc(
                    name = "fullName",
                    description = "The full name of the new collection in the format 'database.collection'."
            )
    )
    public void renameCollection(String fullName) {
        MongoNamespace newCollectionNamespace = new MongoNamespace(fullName);
        collection.renameCollection(newCollectionNamespace);
    }

    @MethodDoc(
            description = "Renames the collection to the provided database name and collection name.",
            howToUse = @SourceCodeDoc(code = "collection.renameCollection('database', 'newCollection');"),
            parameters = {
                    @ParameterDoc(name = "databaseName", description = "The name of the database."),
                    @ParameterDoc(name = "collectionName", description = "The new name of the collection.")
            }
    )
    public void renameCollection(String databaseName, String collectionName) {
        MongoNamespace newCollectionNamespace = new MongoNamespace(databaseName, collectionName);
        collection.renameCollection(newCollectionNamespace);
    }

    @MethodDoc(
            description = "Gets an estimate of the count of documents in a collection using collection metadata.",
            howToUse = @SourceCodeDoc(code = "collection.estimatedDocumentCount();"),
            returnDescription = "The number of documents in the collection."
    )
    public long estimatedDocumentCount() {
        return collection.estimatedDocumentCount();
    }

    @MethodDoc(
            description = "Gets an estimate of the count of documents in a collection using collection metadata.",
            parameters = @ParameterDoc(name = "options", description = "The options describing the count."),
            returnDescription = "The number of documents in the collection."
    )
    public long estimatedDocumentCount(com.mongodb.client.model.EstimatedDocumentCountOptions options) {
        return collection.estimatedDocumentCount(options);
    }

    @MethodDoc(
            description = "Counts the number of documents in the collection.",
            howToUse = @SourceCodeDoc(code = "collection.countDocuments();"),
            returnDescription = "The number of documents in the collection."
    )
    public long countDocuments() {
        return collection.countDocuments();
    }

    @MethodDoc(
            description = "Counts the number of documents in the collection.",
            howToUse = @SourceCodeDoc(
                    code = "collection.countDocuments(_mongo.filters().eq('category', 'main'));"
            ),
            parameters = @ParameterDoc(name = "filter", description = "The query filter."),
            returnDescription = "The number of documents in the collection."
    )
    public long countDocuments(Bson filter) {
        return collection.countDocuments(filter);
    }

    @MethodDoc(
            description = "Counts the number of documents in the collection.",
            parameters = {
                    @ParameterDoc(name = "filter", description = "The query filter."),
                    @ParameterDoc(name = "options", description = "The options describing the count.")
            },
            returnDescription = "The number of documents in the collection."
    )
    public long countDocuments(Bson filter, com.mongodb.client.model.CountOptions options) {
        return collection.countDocuments(filter, options);
    }

    @MethodDoc(
            description = "Creates an index with the given keys.",
            howToUse = @SourceCodeDoc(
                    code = "collection.createIndex(_mongo.indexes().ascending('quantity', 'price'));"
            ),
            parameters = @ParameterDoc(
                    name = "keys",
                    description = "An object describing the index key(s), which may not be null."
            ),
            returnDescription = "The index name."
    )
    public String createIndex(Bson keys) {
        return collection.createIndex(keys);
    }

    @MethodDoc(
            description = "Aggregates documents according to the specified aggregation pipeline.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            const docs = collection.aggregate(
                                              _mongo.aggregates().match(
                                                _mongo.filters().eq('status', 'Active')
                                              ),
                                              _mongo.aggregates().group(
                                                '$customerId',
                                                _mongo.accumulators().sum('total', '$price')
                                              ),
                                              _mongo.aggregates().project(
                                                _mongo.projections().fields(
                                                  _mongo.projections().include('total'),
                                                  _mongo.projections().excludeId()
                                                )
                                              )
                                            ).all();
                                            """
            ),
            parameters = @ParameterDoc(name = "pipeline", description = "The aggregation pipeline."),
            returnDescription = "An iterable containing the result of the aggregation operation."
    )
    public MongoAggregateIterable aggregate(Bson... pipeline) {
        return new MongoAggregateIterable(mongo, collection.aggregate(List.of(pipeline)));
    }

    @MethodDoc(
            description = "Aggregates documents according to the specified aggregation pipeline.",
            parameters = @ParameterDoc(name = "pipeline", description = "The aggregation pipeline."),
            returnDescription = "An iterable containing the result of the aggregation operation."
    )
    public MongoAggregateIterable aggregate(List<? extends Bson> pipeline) {
        return new MongoAggregateIterable(mongo, collection.aggregate(pipeline));
    }

    @MethodDoc(
            description = "Finds all documents in the collection.",
            returnDescription = "The find iterable interface."
    )
    public MongoFindIterable find() {
        return new MongoFindIterable(mongo, collection.find());
    }

    @MethodDoc(
            description = "Finds all documents in the collection.",
            parameters = @ParameterDoc(name = "filter", description = "The query filter."),
            returnDescription = "The find iterable interface."
    )
    public MongoFindIterable find(Bson filter) {
        return new MongoFindIterable(mongo, collection.find(filter));
    }

    @MethodDoc(
            description = "Inserts a single document into the collection.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            const id = collection.insertOne(
                                                _val.map()
                                                  .set('name', 'Abc')
                                                  .set('quantity', 100)
                                                  .set('price', 9.99)
                                                  .set('category', 'main')
                                            );
                                            """
            ),
            parameters = @ParameterDoc(name = "data", description = "The data of the document to insert."),
            returnDescription = "The ID of the inserted document."
    )
    public String insertOne(Values data) {
        return insertOne(data, null);
    }

    @MethodDoc(
            description = "Inserts a single document into the collection with the specified options.",
            parameters = {
                    @ParameterDoc(name = "data", description = "The data of the document to insert."),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the insert operation."
                    )
            },
            returnDescription = "The ID of the inserted document."
    )
    public String insertOne(Values data, InsertOneOptions options) {
        var result = options != null ? collection.insertOne(mongo.valToDoc(data), options) : collection.insertOne(mongo.valToDoc(data));
        if (result.getInsertedId() == null) {
            return null;
        }
        return result.getInsertedId().asObjectId().getValue().toString();
    }

    @MethodDoc(
            description = "Inserts multiple documents into the collection.",
            parameters = @ParameterDoc(name = "data", description = "The data of the documents to insert."),
            returnDescription = "The list of IDs of the inserted documents."
    )
    public List<String> insertMany(Values data) {
        return insertMany(data, null);
    }

    @MethodDoc(
            description = "Inserts multiple documents into the collection with the specified options.",
            parameters = {
                    @ParameterDoc(name = "data", description = "The data of the documents to insert."),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the insert operation."
                    )
            },
            returnDescription = "The list of IDs of the inserted documents."
    )
    public List<String> insertMany(Values data, InsertManyOptions options) {
        List<Document> docs = new ArrayList<>();
        data.listOfValues().forEach((v) -> docs.add(mongo.valToDoc(v)));
        var result = options != null ? collection.insertMany(docs, options) : collection.insertMany(docs);
        List<String> insertedIds = new ArrayList<>();
        result.getInsertedIds().values().forEach(doc -> insertedIds.add(doc.asObjectId().getValue().toString()));
        return insertedIds;
    }

    @MethodDoc(
            description = "Updates a single document in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    )
            },
            returnDescription = "The result of the single-document update operation."
    )
    public long updateOne(Bson filter, Bson update) {
        var result = collection.updateOne(filter, update);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates a single document in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The result of the single-document update operation."
    )
    public long updateOne(Bson filter, Bson update, UpdateOptions options) {
        var result = collection.updateOne(filter, update, options);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates a single document in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    )
            },
            returnDescription = "The result of the single-document update operation."
    )
    public long updateOne(Bson filter, List<? extends Bson> update) {
        var result = collection.updateOne(filter, update);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates a single document in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The result of the single-document update operation."
    )
    public long updateOne(Bson filter, List<? extends Bson> update, UpdateOptions options) {
        var result = collection.updateOne(filter, update, options);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates multiple documents in the collection according to the specified arguments.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            collection.updateMany(
                                              _mongo.filters().eq('status', 'Active'),
                                              _mongo.updates().set('status', 'Inactive')
                                            );
                                            """
            ),
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long updateMany(Bson filter, Bson update) {
        var result = collection.updateMany(filter, update);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates multiple documents in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long updateMany(Bson filter, Bson update, UpdateOptions options) {
        var result = collection.updateMany(filter, update, options);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates multiple documents in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long updateMany(Bson filter, List<? extends Bson> update) {
        var result = collection.updateMany(filter, update);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Updates multiple documents in the collection according to the specified arguments.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long updateMany(Bson filter, List<? extends Bson> update, UpdateOptions options) {
        var result = collection.updateMany(filter, update, options);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Atomically find a document and update it.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            const setUpdate = _mongo.updates().set('quantity', 42);
                                            const renameUpdate = _mongo.updates().rename('other', 'more');

                                            const combinedUpdates = _mongo.updates().combine(setUpdate, renameUpdate);

                                            collection.findOneAndUpdate(
                                              _mongo.filters().eq('name', 'Abc'),
                                              combinedUpdates
                                            );
                                            """
            ),
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndUpdate(Bson filter, Bson update) {
        var doc = collection.findOneAndUpdate(filter, update);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Atomically find a document and update it.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A document describing the update, which may not be null. The update to apply must include at least one update operator."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndUpdate(Bson filter, Bson update, FindOneAndUpdateOptions options) {
        var doc = collection.findOneAndUpdate(filter, update, options);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Atomically find a document and update it.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    )
            },
            returnDescription = "The document that was updated before the update was applied. If no documents matched the query filter, then null will be returned."
    )
    public Values findOneAndUpdate(Bson filter, List<? extends Bson> update) {
        var doc = collection.findOneAndUpdate(filter, update);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Atomically find a document and update it.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "update",
                            description = "A pipeline describing the update, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the update operation."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndUpdate(Bson filter, List<? extends Bson> update, FindOneAndUpdateOptions options) {
        var doc = collection.findOneAndUpdate(filter, update, options);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Replaces a single document in the collection according to the specified filter.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            collection.replaceOne(
                                              _mongo.filters().eq('name', 'Product'),
                                              _val.map()
                                                .set('quantity', 200)
                                                .set('price', 12.99)
                                                .set('category', 'food')
                                            );
                                            """
            ),
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "The replacement document, which must not contain update operators."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long replaceOne(Bson filter, Values data) {
        var result = collection.replaceOne(filter, mongo.valToDoc(data));
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Replaces a single document in the collection according to the specified filter.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "The replacement document, which must not contain update operators."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the replace operation."
                    )
            },
            returnDescription = "The number of modified documents."
    )
    public long replaceOne(Bson filter, Values data, ReplaceOptions options) {
        var result = collection.replaceOne(filter, mongo.valToDoc(data), options);
        return result.getModifiedCount();
    }

    @MethodDoc(
            description = "Atomically find a document and replace it.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            const old = collection.findOneAndReplace(
                                              _mongo.filters().eq('name', 'Product'),
                                              _val.map()
                                                .set('quantity', 200)
                                                .set('price', 12.99)
                                                .set('category', 'food')
                                            );
                                            """
            ),
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "The replacement document, which must not contain update operators."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndReplace(Bson filter, Values data) {
        var doc = collection.findOneAndReplace(filter, mongo.valToDoc(data));
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Atomically find a document and replace it.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "data",
                            description = "The replacement document, which must not contain update operators."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the replace operation."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndReplace(Bson filter, Values data, FindOneAndReplaceOptions options) {
        var doc = collection.findOneAndReplace(filter, mongo.valToDoc(data), options);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Deletes a single document from the collection.",
            howToUse = @SourceCodeDoc(code = "collection.deleteOne(_mongo.filters().eq('name', 'Product'));"),
            parameters = @ParameterDoc(
                    name = "filter",
                    description = "A document describing the query filter, which may not be null."
            )
    )
    public void deleteOne(Bson filter) {
        collection.deleteOne(filter);
    }

    @MethodDoc(
            description = "Deletes a single document from the collection with the specified options.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the delete operation."
                    )
            }
    )
    public void deleteOne(Bson filter, DeleteOptions options) {
        collection.deleteOne(filter, options);
    }

    @MethodDoc(
            description = "Deletes multiple documents from the collection.",
            howToUse = @SourceCodeDoc(
                    code = "collection.deleteMany(_mongo.filters().eq('status', 'Inactive'));"
            ),
            parameters = @ParameterDoc(
                    name = "filter",
                    description = "A document describing the query filter, which may not be null."
            )
    )
    public void deleteMany(Bson filter) {
        collection.deleteMany(filter);
    }

    @MethodDoc(
            description = "Deletes multiple documents from the collection with the specified options.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the delete operation."
                    )
            }
    )
    public void deleteMany(Bson filter, DeleteOptions options) {
        collection.deleteMany(filter, options);
    }

    @MethodDoc(
            description = "Atomically find a document and delete it.",
            howToUse = @SourceCodeDoc(
                    code = "const old = collection.findOneAndDelete(_mongo.filters().eq('name', 'Product'));"
            ),
            parameters = @ParameterDoc(
                    name = "filter",
                    description = "A document describing the query filter, which may not be null."
            ),
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndDelete(Bson filter) {
        var doc = collection.findOneAndDelete(filter);
        return mongo.docToVal(doc);
    }

    @MethodDoc(
            description = "Atomically find a document and delete it.",
            parameters = {
                    @ParameterDoc(
                            name = "filter",
                            description = "A document describing the query filter, which may not be null."
                    ),
                    @ParameterDoc(
                            name = "options",
                            description = "The options to apply to the delete operation."
                    )
            },
            returnDescription = "The found document, or null if no document matched."
    )
    public Values findOneAndDelete(Bson filter, FindOneAndDeleteOptions options) {
        var doc = collection.findOneAndDelete(filter, options);
        return mongo.docToVal(doc);
    }
}
