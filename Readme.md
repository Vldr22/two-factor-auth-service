![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Quarkus](https://img.shields.io/badge/Quarkus-3.38.0-4695EB?logo=quarkus&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-build-1f6fb2?logo=apachemaven&logoColor=white) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4479A1?logo=postgresql&logoColor=white) ![Docker](https://img.shields.io/badge/Docker%20Compose-ready-2496ED?logo=docker&logoColor=white) ![Swagger](https://img.shields.io/badge/OpenAPI-3.1-85EA2D?logo=swagger&logoColor=black) ![JaCoCo](https://img.shields.io/badge/JaCoCo-coverage-D5A93E)

# Two-Factor Auth Service

REST-сервис условной двухфакторной авторизации по одноразовому коду. Клиент запрашивает код для входа (через email/phone), передаёт полученный код для входа, проверяет статус последней попытки.

## Технологический стек

- **Backend:** Java 21, Quarkus 3.38.0 (RESTEasy Reactive)
- **БД:** PostgreSQL 18 + Hibernate ORM Panache, миграции через Liquibase
- **Документация:** SmallRye OpenAPI 3.1 (Swagger UI)
- **Rate limiting:** Bucket4j (по IP)
- **Контейнеризация:** Docker, Docker Compose
- **Тесты:** JUnit 5, Mockito, AssertJ, rest-assured (интеграционные), Datafaker; покрытие — JaCoCo

## Возможности и ключевые решения

- Генерация одноразового 6-значного кода: без лидирующего нуля, без повторения соседних цифр, уникален относительно всех ранее выданных кодов для текущего пользователя.
- Проверка кода с учётом срока действия и лимита неуспешных попыток; при истечении срока или превышении лимита код помечается 'FAILED'.
- Единый идентификатор входа - email или phone, определяется автоматически по формату либо передаётся явно.

Решения, на которые стоит обратить внимание:

- **Стратегия обработки идентификаторов:** email и phone обрабатываются через общий интерфейс (паттерн Стратегия), что упрощает возможность добавление новых способов аутентификации.
- **Код нигде не хранится в открытом виде** - только HMAC-SHA256 хеш с секретом в БД.
- **Ошибки входа нарочно неинформативны** - неверный код, отсутствующий код и незнакомый пользователь возвращают один и тот же ответ, чтобы не подсказывать атакующему, что именно не так.
- **Генерация кода гарантированно не повторяет предыдущие** - при коллизии просто перегенерируется.
- **Rate limiting по IP** на всех трёх эндпоинтах - от простой защиты до предотвращения перебора.

## API

Базовый путь — `/api/v1/auth`.

| Метод  | Путь                    | Описание                                   |
| ------ | ----------------------- | ------------------------------------------- |
| `POST` | `/api/v1/auth/code`     | Сгенерировать код для входа                 |
| `POST` | `/api/v1/auth/login`    | Войти по коду                               |
| `GET`  | `/api/v1/auth/status`   | Получить статус последней попытки входа     |

**Запрос `/code`:**
```json
{
  "identifier": "user@mail.com",
  "identifierType": "EMAIL"
}
```

**Ответ `201 Created`:**
```json
{
  "code": "943726",
  "expiresAt": "2026-08-05T12:15:50"
}
```

**Запрос `/login`:**
```json
{
  "identifier": "user@mail.com",
  "identifierType": "EMAIL",
  "code": "943726"
}
```

**Ответ `200 OK`:**
```json
{
  "message": "Вход успешно выполнен"
}
```

**Запрос `/status`:**
```
GET /api/v1/auth/status?identifier=user@mail.com
```

**Ответ `200 OK`:**
```json
{
  "loginStatus": "SUCCESS",
  "lastAttemptAt": "2026-08-08T02:18:09"
}
```

Значения `loginStatus`: `SUCCESS` (был успешный вход), `FAILED` (попытка провалена или код истёк), `NO_ATTEMPTS` (попыток входа ещё не было). Подробности — в Swagger.

### Поведение и коды ответов

- **Код верный, срок не истёк, лимит попыток не исчерпан** — `200`, вход выполнен, код помечается 'USED'.
- **Код неверный / пользователь или активный код не найден** — `400`, единый нейтральный ответ.
- **Срок действия кода истёк** — `409`, код помечается 'FAILED'.
- **Превышен лимит попыток ввода кода** — `429`, код помечается 'FAILED'.
- **Превышен лимит запросов (rate limit)** — `429`.
- **Невалидный идентификатор (email/телефон)** — `400`.

Полная спецификация — [docs/api-docs.yaml](docs/api-docs.yaml). **Swagger UI** доступен только в dev-профиле: `http://localhost:8080/q/swagger-ui`; в prod-профиле отключён.

![Swagger UI](docs/images/swagger-ui.png)


## Быстрый старт
Требуется **Docker** и **JDK 21**
```bash
cp .env.example .env                # заполнить значениями
./mvnw clean package -DskipTests
docker compose up -d --build
```
Приложение доступно через: `http://localhost:8080`.

## Тестирование
```bash
./mvnw verify
```

Проект покрыт unit-тестами (Mockito) и интеграционными тестами (`@QuarkusTest` + rest-assured).
Интеграционные тесты поднимают реальную БД через Testcontainers и проверяют полный HTTP-флоу.

Отчёт о покрытии - `target/site/jacoco/index.html`. Интеграционные тесты не покрываются отчетом jacoco

![JaCoCo coverage](docs/images/jacoco.png)