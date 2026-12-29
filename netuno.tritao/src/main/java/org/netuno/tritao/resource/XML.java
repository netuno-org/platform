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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;
import org.apache.commons.io.IOUtils;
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
import org.netuno.proteu.Proteu;
import org.netuno.psamata.io.File;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.FileSystemPath;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * XML - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "xml")
@LibraryDoc(
        title = "XML",
        introduction = "This feature uses Java's native engine for creating and interpreting _XML_, based on `javax.xml` and `org.w3c.dom`.",
        howToUse = @SourceCodeDoc(
                code = "// Create XML file\n"
                        + "const xml = _xml.create();\n"+
                        "const document = xml.builder().newDocument();\n"+
                        "const root = document.createElement(\"root\");\n"+
                        "const item = document.createElement(\"item\");\n"+
                        "const attItemId = document.createAttribute(\"id\");\n"+
                        "attItemId.setValue(\"1\");\n"+
                        "item.setAttributeNode(attItemId);\n"+
                        "item.appendChild(document.createTextNode(\"Text...\"))\n"+
                        "root.appendChild(item);\n"+
                        "document.appendChild(root);\n"+
                        "xml.output(document);"
        )
)
public class XML extends ResourceBase {
	
    DocumentBuilderFactory factory = null;
    DocumentBuilder builder = null;
	
