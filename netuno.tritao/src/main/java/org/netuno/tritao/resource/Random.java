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

package org.netuno.tritao.resource;

import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.crypto.RandomString;
import org.netuno.tritao.hili.Hili;

/**
 * Random - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "random")
@LibraryDoc(
        title = "Random",
        introduction = "Generation of random data, such as keys, identifiers, passwords, etc."
)
public class Random extends ResourceBase {
    
    public final String UPPERCASE = RandomString.UPPERCASE;

    public final String LOWERCASE = RandomString.LOWERCASE;

    public final String DIGITS = RandomString.DIGITS;

    public final String ALPHANUMERIC = RandomString.ALPHANUMERIC;

    public final String SYMBOLS = RandomString.SYMBOLS;

    public Random(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }


    @MethodDoc(
            description = "Generates the entire Random class.",
            returnDescription = "Returns a class."
    )


    public java.util.Random init() {
        return new java.util.Random();
    }
    @MethodDoc(
            description = "Generates a random seed.",
            returnDescription = "Returns a seed."
    )

    public java.util.Random init(long seed) {
        return new java.util.Random(seed);
    }

    public java.security.SecureRandom initSecure(byte[] seed) {
        return new java.security.SecureRandom(seed);
    }

    public java.security.SecureRandom initSecure() {
        return new java.security.SecureRandom();
    }
    @MethodDoc(
            description = "Generates a random text of 24 characters.",
            returnDescription = "Returns a random 24-character string."
    )

    public RandomString initString() {
        return new RandomString();
    }

    public RandomString initString(int length) {
        return new RandomString(length);
    }

    public RandomString initString(int length, java.util.Random random) {
        return new RandomString(length, random);
    }

    public RandomString initString(int length, boolean withSymbols) {
        return new RandomString(length, withSymbols);
    }

    public RandomString initString(int length, java.util.Random random, String chars) {
        return new RandomString(length, random, chars);
    }

    public RandomString initString(int length, java.util.Random random, boolean withSymbols) {
        return new RandomString(length, random, withSymbols);
    }
    
    public RandomString initString(int length, String chars) {
        return new RandomString(length, chars);
    }
}
