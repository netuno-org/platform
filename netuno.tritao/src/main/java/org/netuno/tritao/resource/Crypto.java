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

import org.apache.commons.codec.digest.Crypt;
import org.apache.commons.codec.digest.DigestUtils;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.PsamataException;
import org.netuno.psamata.crypto.AES256;
import org.netuno.psamata.crypto.BCrypt;
import org.netuno.psamata.crypto.DES;
import org.netuno.psamata.crypto.MD5;
import org.netuno.tritao.hili.Hili;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.InvalidParameterSpecException;

import org.netuno.psamata.crypto.HMAC;

/**
 * Crypto - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "crypto")
@LibraryDoc(
        title = "Crypto",
        introduction = "Data encryption algorithms."
)
public class Crypto extends ResourceBase {

    public Crypto(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Decrypts AES256-encoded content.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Key used in encryption."),
                    @ParameterDoc(name = "content", description = "Data content encrypted with AES256.")
            },
            returnDescription = "Decrypted original content."
    )
    public String aes256Decrypt(String key, String content) throws NoSuchPaddingException, InvalidAlgorithmParameterException, NoSuchAlgorithmException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, InvalidKeySpecException {
        return AES256.decrypt(key, content);
    }

    @MethodDoc(
            description = "Encrypts data with AES256.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encryption."),
                    @ParameterDoc(name = "content", description = "Content to be encrypted with AES256.")
            },
            returnDescription = "Data encrypted with AES256."
    )
    public String aes256Encrypt(String key, String content) throws NoSuchPaddingException, NoSuchAlgorithmException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, InvalidKeySpecException, InvalidParameterSpecException, UnsupportedEncodingException {
        return AES256.encrypt(key, content);
    }

    @MethodDoc(
            description = "It encodes the data with HMAC256, which serves to guarantee integrity and authenticity.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encoding."),
                    @ParameterDoc(name = "content", description = "Content to be encoded with HMAC256.")
            },
            returnDescription = "Data encoded with HMAC256."
    )
    public byte[] hmac256(byte[] key, byte[] content) throws NoSuchAlgorithmException, InvalidKeyException {
        return HMAC.encrypt256(key, content);
    }

    //repetido?
    public byte[] hmac256(String key, String content) throws NoSuchAlgorithmException, InvalidKeyException, UnsupportedEncodingException {
        return HMAC.encrypt256(key, content);
    }

    @MethodDoc(
            description = "Encodes data with HMAC256 and converts to hexadecimal, which serves to guarantee integrity and authenticity.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encoding."),
                    @ParameterDoc(name = "content", description = "Content to be encoded with HMAC256.")
            },
            returnDescription = "Data encoded with HMAC256 and in hexadecimal format."
    )
    public String hmac256Hex(byte[] key, byte[] content) throws NoSuchAlgorithmException, InvalidKeyException {
        return HMAC.encrypt256Hex(key, content);
    }

    public String hmac256Hex(String key, String content) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        return HMAC.encrypt256Hex(key, content);
    }

    @MethodDoc(
            description = "Encodes data with HMAC256 and converts to Base64, which serves to guarantee integrity and authenticity.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encoding."),
                    @ParameterDoc(name = "content", description = "Content to be encoded with HMAC256.")
            },
            returnDescription = "Data encoded with HMAC256 and in Base64 format."
    )
    public String hmac256Base64(byte[] key, byte[] content) throws NoSuchAlgorithmException, InvalidKeyException {
        return HMAC.encrypt256Base64(key, content);
    }

    public String hmac256Base64(String key, String content) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        return HMAC.encrypt256Base64(key, content);
    }

    @MethodDoc(
            description = "Encodes data with SHA256 (SHA-2) and converts binary encryption to hexadecimal.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Content encrypted in SHA256 (SHA2) and converted to hexadecimal."
    )
    public String sha256(byte[] data) {
        return DigestUtils.sha256Hex(data);
    }

    public String sha256(String content) {
        return DigestUtils.sha256Hex(content);
    }

    @MethodDoc(
            description = "Encodes data with SHA256 (SHA-2) and returns binary encryption.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Binary data of the content encrypted in SHA256 (SHA-2)."
    )
    public byte[] sha256AsBytes(byte[] data) {
        return DigestUtils.sha256(data);
    }

    public byte[] sha256AsBytes(String content) {
        return DigestUtils.sha256(content);
    }

    @MethodDoc(
            description = "Encodes data with SHA384 (SHA-2) and converts binary encryption to hexadecimal.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Content encrypted in SHA384 (SHA2) and converted to hexadecimal."
    )
    public String sha384(byte[] data) {
        return DigestUtils.sha384Hex(data);
    }

    public String sha384(String content) {
        return DigestUtils.sha384Hex(content);
    }

    @MethodDoc(
            description = "Encodes data with SHA384 (SHA-2) and returns binary encryption.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Binary data of the content encrypted in SHA384 (SHA-2)."
    )
    public byte[] sha384AsBytes(byte[] data) {
        return DigestUtils.sha384(data);
    }

    public byte[] sha384AsBytes(String content) {return DigestUtils.sha384(content);}

    @MethodDoc(
            description = "Encodes data with SHA512 (SHA-2) and converts binary encryption to hexadecimal.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Content encrypted in SHA512 (SHA2) and converted to hexadecimal."
    )
    public String sha512(byte[] data) {
    	return DigestUtils.sha512Hex(data);
    }
    
    public String sha512(String content) {
    	return DigestUtils.sha512Hex(content);
    }

    @MethodDoc(
            description = "Encodes data with SHA512 (SHA-2) and returns binary encryption.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Binary data of the content encrypted in SHA512 (SHA-2)."
    )
    public byte[] sha512AsBytes(byte[] data) {
    	return DigestUtils.sha512(data);
    }
    @MethodDoc(
            description = "Encodes data with SHA512 (SHA-512) and returns binary encryption.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Binary data of the content encrypted in SHA512 (SHA-2)."
    )
    public byte[] sha512AsBytes(String content) {
    	return DigestUtils.sha512(content);
    }

    @MethodDoc(
            description = "Encodes data with DES and returns the encrypted binary data.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encoding."),
                    @ParameterDoc(name = "content", description = "Content to be encrypted."),
                    @ParameterDoc(name = "charset", description = "Charset.")
            },
            returnDescription = "Binary data of the content encrypted with desEncode."
    )
    public byte[] desEncode(String key, String content, String charset) throws PsamataException {
        return new DES(key, charset).encode(content);
    }
    public byte[] desEncode(String key, String content) throws PsamataException {
        return new DES(key).encode(content);
    }

    @MethodDoc(
            description = "Encodes data with DES and returns the encrypted content as a Base64 string.",
            parameters = {
                    @ParameterDoc(name = "key", description = "Secret key for encoding."),
                    @ParameterDoc(name = "content", description = "Content to be encrypted."),
                    @ParameterDoc(name = "charset", description = "Charset.")
            },
            returnDescription = "String of the content encrypted with desEncode in Base64 format."
    )
    public String desEncodeBase64(String key, String content, String charset) throws PsamataException {
        Convert convert = resource(Convert.class);
        return convert.toBase64(new DES(key, charset).encode(content));
    }
    @MethodDoc(
            description = "Decodes data encrypted with DES.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be decrypted."),
                    @ParameterDoc(name = "data", description = "Data to be decrypted.")
            },
            returnDescription = "Decrypted content."
    )
    public String desDecode(String key, byte[] data) throws PsamataException {
        return new DES(key).decode(data);
    }
    @MethodDoc(
            description = "Decodes data encrypted with DES using the specified character set.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be decrypted."),
                    @ParameterDoc(name = "data", description = "Data to be decrypted."),
                    @ParameterDoc(name = "charset", description = "Charset.")
            },
            returnDescription = "Decrypted content."
    )
    public String desDecode(String key, byte[] data, String charset) throws PsamataException {
        return new DES(key, charset).decode(data);
    }
    @MethodDoc(
            description = "Decodes Base64-encoded data encrypted with DES using the specified character set.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be decrypted."),
                    @ParameterDoc(name = "data", description = "Base64-encoded data to be decrypted."),
                    @ParameterDoc(name = "charset", description = "Charset.")
            },
            returnDescription = "Decrypted content from Base64."
    )
    public String desDecodeBase64(String key, String data, String charset) throws PsamataException {
        Convert convert = resource(Convert.class);
        return new DES(key, charset).decode(convert.fromBase64AsBytes(data));
    }
    @MethodDoc(
            description = "Generates a BCrypt salt.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "The generated BCrypt salt."
    )
    public String bcryptSalt() {
        return BCrypt.gensalt();
    }
    @MethodDoc(
            description = "Generates a BCrypt salt with the specified number of rounds.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "The generated BCrypt salt."
    )
    public String bcryptSalt(int rounds) {
        return BCrypt.gensalt(rounds);
    }
    @MethodDoc(
            description = "Generates a BCrypt salt with the specified number of rounds and secure random source.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be encrypted."),
                    @ParameterDoc(
                            name = "secureRandom",
                            description = "Random value generated with initSecure."
                    )
            },
            returnDescription = "The generated BCrypt salt."
    )
    public String bcryptSalt(int rounds, SecureRandom secureRandom) {
        return BCrypt.gensalt(rounds, secureRandom);
    }

    @MethodDoc(
            description = "Generates a hash from the string and salt.",
            howToUse = @SourceCodeDoc(code = "let hash = _crypto.bcryptHash('netuno',_crypto.bcryptSalt(10))"),
            parameters = {
                    @ParameterDoc(name = "password", description = "Password or string to be hashed."),
                    @ParameterDoc(name = "salt", description = "Salt generated with bcryptSalt.")
            },
            returnDescription = "Result of hashing the string."
    )
    public String bcryptHash(String password, String salt) {
        return BCrypt.hashpw(password, salt);
    }

    @MethodDoc(
            description = "Checks whether a string and a hash match.",
            howToUse = @SourceCodeDoc(
                    code = "_out.println(_crypto.bcryptCheck('text', _crypto.bcryptHash('text',_crypto.bcryptSalt(10))))"
            ),
            parameters = {
                    @ParameterDoc(name = "plaintext", description = "Plaintext string to be verified."),
                    @ParameterDoc(name = "hashed", description = "Hashed content.")
            },
            returnDescription = "Verification result, returning true if the string and hash match."
    )
    public boolean bcryptCheck(String plaintext, String hashed) {
        return BCrypt.checkpw(plaintext, hashed);
    }

    @MethodDoc(
            description = "Encodes data with MD5 and returns 128-bit encryption.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Data of the content encrypted in MD5."
    )
    public byte[] md5(String content) throws PsamataException {
        return MD5.crypt(content);
    }
    @MethodDoc(
            description = "Encodes data with MD5 and converts the encryption to hexadecimal.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Data of the content encrypted in MD5 and converted to hexadecimal format."
    )

    public String md5Hex(String content) throws PsamataException {
        return MD5.cryptHex(content);
    }
    @MethodDoc(
            description = "Encodes data with MD5 and returns the encryption in Base64.",
            parameters = @ParameterDoc(name = "content", description = "Content to be encrypted."),
            returnDescription = "Data of the content encrypted in MD5 and encoded in Base64."
    )
    public String md5Base64(String content) throws PsamataException {
        return MD5.cryptBase64(content);
    }
    @MethodDoc(
            description = "Encodes data with cryptHash.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be encrypted."),
                    @ParameterDoc(name = "salt", description = "Hash salt to be used in encryption.")
            },
            returnDescription = "Data of the content encrypted with cryptHash."
    )
    public String cryptHash(String key, String salt) {
        return Crypt.crypt(key, salt);
    }

    @MethodDoc(
            description = "Encodes data with cryptHash.",
            parameters = {
                    @ParameterDoc(name = "content", description = "Content to be encrypted."),
                    @ParameterDoc(name = "salt", description = "Hash salt to be used in encryption.")
            },
            returnDescription = "Data of the content encrypted with cryptHash."
    )
    public String cryptHash(String key) {
        return Crypt.crypt(key);
    }

    public String cryptHash(byte[] key, String salt) {
        return Crypt.crypt(key, salt);
    }

    public String cryptHash(byte[] key) {
        return Crypt.crypt(key);
    }


}
