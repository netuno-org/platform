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

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.text.StringEscapeUtils;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.io.SafePath;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.netuno.psamata.io.File;

/**
 * Convert - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "convert")
@LibraryDoc(
        title = "Convert",
        introduction = "Application data type converter."
)
public class Convert extends ResourceBase {

    public Convert(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

	@MethodDoc(
         description = "Convert bytes to **hexadecimal** with lowercase letters.",
         parameters = @ParameterDoc(name = "bytes", description = "Bytes to be converted."),
         returnDescription = "Returns the received bytes in **hexadecimal** in lowercase."
	)
	public String toHex(byte[] bytes) {
		return Hex.encodeHexString(bytes);
	}

	@MethodDoc(
         description = "Convert bytes to **hexadecimal** with uppercase letters.",
         parameters = @ParameterDoc(name = "bytes", description = "Bytes to be converted."),
         returnDescription = "Returns the received bytes in **hexadecimal** in uppercase."
	)
	public String toHEX(byte[] bytes) {
		return Hex.encodeHexString(bytes, false);
	}

	@MethodDoc(
         description = "Converts the Base64 content to the original decoded byte array.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns decoded bytes that were in Base64."
	)
	public byte[] fromBase64AsBytes(byte[] content) {
		return Base64.getDecoder().decode(content);
	}

	public byte[] fromBase64AsBytes(String content) {
		return Base64.getDecoder().decode(content);
	}

	@MethodDoc(
         description = "Converts Base64 content to a decoded string.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns the decoded string that was in Base64."
	)
	public String fromBase64(byte[] content) {
		return new String(Base64.getDecoder().decode(content));
	}

	public String fromBase64(String content) {
		return new String(Base64.getDecoder().decode(content));
	}


	@MethodDoc(
         description = "Converts the content to a Base64 encoded string.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns the encoded string in Base64."
	)
	public byte[] toBase64AsBytes(byte[] content) {
		return Base64.getEncoder().encode(content);
	}

	@MethodDoc(
         description = "Convert the content into Base64 encoding.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns Base64 encoded bytes."
	)
	public byte[] toBase64AsBytes(String content) {
		return Base64.getEncoder().encode(content.getBytes());
	}

	@MethodDoc(
         description = "Converts the content to a Base64 encoded string.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns the encoded string in Base64."
	)
	public String toBase64(byte[] content) {
		return Base64.getEncoder().encodeToString(content);
	}
	@MethodDoc(
         description = "Converts the content to a Base64 encoded string.",
         parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
         returnDescription = "Returns the encoded string in Base64."
	)

	public String toBase64(String content) {
		return Base64.getEncoder().encodeToString(content.getBytes());
	}

	@MethodDoc(
         description = "Converts a byte array to text.",
         parameters = {
                 @ParameterDoc(name = "bytes", description = "Byte array."),
                 @ParameterDoc(name = "charset", description = "Character encoding code.")
         },
         returnDescription = "Returns the text obtained from the byte array."
	)
	public String textFromBytes(byte[] bytes, String charset) throws UnsupportedEncodingException {
		return new String(bytes, charset);
	}

	public String textFromBytes(byte[] bytes) {
		return new String(bytes);
	}

	@MethodDoc(
         description = "Converts a text to byte array.",
         parameters = {
                 @ParameterDoc(name = "text", description = "Text content."),
                 @ParameterDoc(name = "charset", description = "Character encoding code.")
         },
         returnDescription = "Returns the byte array obtained from text."
	)
	public byte[] bytesFromText(String text, String charset) throws UnsupportedEncodingException {
		return text.getBytes(charset);
	}

	public byte[] bytesFromText(String text) {
		return text.getBytes();
	}

    @MethodDoc(
            description = "Converts the received value to **byte**.",
            howToUse = @SourceCodeDoc(code = "_convert.toByte(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **byte**."
    )
    public byte toByte(int value) {
        return (byte)value;
    }

    public byte toByte(long value) {
        return (byte)value;
    }

    public byte toByte(short value) {
        return (byte)value;
    }

    @MethodDoc(
            description = "Converts the received value to **short**.",
            howToUse = @SourceCodeDoc(code = "_convert.toShort(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **short**."
    )
    public short toShort(int value) {
        return (short)value;
    }

    public short toShort(long value) {
        return (short)value;
    }

    public short toShort(byte value) {
        return (short)value;
    }

    @MethodDoc(
            description = "Converts the received value to **int**.",
            howToUse = @SourceCodeDoc(code = "_convert.toInt(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **int**."
    )
    public int toInt(byte value) {
        return (int)value;
    }

    public int toInt(long value) {
        return (int)value;
    }

    public int toInt(short value) {
        return (int)value;
    }

    public int toInt(float value) {
        return (int)value;
    }

    public int toInt(double value) {
        return (int)value;
    }

    @MethodDoc(
            description = "Converts the received value to **long**.",
            howToUse = @SourceCodeDoc(code = "_convert.toLong(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **long**."
    )
    public long toLong(byte value) {
        return (long)value;
    }

    public long toLong(int value) {
        return (long)value;
    }

    public long toLong(short value) {
        return (long)value;
    }

    public long toLong(float value) {
        return (long)value;
    }

    public long toLong(double value) {
        return (long)value;
    }

    @MethodDoc(
            description = "Converts the received value to **float**.",
            howToUse = @SourceCodeDoc(code = "_convert.toFloat(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **float**."
    )
    public float toFloat(double value) {
        return (float)value;
    }

    public float toFloat(int value) {
        return (float)value;
    }

    public float toFloat(long value) {
        return (float)value;
    }

    public float toFloat(short value) {
        return (float)value;
    }

    public float toFloat(byte value) {
        return (float)value;
    }

    @MethodDoc(
            description = "Converts the received value to **double**.",
            howToUse = @SourceCodeDoc(code = "_convert.toDouble(3456)"),
            parameters = @ParameterDoc(name = "value", description = "Value to be converted."),
            returnDescription = "Returns the value received in **double**."
    )
    public double toDouble(float value) {
        return (double)value;
    }

    public double toDouble(int value) {
        return (double)value;
    }

    public double toDouble(long value) {
        return (double)value;
    }

    public double toDouble(short value) {
        return (double)value;
    }

    public double toDouble(byte value) {
        return (double)value;
    }
    
    @MethodDoc(
            description = "Converts the received object to a generic object type.",
            howToUse = @SourceCodeDoc(code = "const genericObject = _convert.toObject(\"Text...\")\n"),
            parameters = @ParameterDoc(name = "object", description = "Object to be converted."),
            returnDescription = "Returns as a generic object type."
    )
    public Object toObject(Object o) {
        return (Object)o;
    }

    @MethodDoc(
            description = "Converts the received object into a Throwable type error.",
            howToUse = @SourceCodeDoc(
                    code = "const error = _error.createError(\"Serious failure.\")\n"
                            + "const asThrowable = _convert.toThrowable(error)\n"
                            + "_error.rise(asThrowable)"
            ),
            parameters = @ParameterDoc(name = "object", description = "Object to be converted."),
            returnDescription = "Returns the object transformed into a Throwable type error object."
    )
    public Throwable toThrowable(Object o) {
        return (Throwable)o;
    }
    
    @MethodDoc(
            description = "Converts the received object to an Error object.",
            howToUse = @SourceCodeDoc(
                    code = "const originalError = _error.createError(\"Serious failure.\")\n"
                            + "const generic = _convert.toObject(originalError)\n"
                            + "const backAsError = _convert.toError(generic)\n"
                            + "if (_error.isError(backAsError)) {\n"
                            + "    _error.info(\"It is really a serious failure...\")\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "object", description = "Object to be converted."),
            returnDescription = "Returns the object converted as Error."
    )
    public java.lang.Error toError(Object o) {
        return (java.lang.Error)o;
    }
    
    @MethodDoc(
            description = "Converts the received object to an Exception object.",
            howToUse = @SourceCodeDoc(
                    code = "const originalException = _error.createException(\"Serious failure.\")\n"
                            + "const generic = _convert.toObject(originalException)\n"
                            + "const backAsException = _convert.toException(generic)\n"
                            + "if (_error.isException(backAsException)) {\n"
                            + "    _error.info(\"It is really a serious failure...\")\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "object", description = "Object to be converted."),
            returnDescription = "Returns the object converted as Exception."
    )
    public Exception toException(Object o) {
        return (java.lang.Exception)o;
    }

	@MethodDoc(
         description = "Retrieves the object that represents a Java character encoding type.",
         parameters = @ParameterDoc(name = "name", description = "Name or code of the character encoding type."),
         returnDescription = "Returns the object that represents a character encoding type."
	)
	public Charset toCharset(String name) {
		return Charset.forName(name);
	}

    @MethodDoc(
            description = "Converts special characters in the text to ensure that they are valid in HTML.",
            howToUse = @SourceCodeDoc(
                    code = "// Will print: &euro;s A&ccedil;&atilde;o\n"
                            + "_out.print(_convert.toHTML(\"€s Ação\"))"
            ),
            parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
            returnDescription = "Text formatted with encoding of special characters in HTML."
    )
    public String toHTML(String content) {
        return StringEscapeUtils.escapeHtml4(content);
    }

    @MethodDoc(
            description = "Transforms the encoding of special HTML characters to plain text.",
            howToUse = @SourceCodeDoc(
                    code = "// Will print: €s Ação\n"
                            + "_out.print(_convert.fromHTML(\"&euro;s A&ccedil;&atilde;o\"))"
            ),
            parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
            returnDescription = "Text with encoding of special characters in HTML transformed to normal text."
    )
    public String fromHTML(String content) {
        return StringEscapeUtils.unescapeHtml4(content);
    }

    @MethodDoc(
            description = "Converts special characters in the text to ensure that they are valid in JSON.",
            howToUse = @SourceCodeDoc(
                    code = "// Will print: \\u20ACs A\\u00E7\\u00E3o\n"
                            + "_out.print(_convert.toJSON(\"€s Ação\"))"
            ),
            parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
            returnDescription = "Text formatted with encoding of special characters in JSON."
    )
    public String toJSON(String content) {
        return StringEscapeUtils.escapeJson(content);
    }

    @MethodDoc(
            description = "Transforms the encoding of special characters from JSON to normal text.",
            howToUse = @SourceCodeDoc(
                    code = "// Will print: €s Ação\n"
                            + "_out.print(_convert.toJSON(\"\\u20ACs A\\u00E7\\u00E3o\"))"
            ),
            parameters = @ParameterDoc(name = "content", description = "Content to be converted."),
            returnDescription = "Text with encoding of special characters in JSON transformed to normal text."
    )
    public String fromJSON(String content) {
        return StringEscapeUtils.unescapeJson(content);
    }
    
    @MethodDoc(
            description = "Initializes a UUID object with the received content.",
            parameters = @ParameterDoc(name = "value", description = "String with content in the UUID format."),
            returnDescription = "The initialized UUID object."
    )
    public UUID toUUID(String value) {
    	try{
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
    
    @MethodDoc(
            description = "Starts a file object in memory with the contents of the received bytes.",
            parameters = {
                    @ParameterDoc(name = "fileName", description = "Name of the file."),
                    @ParameterDoc(name = "contentType", description = "Type of content."),
                    @ParameterDoc(name = "bytes", description = "Bytes that represent the file content.")
            },
            returnDescription = "The initialized file object that allows the bytes to be manipulated as a file."
    )
    public File toFile(String fileName, String contentType, byte[] bytes) {
        return new File(fileName, contentType, new java.io.ByteArrayInputStream(bytes))
                .ensureJail(Config.getPathAppBase(getProteu()));
    }

	@MethodDoc(
         description = "Converts an array of primitive types to a list (collection).",
         parameters = @ParameterDoc(name = "array", description = "Array that will be converted into a list (collection)."),
         returnDescription = "New list with all array elements."
	)
	public List arrayToList(Object array) {
		ArrayList list = new ArrayList();
		for (int i = 0; i < Array.getLength(array); i++) {
			list.add(Array.get(array, i));
		}
		return list;
	}

	@MethodDoc(
         description = "Replace accents with the corresponding unaccented letter.",
         parameters = @ParameterDoc(name = "text", description = "Content that will be converted."),
         returnDescription = "Text without accents."
	)
	public String stripAccents(String text) {
		return org.apache.commons.lang3.StringUtils.stripAccents(text);
	}

	@MethodDoc(
         description = "Ensures that it is safe to use as a path in the file system or URL, converts \\ to /.",
         parameters = @ParameterDoc(name = "path", description = "Path that will be converted to ensure safety."),
         returnDescription = "Safe path."
	)
	public String safePath(String path) {
		return SafePath.path(path);
	}

	@MethodDoc(
         description = "Ensures that it is safe to use as a file name.",
         parameters = @ParameterDoc(name = "fileName", description = "Filename that will be converted to ensure security."),
         returnDescription = "Safe file name."
	)
	public String safeFileName(String fileName) {
		return SafePath.path(fileName);
	}

	@MethodDoc(
         description = "Ensures that it is safe to use as a file path in the system, adapting the / or \\ to the correct operating system format.",
         parameters = @ParameterDoc(name = "path", description = "System path that will be converted to ensure safety."),
         returnDescription = "Safe system path."
	)
	public String safeSystemPath(String systemPath) {
		return SafePath.systemPath(systemPath);
	}

	@MethodDoc(
         description = "Converts the text to be safely injected into the URL, used to describe the page content in SEO.",
         parameters = @ParameterDoc(name = "text", description = "Content that will be converted."),
         returnDescription = "Safe text to use in URLs."
	)
	public String slug(String text) {
		return safeFileName(stripAccents(text)).replaceAll("\\s", "-");
	}
}
