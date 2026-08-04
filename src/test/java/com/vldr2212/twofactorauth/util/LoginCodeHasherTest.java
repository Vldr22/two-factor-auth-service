package com.vldr2212.twofactorauth.util;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LoginCodeHasher - хэширование кода через HMAC-SHA256")
public class LoginCodeHasherTest {

    private static final String SECRET = "secret-string-value";
    private static final String CODE = "123456";

    @Test
    @DisplayName("hash - одинаковый входа дает одинаковых выход")
    void hash_shouldIdempotence_whenSameInput() {
        //when
        String firstHash = LoginCodeHasher.hash(CODE, SECRET);
        String secondHash = LoginCodeHasher.hash(CODE, SECRET);

        //then
        assertThat(firstHash).isEqualTo(secondHash);
    }

    @Test
    @DisplayName("hash - разные секреты дают разный результат")
    void hash_shouldDiffer_whenDifferentSecret() {
        //when
        String firstHash = LoginCodeHasher.hash(CODE, SECRET);
        String secondHash = LoginCodeHasher.hash(CODE, "not-equels-secret");

        //then
        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    @DisplayName("hash - разные коды дают разные хэши")
    void  hash_shouldDiffer_whenDifferentCode() {
        String firstHash = LoginCodeHasher.hash("123896", SECRET);
        String secondHash = LoginCodeHasher.hash("141451", SECRET);

        //then
        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    @DisplayName("hash - результат хэширования не совпадает с сырым кодом")
    void  hash_shouldNotEqualsRawCode() {
        //when
        String hash = LoginCodeHasher.hash(CODE, SECRET);

        //then
        assertThat(hash).isNotEqualTo(CODE);
    }

}