    public XML(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    @MethodDoc(
            description = "Creates a new instance for manipulating XML.",
            howToUse = @SourceCodeDoc(code = "const xml = _xml.create();"),
            returnDescription = "New instance of the XML resource."
    )
    public XML create() {
        XML xml = new XML(getProteu(), getHili());
        xml.factory = DocumentBuilderFactory.newInstance();
        try {
            xml.builder = xml.factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new ResourceException("_xml.create():\n "+ e.getMessage(), e);
        }
        return xml;
    }

    @MethodDoc(
            dependency = "create",
            description = "Provides access to the factory API that creates objects for building or parsing XML documents.",
            returnDescription = "API of the factory that creates objects for manipulating XML documents."
    )
    public DocumentBuilderFactory factory() {
        return factory;
    }
    
    @MethodDoc(
            dependency = "create",
            description = "Provides access to the object that manages the construction or interpretation of XML documents.",
            returnDescription = "Object that manages the manipulation of XML documents."
    )
    public DocumentBuilder builder() {
        return builder;
    }

    @MethodDoc(
            dependency = "create",
            description = "Obtains the XML document representation object from an XML string so it can be interpreted and processed.",
            parameters = @ParameterDoc(name = "content", description = "XML content to be interpreted and processed."),
            returnDescription = "Obtained XML document representation object."
    )
    public Document parse(String content) {
        try {
            return builder.parse(new ByteArrayInputStream(content.getBytes()));
        } catch (Exception e) {
            String errorContent = (content.length() > 100 ? content.substring(0, 100) + "..." : content);
            throw new ResourceException("_xml.parse("+ errorContent +"):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            dependency = "create",
            description = "Obtains the XML document representation object from an XML string so it can be interpreted and processed.",
            parameters = {
                    @ParameterDoc(
                            name = "content",
                            description = "XML content to be interpreted and processed."
                    ),
                    @ParameterDoc(
                            name = "charset",
                            description = "Character encoding type code such as:<br/>"
                                    + "<ul>"
                                    + "<li>US-ASCII</li>"
                                    + "<li>ISO-8859-1</li>"
                                    + "<li>UTF-8</li>"
                                    + "<li>UTF-16BE</li>"
                                    + "<li>UTF-16LE</li>"
                                    + "<li>UTF-16</li>"
                                    + "</ul>"
                    )
            },
            returnDescription = "Obtained XML document representation object."
    )
    public Document parse(String content, String charset) {
        try {
            return builder.parse(IOUtils.toInputStream(content, charset));
        } catch (Exception e) {
            String errorContent = (content.length() > 100 ? content.substring(0, 100) + "..." : content);
            throw new ResourceException("_xml.parse("+ errorContent +"):\n "+ e.getMessage(), e);
        }
    }

    @MethodDoc(
            dependency = "create",
            description = "Obtains the XML document representation object from an XML file so it can be interpreted and processed.",
            parameters = @ParameterDoc(name = "file", description = "XML file to be interpreted and processed."),
            returnDescription = "Obtained XML document representation object."
    )
    public Document parse(File file) {
        try {
            return builder.parse(file.getInputStream());
        } catch (SAXException e) {
            throw new ResourceException("_xml.parse("+ file.getPath() +"):\n "+ e.getMessage(), e);
        } catch (IOException e) {
            throw new ResourceException("_xml.parse("+ file.getPath() +"):\n "+ e.getMessage(), e);
        }
    }

    @MethodDoc(
            dependency = "create",
            description = "Obtains the XML document representation object from an XML input data stream so it can be interpreted and processed.",
            parameters = @ParameterDoc(name = "input", description = "XML input data stream."),
            returnDescription = "Obtained XML document representation object."
    )
    public Document parse(InputStream input) {
        try {
            return builder.parse(input);
        } catch (Exception e) {
            throw new ResourceException("_xml.parse(input):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Gets the identifier for a node type in the XML structure.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Identifier of the XML structure node type by name, supports:<br/>"+
                            "<ul>"+
                            "<li>element</li>"+
                            "<li>attribute</li>"+
                            "<li>text</li>"+
                            "<li>cdata-section</li>"+
                            "<li>entity-reference</li>"+
                            "<li>entity</li>"+
                            "<li>processing-instruction</li>"+
                            "<li>comment</li>"+
                            "<li>document</li>"+
                            "<li>document-type</li>"+
                            "<li>document-fragment</li>"+
                            "<li>notation</li>"+
                            "</ul>"
            ),
            returnDescription = "Identifier of the node type in XML."
    )
    public short nodeType(String type) {
        try {
            String field = enumValueOf(type);
            if (!field.endsWith("_NODE")) {
                field += "_NODE";
            }
            return (Short)Node.class.getDeclaredField(field).get(null);
        } catch (Exception e1) {
            try {
                return (Short)Node.class.getDeclaredField(enumValueOf(type)).get(null);
            } catch (Exception e2) {
                return 0;
            }
        }
    }
    
    protected void transform(Document document, StreamResult streamResult) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        DOMSource domSource = new DOMSource(document);
        transformer.transform(domSource, streamResult);
    }
    
    @MethodDoc(
            description = "Obtains a string with the final XML result from the document definition.",
            parameters = @ParameterDoc(
                    name = "document",
                    description = "Object containing the structure and data of the XML document."
            ),
            returnDescription = "All final XML content as text."
    )
    public String toString(Document document) {
        try {
            StringWriter writer = new StringWriter();
            StreamResult streamResult = new StreamResult(writer);
            transform(document, streamResult);
            return writer.toString();
        } catch (Exception e) {
            throw new ResourceException("_xml.transform(document):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Saves the document to an output data stream.",
            parameters = {
                    @ParameterDoc(
                            name = "document",
                            description = "Object containing the structure and data of the XML document."
                    ),
                    @ParameterDoc(
                            name = "out",
                            description = "Output data stream where the document should be saved."
                    )
            }
    )
    public void save(Document document, OutputStream out) {
        try {
            StreamResult streamResult = new StreamResult(out);
            transform(document, streamResult);
        } catch (Exception e) {
            throw new ResourceException("_xml.transform(document, out):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Saves the document to the application's storage.",
            parameters = {
                    @ParameterDoc(
                            name = "document",
                            description = "Object containing the structure and data of the XML document."
                    ),
                    @ParameterDoc(
                            name = "storage",
                            description = "Destination in the application's storage where the document should be saved."
                    )
            }
    )
    public void save(Document document, Storage storage) {
        try {
            StreamResult streamResult = new StreamResult(new java.io.File(FileSystemPath.absoluteFromStorage(getProteu(), storage)));
            transform(document, streamResult);
        } catch (Exception e) {
            throw new ResourceException("_xml.transform(document, "+ storage.path() +"):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Saves the document to a file.",
            parameters = {
                    @ParameterDoc(
                            name = "document",
                            description = "Object containing the structure and data of the XML document."
                    ),
                    @ParameterDoc(
                            name = "file",
                            description = "Destination file where the document should be saved."
                    )
            }
    )
    public void save(Document document, File file) {
        try {
            StreamResult streamResult = new StreamResult(new java.io.File(file.fullPath()));
            transform(document, streamResult);
        } catch (Exception e) {
            throw new ResourceException("_xml.transform(document, "+ file.getName() +"):\n "+ e.getMessage(), e);
        }
    }
    
    @MethodDoc(
            description = "Outputs the final XML file so the client can download it directly, and also prevents browser caching.",
            parameters = {
                    @ParameterDoc(
                            name = "document",
                            description = "Object containing the structure and data of the XML document."
                    ),
                    @ParameterDoc(
                            name = "fileName",
                            description = "Name of the file that will be indicated to the client for download."
                    )
            }
    )
    public void output(Document document, String fileName) throws IOException {
        getProteu().setResponseHeaderNoCache();
        getProteu().setResponseHeaderDownloadFile(fileName);
        save(document, getProteu().getOutput());
    }
    
    @MethodDoc(
            description = "Outputs the final XML directly to the client and also prevents browser caching.",
            parameters = @ParameterDoc(
                    name = "document",
                    description = "Object containing the structure and data of the XML document."
            )
    )
    public void output(Document document) throws IOException {
        getProteu().setResponseHeaderNoCache();
        getProteu().setResponseHeader(Proteu.ContentType.XML);
        save(document, getProteu().getOutput());
    }
}
