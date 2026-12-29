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

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.*;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFontFactory.EmbeddingStrategy;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.DashedLine;
import com.itextpdf.kernel.pdf.canvas.draw.DottedLine;
import com.itextpdf.kernel.pdf.canvas.draw.ILineDrawer;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Style;
import com.itextpdf.layout.borders.*;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.layout.LayoutArea;
import com.itextpdf.layout.layout.LayoutContext;
import com.itextpdf.layout.layout.LayoutResult;
import com.itextpdf.layout.properties.AreaBreakType;

import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.layout.renderer.IRenderer;
import org.apache.logging.log4j.LogManager;

import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.File;
import com.itextpdf.layout.Document;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.Resource;
import org.netuno.tritao.resource.ResourceBase;
import org.netuno.tritao.resource.Storage;
import org.netuno.tritao.resource.util.FileSystemPath;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;

/**
 * PDF - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "pdf")
@LibraryDoc(
        title = "PDF",
        introduction = "Allows you to read, create and modify PDF files.\n\n" +
                "The [iText](https://itextpdf.com/) library is used to generate PDFs."
)
public class PDF extends ResourceBase implements PDFToText, PDFToHTML, PDFExtract, PDFToImage, HTMLToPDF {
    private static org.apache.logging.log4j.Logger logger = LogManager.getLogger(PDF.class);

    public PdfWriter writer = null;
    public PdfDocument pdfDocument = null;
    public PdfReader reader = null;
    public Document document = null;

    public PDF(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Creates a new resource object to build PDFs.",
            howToUse = @SourceCodeDoc(code = "const pdf = _pdf.init();"),
            returnDescription = "New instance of the PDF resource."
    )
    public PDF init() {
        return new PDF(getProteu(), getHili());
    }

    @MethodDoc(
            description = "Gets the iText PdfWriter object for writing the bytes of the PDF file.",
            returnDescription = "Manages the writing of bytes in the PDF file."
    )
    public PdfWriter getPdfWriter() {
        return writer;
    }

    @MethodDoc(
            description = "Gets the iText PdfDocument object for building the PDF document.",
            returnDescription = "Manages the building of the PDF document."
    )
    public PdfDocument getPdfDocument() {
        return pdfDocument;
    }

    @MethodDoc(
            description = "Gets the iText PdfReader object for reading the PDF document.",
            returnDescription = "Manages the reading of the PDF document."
    )
    public PdfReader getPdfReader() {
        return reader;
    }

    @MethodDoc(
            description = "Gets the iText Document object for the PDF document structure.",
            returnDescription = "Manages the document structure."
    )
    public Document getDocument() {
        return document;
    }

    @MethodDoc(
            description = "Sets the iText PDF document object.",
            parameters = @ParameterDoc(name = "document", description = "iText document object."),
            returnDescription = "The current instance of the PDF resource."
    )
    public PDF setDocument(Document document) {
        this.document = document;
        return this;
    }

    @MethodDoc(
            description = "Gets the page size definition, supported page codes:<br/>"+
                    "<ul>"+
                    "<li>A0</li>"+
                    "<li>A1</li>"+
                    "<li>A2</li>"+
                    "<li>A3</li>"+
                    "<li>A4</li>"+
                    "<li>A5</li>"+
                    "<li>A6</li>"+
                    "<li>A7</li>"+
                    "<li>A8</li>"+
                    "<li>A9</li>"+
                    "<li>A10</li>"+
                    "<li>B0</li>"+
                    "<li>B1</li>"+
                    "<li>B2</li>"+
                    "<li>B3</li>"+
                    "<li>B4</li>"+
                    "<li>B5</li>"+
                    "<li>B6</li>"+
                    "<li>B7</li>"+
                    "<li>B8</li>"+
                    "<li>B9</li>"+
                    "<li>B10</li>"+
                    "<li>default</li>"+
                    "<li>executive</li>"+
                    "<li>ledger</li>"+
                    "<li>legal</li>"+
                    "<li>letter</li>"+
                    "<li>tabloid</li>"+
                    "</ul>",
            parameters = @ParameterDoc(name = "page", description = "Page type code."),
            returnDescription = "Page definition."
    )
    public PageSize pageSize(String page) {
        try {
            return (PageSize)PageSize.class.getDeclaredField(page.toUpperCase()).get(PageSize.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    @MethodDoc(
            description = "Gets the page size definition from the width and height.",
            parameters = {
                    @ParameterDoc(name = "width", description = "Width of the page."),
                    @ParameterDoc(name = "height", description = "Height of the page.")
            },
            returnDescription = "Page definition."
    )
    public PageSize pageSize(float width, float height) {
        return new PageSize(width, height);
    }

    @MethodDoc(
            description = "Creates a new document."
    )
    public Document newDocument() {
        return newDocument(PageSize.A4);
    }

    @MethodDoc(
            description = "Creates a new PDF document with A4 page size.",
            returnDescription = "Returns a new document with A4 page size."
    )
    public Document newDocument(java.io.OutputStream out) {
        return newDocument(out, PageSize.A4);
    }

    @MethodDoc(
            description = "Creates a new PDF document with a specific page size.",
            parameters = @ParameterDoc(name = "pageSize", description = "Page size."),
            returnDescription = "Returns a new document with the defined page size."
    )
    public Document newDocument(PageSize pageSize) {
        writer = new PdfWriter(getProteu().getOutput());
        pdfDocument = new PdfDocument(writer);
        document = new Document(pdfDocument, pageSize);
        return document;
    }

    @MethodDoc(
            description = "Creates a new PDF document with a specific page size.",
            parameters = {
                    @ParameterDoc(name = "out", description = "File path."),
                    @ParameterDoc(name = "pageSize", description = "Page size.")
            },
            returnDescription = "Returns a new document with the defined page size."
    )
    public Document newDocument(org.netuno.psamata.io.IO out, PageSize pageSize) throws IOException {
        return newDocument(out.getOutputStream(), pageSize);
    }
    public Document newDocument(java.io.OutputStream out, PageSize pageSize) {
        writer = new PdfWriter(out);
        pdfDocument = new PdfDocument(writer);
        document = new Document(pdfDocument, pageSize);
        return document;
    }

    @MethodDoc(
            description = "Opens the PDF document corresponding to the inserted path.",
            parameters = @ParameterDoc(name = "path", description = "File path."),
            returnDescription = "Returns the opened PDF document."
    )
    public Document openDocument(org.netuno.psamata.io.IO io) throws IOException {
        return openDocument(io.getInputStream());
    }

    public Document openDocument(java.io.InputStream in) throws IOException {
        writer = new PdfWriter(getProteu().getOutput());
        reader = new PdfReader(in);
        pdfDocument = new PdfDocument(reader, writer);
        document = new Document(pdfDocument);
        return document;
    }

    public Document openDocument(org.netuno.psamata.io.IO in, java.io.OutputStream out) throws IOException {
        return openDocument(in.getInputStream(), out);
    }

    public Document openDocument(org.netuno.psamata.io.IO in, org.netuno.psamata.io.IO out) throws IOException {
        return openDocument(in.getInputStream(), out.getOutputStream());
    }

    public Document openDocument(java.io.InputStream in, org.netuno.psamata.io.IO out) throws IOException {
        return openDocument(in, out.getOutputStream());
    }

    public Document openDocument(java.io.InputStream in, java.io.OutputStream out) throws IOException {
        writer = new PdfWriter(out);
        reader = new PdfReader(in);
        pdfDocument = new PdfDocument(reader, writer);
        document = new Document(pdfDocument);
        return document;
    }
    
    @MethodDoc(
            description = "Creates an AreaBreak that terminates a previous area type.",
            returnDescription = "Terminates the previous area and returns a new one."
    )
    public AreaBreak areaBreak() {
        AreaBreak areaBreak = new AreaBreak();
        return areaBreak;
    }

    @MethodDoc(
            description = "Creates an AreaBreak that terminates a previous area type.",
            parameters = @ParameterDoc(name = "pageSize", description = "Size of the new content."),
            returnDescription = "Terminates the previous area and returns a new one."
    )
    public AreaBreak areaBreak(PageSize pageSize) {
        AreaBreak areaBreak = new AreaBreak(pageSize);
        return areaBreak;
    }

    @MethodDoc(
            description = "Creates an AreaBreak that terminates a previous area type.",
            parameters = @ParameterDoc(name = "type", description = "Type of the new area."),
            returnDescription = "Terminates the previous area and returns a new one."
    )
    public AreaBreak areaBreak(String type) {
        type = type.toLowerCase().replace('-', '_');
        try {
            AreaBreakType areaBreakType = (AreaBreakType)AreaBreakType.class.getDeclaredField(type.toUpperCase()).get(AreaBreakType.class);
            return new AreaBreak(areaBreakType);
        } catch (NoSuchFieldException | SecurityException | IllegalAccessException e) {
            return null;
        }
    }

    @MethodDoc(
            description = "Creates a rectangular text area."
    )
    public PdfCanvas canvas(PdfDocument doc, int pageNum) {
        return new PdfCanvas(doc, pageNum);
    }
    
    @MethodDoc(
            description = "Creates a rectangular text area."
    )
    public PdfCanvas canvas(PdfPage page) {
        return new PdfCanvas(page);
    }

    @MethodDoc(
            description = "Creates a new table.",
            parameters = @ParameterDoc(name = "columns", description = "Number of columns."),
            returnDescription = "Returns the created table."
    )
    public Table table(int columns) {
        return new Table(columns);
    }

    @MethodDoc(
            description = "Creates a table with the column widths defined.",
            parameters = {
                    @ParameterDoc(name = "columnWidth", description = "List of widths of each table column."),
                    @ParameterDoc(name = "largeTable", description = "Defines the table as large.")
            },
            returnDescription = "Returns a table with the defined column widths."
    )
    public Table table(java.util.List<?> columnWidths, boolean largeTable) {
        float[] widths = new float[columnWidths.size()];
        for (int i = 0; i < columnWidths.size(); i++) {
            widths[i] = Float.valueOf(columnWidths.get(i).toString()).floatValue();
        }
        return table(widths, largeTable);
    }

    public Table table(Values columnWidths, boolean largeTable) {
        float[] widths = new float[columnWidths.size()];
        for (int i = 0; i < columnWidths.size(); i++) {
            widths[i] = columnWidths.getFloat(i);
        }
        return table(widths, largeTable);
    }

    public Table table(int[] columnWidths, boolean largeTable) {
        float[] widths = new float[columnWidths.length];
        for (int i = 0; i < columnWidths.length; i++) {
            widths[i] = (float)columnWidths[i];
        }
        return table(widths, largeTable);
    }

    public Table table(double[] columnWidths, boolean largeTable) {
        float[] widths = new float[columnWidths.length];
        for (int i = 0; i < columnWidths.length; i++) {
            widths[i] = (float)columnWidths[i];
        }
        return table(widths, largeTable);
    }

    public Table table(float[] columnWidths, boolean largeTable) {
        return new Table(columnWidths, largeTable);
    }

    public Table table(java.util.List<?> columnWidths) {
        float[] widths = new float[columnWidths.size()];
        for (int i = 0; i < columnWidths.size(); i++) {
            widths[i] = Float.valueOf(columnWidths.get(i).toString()).floatValue();
        }
        return table(widths);
    }

    public Table table(Values columnWidths) {
        float[] widths = new float[columnWidths.size()];
        for (int i = 0; i < columnWidths.size(); i++) {
            widths[i] = columnWidths.getFloat(i);
        }
        return table(widths);
    }

    public Table table(int[] columnWidths) {
        float[] widths = new float[columnWidths.length];
        for (int i = 0; i < columnWidths.length; i++) {
            widths[i] = (float)columnWidths[i];
        }
        return table(widths);
    }

    public Table table(double[] columnWidths) {
        float[] widths = new float[columnWidths.length];
        for (int i = 0; i < columnWidths.length; i++) {
            widths[i] = (float)columnWidths[i];
        }
        return table(widths);
    }

    public Table table(float[] columnWidths) {
        return new Table(columnWidths);
    }

    @MethodDoc(
            description = "Creates a new table cell.",
            returnDescription = "Returns the created cell."
    )
    public Cell cell() {
        return new Cell();
    }

    @MethodDoc(
            description = "Creates a new table cell with rowspan or colspan.",
            parameters = {
                    @ParameterDoc(name = "rowspan", description = "Number of spanned rows."),
                    @ParameterDoc(name = "colspan", description = "Number of spanned columns.")
            },
            returnDescription = "Returns the created cell."
    )
    public Cell cell(int rowspan, int colspan) {
        return new Cell(rowspan, colspan);
    }

    @MethodDoc(
            description = "Creates a border type.",
            parameters = @ParameterDoc(name = "border", description = "Border type."),
            returnDescription = "Returns a border of the specified type."
    )
    public Border border(String border) {
        return border(border, ColorConstants.BLACK, 1, 1);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a black border with the specified type and width."
    )
    public Border border(String border, int width) {
        return border(border, (float)width);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a black border with the specified type and width."
    )
    public Border border(String border, double width) {
        return border(border, (float)width);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a black border with the specified type and width."
    )
    public Border border(String border, float width) {
        return border(border, ColorConstants.BLACK, width, 1);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, int width, int opacity) {
        return border(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, int width, double opacity) {
        return border(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, int width, float opacity) {
        return border(border, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, double width, double opacity) {
        return border(border, (float)width, (float)opacity);
    }

    public Border border(String border, double width, int opacity) {
        return border(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, double width, float opacity) {
        return border(border, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, float width, int opacity) {
        return border(border, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, float width, double opacity) {
        return border(border, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black border with the specified type, width and opacity."
    )
    public Border border(String border, float width, float opacity) {
        return border(border, ColorConstants.BLACK, width, opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, int width) {
        return border(border, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, double width) {
        return border(border, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, float width) {
        return border(border, color, width, 1);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, int width, int opacity) {
        return border(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, int width, double opacity) {
        return border(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, int width, float opacity) {
        return border(border, color, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, double width, double opacity) {
        return border(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, double width, int opacity) {
        return border(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, double width, float opacity) {
        return border(border, color, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a border with the specified type, color, width and opacity."
    )
    public Border border(String border, Color color, float width, int opacity) {
        return border(border, color, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a border with the specified type, width and color."
    )
    public Border border(String border, Color color, float width, double opacity) {
        return border(border, color, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a customized border with the specified border type, color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns the created customized border."
    )
    public Border border(String border, Color color, float width, float opacity) {
        try {
            if (border.replace("-", "").replace("_", "").equalsIgnoreCase("noborder")) {
                return null;
            }
            border = border.toLowerCase().replace('-', '_');
            Border.class.getDeclaredField(border.toUpperCase()).get(Border.class);
            String[] borderNameParts = border.split("_");
            String className = "";
            for (String borderName : borderNameParts) {
                className += borderName.substring(0, 1).toUpperCase()
                        + borderName.substring(1).toLowerCase();
            }
            return (Border)Class.forName("com.itextpdf.layout.borders."+ className +"Border")
                    .getConstructor(Color.class, Float.TYPE, Float.TYPE)
                    .newInstance(color, width, opacity);
        } catch (NoSuchFieldException | IllegalAccessException | ClassNotFoundException
                | NoSuchMethodException | InstantiationException | InvocationTargetException e) {
            return null;
        }
    }

    public Border3D border3D(String border) {
        return border3D(border, ColorConstants.BLACK, 1, 1);
    }

    @MethodDoc(
            description = "Creates a 3D border type.",
            parameters = @ParameterDoc(name = "border", description = "Border type."),
            returnDescription = "Returns a black 3D border of the specified type."
    )
    public Border3D border3D(String border, int width) {
        return border3D(border, (float)width);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a black 3D border with the specified type and width."
    )
    public Border3D border3D(String border, double width) {
        return border3D(border, (float)width);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a black 3D border with the specified type and width."
    )
    public Border3D border3D(String border, float width) {
        return border3D(border, ColorConstants.BLACK, width, 1);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, int width, int opacity) {
        return border3D(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, int width, double opacity) {
        return border3D(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, int width, float opacity) {
        return border3D(border, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, double width, double opacity) {
        return border3D(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, double width, int opacity) {
        return border3D(border, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, double width, float opacity) {
        return border3D(border, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, float width, int opacity) {
        return border3D(border, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, float width, double opacity) {
        return border3D(border, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a black 3D border with the specified type, width and opacity."
    )
    public Border3D border3D(String border, float width, float opacity) {
        return border3D(border, ColorConstants.BLACK, width, opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, int width) {
        return border3D(border, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, double width) {
        return border3D(border, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, float width) {
        return border3D(border, color, width, 1);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a 3D border with the specified type, color, width and opacity."
    )
    public Border3D border3D(String border, Color color, int width, int opacity) {
        return border3D(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, int width, double opacity) {
        return border3D(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, int width, float opacity) {
        return border3D(border, color, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, double width, double opacity) {
        return border3D(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, double width, int opacity) {
        return border3D(border, color, (float)width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, double width, float opacity) {
        return border3D(border, color, (float)width, opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns a 3D border with the specified type, color, width and opacity."
    )
    public Border3D border3D(String border, Color color, float width, int opacity) {
        return border3D(border, color, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a 3D border type with the specified color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width.")
            },
            returnDescription = "Returns a 3D border with the specified type, color and width."
    )
    public Border3D border3D(String border, Color color, float width, double opacity) {
        return border3D(border, color, width, (float)opacity);
    }

    @MethodDoc(
            description = "Creates a customized 3D border with the specified border type, color, width and opacity.",
            parameters = {
                    @ParameterDoc(name = "border", description = "Border type."),
                    @ParameterDoc(name = "color", description = "Border color."),
                    @ParameterDoc(name = "width", description = "Border width."),
                    @ParameterDoc(name = "opacity", description = "Border opacity.")
            },
            returnDescription = "Returns the created customized 3D border."
    )
    public Border3D border3D(String border, Color color, float width, float opacity) {
        try {
            if (border.replace("-", "").replace("_", "").equalsIgnoreCase("noborder")) {
                return null;
            }
            border = border.toLowerCase().replace('-', '_');
            Border.class.getDeclaredField("_3D_"+ border.toUpperCase()).get(Border.class);
            String[] borderNameParts = border.split("_");
            String className = "";
            for (String borderName : borderNameParts) {
                className += borderName.substring(0, 1).toUpperCase()
                        + borderName.substring(1).toLowerCase();
            }
            return (Border3D)Class.forName("com.itextpdf.layout.borders."+ className +"Border")
                    .getConstructor(Color.class, Float.TYPE, Float.TYPE)
                    .newInstance(color, width, opacity);
        } catch (NoSuchFieldException | IllegalAccessException | ClassNotFoundException
                | NoSuchMethodException | InstantiationException | InvocationTargetException e) {
            return null;
        }
    }

    @MethodDoc(
            description = "Creates a line type with the specified color and width.",
            parameters = {
                    @ParameterDoc(name = "line", description = "Line type."),
                    @ParameterDoc(name = "color", description = "Line color."),
                    @ParameterDoc(name = "width", description = "Line width.")
            },
            returnDescription = "Returns the line with the specified type, color and width."
    )
    public ILineDrawer line(String type, Color color, int width) {
        return line(type, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a line with the specified type, color and width.",
            parameters = {
                    @ParameterDoc(name = "type", description = "Line type."),
                    @ParameterDoc(name = "color", description = "Line color."),
                    @ParameterDoc(name = "width", description = "Line width.")
            },
            returnDescription = "Returns the created customized line."
    )
    public ILineDrawer line(String type, Color color, double width) {
        return line(type, color, (float)width);
    }

    @MethodDoc(
            description = "Creates a customized line with the specified type, color and width.",
            parameters = {
                    @ParameterDoc(name = "type", description = "Line type."),
                    @ParameterDoc(name = "color", description = "Line color."),
                    @ParameterDoc(name = "width", description = "Line width.")
            },
            returnDescription = "Returns the created customized line."
    )
    public ILineDrawer line(String type, Color color, float width) {
        ILineDrawer line = null;
        if (type.equalsIgnoreCase("solid")) {
            line = new SolidLine();
        } else if (type.equalsIgnoreCase("dotted")) {
            line = new DottedLine();
        } else if (type.equalsIgnoreCase("dashed")) {
            line = new DashedLine();
        }
        line.setColor(color);
        line.setLineWidth(width);
        return line;
    }

    @MethodDoc(
            description = "Creates a paragraph.",
            parameters = @ParameterDoc(name = "text", description = "Text that will be presented in the paragraph."),
            returnDescription = "The new paragraph object with the text."
    )
    public Paragraph paragraph(String text) {
        Paragraph paragraph = new Paragraph(text);
        return paragraph;
    }

    @MethodDoc(
            description = "Creates a paragraph.",
            parameters = @ParameterDoc(
                    name = "text",
                    description = "Text object that will be used as content in the paragraph."
            ),
            returnDescription = "The new paragraph object with the text object added as content."
    )
    public Paragraph paragraph(Text text) {
        Paragraph paragraph = new Paragraph(text);
        return paragraph;
    }

    public Paragraph paragraph() {
        Paragraph paragraph = new Paragraph();
        return paragraph;
    }

    @MethodDoc(
            description = "Calculates the area of a paragraph, allows you to obtain the height and width that the paragraph text will occupy in the PDF.",
            parameters = @ParameterDoc(
                    name = "paragraph",
                    description = "The paragraph object whose area will be calculated."
            ),
            returnDescription = "A rectangle with the width and height that the paragraph text dimensions occupy in the PDF."
    )
    public Rectangle paragraphArea(Paragraph paragraph) {
        float max = Math.max(getPdfDocument().getFirstPage().getPageSize().getWidth(), getPdfDocument().getFirstPage().getPageSize().getHeight()) * 5;
        IRenderer paragraphRenderer = paragraph.createRendererSubTree();
        LayoutResult result = paragraphRenderer.setParent(document.getRenderer()).
                layout(new LayoutContext(new LayoutArea(1, new Rectangle(max, max))));
        return result.getOccupiedArea().getBBox();
    }

    @MethodDoc(
            description = "String is a sequence of characters, that is, it is a text, this method obtains a native string object for PDF.",
            parameters = {
                    @ParameterDoc(
                            name = "text",
                            description = "The string that will be used in the new PDF native string."
                    ),
                    @ParameterDoc(name = "encoding", description = "Name of the encoding type for the text.")
            },
            returnDescription = "The new native string for PDF."
    )
    public PdfString string(String text, String encoding) {
        return new PdfString(text, encoding);
    }

    public PdfString string(String text) {
        return new PdfString(text);
    }

    @MethodDoc(
            description = "String is a sequence of characters, that is, it is a text, this method obtains a native string object for PDF from an array of bytes.",
            parameters = @ParameterDoc(
                    name = "text",
                    description = "The text bytes that will be used in the new native PDF string."
            ),
            returnDescription = "The new native string for PDF."
    )
    public PdfString string(byte[] text) {
        return new PdfString(text);
    }

    @MethodDoc(
            description = "Creates new text with the inserted content.",
            parameters = @ParameterDoc(name = "content", description = "Content to be created."),
            returnDescription = "Returns the text content."
    )
    public Text text(String content) {
        Text text = new Text(content);
        return text;
    }

    public DeviceGray colorGray(int value) {
        return colorGray((float)value);
    }

    public DeviceGray colorGray(double value) {
        return colorGray((float)value);
    }

    public DeviceGray colorGray(float value) {
        return new DeviceGray(value);
    }

    public DeviceRgb colorRGB(int red, int green, int blue) {
        return colorRGB((float)red, (float)green, (float)blue);
    }

    public DeviceRgb colorRGB(double red, double green, double blue) {
        return colorRGB((float)red, (float)green, (float)blue);
    }

    public DeviceRgb colorRGB(float red, float green, float blue) {
        return new DeviceRgb(red, green, blue);
    }

    public DeviceCmyk colorCMYK(int cyan, int magenta, int yellow, int black) {
        return colorCMYK((float)cyan, (float)magenta, (float)yellow, (float)black);
    }

    public DeviceCmyk colorCMYK(double cyan, double magenta, double yellow, double black) {
        return colorCMYK((float)cyan, (float)magenta, (float)yellow, (float)black);
    }

    public DeviceCmyk colorCMYK(float cyan, float magenta, float yellow, float black) {
        return new DeviceCmyk(cyan, magenta, yellow, black);
    }

    public Color color(String color) {
        if (color.startsWith("#")) {
            return WebColors.getRGBColor(color);
        } else {
            try {
                color = color.replace("-", "_");
                return (Color)ColorConstants.class.getDeclaredField(color.toUpperCase()).get(ColorConstants.class);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                return null;
            }
        }
    }

    public Image image(Storage storage) throws MalformedURLException {
        Image image = new Image(
                ImageDataFactory.create(
                        FileSystemPath.absoluteFromStorage(getProteu(), storage)
                )
        );
        return image;
    }

    public Image image(File file) throws MalformedURLException {
        Image image = new Image(
                ImageDataFactory.create(
                        file.getFullPath()
                )
        );
        return image;
    }

    @MethodDoc(
            description = "Creates a font.",
            parameters = @ParameterDoc(name = "storage", description = "Storage path."),
            returnDescription = "Returns the created font."
    )
    public PdfFont font(String font) throws IOException {
        if (font.equalsIgnoreCase("helvetica")) {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA);
        } else if (font.equalsIgnoreCase("helvetica-bold")) {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        } else if (font.equalsIgnoreCase("helvetica-boldoblique")) {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLDOBLIQUE);
        } else if (font.equalsIgnoreCase("helvetica-oblique")) {
            return PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);
        } else {
            return null;
        }
    }

    @MethodDoc(
            description = "Creates a font.",
            parameters = @ParameterDoc(name = "storage", description = "Storage path."),
            returnDescription = "Returns the created font."
    )
    public PdfFont font(Storage storage) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                FileSystemPath.absoluteFromStorage(getProteu(), storage)
        );
        return font;
    }

    public PdfFont font(File file) throws IOException {
        PdfFont font = PdfFontFactory.createFont(file.getFullPath());
        return font;
    }

    @MethodDoc(
            description = "Creates a font.",
            parameters = {
                    @ParameterDoc(name = "storage", description = "Storage path."),
                    @ParameterDoc(name = "encoding", description = "Font encoding.")
            },
            returnDescription = "Returns the created font."
    )
    public PdfFont font(Storage storage, String encoding) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                FileSystemPath.absoluteFromStorage(getProteu(), storage),
                encoding
        );
        return font;
    }

    public PdfFont font(File file, String encoding) throws IOException {
        PdfFont font = PdfFontFactory.createFont(file.getFullPath(), encoding);
        return font;
    }

    @MethodDoc(
            description = "Creates a font.",
            parameters = {
                    @ParameterDoc(name = "storage", description = "Storage path."),
                    @ParameterDoc(name = "encoding", description = "Font encoding.")
            },
            returnDescription = "Returns the created font."
    )
    public PdfFont font(Storage storage, boolean embedded) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                FileSystemPath.absoluteFromStorage(getProteu(), storage),
                "",
                embedded ? EmbeddingStrategy.FORCE_EMBEDDED : EmbeddingStrategy.PREFER_EMBEDDED
        );
        return font;
    }

    public PdfFont font(File file, boolean embedded) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                file.getFullPath(), 
                "", 
                embedded ? EmbeddingStrategy.FORCE_EMBEDDED : EmbeddingStrategy.PREFER_EMBEDDED
        );
        return font;
    }

    @MethodDoc(
            description = "Creates a font.",
            parameters = {
                    @ParameterDoc(name = "storage", description = "Storage path."),
                    @ParameterDoc(name = "encoding", description = "Font encoding.")
            },
            returnDescription = "Returns the created font."
    )
    public PdfFont font(Storage storage, String encoding, boolean embedded) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                FileSystemPath.absoluteFromStorage(getProteu(), storage),
                encoding,
                embedded ? EmbeddingStrategy.FORCE_EMBEDDED : EmbeddingStrategy.PREFER_EMBEDDED
        );
        return font;
    }

    public PdfFont font(File file, String encoding, boolean embedded) throws IOException {
        PdfFont font = PdfFontFactory.createFont(
                file.getFullPath(),
                encoding,
                embedded ? EmbeddingStrategy.FORCE_EMBEDDED : EmbeddingStrategy.PREFER_EMBEDDED
        );
        return font;
    }

    @MethodDoc(
            description = "Creates a new style that is useful for reusing styling.",
            returnDescription = "Returns a new style for PDF."
    )
    public Style style() {
        Style style = new Style();
        return style;
    }

    @MethodDoc(
            description = "Creates the text alignment type.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Name of the alignment type, supports:"+
                            "<ul>"+
                            "<li>left</li>"+
                            "<li>center</li>"+
                            "<li>right</li>"+
                            "<li>justified</li>"+
                            "<li>justified-all</li>"+
                            "</ul>"
            ),
            returnDescription = "Returns the alignment type for text."
    )
    public TextAlignment textAlignment(String key) {
        try {
            key = key.toUpperCase().replace('-', '_');
            return (TextAlignment)TextAlignment.class.getDeclaredField(key).get(TextAlignment.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    @MethodDoc(
            description = "Creates the horizontal alignment type.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Name of the alignment type, supports:"+
                            "<ul>"+
                            "<li>left</li>"+
                            "<li>center</li>"+
                            "<li>right</li>"+
                            "</ul>"
            ),
            returnDescription = "Returns the horizontal alignment type."
    )
    public HorizontalAlignment horizontalAlignment(String key) {
        try {
            key = key.toUpperCase();
            return (HorizontalAlignment)HorizontalAlignment.class.getDeclaredField(key).get(HorizontalAlignment.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    @MethodDoc(
            description = "Creates the vertical alignment type.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Name of the alignment type, supports:"+
                            "<ul>"+
                            "<li>top</li>"+
                            "<li>middle</li>"+
                            "<li>bottom</li>"+
                            "</ul>"
            ),
            returnDescription = "Returns the vertical alignment type."
    )
    public VerticalAlignment verticalAlignment(String key) {
        try {
            key = key.toUpperCase();
            return (VerticalAlignment)VerticalAlignment.class.getDeclaredField(key).get(VerticalAlignment.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }
}
