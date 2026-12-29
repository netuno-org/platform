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

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import io.jsonwebtoken.security.SignatureAlgorithm;

import org.apache.logging.log4j.LogManager;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ResourceException;

import javax.crypto.SecretKey;

import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;

/**
 * JWT (JSON Web Token) - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 * @author Érica Ferreira
 */
@Resource(name = "jwt")
@LibraryDoc(
        title = "JWT",
        introduction = "Handling JSON Web Tokens."
)
public class JWT extends ResourceBase {
    private static org.apache.logging.log4j.Logger logger = LogManager.getLogger(JWT.class);
    private boolean enabled = false;
    private SecretKey key = null;

    public JWT(Proteu proteu, Hili hili) {
        super(proteu, hili);
        if (!Config.isAppConfigLoaded(proteu)) {
            return;
        }
        isEnabled();
    }

    public JWT(Proteu proteu, Hili hili, SecretKey key) {
        super(proteu, hili);
        this.key = key;
        isEnabled();
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        getProteu().getConfig().set("_jwt", getProteu().getConfig().getValues("_app:config").getValues("jwt"));
        init();
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeServiceConfiguration)
    private void beforeServiceConfiguration() {
        init();
    }

    public JWT init() throws ResourceException {
        return new JWT(getProteu(), getHili());
    }

    public JWT init(String secret) throws ResourceException {
        if (secret.isEmpty() || secret.length() < 16) {
            throw new ResourceException("JWT secret is weak! Please choose a more secure secret with at least 16 characters.");
        }
        JWT jwt = new JWT(getProteu(), getHili());
        jwt.setHMACKeyFromSecret(secret);
        return jwt;
    }

    public JWT init(SecretKey key) throws ResourceException {
        JWT jwt = new JWT(getProteu(), getHili());
        jwt.key(key);
        return jwt;
    }

    @MethodDoc(
            description = "Checks whether the JWT is enabled.",
            returnDescription = "Returns whether it is enabled."
    )
    public boolean enabled() {
        return enabled;
    }
    public boolean isEnabled() {
        return enabled();
    }

    public JWT enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    public JWT setEnabled(boolean enabled) {
        return enabled(enabled);
    }

    public JWT setHMACKeyFromSecret(String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        return this;
    }

    public SecretKey getHMACKeyFromSecret(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public SecretKey key() {
        return key;
    }

    public SecretKey getKey() {
        return key();
    }

    public JWT key(SecretKey key) {
        this.key = key;
        return this;
    }

    public JWT setKey(SecretKey key) {
        return key(key);
    }

    @MethodDoc(
            description = "Generates a token through jwtBuilder.",
            parameters = @ParameterDoc(name = "Values", description = "Values for the jwtBuilder."),
            returnDescription = "Returns what was generated."
    )
    public String token(Values data) {
        JwtBuilder jwtBuilder = Jwts.builder();
        jwtBuilder.claim("token_type", "Bearer");
        /*jwtBuilder.claim("expires_in", 86400);
        JWT refreshToken = init();
        refreshToken.token(
                new Values()
                        .set("expires", System.currentTimeMillis() + 600000)
                        .set("expires_in", System.currentTimeMillis() + 600000)
        );*/
        jwtBuilder.claim("uid", new UID(getProteu(), getHili()).generate());
        for (String key : data.keys()) {
            jwtBuilder.claim(key, data.get(key));
        }
        return jwtBuilder.signWith(key()).compact();
    }

    @MethodDoc(
            description = "Encodes the inserted body value.",
            parameters = @ParameterDoc(name = "body", description = "Body value."),
            returnDescription = "Returns the encoded value."
    )
    public String encode(Values body) {
        return encode(new Values(), body);
    }

    @MethodDoc(
            description = "Encodes the inserted header and body values.",
            parameters = {
                    @ParameterDoc(name = "header", description = "Header value."),
                    @ParameterDoc(name = "body", description = "Body value.")
            },
            returnDescription = "Returns the encoded values."
    )
    public String encode(Values header, Values body) {
        JwtBuilder jwtBuilder = Jwts.builder();
        header.keys().forEach(key -> {
            jwtBuilder.header().add(key, header.get(key));
        });
        body.keys().forEach(key -> {
            jwtBuilder.claim(key, body.get(key));
        });
        return jwtBuilder.signWith(key()).compact();
    }
    @MethodDoc(
            description = "Decodes the token, returning the header and body values.",
            parameters = @ParameterDoc(name = "token", description = "Access code."),
            returnDescription = "Returns the decoded values."
    )
    public Values decode(String token) {
        Jws<Claims> jwtParts = Jwts.parser().verifyWith(key()).build().parseSignedClaims(token);
        JwsHeader jwtHeader = jwtParts.getHeader();
        Claims jwtPayload = jwtParts.getPayload();
        Values header = new Values();
        jwtHeader.keySet().forEach(key -> {
            header.set(key.toString(), jwtHeader.get(key));
        });
        Values body = new Values();
        jwtPayload.keySet().forEach(key -> {
            body.set(key, jwtPayload.get(key));
        });
        return new Values().set("header", header)
                .set("body", body)
                .set("signature", jwtParts.getDigest());
    }

    public Values data(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
            Values data = new Values();
            for (String key : claims.keySet()) {
                data.set(key, claims.get(key));
            }
            return data;
        } catch (Exception e) {
            logger.fatal(e);
            return null;
        }
    }

