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

import com.mongodb.client.model.Projections;

/**
 * MongoProjections
 * @author Henrique Sousa - @Henrique-Sousa
 */
@LibraryDoc(
        title = "MongoProjections",
        introduction = "Definition of the projections in **Bson** that are used in MongoDB collection queries to select specific fields."
)
public class MongoProjections {
    @MethodDoc(
            description = "Creates a projection that includes all of the given fields.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().include('name', 'quantity')).all();"
            ),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The projection."
    )
    public Bson include(String... fieldNames) {
        return Projections.include(fieldNames);
    }

    @MethodDoc(
            description = "Creates a projection that includes all fields from a list.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The projection."
    )
    public Bson include(List<String> fieldNames) {
        return Projections.include(fieldNames);
    }

    @MethodDoc(
            description = "Creates a projection that excludes all of the given fields.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().exclude('internalField')).all();"
            ),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The projection."
    )
    public Bson exclude(String... fieldNames) {
        return Projections.exclude(fieldNames);
    }

    @MethodDoc(
            description = "Creates a projection that excludes all fields from a list.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The projection."
    )
    public Bson exclude(List<String> fieldNames) {
        return Projections.exclude(fieldNames);
    }

    @MethodDoc(
            description = "Creates a projection that excludes the _id field.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().excludeId()).all();"
            ),
            returnDescription = "The projection."
    )
    public Bson excludeId() {
        return Projections.excludeId();
    }

    @MethodDoc(
            description = "Creates a projection that combines the list of projections into a single one. If there are duplicate keys, the last one takes precedence.",
            howToUse = @SourceCodeDoc(
                    code = """
                                        const docs = collection.find().projection( _mongo.projections().fields(
                                                _mongo.projections().include("name", "quantity"),
                                                _mongo.projections().excludeId()
                                                )
                                            ).all();

                                        """
            ),
            parameters = @ParameterDoc(name = "projections", description = "The list of projections to combine."),
            returnDescription = "The combined projection."
    )
    public Bson fields(Bson... projections) {
        return Projections.fields(projections);
    }

    @MethodDoc(
            description = "Creates a projection that combines the list of projections from a list.",
            parameters = @ParameterDoc(name = "projections", description = "The list of projections to combine."),
            returnDescription = "The combined projection."
    )
    public Bson fields(List<? extends Bson> projections) {
        return Projections.fields(projections);
    }

    @MethodDoc(
            description = "Creates a projection that returns only the first N elements of an array.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().slice('tags', 5)).all();"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "fieldName",
                            description = "The field name whose value is the array."
                    ),
                    @ParameterDoc(name = "limit", description = "The number of elements to return.")
            },
            returnDescription = "The projection."
    )
    public Bson slice(String fieldName, int limit) {
        return Projections.slice(fieldName, limit);
    }

    @MethodDoc(
            description = "Creates a projection that skips N elements and returns the next M elements of an array.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find().projection(_mongo.projections().slice('tags', 2, 5)).all();"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "fieldName",
                            description = "The field name whose value is the array."
                    ),
                    @ParameterDoc(name = "skip", description = "The number of elements to skip."),
                    @ParameterDoc(name = "limit", description = "The number of elements to return.")
            },
            returnDescription = "The projection."
    )
    public Bson slice(String fieldName, int skip, int limit) {
        return Projections.slice(fieldName, skip, limit);
    }

    @MethodDoc(
            description = "Creates a projection that includes for the given field only the first element of an array that matches the query filter.",
            howToUse = @SourceCodeDoc(
                    code = "const docs = collection.find(_mongo.filters().gt('array', 7)).projection(_mongo.projections().elemMatch('array')).all();"
            ),
            parameters = @ParameterDoc(name = "fieldName", description = "The field name whose value is the array."),
            returnDescription = "The projection."
    )
    public Bson elemMatch(String fieldName) {
        return Projections.elemMatch(fieldName);
    }
    
    @MethodDoc(
            description = "Creates a projection that includes for the given field only the first element of the array value of that field that matches the given query filter.",
            howToUse = @SourceCodeDoc(
                    code = """
                                           const docs = collection.find().projection(
                                             _mongo.projections().elemMatch(
                                               "orders", 
                                               _mongo.filters().eq("status", "pending")
                                             )
                                           ).all();
                                           """
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The field name."),
                    @ParameterDoc(name = "filter", description = "The filter to apply.")
            },
            returnDescription = "The projection."
    )
    public Bson elemMatch(String fieldName, Bson filter) {
        return Projections.elemMatch(fieldName, filter);
    }

    @MethodDoc(
            description = "Creates a projection that adds a computed field to the result.",
            howToUse = @SourceCodeDoc(code = "_mongo.projections().computed('fullName', expression);"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The computed field expression.")
            },
            returnDescription = "The projection."
    )
    public Bson computed(String fieldName, Bson expression) {
        return Projections.computed(fieldName, expression);
    }
}
