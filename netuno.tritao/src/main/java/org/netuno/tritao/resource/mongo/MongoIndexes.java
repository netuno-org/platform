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

import com.mongodb.client.model.Indexes;

/**
 * MongoIndexes
 * @author Henrique Sousa - @Henrique-Sousa
 */
@LibraryDoc(
        title = "MongoIndexes",
        introduction = "Definition of the index keys in **Bson** that are used in MongoDB index operations."
)
public class MongoIndexes {
    @MethodDoc(
            description = "Creates a compound index specification. If any field names are repeated, the last one takes precedence.",
            howToUse = @SourceCodeDoc(
                    code = """
                                            collection.createIndex(_mongo.indexes().compoundIndex(
                                              _mongo.indexes().descending('price'),
                                              _mongo.indexes().ascending('quantity')
                                            ));
                                            """
            ),
            parameters = @ParameterDoc(name = "index", description = "The index specifications."),
            returnDescription = "The compound index specifications."
    )
    public Bson compoundIndex(Bson... indexes) {
        return Indexes.compoundIndex(indexes);
    }

    @MethodDoc(
            description = "Creates a compound index specification from a list.",
            parameters = @ParameterDoc(name = "indexes", description = "The list of index specifications."),
            returnDescription = "The compound index specifications."
    )
    public Bson compoundIndex(List<? extends Bson> indexes) {
        return Indexes.compoundIndex(indexes);
    }

    @MethodDoc(
            description = "Creates an ascending index specification for the given fields.",
            howToUse = @SourceCodeDoc(
                    code = "collection.createIndex(_mongo.indexes().ascending('quantity', 'price'));"
            ),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The index specification."
    )
    public Bson ascending(String... fieldNames) {
        return Indexes.ascending(fieldNames);
    }

    @MethodDoc(
            description = "Creates an ascending index specification from a list of field names.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The index specification."
    )
    public Bson ascending(List<String> fieldNames) {
        return Indexes.ascending(fieldNames);
    }

    @MethodDoc(
            description = "Creates a descending index specification for the given fields.",
            howToUse = @SourceCodeDoc(code = "collection.createIndex(_mongo.indexes().descending('price'));"),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The index specification."
    )
    public Bson descending(String... fieldNames) {
        return Indexes.descending(fieldNames);
    }

    @MethodDoc(
            description = "Creates a descending index specification from a list of field names.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The index specification."
    )
    public Bson descending(List<String> fieldNames) {
        return Indexes.descending(fieldNames);
    }
}
