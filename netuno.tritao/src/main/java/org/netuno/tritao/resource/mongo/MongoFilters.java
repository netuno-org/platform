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

import java.util.regex.Pattern;

import org.bson.BsonType;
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

import com.mongodb.client.model.TextSearchOptions;

/**
 * MongoFilters
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(
        title = "MongoFilters",
        introduction = "Definition of the filters in **Bson** that are used in MongoDB collection operations."
)
public class MongoFilters {

    protected MongoFilters() {

    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value equals the specified value.",
            parameters = @ParameterDoc(name = "value", description = "Value to compare."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson eq(Object value) {
        return com.mongodb.client.model.Filters.eq(value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field equals the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson eq(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.eq(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field does not equal the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson ne(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.eq(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field is greater than the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson gt(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.gt(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field is less than the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson lt(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.lt(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field is greater than or equal to the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson gte(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.gte(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field is less than or equal to the given value.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "value", description = "Value to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson lte(String fieldName, Object value) {
        return com.mongodb.client.model.Filters.lte(fieldName, value);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field matches any of the given values.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson in(String fieldName, Object... values) {
        return com.mongodb.client.model.Filters.in(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field matches any of the given values in the iterable.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson in(String fieldName, Iterable<Object> values) {
        return com.mongodb.client.model.Filters.in(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field does not match any of the given values.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson nin(String fieldName, Object... values) {
        return com.mongodb.client.model.Filters.nin(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field does not match any of the given values in the iterable.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values to compare.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson nin(String fieldName, Iterable<Object> values) {
        return com.mongodb.client.model.Filters.nin(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the array field contains all the given values.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values that the array must contain.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson all(String fieldName, Iterable<Object> values) {
        return com.mongodb.client.model.Filters.all(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the array field contains all the given values.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "values", description = "Values that the array must contain.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson all(String fieldName, Object... values) {
        return com.mongodb.client.model.Filters.all(fieldName, values);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where all the given conditions are true (logical AND).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical AND."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson and(Iterable<Bson> filters) {
        return com.mongodb.client.model.Filters.and(filters);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where all the given conditions are true (logical AND).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical AND."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson and(Bson... filters) {
        return com.mongodb.client.model.Filters.and(filters);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where at least one of the given conditions is true (logical OR).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical OR."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson or(Iterable<Bson> filters) {
        return com.mongodb.client.model.Filters.or(filters);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where at least one of the given conditions is true (logical OR).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical OR."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson or(Bson... filters) {
        return com.mongodb.client.model.Filters.or(filters);
    }

    @MethodDoc(
            description = "Creates an empty filter that matches all documents in the collection.",
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson empty() {
        return com.mongodb.client.model.Filters.empty();
    }

    @MethodDoc(
            description = "Creates a filter that negates the given filter (logical NOT).",
            parameters = @ParameterDoc(name = "filter", description = "Filter to negate."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson not(Bson filter) {
        return com.mongodb.client.model.Filters.not(filter);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where none of the given conditions are true (logical NOR).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical NOR."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson nor(Bson... filters) {
        return com.mongodb.client.model.Filters.nor(filters);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where none of the given conditions are true (logical NOR).",
            parameters = @ParameterDoc(name = "filters", description = "Filters to combine with logical NOR."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson nor(Iterable<Bson> filters) {
        return com.mongodb.client.model.Filters.nor(filters);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the specified field exists.",
            parameters = @ParameterDoc(name = "fieldName", description = "Document field name."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson exists(String fieldName) {
        return com.mongodb.client.model.Filters.exists(fieldName);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the specified field exists or does not exist, according to the given flag.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(
                            name = "exists",
                            description = "True to check if the field exists, false to check if it does not exist."
                    )
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson exists(String fieldName, boolean exists) {
        return com.mongodb.client.model.Filters.exists(fieldName, exists);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the specified field is of the given BsonType.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "type", description = "BsonType of the field.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson type(final String fieldName, final BsonType type) {
        return com.mongodb.client.model.Filters.type(fieldName, type);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the specified field is of the type indicated by the string.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "type", description = "Field type as string.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson type(final String fieldName, final String type) {
        return com.mongodb.client.model.Filters.type(fieldName, type);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents for which the given text search expression matches.",
            parameters = @ParameterDoc(name = "search", description = "Text to search for."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson text(String search) {
        return com.mongodb.client.model.Filters.text(search);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents for which the given text search expression matches, with the specified text search options.",
            parameters = {
                    @ParameterDoc(name = "search", description = "Text to search for."),
                    @ParameterDoc(name = "textSearchOptions", description = "Text search options.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson text(String search, TextSearchOptions textSearchOptions) {
        return com.mongodb.client.model.Filters.text(search, textSearchOptions);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of a field divided by a divisor has the specified remainder (i.e. perform a modulo operation to select documents).",
            howToUse = @SourceCodeDoc(code = "_mongo.filters().mod('quantity', 5, 2);"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "divisor", description = "The modulus of the operation."),
                    @ParameterDoc(name = "remainder", description = "The remainder of the operation.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson mod(String fieldName, long divisor, long remainder) {
        return com.mongodb.client.model.Filters.mod(fieldName, divisor, remainder);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the specified field matches the given regular expression pattern.",
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "pattern", description = "Regular expression pattern.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson regex(String fieldName, Pattern pattern) {
        return com.mongodb.client.model.Filters.regex(fieldName, pattern);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the field matches the given regular expression pattern.",
            howToUse = @SourceCodeDoc(code = "_mongo.filters().regex('fieldName', 'regex');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "pattern", description = "Regular expression.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson regex(String fieldName, String pattern) {
        return com.mongodb.client.model.Filters.regex(fieldName, pattern);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of the field matches the given regular expression pattern with the given options applied.",
            howToUse = @SourceCodeDoc(code = "_mongo.filters().regex('fieldName', 'regex', 'i');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "pattern", description = "Regular expression."),
                    @ParameterDoc(name = "options", description = "Regex options.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson regex(String fieldName, String pattern, String options) {
        return com.mongodb.client.model.Filters.regex(fieldName, pattern, options);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents for which the given expression is true.",
            howToUse = @SourceCodeDoc(code = "_mongo.filters().where('javascript-expression');"),
            parameters = @ParameterDoc(name = "javaScriptExpression", description = "JavaScript expression."),
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson where(String javaScriptExpression) {
        return com.mongodb.client.model.Filters.where(javaScriptExpression);
    }

    @MethodDoc(
            description = "Creates a filter that matches all documents where the value of a field is an array of the specified size.",
            howToUse = @SourceCodeDoc(code = "_mongo.filters().size('fieldName', '3');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "Document field name."),
                    @ParameterDoc(name = "size", description = "Size of the array.")
            },
            returnDescription = "Returns a filter in Bson format."
    )
    public Bson size(String fieldName, int size) {
        return com.mongodb.client.model.Filters.size(fieldName, size);
    }
}
