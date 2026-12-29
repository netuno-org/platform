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

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.proteu.ProteuException;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.Buffer;
import org.netuno.tritao.hili.Hili;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.psamata.io.File;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * Output - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "out")
@LibraryDoc(
        title = "Out",
        introduction = "Resource for responding to HTTP requests."
)
public class Out extends ResourceBase {

    public int jsonIndentFactor = 0;
    public boolean jsonHTMLEscape = false;
    public List<OutputStream> mirrors = null;

    public Out(Proteu proteu, Hili hili) {
        super(proteu, hili);
        mirrors = getProteu().getOutput().getMirrors();
    }

    @MethodDoc(
            description = "Starts a new instance of output.",
            returnDescription = "The new instance of the Output feature."
    )
    public Out init() {
        return new Out(getProteu(), getHili());
    }

    @MethodDoc(
            description = "Starts the output, the HTTP header (_header_) is sent."
    )
    public void start() {
        getProteu().start();
    }

    @MethodDoc(
            description = "Checks whether the response to the HTTP request has already started.",
            returnDescription = "The HTTP request response has started and the header has already been sent."
    )
    public boolean started() {
        return getProteu().isStarted();
    }

    public boolean isStarted() {
        return getProteu().isStarted();
    }

    @MethodDoc(
            description = "Sends what is pending accumulated in the buffer."
    )
    public void flush() throws IOException {
        if (!isStarted()) {
            getProteu().start();
        }
        getProteu().getOutput().flush();
    }
    
    @MethodDoc(
            description = "Closes the sending of HTTP response data."
    )
    public Out close() {
        getProteu().close();
        return this;
    }

    @MethodDoc(
            description = "Checks whether the response to the HTTP request has already been closed.",
            returnDescription = "The response to the HTTP request has been closed."
    )
    public boolean closed() {
        return getProteu().isClosed();
    }

    public boolean isClosed() {
        return getProteu().isClosed();
    }

    @MethodDoc(
            description = "Gets the output replicas.",
            returnDescription = "List of replicas."
    )
    public List<OutputStream> mirrors() {
        return mirrors;
    }

    public List<OutputStream> getMirrors() {
        return mirrors;
    }
    
    @MethodDoc(
            description = "Provides the original output stream.",
            returnDescription = "The original output stream."
    )
    public OutputStream output() {
        return getProteu().getOutput();
    }

    @MethodDoc(
            description = "Sends a line break.",
            returnDescription = "Current data output."
    )
    public Out println() throws IOException {
        getProteu().getOutput().println();
        return this;
    }

    @MethodDoc(
            description = "Sends the text content with a line break.",
            parameters = @ParameterDoc(name = "text", description = "Content that will be sent with the line break."),
            returnDescription = "Current data output."
    )
    public Out println(String line) throws IOException {
        getProteu().getOutput().println(line);
        return this;
    }

    public Out println(String line, String charset) throws IOException {
        getProteu().getOutput().println(line, charset);
        return this;
    }

    public Out println(String line, Charset charset) throws IOException {
        getProteu().getOutput().println(line, charset);
        return this;
    }

    @MethodDoc(
            description = "Sends the number with a line break.",
            parameters = @ParameterDoc(name = "number", description = "Number that will be sent with the line break."),
            returnDescription = "Current data output."
    )
    public Out println(byte i) throws IOException {
        getProteu().getOutput().println(i);
        return this;
    }

    public Out println(short s) throws IOException {
        getProteu().getOutput().println(s);
        return this;
    }

    public Out println(int i) throws IOException {
        getProteu().getOutput().println(i);
        return this;
    }

    public Out println(long l) throws IOException {
        getProteu().getOutput().println(l);
        return this;
    }

    public Out println(float f) throws IOException {
        getProteu().getOutput().println(f);
        return this;
    }

    public Out println(double d) throws IOException {
        getProteu().getOutput().println(d);
        return this;
    }

