package com.vldr2212.twofactorauth.service;

import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.exception.InvalidIdentifierException;
import com.vldr2212.twofactorauth.strategy.EmailProcessor;
import com.vldr2212.twofactorauth.strategy.IdentifierProcessor;
import com.vldr2212.twofactorauth.strategy.PhoneProcessor;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("IdentifierService - нормализация и валидация email/phone, явный тип и автоопределение")
class IdentifierServiceTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private IdentifierService identifierService;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @BeforeEach
    void setUp() {
        List<IdentifierProcessor> processors = List.of(
                new EmailProcessor(validator),
                new PhoneProcessor()
        );
        identifierService = new IdentifierService(processors);
    }

    @Test
    @DisplayName("normalizeAndValidate с явным типом - нормализует и валидирует корректный email")
    void normalizeAndValidate_withExplicitType_shouldNormalizeValidEmail() {
        // given
        String rawEmail = "  Test@Mail.com  ";

        // when
        String result = identifierService.normalizeAndValidate(rawEmail, IdentifierType.EMAIL);

        // then
        assertThat(result).isEqualTo("test@mail.com");
    }

    @Test
    @DisplayName("normalizeAndValidate с явным типом - бросает ошибку на некорректный email")
    void normalizeAndValidate_withExplicitType_shouldThrow_whenEmailInvalid() {
        // given
        String rawEmail = "not-an-email";

        // when / then
        assertThatThrownBy(() -> identifierService.normalizeAndValidate(rawEmail, IdentifierType.EMAIL))
                .isInstanceOf(InvalidIdentifierException.class);
    }

    @Test
    @DisplayName("normalizeAndValidate с явным типом - нормализует телефон с 8 в +7")
    void normalizeAndValidate_withExplicitType_shouldNormalizePhoneWithLeadingEight() {
        // given
        String rawPhone = "89111234567";

        // when
        String result = identifierService.normalizeAndValidate(rawPhone, IdentifierType.PHONE);

        // then
        assertThat(result).isEqualTo("+79111234567");
    }

    @Test
    @DisplayName("normalizeAndValidate с явным типом - бросает ошибку на некорректный телефон")
    void normalizeAndValidate_withExplicitType_shouldThrow_whenPhoneInvalid() {
        // given
        String rawPhone = "12345";

        // when / then
        assertThatThrownBy(() -> identifierService.normalizeAndValidate(rawPhone, IdentifierType.PHONE))
                .isInstanceOf(InvalidIdentifierException.class);
    }

    @Test
    @DisplayName("normalizeAndValidate без типа - определяет email по наличию @")
    void normalizeAndValidate_withoutType_shouldDetectEmail() {
        // given
        String rawEmail = "vldr@mail.com";

        // when
        String result = identifierService.normalizeAndValidate(rawEmail);

        // then
        assertThat(result).isEqualTo("vldr@mail.com");
    }

    @Test
    @DisplayName("normalizeAndValidate без типа - определяет телефон по отсутствию @ и наличию цифр")
    void normalizeAndValidate_withoutType_shouldDetectPhone() {
        // given
        String rawPhone = "+79111234567";

        // when
        String result = identifierService.normalizeAndValidate(rawPhone);

        // then
        assertThat(result).isEqualTo("+79111234567");
    }

    @Test
    @DisplayName("normalizeAndValidate без типа - бросает ошибку когда не подходит ни под один процессор")
    void normalizeAndValidate_withoutType_shouldThrow_whenNoProcessorMatches() {
        // given
        String unmatchesValue = "!!!!!!!!";

        // when / then
        assertThatThrownBy(() -> identifierService.normalizeAndValidate(unmatchesValue))
                .isInstanceOf(InvalidIdentifierException.class);
    }
}
