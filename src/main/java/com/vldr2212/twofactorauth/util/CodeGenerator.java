package com.vldr2212.twofactorauth.util;

import lombok.experimental.UtilityClass;

import java.security.SecureRandom;

/**
 * Генерирует 6-значный код: без лидирующего нуля и без повтора соседних цифр
 */
@UtilityClass
public class CodeGenerator {

    private final int CODE_LENGTH = 6;

    public String generate() {
        SecureRandom secureRandom = new SecureRandom();
        int[] digits = new int[CODE_LENGTH];

        digits[0] = secureRandom.nextInt(1, 10);

        for (int i = 1; i < CODE_LENGTH; i++) {
            int prev = digits[i - 1];
            int next = secureRandom.nextInt(0, 10);

            while (prev == next) {
                next = secureRandom.nextInt(0, 10);
            }

            digits[i] = next;
        }

        return convertToString(digits);
    }

    private String convertToString(int[] digits) {
        char[] chars = new char[digits.length];
        for (int i = 0; i < digits.length; i++) {
            chars[i] = Character.forDigit(digits[i], 10);
        }
        return  new String(chars);
    }
}