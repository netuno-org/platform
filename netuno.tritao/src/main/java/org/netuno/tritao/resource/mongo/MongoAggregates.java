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


import java.util.List;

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

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.BsonField;

/**
 * MongoAggregates
 * @author Henrique Sousa - @Henrique-Sousa
 */
@LibraryDoc(
        title = "MongoAggregates",
        introduction = "Definition of the aggregation pipeline stages in **Bson** used in MongoDB aggregation operations."
)
public class MongoAggregates {
    @MethodDoc(
            description = "Filters the input documents to select only those that match the specified filter.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.aggregates().match(_mongo.filters().eq('status', 'Active'));"
            ),
            parameters = @ParameterDoc(name = "filter", description = "The query filter."),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson match(Bson filter) {
        return Aggregates.match(filter);
    }

    @MethodDoc(
            description = "Transforms each input document, adding, removing or altering fields.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.aggregates().project(_mongo.projections().include('name', 'quantity'));"
            ),
            parameters = @ParameterDoc(name = "projection", description = "The projection specification."),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson project(Bson projection) {
        return Aggregates.project(projection);
    }

    @MethodDoc(
            description = "Groups the input documents by the specified field and applies the accumulators to the resulting groups.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.aggregates().group('$customerId', _mongo.accumulators().sum('total', '$price'));"
            ),
            parameters = {
                    @ParameterDoc(name = "id", description = "The group field expression."),
                    @ParameterDoc(
                            name = "fieldAccumulators",
                            description = "The accumulators to apply to the groups."
                    )
            },
            returnDescription = "The Bson aggregation stage."
    )
    public Bson group(String id, BsonField... fieldAccumulators) {
        return Aggregates.group(id, fieldAccumulators);
    }

    @MethodDoc(
            description = "Groups the input documents by the specified field and applies the accumulators to the resulting groups.",
            parameters = {
                    @ParameterDoc(name = "id", description = "The group field expression."),
                    @ParameterDoc(
                            name = "fieldAccumulators",
                            description = "The accumulators to apply to the groups."
                    )
            },
            returnDescription = "The Bson aggregation stage."
    )
    public Bson group(String id, List<BsonField> fieldAccumulators) {
        return Aggregates.group(id, fieldAccumulators);
    }

    @MethodDoc(
            description = "Performs a join with another collection.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.aggregates().lookup('orders', 'customerId', '_id', 'orders');"
            ),
            parameters = {
                    @ParameterDoc(name = "from", description = "The collection to join."),
                    @ParameterDoc(name = "localField", description = "The field from the input documents."),
                    @ParameterDoc(
                            name = "foreignField",
                            description = "The field from the documents of the \"from\" collection."
                    ),
                    @ParameterDoc(name = "as", description = "The output field name.")
            },
            returnDescription = "The Bson aggregation stage."
    )
    public Bson lookup(String from, String localField, String foreignField, String as) {
        return Aggregates.lookup(from, localField, foreignField, as);
    }

    @MethodDoc(
            description = "Performs a join with another collection using a pipeline.",
            parameters = {
                    @ParameterDoc(name = "from", description = "The collection to join."),
                    @ParameterDoc(
                            name = "pipeline",
                            description = "The aggregation pipeline to run on the from collection."
                    ),
                    @ParameterDoc(name = "as", description = "The output field name.")
            },
            returnDescription = "The Bson aggregation stage."
    )
    public Bson lookup(String from, List<? extends Bson> pipeline, String as) {
        return Aggregates.lookup(from, pipeline, as);
    }

    @MethodDoc(
            description = "Sorts the input documents.",
            howToUse = @SourceCodeDoc(code = "_mongo.aggregates().sort(_mongo.sorts().descending('date'));"),
            parameters = @ParameterDoc(name = "sort", description = "The sort specification."),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson sort(Bson sort) {
        return Aggregates.sort(sort);
    }

    @MethodDoc(
            description = "Skips the first N documents of the input.",
            howToUse = @SourceCodeDoc(code = "_mongo.aggregates().skip(10);"),
            parameters = @ParameterDoc(name = "skip", description = "The number of documents to skip."),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson skip(int skip) {
        return Aggregates.skip(skip);
    }

    @MethodDoc(
            description = "Limits the input documents to the first N documents.",
            howToUse = @SourceCodeDoc(code = "_mongo.aggregates().limit(5);"),
            parameters = @ParameterDoc(name = "limit", description = "The maximum number of documents."),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson limit(int limit) {
        return Aggregates.limit(limit);
    }

    @MethodDoc(
            description = "Counts the number of input documents.",
            howToUse = @SourceCodeDoc(code = "_mongo.aggregates().count();"),
            returnDescription = "The Bson aggregation stage."
    )
    public Bson count() {
        return Aggregates.count();
    }
}