    @MethodDoc(
            description = "Sends the boolean result with a line break.",
            parameters = @ParameterDoc(name = "bool", description = "Boolean value that will be sent with the line break."),
            returnDescription = "Current data output."
    )
    public Out println(boolean b) throws IOException {
        getProteu().getOutput().println(b);
        return this;
    }

    @MethodDoc(
            description = "Sends the character with a line break.",
            parameters = @ParameterDoc(
                    name = "character",
                    description = "Character that will be sent with the line break."
            ),
            returnDescription = "Current data output."
    )
    public Out println(char c) throws IOException {
        getProteu().getOutput().println(c);
        return this;
    }

    @MethodDoc(
            description = "Converts the object to text and sends it with a line break.",
            parameters = @ParameterDoc(
                    name = "obj",
                    description = "Object that will be converted to text and sent with the line break."
            ),
            returnDescription = "Current data output."
    )
    public Out println(Object line) throws IOException {
        getProteu().getOutput().println(line.toString());
        return this;
    }

    public Out printlnAndClose(String line) throws IOException {
        getProteu().getOutput().printlnAndClose(line);
        return this;
    }

    public Out printlnAndClose(String line, String charset) throws IOException {
        getProteu().getOutput().printlnAndClose(line, charset);
        return this;
    }

    public Out printlnAndClose(String line, Charset charset) throws IOException {
        getProteu().getOutput().printlnAndClose(line, charset);
        return this;
    }

