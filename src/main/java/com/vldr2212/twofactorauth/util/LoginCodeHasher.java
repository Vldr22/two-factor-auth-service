package com.vldr2212.twofactorauth.util;

import lombok.experimental.UtilityClass;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Хеширует код входа через алгоритм HmacSHA256 + секрет строка.
 * Сырой код нигде не хранится
 */
@UtilityClass
public class LoginCodeHasher {

    private final String ALGORITHM = "HmacSHA256";

    public String hash(String code, String secret) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            mac.init(keySpec);

            byte[] hashBytes = mac.doFinal(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash login code", e);
        }
    }
}