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

import com.mongodb.client.model.Updates;

/**
 * MongoUpdates
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(
        title = "MongoUpdates",
        introduction = "Definition of the changes in **Bson** that are used in data changes in MongoDB collections."
)
public class MongoUpdates {
    @MethodDoc(
            description = "Sets the value of a field in a document.",
            howToUse = @SourceCodeDoc(code = "_mongo.updates().set('name', 'new value');"),
            parameters = {
                    @ParameterDoc(name = "name", description = "The field name."),
                    @ParameterDoc(name = "o", description = "The value to set.")
            },
            returnDescription = "The update in Bson format."
    )
    public Bson set(String name, Object o) {
        return Updates.set(name, o);
    }

    @MethodDoc(
            description = "Removes the value of a field in a document.",
            howToUse = @SourceCodeDoc(code = "_mongo.updates().unset('name');"),
            parameters = @ParameterDoc(name = "name", description = "The field name."),
            returnDescription = "The update in Bson format."
    )
    public Bson unset(String name) {
        return Updates.unset(name);
    }

    @MethodDoc(
            description = "Renames a field in a document.",
            howToUse = @SourceCodeDoc(code = "_mongo.updates().rename('oldName', 'newName');"),
            parameters = {
                    @ParameterDoc(name = "name", description = "The current field name."),
                    @ParameterDoc(name = "newName", description = "The new field name.")
            },
            returnDescription = "The update in Bson format."
    )
    public Bson rename(String name, String newName) {
        return Updates.rename(name, newName);
    }

    @MethodDoc(
            description = "Adds a value to an array in a document.",
            howToUse = @SourceCodeDoc(code = "_mongo.updates().push('tags', 'newTag');"),
            parameters = {
                    @ParameterDoc(name = "name", description = "The array field name."),
                    @ParameterDoc(name = "o", description = "The value to add.")
            },
            returnDescription = "The update in Bson format."
    )
    public Bson push(String name, Object o) {
        return Updates.push(name, o);
    }

    @MethodDoc(
            description = "Combines a list of updates into a single update.",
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
            parameters = @ParameterDoc(name = "updates", description = "The list of updates."),
            returnDescription = "A combined update."
    )
    public Bson combine(Bson... updates) {
        return Updates.combine(updates);
    }

    @MethodDoc(
            description = "Combines a list of updates into a single update.",
            parameters = @ParameterDoc(name = "updates", description = "The list of updates."),
            returnDescription = "A combined update."
    )
    public Bson combine(List<? extends Bson> updates) {
        return Updates.combine(updates);
    }
}