    public Out printlnAndClose(byte v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(short v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(int v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(long v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(float v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(double v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(char v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(boolean v) throws IOException {
        getProteu().getOutput().printlnAndClose(v);
        return this;
    }

    public Out printlnAndClose(Object line) throws IOException {
        getProteu().getOutput().printlnAndClose(line.toString());
        return this;
    }

    @MethodDoc(
            description = "Sends the text content.",
            parameters = @ParameterDoc(name = "text", description = "Content that will be sent."),
            returnDescription = "Current data output."
    )
    public Out print(String text) throws IOException {
        getProteu().getOutput().print(text);
        return this;
    }

    public Out print(String text, String charset) throws IOException {
        getProteu().getOutput().print(text, charset);
        return this;
    }

    public Out print(String text, Charset charset) throws IOException {
        getProteu().getOutput().print(text, charset);
        return this;
    }

    @MethodDoc(
            description = "Sends the number.",
            parameters = @ParameterDoc(name = "number", description = "Number that will be sent."),
            returnDescription = "Current data output."
    )
    public Out print(byte i) throws IOException {
        getProteu().getOutput().print(i);
        return this;
    }

    public Out print(int i) throws IOException {
        getProteu().getOutput().print(i);
        return this;
    }

    public Out print(short s) throws IOException {
        getProteu().getOutput().print(s);
        return this;
    }

    public Out print(long l) throws IOException {
        getProteu().getOutput().print(l);
        return this;
    }

    public Out print(float f) throws IOException {
        getProteu().getOutput().print(f);
        return this;
    }

    public Out print(double d) throws IOException {
        getProteu().getOutput().print(d);
        return this;
    }

    @MethodDoc(
            description = "Sends the boolean result.",
            parameters = @ParameterDoc(name = "bool", description = "Boolean value that will be sent."),
            returnDescription = "Current data output."
    )
    public Out print(boolean b) throws IOException {
        getProteu().getOutput().print(b);
        return this;
    }

    @MethodDoc(
            description = "Sends the character.",
            parameters = @ParameterDoc(name = "character", description = "Character that will be sent."),
            returnDescription = "Current data output."
    )
    public Out print(char c) throws IOException {
        getProteu().getOutput().print(c);
        return this;
    }

    @MethodDoc(
            description = "Converts the object to text and sends it.",
            parameters = @ParameterDoc(name = "obj", description = "Object that will be converted to text and sent."),
            returnDescription = "Current data output."
    )
    public Out print(Object text) throws IOException {
        getProteu().getOutput().print(text.toString());
        return this;
    }

    public Out printAndClose(String text) throws IOException {
        getProteu().getOutput().printAndClose(text);
        return this;
    }

    public Out printAndClose(String text, String charset) throws IOException {
        getProteu().getOutput().printAndClose(text, charset);
        return this;
    }

    public Out printAndClose(String text, Charset charset) throws IOException {
        getProteu().getOutput().printAndClose(text, charset);
        return this;
    }

    public Out printAndClose(byte v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(short v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(int v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(long v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(float v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(double v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(char v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(boolean v) throws IOException {
        getProteu().getOutput().printAndClose(v);
        return this;
    }

    public Out printAndClose(Object text) throws IOException {
        getProteu().getOutput().printAndClose(text.toString());
        return this;
    }

    public Out printf(final String format, final Object... objects) throws IOException {
        getProteu().getOutput().printf(format, objects);
        return this;
    }

    public Out printf(final String format, final String charset, final Object... objects) throws IOException {
        getProteu().getOutput().printf(format, charset, objects);
        return this;
    }

    public Out printf(final String format, final Charset charset, final Object... objects) throws IOException {
        getProteu().getOutput().printf(format, charset, objects);
        return this;
    }

    @MethodDoc(
            description = "Writes a single byte to the body of the HTTP response.\n" +
                    "\n" +
                    "Internally, this method delegates the operation to the output stream managed by Proteu, which can perform status checks, start the stream if necessary, and replicate the output to additional streams (mirrors), as well as keeping track of the total number of bytes written.\n" +
                    "\n" +
                    "It is useful for manually constructing responses byte by byte or for custom write streams.",
            parameters = @ParameterDoc(
                    name = "int",
                    description = "The byte to be written, represented as an integer value (only the least significant 8 bits are used)."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out write(int b) throws IOException {
        getProteu().getOutput().write(b);
        return this;
    }

    @MethodDoc(
            description = "Writes a single byte to the HTTP response stream.\n" +
                    "\n" +
                    "This method is ideal for direct binary output, such as raw data or file contents. " +
                    "Internally, it delegates the call to writeByte(int b) of the Proteu instance's OutputStream, which manages the main output stream and its mirrors (if configured).",
            parameters = @ParameterDoc(
                    name = "int",
                    description = "The value to be written as a byte. Only the least significant 8 bits are considered (equivalent to b & 0xFF)."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeByte(int b) throws IOException {
        getProteu().getOutput().writeByte(b);
        return this;
    }

    @MethodDoc(
            description = "Writes an integer value (32 bits) to the HTTP response stream as four bytes in big-endian order (from the most significant byte to the least significant byte).\n" +
                    "\n" +
                    "This method is useful for generating structured binary outputs, such as file headers, binary communication with clients, or custom protocols.\n" +
                    "\n" +
                    "Internally, each byte of the integer is extracted with bit shifts and sent individually to the main OutputStream and its mirrors, if any.",
            parameters = @ParameterDoc(
                    name = "int",
                    description = "The entire value to be written. It will be broken into four bytes and written sequentially to the stream."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeInt(int i) throws IOException {
        getProteu().getOutput().writeInt(i);
        return this;
    }

    @MethodDoc(
            description = "Writes a short value (16 bits) to the binary output.\n" +
                    "The value is converted to a sequence of 2 bytes in big-endian format (most significant byte first), which ensures compatibility with binary protocols and file formats.",
            parameters = @ParameterDoc(name = "boolean", description = "The short value that will be written."),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeShort(short s) throws IOException {
        getProteu().getOutput().writeShort(s);
        return this;
    }

    @MethodDoc(
            description = "Writes a long value (64 bits) to the binary output.\n" +
                    "The value is converted to a sequence of 8 bytes in big-endian format (most significant byte first), which ensures compatibility with most binary protocols and file formats.",
            parameters = @ParameterDoc(
                    name = "long",
                    description = "The numerical value that will be recorded in the binary output."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeLong(long l) throws IOException {
        getProteu().getOutput().writeLong(l);
        return this;
    }

    @MethodDoc(
            description = "Writes a floating point value (32 bits, floating point) to the binary output.\n" +
                    "The value is converted to its 4-byte binary representation according to the IEEE 754 standard and then written to the stream in big-endian order.",
            parameters = @ParameterDoc(
                    name = "float",
                    description = "The floating point number that will be written to the binary output."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeFloat(float f) throws IOException {
        getProteu().getOutput().writeFloat(f);
        return this;
    }

    @MethodDoc(
            description = "Writes a double value (64 bits, floating point) to the binary output.\n" +
                    "The number is converted to its 8-byte binary representation according to the IEEE 754 standard and written to the output stream in big-endian order.",
            parameters = @ParameterDoc(
                    name = "double",
                    description = "The floating point value that will be written to the binary output."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeDouble(double d) throws IOException {
        getProteu().getOutput().writeDouble(d);
        return this;
    }

    @MethodDoc(
            description = "Writes a Boolean value to the binary output.\n" +
                    "The value true is represented as 1 (byte) and false as 0, and is written directly to the output stream.",
            parameters = @ParameterDoc(
                    name = "boolean",
                    description = "The value to be written to the binary output (true or false)."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeBoolean(boolean b) throws IOException {
        getProteu().getOutput().writeBoolean(b);
        return this;
    }

    @MethodDoc(
            description = "Writes a Unicode character (UTF-16) as two bytes in the binary output.\n" +
                    "\n" +
                    "The character is divided into two 8-bit parts: the most significant byte and the least significant byte. Both are written to the output in big-endian order (most significant bits first).",
            parameters = @ParameterDoc(name = "char", description = "Character to be written to the binary output."),
            returnDescription = "Returns the Out object itself"
    )
    public Out writeChar(char c) throws IOException {
        getProteu().getOutput().writeChar(c);
        return this;
    }

    @MethodDoc(
            description = "Writes all bytes of an array directly to binary output.\n" +
                    "\n" +
                    "The method delegates writing to the output stream associated with Proteu, ensuring that all bytes are transferred in the order of the array. It also propagates writing to mirror streams, if present.",
            parameters = @ParameterDoc(name = "bytes", description = "Array of bytes to be written."),
            returnDescription = "Returns the Out object itself"
    )
    public Out write(byte[] bytes) throws IOException {
        getProteu().getOutput().write(bytes);
        return this;
    }

    @MethodDoc(
            description = "Writes a specific sequence of bytes from an array to binary output.\n" +
                    "\n" +
                    "This method allows you to write only a portion of the array, starting from a given index (off) and writing up to a defined length (len). The operation also propagates to mirror streams, if they exist.",
            parameters = {
                    @ParameterDoc(
                            name = "bytes",
                            description = "Array of bytes from which the data will be extracted."
                    ),
                    @ParameterDoc(name = "off", description = "Initial position in the array."),
                    @ParameterDoc(name = "len", description = "Number of bytes to be written.")
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out write(byte[] bytes, int off, int len) throws IOException {
        getProteu().getOutput().write(bytes, off, len);
        return this;
    }

    @MethodDoc(
            description = "Copies all content from a Storage resource to the current output, without skipping bytes at the beginning and without a size limit.\n" +
                    "\n" +
                    "This method is a simplified way of calling copy(Storage storage, long skip, long size) with the skip and size parameters set to -1, indicating that there is no initial skip and all content should be copied.",
            parameters = @ParameterDoc(
                    name = "storage",
                    description = "The storage resource representing the file to be copied."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(Storage storage) throws IOException {
        return copy(storage, -1, -1);
    }

    @MethodDoc(
            description = "Copies data from a Storage resource to the current output, starting reading after skipping a specified number of bytes (skip).\n" +
                    "\n" +
                    "This method is a convenient way to call copy(Storage storage, long skip, long size) with size set to -1, i.e., no size limit — copying all remaining content after skip.",
            parameters = {
                    @ParameterDoc(
                            name = "storage",
                            description = "The storage resource representing the file to be copied."
                    ),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to be skipped at the beginning of the file."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(Storage storage, long skip) throws IOException {
        return copy(storage, skip, -1);
    }

    @MethodDoc(
            description = "Copies a range of data from a storage resource to the response output (OutputStream).\n" +
                    "\n" +
                    "This method is a convenience that encapsulates opening the file's InputStream and delegates the operation to the copy(InputStream, long, long) method.",
            parameters = {
                    @ParameterDoc(
                            name = "storage",
                            description = "The storage resource representing the file to be copied."
                    ),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to be skipped at the beginning of the file."
                    ),
                    @ParameterDoc(
                            name = "size",
                            description = "Maximum number of bytes to copy after skipping."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(Storage storage, long skip, long size) throws IOException {
        if (storage.isFile()) {
            return copy(storage.file().getInputStream(), skip, size);
        }
        throw new ResourceException("out.copy("+ storage.file().fullPath() +"):\nThe path is not a file.");
    }

    @MethodDoc(
            description = "Copies all content from a file to the response output (OutputStream).\n" +
                    "\n" +
                    "This method is a convenience that encapsulates the creation of an InputStream from a File, and delegates the copy operation to the copy(InputStream in) method.",
            parameters = @ParameterDoc(name = "file", description = "The file from which the data will be copied."),
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(File file) throws IOException {
        return copy(file.getInputStream());
    }

    @MethodDoc(
            description = "Copies data from a file to the response output (OutputStream), skipping an initial number of bytes.\n" +
                    "\n" +
                    "This method is a convenience that abstracts the creation of an InputStream from a File and delegates the logic to the copy(InputStream in, long skip) method.",
            parameters = {
                    @ParameterDoc(name = "file", description = "The file from which the data will be copied."),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to be skipped at the beginning of the file."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(File file, long skip) throws IOException {
        return copy(file.getInputStream(), skip);
    }

    @MethodDoc(
            description = "Copies a range of data from a file to the output (OutputStream) of the Proteu instance.\n" +
                    "\n" +
                    "This method is a convenience that encapsulates opening the InputStream of the file and delegates the operation to the copy(InputStream, long, long) method.",
            parameters = {
                    @ParameterDoc(name = "file", description = "The file from which the data will be copied."),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to be skipped at the beginning of the file."
                    ),
                    @ParameterDoc(
                            name = "size",
                            description = "Number of bytes to be copied after the skip. If size is negative (< 0), all remaining content will be copied."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(File file, long skip, long size) throws IOException {
        return copy(file.getInputStream(), skip, size);
    }

    @MethodDoc(
            description = "Copies all data from an InputStream to Proteu's standard output (OutputStream), starting from the beginning of the input stream.\n" +
                    "\n" +
                    "It is a straightforward utility method, ideal for complete transfers of binary content (such as files, images, etc.), without the need to manipulate positions or limits.",
            parameters = @ParameterDoc(
                    name = "in",
                    description = "Input stream from which data will be read and transferred to the output."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(InputStream in) throws IOException {
        new Buffer().copy(in, getProteu().getOutput());
        return this;
    }

    @MethodDoc(
            description = "Copies data from an InputStream to the current output (Proteu OutputStream), optionally skipping the first bytes specified by skip.\n" +
                    "\n" +
                    "This method is a simplified version of the copy method with limited size, useful for transferring entire data streams, starting from a specific position.",
            parameters = {
                    @ParameterDoc(name = "in", description = "The input stream from which data will be read."),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to skip before starting the copy. Use 0 to start from the beginning."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(InputStream in, long skip) throws IOException {
        new Buffer().copy(in, getProteu().getOutput(), skip);
        return this;
    }

    @MethodDoc(
            description = "Copies data from an InputStream to the current output (OutputStream associated with Out), with optional support for skipping bytes and limiting the total size copied.\n" +
                    "\n" +
                    "This method is useful for efficient transfers of binary streams, with precise control over the starting point and volume of data.",
            parameters = {
                    @ParameterDoc(
                            name = "in",
                            description = "The input stream from which the data will be read."
                    ),
                    @ParameterDoc(
                            name = "skip",
                            description = "Number of bytes to skip before starting the copy (use 0 to skip none)."
                    ),
                    @ParameterDoc(
                            name = "size",
                            description = "Maximum number of bytes to copy (use -1 to copy to the end of the stream)."
                    )
            },
            returnDescription = "Returns the Out object itself"
    )
    public Out copy(InputStream in, long skip, long size) throws IOException {
        new Buffer().copy(in, getProteu().getOutput(), skip, size);
        return this;
    }

    @MethodDoc(
            description = "The current value of the indentation factor used when generating the JSON response.\n"
                    + "This value controls the number of spaces used per indentation level in JSON.",
            returnDescription = "Returns the value of the JSON indentation factor."
    )
    public int jsonIndentFactor() {
        return this.jsonIndentFactor;
    }

    @MethodDoc(
            description = "Auxiliary method that returns the same value as jsonIndentFactor(), maintaining compatibility with JavaBeans-style naming conventions.",
            returnDescription = "Returns the value of the JSON indentation factor."
    )
    public int getJSONIndentFactor() {
        return jsonIndentFactor();
    }

    @MethodDoc(
            description = "Sets the indentation factor used when generating the JSON response.\n" +
                    "This value determines how many spaces will be used to indent each level of the JSON, making the output more readable for humans.",
            parameters = @ParameterDoc(name = "int", description = "Number of spaces used per indentation level."),
            returnDescription = "Returns the Out object itself"
    )
    public Out jsonIndentFactor(int jsonIndentFactor) {
        this.jsonIndentFactor = jsonIndentFactor;
        return this;
    }

    @MethodDoc(
            description = "Sets the indentation factor (spacing) used when generating pretty-printed JSON output.\n" +
                    "\n" +
                    "This method is a shortcut that internally delegates to jsonIndentFactor(int jsonIndentFactor), maintaining consistency with JavaBeans conventions (use of set as a prefix).",
            parameters = @ParameterDoc(
                    name = "jsonIdentFactor",
                    description = "An integer representing the number of spaces for each indentation level in formatted JSON.\n" +
                            "Example:\n" +
                            "\n" +
                            "0 or negative values → no indentation (compact JSON)\n" +
                            "2 → each indentation level will have 2 spaces\n" +
                            "4 → more readable indentation, with 4 spaces per level"
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out setJSONIndentFactor(int jsonIndentFactor) {
        return jsonIndentFactor(jsonIndentFactor);
    }

    @MethodDoc(
            description = "Checks the current status of the HTML character escape configuration in the JSON response.\n" +
                    "\n" +
                    "This configuration determines whether special HTML characters (such as &lt;, &gt;, &amp;, &bsol;') will be converted to HTML entities when generating JSON output.",
            returnDescription = "Returns true if HTML escaping is enabled, otherwise returns false."
    )
    public boolean jsonHTMLEscape() {
        return this.jsonHTMLEscape;
    }

    @MethodDoc(
            description = "Returns the current state of HTML escape configuration in the JSON response.\n" +
                    "\n" +
                    "This method is equivalent to jsonHTMLEscape() and is present to maintain consistency with JavaBeans-based naming conventions (use of get as a prefix).",
            returnDescription = "Returns true if HTML escaping is enabled, otherwise returns false."
    )
    public boolean getJSONHTMLEscape() {
        return jsonHTMLEscape();
    }

    @MethodDoc(
            description = "Defines whether special HTML characters should be escaped in the generated JSON response.\n" +
                    "\n" +
                    "When enabled (true), characters such as &lt; , &gt; , &amp; and &bsol; will be converted to their corresponding HTML entities ('&lt', '&gt', '&bsol', etc.), ensuring greater security when displaying JSON in HTML contexts.",
            parameters = @ParameterDoc(
                    name = "htmlEscape",
                    description = "true to escape HTML characters in JSON content. false to disable escaping."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out jsonHTMLEscape(boolean htmlEscape) {
        this.jsonHTMLEscape = htmlEscape;
        return this;
    }

    @MethodDoc(
            description = "Defines whether the generated JSON content should escape special HTML characters (such as &lt;, &gt;, &amp;, etc.).\n" +
                    "\n" +
                    "This method is an alias or helper method that delegates directly to jsonHTMLEscape(boolean htmlEscape), maintaining consistency with the JavaBeans naming convention (use of set as a prefix).",
            parameters = @ParameterDoc(
                    name = "htmlEscape",
                    description = "true to enable HTML escaping in JSON strings; false to keep the original characters."
            ),
            returnDescription = "Returns the Out object itself"
    )
    public Out setJSONHTMLEscape(boolean htmlEscape) {
        return jsonHTMLEscape(htmlEscape);
    }

    @MethodDoc(
            description = "Sends a response in JSON format to the client. This method sets the appropriate headers to ensure that the response is not cached and that the content is treated as valid JSON.",
            parameters = @ParameterDoc(
                    name = "String",
                    description = "Text in JSON format to be sent as a response. Must be a valid JSON string."
            ),
            returnDescription = "Returns the Out object itself"
    )

    public Out json(String json) throws IOException {
        getProteu().outputJSON(json);
        return this;
    }

    @MethodDoc(
            description = "Generates a formatted JSON response from an instance of the Values class.",
            parameters = @ParameterDoc(
                    name = "Values",
                    description = "Object containing the data that will be automatically converted to JSON."
            ),
            returnDescription = "Returns the Out object itself"
    )

    public Out json(Values json) throws IOException, ProteuException {
        getProteu().outputJSON(json, jsonHTMLEscape, jsonIndentFactor);
        return this;
    }

    @MethodDoc(
            description = "Generates a JSON response from a Map, using an instance of Values to structure the content",
            parameters = @ParameterDoc(
                    name = "Values",
                    description = "The data contained in the Map will be automatically converted to JSON."
            ),
            returnDescription = "Returns the Out object itself"
    )

    public Out json(Map json) throws IOException, ProteuException {
        getProteu().outputJSON(new Values(json), jsonHTMLEscape, jsonIndentFactor);
        return this;
    }

    @MethodDoc(
            description = "Generates a formatted JSON response from an array of objects. The content is automatically structured based on a list of objects of type Values.",
            parameters = @ParameterDoc(
                    name = "Values",
                    description = "Object of type Values that will be converted into text and sent as JSON."
            ),
            returnDescription = "Returns the Out object itself"
    )

    public Out json(List<Values> json) throws IOException, ProteuException {
        getProteu().outputJSON(json, jsonHTMLEscape, jsonIndentFactor);
        return this;
    }

    @MethodDoc(
            description = "Sends a response in JSON format to the client. This method sets the appropriate headers to ensure that the response is not cached and that the content is treated as valid JSON.",
            parameters = @ParameterDoc(
                    name = "Values",
                    description = "Object of type Values that will be converted into text and sent as JSON."
            ),
            returnDescription = "Returns the Out object itself"
    )

    public Out json(Object json) throws IOException {
        getProteu().outputJSON(json.toString());
        return this;
    }
}
