package com.nmbz.gwenyaplus.utils;


import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;

@Component
public class SecretKeyGenerator {

    private static final Logger logger = LoggerFactory.getLogger(SecretKeyGenerator.class);

    @Value("${jwt.secret-key.algorithm:HS512}") // Default to HS512 if not specified
    private String algorithm;

    @PostConstruct
    public String generateSecretKey() {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.forName(algorithm));
        String SECRET_KEY = Encoders.BASE64.encode(key.getEncoded());
        logger.info("Generated Secret Key: {}", SECRET_KEY);
        return SECRET_KEY;
    }
}