    @MethodDoc(
            description = "Gets the signing algorithm type for ECDSA.",
            parameters = @ParameterDoc(
                    name = "bits",
                    description = "Number of bits in the signature algorithm, which can be 256, 384 or 512."
            ),
            returnDescription = "Returns the signature algorithm type object."
    )
    public SignatureAlgorithm algorithmES(int bits) {
        try {
            return (SignatureAlgorithm)Jwts.SIG.class.getDeclaredField("ES"+ bits).get(null);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new ResourceException(e.toString() +" >> The quantity of bits available in the signature algorithm is 256, 384, or 512.");
        }
    }

    @MethodDoc(
            description = "Gets the signing algorithm type for HMAC.",
            parameters = @ParameterDoc(
                    name = "bits",
                    description = "Number of bits in the signature algorithm, which can be 256, 384 or 512."
            ),
            returnDescription = "Returns the signature algorithm type object."
    )
    public MacAlgorithm algorithmHS(int bits) {
        try {
            return (MacAlgorithm)Jwts.SIG.class.getDeclaredField("HS"+ bits).get(null);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new ResourceException(e.toString() +" >> The quantity of bits available in the signature algorithm is 256, 384, or 512.");
        }
    }
    
    @MethodDoc(
            description = "Gets the signing algorithm type for RSASSA-PSS and MGF1.",
            parameters = @ParameterDoc(
                    name = "bits",
                    description = "Number of bits in the signature algorithm, which can be 256, 384 or 512."
            ),
            returnDescription = "Returns the signature algorithm type object."
    )
    public SignatureAlgorithm algorithmPS(int bits) {
        try {
            return (SignatureAlgorithm)Jwts.SIG.class.getDeclaredField("PS"+ bits).get(null);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new ResourceException(e.toString() +" >> The quantity of bits available in the signature algorithm is 256, 384, or 512.");
        }
    }

    @MethodDoc(
            description = "Gets the signing algorithm type for RSASSA-PKCS1-v1_5.",
            parameters = @ParameterDoc(
                    name = "bits",
                    description = "Number of bits in the signature algorithm, which can be 256, 384 or 512."
            ),
            returnDescription = "Returns the signature algorithm type object."
    )
    public SignatureAlgorithm algorithmRS(int bits) {
        try {
            return (SignatureAlgorithm)Jwts.SIG.class.getDeclaredField("RS"+ bits).get(null);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new ResourceException(e.toString() +" >> The quantity of bits available in the signature algorithm is 256, 384, or 512.");
        }
    }
}
