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

import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.pdf.PDFParser;
import org.apache.tika.sax.BodyContentHandler;
import org.netuno.library.doc.*;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.IO;
import org.netuno.psamata.io.InputStream;

import java.io.StringWriter;

/**
 * PDF Extract
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public interface PDFExtract {
    @MethodDoc(
            description = "Extracts the content of PDFs.",
            parameters = @ParameterDoc(name = "storage", description = "Storage path."),
            returnDescription = "Returns the extracted content."
    )
    default Values extract(IO io) throws Exception {
        try (InputStream in = io.input()) {
            return extract(in);
        }
    }

    @MethodDoc(
            description = "Extracts the content of PDFs.",
            parameters = @ParameterDoc(name = "content", description = "Content to be extracted."),
            returnDescription = "Returns the extracted content."
    )
    default Values extract(InputStream in) throws Exception {
        return extract((java.io.InputStream)in);
    }

    default Values extract(java.io.InputStream in) throws Exception {
        StringWriter any = new StringWriter();
        BodyContentHandler handler = new BodyContentHandler(any);
        Metadata metadata = new Metadata();
        ParseContext pContext = new ParseContext();

        PDFParser pdfparser = new PDFParser();
        try (TikaInputStream tikaIn = TikaInputStream.get(closeShield(in))) {
            pdfparser.parse(tikaIn, handler, metadata, pContext);
        }

        Values result = new Values();
        Values resultMetadata = new Values();
        String[] metadataNames = metadata.names();
        for(String name : metadataNames) {
            resultMetadata.set(name, metadata.get(name));
        }
        result.set("metadata", resultMetadata);
        result.set("content", handler.toString());
        return result;
    }

    private static java.io.InputStream closeShield(java.io.InputStream in) {
        return new java.io.FilterInputStream(in) {
            @Override
            public void close() { }
        };
    }
}
