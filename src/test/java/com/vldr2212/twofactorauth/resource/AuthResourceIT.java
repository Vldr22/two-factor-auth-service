package com.vldr2212.twofactorauth.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vldr2212.twofactorauth.domain.IdentifierType;
import com.vldr2212.twofactorauth.domain.LoginCodeStatus;
import com.vldr2212.twofactorauth.dto.*;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
@DisplayName("AuthResource - генерация кода, вход и получение статуса через реальные email/phone")
class AuthResourceIT {

    private static final String CODE_PATH = "/api/v1/auth/code";
    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String STATUS_PATH = "/api/v1/auth/status";

    private static final Faker faker = new Faker();

    @Inject
    ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /code - возвращает код и время истечения для email")
    void generate_shouldReturnCode_whenEmailValid() throws Exception {
        String email = uniqueEmail();
        GenerationCodeRequest request = new GenerationCodeRequest(email, IdentifierType.EMAIL);

        GenerationCodeResponse response = given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(CODE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .as(GenerationCodeResponse.class);

        assertThat(response.code()).isNotNull();
        assertThat(response.expiresAt()).isNotNull();
    }

    @Test
    @DisplayName("POST /code - возвращает код и время истечения для телефона")
    void generate_shouldReturnCode_whenPhoneValid() throws Exception {
        String phone = uniquePhone();
        GenerationCodeRequest request = new GenerationCodeRequest(phone, IdentifierType.PHONE);

        GenerationCodeResponse response = given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(CODE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .as(GenerationCodeResponse.class);

        assertThat(response.code()).isNotNull();
        assertThat(response.expiresAt()).isNotNull();
    }

    @Test
    @DisplayName("POST /code - возвращает 400 когда email некорректный")
    void generate_shouldFail_whenEmailInvalid() throws Exception {
        GenerationCodeRequest request = new GenerationCodeRequest("not-an-email", IdentifierType.EMAIL);

        given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(CODE_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("POST /login - успешный вход по email с корректным кодом")
    void login_shouldSucceed_whenEmailAndCodeValid() throws Exception {
        String email = uniqueEmail();
        String code = generateCode(email, IdentifierType.EMAIL);

        LoginRequest loginRequest = new LoginRequest(email, IdentifierType.EMAIL, code);

        LoginResponse response = given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(loginRequest))
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginResponse.class);

        assertThat(response.message()).isNotBlank();
    }

    @Test
    @DisplayName("POST /login - успешный вход по телефону с корректным кодом")
    void login_shouldSucceed_whenPhoneAndCodeValid() throws Exception {
        String phone = uniquePhone();
        String code = generateCode(phone, IdentifierType.PHONE);

        LoginRequest loginRequest = new LoginRequest(phone, IdentifierType.PHONE, code);

        LoginResponse response = given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(loginRequest))
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginResponse.class);

        assertThat(response.message()).isNotBlank();
    }

    @Test
    @DisplayName("POST /login - возвращает ошибку когда код неверный")
    void login_shouldFail_whenCodeInvalid() throws Exception {
        String email = uniqueEmail();
        generateCode(email, IdentifierType.EMAIL);

        LoginRequest invalidLoginRequest = new LoginRequest(email, IdentifierType.EMAIL, "000000");

        given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(invalidLoginRequest))
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("GET /status - возвращает статус USED после успешного входа")
    void getStatus_shouldReturnUsed_afterSuccessfulLogin() throws Exception {
        String email = uniqueEmail();
        String code = generateCode(email, IdentifierType.EMAIL);

        LoginRequest loginRequest = new LoginRequest(email, IdentifierType.EMAIL, code);
        given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(loginRequest))
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(200);

        LoginStatusResponse response = given()
                .queryParam("identifier", email)
                .when()
                .get(STATUS_PATH)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginStatusResponse.class);

        assertThat(response.loginCodeStatus()).isEqualTo(LoginCodeStatus.USED);
    }

    @Test
    @DisplayName("GET /status - определяет тип по телефону без явного указания")
    void getStatus_shouldDetectPhoneType_withoutExplicitParam() throws Exception {
        String phone = uniquePhone();
        generateCode(phone, IdentifierType.PHONE);

        LoginStatusResponse response = given()
                .queryParam("identifier", phone)
                .when()
                .get(STATUS_PATH)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginStatusResponse.class);

        assertThat(response.loginCodeStatus()).isEqualTo(LoginCodeStatus.ACTIVE);
    }

    @Test
    @DisplayName("POST /login - возвращает 429 при превышении лимита неверных попыток")
    void login_shouldFail_withTooManyRequests_whenMaxAttemptsExceeded() throws Exception {
        String email = uniqueEmail();
        generateCode(email, IdentifierType.EMAIL);

        exhaustAttempts(email, 3);

        assertLoginFails(email, "000000", 429);
    }

    private void exhaustAttempts(String identifier, int attempts) throws Exception {
        LoginRequest invalidRequest = new LoginRequest(identifier, IdentifierType.EMAIL, "000000");
        for (int i = 0; i < attempts; i++) {
            given()
                    .contentType(ContentType.JSON)
                    .body(objectMapper.writeValueAsString(invalidRequest))
                    .when()
                    .post(LOGIN_PATH)
                    .then()
                    .statusCode(400);
        }
    }


    private String generateCode(String identifier, IdentifierType type) throws Exception {
        GenerationCodeRequest request = new GenerationCodeRequest(identifier, type);
        GenerationCodeResponse response = given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(CODE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .as(GenerationCodeResponse.class);

        return response.code();
    }

    private void assertLoginFails(String identifier, String code, int expectedStatus) throws Exception {
        LoginRequest request = new LoginRequest(identifier, IdentifierType.EMAIL, code);
        given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(expectedStatus);
    }


    private String uniqueEmail() {
        return faker.internet().emailAddress();
    }

    private String uniquePhone() {
        return "+7" + faker.number().digits(10);
    }
}