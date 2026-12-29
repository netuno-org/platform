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

import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.BsonField;

/**
 * MongoAccumulators
 * @author Henrique Sousa - @Henrique-Sousa
 */
@LibraryDoc(
        title = "MongoAccumulators",
        introduction = "Definition of the accumulators in **Bson** that are used in MongoDB aggregation operations."
)
public class MongoAccumulators {
    @MethodDoc(
            description = "Creates an accumulator that calculates the average of the values of a field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().avg('averagePrice', '$price');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField avg(String fieldName, String expression) { 
        return Accumulators.avg(fieldName, expression);
    }

    @MethodDoc(
            description = "Creates an accumulator that calculates the sum of the values of a field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().sum('totalPrice', '$price');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField sum(String fieldName, String expression) {
        return Accumulators.sum(fieldName, expression);
    }

    @MethodDoc(
            description = "Gets the field value from the first document in the ordered list.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().first('latestTotal', '$totalAmount');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField first(String fieldName, String expression) {
        return Accumulators.first(fieldName, expression);
    }

    @MethodDoc(
            description = "Gets the first N values of the field from the first documents in the ordered list.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().firstN('topThreeOrders', '$totalAmount', 3);"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "inExpression", description = "The input field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField firstN(String fieldName, String inExpression, Long nExpression){ 
        return Accumulators.firstN(fieldName, inExpression, nExpression);
    }

    @MethodDoc(
            description = "Gets the field value from the last document in the ordered list.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().last('lastTotal', '$totalAmount');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField last(String fieldName, String expression) {
        return Accumulators.last(fieldName, expression);
    }

    @MethodDoc(
            description = "Gets the last N values of the field from the last documents in the ordered list.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().lastN('lastThreeOrders', '$totalAmount', 3);"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "inExpression", description = "The input field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField lastN(String fieldName, String inExpression, Long nExpression){ 
        return Accumulators.lastN(fieldName, inExpression, nExpression);
    }

    @MethodDoc(
            description = "Creates an accumulator that returns the maximum value of the field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().max('maxPrice', '$price');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField max(String fieldName, String expression) {
        return Accumulators.max(fieldName, expression);
    }

    @MethodDoc(
            description = "Returns the top N values of the field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().maxN('topThreePrices', '$price', 3);"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "inExpression", description = "The input field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField maxN(String fieldName, String inExpression, Long nExpression){ 
        return Accumulators.maxN(fieldName, inExpression, nExpression);
    }

    @MethodDoc(
            description = "Creates an accumulator that returns the minimum value of the field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().min('minPrice', '$price');"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "expression", description = "The input field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField min(String fieldName, String expression) {
        return Accumulators.min(fieldName, expression);
    }

    @MethodDoc(
            description = "Returns the bottom N values of the field.",
            howToUse = @SourceCodeDoc(code = "_mongo.accumulators().minN('bottomThreePrices', '$price', 3);"),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "inExpression", description = "The input field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField minN(String fieldName, String inExpression, Long nExpression){ 
        return Accumulators.minN(fieldName, inExpression, nExpression);
    }

    @MethodDoc(
            description = "Returns the top document based on the specified sort.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().top('winner', _mongo.sorts().descending('score'), '$playerId');"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "sortBy", description = "The sort to apply."),
                    @ParameterDoc(name = "outExpression", description = "The output field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField top(String fieldName, Bson sortBy, String outExpression) {
        return Accumulators.top(fieldName, sortBy, outExpression);
    }

    @MethodDoc(
            description = "Returns the top N documents based on the specified sort.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().topN('topThree', _mongo.sorts().descending('score'), '$playerId', 3);"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "sortBy", description = "The sort to apply."),
                    @ParameterDoc(name = "outExpression", description = "The output field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField topN(String fieldName, Bson sortBy, String outExpression, Long nExpression) {
        return Accumulators.topN(fieldName, sortBy, outExpression, nExpression);
    }

    @MethodDoc(
            description = "Returns the bottom document based on the specified sort.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().bottom('loser', _mongo.sorts().ascending('score'), '$playerId');"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "sortBy", description = "The sort to apply."),
                    @ParameterDoc(name = "outExpression", description = "The output field expression.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField bottom(String fieldName, Bson sortBy, String outExpression) {
        return Accumulators.bottom(fieldName, sortBy, outExpression);
    }

    @MethodDoc(
            description = "Returns the bottom N documents based on the specified sort.",
            howToUse = @SourceCodeDoc(
                    code = "_mongo.accumulators().bottomN('bottomThree', _mongo.sorts().ascending('score'), '$playerId', 3);"
            ),
            parameters = {
                    @ParameterDoc(name = "fieldName", description = "The output field name."),
                    @ParameterDoc(name = "sortBy", description = "The sort to apply."),
                    @ParameterDoc(name = "outExpression", description = "The output field expression."),
                    @ParameterDoc(name = "nExpression", description = "The number of values to return.")
            },
            returnDescription = "The BsonField accumulator."
    )
    public BsonField bottomN(String fieldName, Bson sortBy, String outExpression, Long nExpression) {
        return Accumulators.bottomN(fieldName, sortBy, outExpression, nExpression);
    }
}
