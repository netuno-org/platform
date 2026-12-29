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

import com.mongodb.client.model.Sorts;

/**
 * MongoSorts
 * @author Henrique Sousa - @Henrique-Sousa
 */
@LibraryDoc(
        title = "MongoSorts",
        introduction = "Definition of the sorts in **Bson** that are used in MongoDB collection queries."
)
public class MongoSorts {
    @MethodDoc(
            description = "Combines multiple sorts into a single sort.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().sort(_mongo.sorts().orderBy(_mongo.sorts().ascending('name'), _mongo.sorts().descending('date'))).all();"
            ),
            parameters = @ParameterDoc(name = "sorts", description = "The sorts to combine."),
            returnDescription = "The combined sort."
    )
    public Bson orderBy(Bson... sorts) {
        return Sorts.orderBy(sorts);
    }

    @MethodDoc(
            description = "Combines multiple sorts from a list.",
            parameters = @ParameterDoc(name = "sorts", description = "The list of sorts to combine."),
            returnDescription = "The combined sort."
    )
    public Bson orderBy(List<? extends Bson> sorts) {
        return Sorts.orderBy(sorts);
    }

    @MethodDoc(
            description = "Creates an ascending sort for the given fields.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().sort(_mongo.sorts().ascending('name')).all();"
            ),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The sort."
    )
    public Bson ascending(String... fieldNames) {
        return Sorts.ascending(fieldNames);
    }

    @MethodDoc(
            description = "Creates an ascending sort from a list of field names.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The sort."
    )
    public Bson ascending(List<String> fieldNames) {
        return Sorts.ascending(fieldNames);
    }

    @MethodDoc(
            description = "Creates a descending sort for the given fields.",
            howToUse = @SourceCodeDoc(
                    code = "collection.find().sort(_mongo.sorts().descending('date')).all();"
            ),
            parameters = @ParameterDoc(name = "fieldNames", description = "The field names."),
            returnDescription = "The sort."
    )
    public Bson descending(String... fieldNames) {
        return Sorts.descending(fieldNames);
    }

    @MethodDoc(
            description = "Creates a descending sort from a list of field names.",
            parameters = @ParameterDoc(name = "fieldNames", description = "The list of field names."),
            returnDescription = "The sort."
    )
    public Bson descending(List<String> fieldNames) {
        return Sorts.descending(fieldNames);
    }
}
