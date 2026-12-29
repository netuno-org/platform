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

package org.netuno.tritao.resource.pdf;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.netuno.library.doc.*;
import org.netuno.psamata.io.File;
import org.netuno.psamata.io.InputStream;
import org.netuno.tritao.resource.Storage;

import java.io.FileInputStream;
import java.io.IOException;

/**
 * PDF to Text
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public interface PDFToText {

    @MethodDoc(
            description = "Converts the inserted content to text.",
            parameters = @ParameterDoc(name = "content", description = "Content to be converted to text."),
            returnDescription = "Returns the HTML."
    )
    default String toText(Storage storage) throws TikaException, IOException {
        try (FileInputStream fis = new FileInputStream(storage.absolutePath())) {
            return toText(fis);
        }
    }

    default String toText(File file) throws TikaException, IOException {
        try (java.io.InputStream in = file.inputStream()) {
            return toText(in);
        }
    }

    default String toText(InputStream in) throws TikaException, IOException {
        return toText((java.io.InputStream)in);
    }

    default String toText(java.io.InputStream in) throws TikaException, IOException {
        return new Tika().parseToString(in);
    }
}
