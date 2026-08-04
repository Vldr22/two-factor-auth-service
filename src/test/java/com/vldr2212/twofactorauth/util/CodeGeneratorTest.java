package com.vldr2212.twofactorauth.util;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


@DisplayName("CodeGenerator - генерация кода подтверждения")
public class CodeGeneratorTest {

    @Test
    @DisplayName("generate - возвращает код из 6 цифр")
    void generate_shouldReturnSixDigits() {
        // when
        String code = CodeGenerator.generate();

        //then
        assertThat(code).hasSize(6);
    }

    @RepeatedTest(100)
    @DisplayName("generate - код состоит из цифр")
    void generate_shouldReturnOnlyDigits() {
        //when
        String code = CodeGenerator.generate();

        //then
        assertThat(code).containsOnlyDigits();
    }

    @RepeatedTest(100)
    @DisplayName("generate - отсутствуют лидирующие нули")
    void generate_shouldFirstElementNotNull() {
        //when
        String code = CodeGenerator.generate();

        //then
        assertThat(code.charAt(0)).isNotEqualTo('0');
    }


    @RepeatedTest(100)
    @DisplayName("generate - соседние цифры не дублируются")
    void  generate_shouldAdjacentDigitsNotRepeat() {
        //when
        String code = CodeGenerator.generate();

        //then
        for (int i = 1; i < code.length(); i++) {
            assertThat(code.charAt(i))
                    .as("Соседние цифры не должны совпадать в коде: %s", code)
                    .isNotEqualTo(code.charAt(i-1));
        }

    }
}
