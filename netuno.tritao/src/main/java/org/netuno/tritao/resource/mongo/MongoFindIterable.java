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
import java.util.function.Consumer;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.graalvm.polyglot.Value;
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

import com.mongodb.client.FindIterable;

/**
 * MongoFindIterable
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(
        title = "MongoFindIterable",
        introduction = "Processes search interactions across MongoDB collections."
)
public class MongoFindIterable {
    private final Mongo mongo;
    private final FindIterable<Document> find;

    protected MongoFindIterable(Mongo mongo, FindIterable<Document> find) {
        this.mongo = mongo;
        this.find = find;
    }

    @MethodDoc(
            description = "Sets a document describing the fields to return for all matching documents.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().include('name', 'quantity')).all();"
            ),
            parameters = @ParameterDoc(name = "projection", description = "The projection document, which may be null.")
    )
    public MongoFindIterable projection(Bson projection) {
        find.projection(projection);
        return this;
    }

    @MethodDoc(
            description = "Sets the sort order of the query results.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().sort(_mongo.sorts().ascending('name')).all();"
            ),
            parameters = @ParameterDoc(name = "sort", description = "The sort document.")
    )
    public MongoFindIterable sort(Bson sort) {
        find.sort(sort);
        return this;
    }

    @MethodDoc(
            description = "Sets the maximum number of results returned by the query.",
            howToUse = @SourceCodeDoc(code = "const docs = collection.find().limit(10).all();"),
            parameters = @ParameterDoc(name = "limit", description = "The maximum number of results.")
    )
    public MongoFindIterable limit(int limit) {
        find.limit(limit);
        return this;
    }

    @MethodDoc(
            description = "Sets the number of results to skip before returning documents.",
            howToUse = @SourceCodeDoc(code = "const docs = collection.find().skip(5).limit(10).all();"),
            parameters = @ParameterDoc(name = "skip", description = "The number of results to skip.")
    )
    public MongoFindIterable skip(int skip) {
        find.skip(skip);
        return this;
    }

    @MethodDoc(
            description = "Sets the exclusive upper bound for a specific index. A null value means no max is set.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            collection.createIndex(_mongo.indexes().compoundIndex(
                                              _mongo.indexes().descending('price'),
                                              _mongo.indexes().ascending('quantity')
                                            ));

                                            const indexHint = _mongo.valToDoc(_val.map().set('price', 1)).append('quantity', -1);
                                            const maxBound = _mongo.valToDoc(_val.map().set('price', 200)).append('quantity', 23);

                                            const docs = collection.find().hint(indexHint).max(maxBound).all();
                                            """
            ),
            parameters = @ParameterDoc(name = "max", description = "The max.")
    )
    public MongoFindIterable max(Bson max) {
        find.max(max);
        return this;
    }

    @MethodDoc(
            description = "Sets the inclusive lower bound for a specific index. A null value means no min is set.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            collection.createIndex(_mongo.indexes().compoundIndex(
                                              _mongo.indexes().descending('price'),
                                              _mongo.indexes().ascending('quantity')
                                            ));

                                            const indexHint = _mongo.valToDoc(_val.map().set('price', 1)).append('quantity', -1);
                                            const minBound = _mongo.valToDoc(_val.map().set('price', 50)).append('quantity', 10);

                                            const docs = collection.find().hint(indexHint).min(minBound).all();
                                            """
            ),
            parameters = @ParameterDoc(name = "min", description = "The min.")
    )
    public MongoFindIterable min(Bson min) {
        find.min(min);
        return this;
    }

    @MethodDoc(
            description = "Provides an index hint to optimize the query.",
            parameters = @ParameterDoc(name = "hint", description = "The index hint document.")
    )
    public MongoFindIterable hint(Bson hint) {
        find.hint(hint);
        return this;
    }

    @MethodDoc(
            description = "Returns the first document found or null if no document is found.",
            howToUse = @SourceCodeDoc(code = "const doc = collection.find().first();"),
            returnDescription = "The first document found, or null."
    )
    public Values first() {
        var doc = find.first();
        if (doc != null) {
            return mongo.docToVal(doc);
        }
        return null;
    }

    @MethodDoc(
            description = "Returns all matching documents as a list.",
            howToUse = @SourceCodeDoc(code = "const docs = collection.find().all();"),
            returnDescription = "The list of all documents found."
    )
    public List<Values> all() {
        var docs = new ArrayList<Values>();
        find.forEach((doc) -> docs.add(mongo.docToVal(doc)));
        return docs;
    }

    @MethodDoc(
            description = "Iterates over the results using a Java Consumer.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().forEach((doc) => _out.println(doc.getString('name')));"
            ),
            parameters = @ParameterDoc(name = "consumer", description = "The consumer to be called for each document.")
    )
    public MongoFindIterable forEach(Consumer<Values> consumer) {
        find.forEach((doc) -> consumer.accept(mongo.docToVal(doc)));
        return this;
    }

    @MethodDoc(
            description = "Iterates over the results using a GraalVM polyglot function.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().forEach((doc) => _out.println(doc.getString('name')));"
            ),
            parameters = @ParameterDoc(name = "func", description = "The function to be called for each document.")
    )
    public MongoFindIterable forEach(Value func) {
        find.forEach((doc) -> func.execute(mongo.docToVal(doc)));
        return this;
    }
}
